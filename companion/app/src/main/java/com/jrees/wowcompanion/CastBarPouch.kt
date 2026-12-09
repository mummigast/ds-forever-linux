package com.jrees.wowcompanion

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View

/**
 * cb21 THE ITEM POUCH ON THE TAP-TO-CAST BAR (Linux Streaming Edition, 2026-12-09; the user: "Tap to cast bar with items on, like toys,
 * food etc, bindable by the user ... we just add a special button, where we then can bind items to"; the picks: "Start with 8, one
 * shared pouch. Only for tap to cast bar."). The add-on half: ActionBar cb21 (the pouch's store and its cells 27-34 on the castbar row)
 * and Book b103 (the edits). The model: [CastStripModel.Bar.pouch], the edits' taps: [CastBarArrange.pouchCells].
 *
 * Home's card over the room (the host hangs it as the radial's pin picker, over the room only):
 *  - THE POUCH ([openPouch]): the pouch's 8 in two rows of 4. A set slot's tap = its ONE use (the castbar row's cell, as a bar slot's
 *    tap; in a fight too) and the card closes; an empty slot's + = Bags' picker for that slot ([onAdd]); a set slot HELD [HOLD_MS] wears
 *    "Remove", and a tap on it then empties the slot ([onRemove]; anywhere else cancels). A tap outside the card closes it.
 *  - THE CHOICE ([openChoice]): an empty bar slot's + while the pouch is not on the bar yet - "Ability, item or macro" (the
 *    Controller room's chooser, as before) or "Item pouch" (the pouch onto that slot). One tap, then the card closes.
 * Nothing here talks to the game: the host sends the taps. Pixel sizes are physical px on the 1240 px wide bottom screen.
 */
class CastBarPouch(c: Context) : View(c) {

    companion object {
        /** the kit's bags picture (the Bags room's ring art): the pouch's face on the bar and the card's */
        const val ICON = "ricon_bags"
        const val S = 132f
        const val GAP = 30f
        const val COLS = 4
        const val HOLD_MS = 500L
        const val PAD = 36f
        const val HEAD = 66f
        const val FOOT = 56f
    }

    enum class Mode { CLOSED, POUCH, CHOICE }

    var mode = Mode.CLOSED
        private set
    val isOpen: Boolean get() = mode != Mode.CLOSED

    /** a set pouch slot tapped: its use (0..7) */
    var onUse: ((Int) -> Unit)? = null
    /** an empty pouch slot's +: Bags' picker for it */
    var onAdd: ((Int) -> Unit)? = null
    /** a held slot's Remove tapped */
    var onRemove: ((Int) -> Unit)? = null
    /** the choice: [pouch] true = the pouch onto bar slot [slot], false = the chooser on it */
    var onChoose: ((slot: Int, pouch: Boolean) -> Unit)? = null
    /** the bar the card draws (Home's live document by default) */
    var barNow: () -> CastStripModel.Bar? = { CastStripModel.Live.bar }

    private var choiceSlot = -1
    private var removing = -1
    /** the finger that lifted a slot into Remove is still down: its release confirms nothing */
    private var justHeld = false
    private var downTile = -1
    private var downRow = -1
    private var downOut = false
    private var card = RectF()
    private val tiles = ArrayList<Pair<RectF, Int>>()
    private val rowsR = ArrayList<Pair<RectF, Int>>()
    private val ui = Handler(Looper.getMainLooper())
    private val holdRun = Runnable { if (downTile >= 0 && barNow()?.pouch?.getOrNull(downTile)?.filled == true) { removing = downTile; justHeld = true; downTile = -1; invalidate() } }
    private val scrim = Paint().apply { color = Color.argb(150, 0, 0, 0) }
    private val pSweep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 0, 0, 0) }
    private val pRemove = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 120, 10, 10) }
    private val pBmp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    init { visibility = GONE }

    fun openPouch() {
        mode = Mode.POUCH; removing = -1; choiceSlot = -1
        visibility = VISIBLE; invalidate()
    }

    fun openChoice(slot: Int) {
        mode = Mode.CHOICE; choiceSlot = slot; removing = -1
        visibility = VISIBLE; invalidate()
    }

    fun close() {
        if (mode == Mode.CLOSED) return
        mode = Mode.CLOSED; removing = -1; downTile = -1; justHeld = false
        ui.removeCallbacks(holdRun)
        visibility = GONE
    }

    /** a new castbar document (or an item's cooldown): drawn again while open */
    fun refresh() { if (isOpen) invalidate() }

    override fun onDraw(c: Canvas) {
        if (mode == Mode.CLOSED) return
        tiles.clear(); rowsR.clear()
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrim)
        if (mode == Mode.CHOICE) { drawChoice(c); return }
        val w = COLS * S + (COLS - 1) * GAP + 2 * PAD
        val h = HEAD + 2 * S + GAP + FOOT + PAD
        val l = (width - w) / 2f; val t = maxOf(20f, (height - h) / 2f)
        card = RectF(l, t, l + w, t + h)
        val inner = UiKit.menu(c, card, solid = true)
        UiKit.tex(ICON)?.let { c.drawBitmap(it, null, RectF(inner.left + 14f, inner.top + 8f, inner.left + 62f, inner.top + 56f), pBmp) }
        c.drawText(Tr.t("Item pouch"), inner.left + 74f, inner.top + 44f, UiKit.titlePaint(32f))
        val bar = barNow()
        var sweeping = false
        for (i in 0 until CastStripModel.SLOTS) {
            val x = card.left + PAD + (i % COLS) * (S + GAP)
            val y = card.top + HEAD + (i / COLS) * (S + GAP)
            val r = RectF(x, y, x + S, y + S)
            tiles.add(r to i)
            val s = bar?.pouch?.getOrNull(i)
            if (s == null || !s.filled) {
                UiKit.slot(c, null, x, y, S)
                val p = UiKit.titlePaint(64f, if (bar?.pouchLayer == true) Theme.gold else Theme.dim)
                val tw = p.measureText("+")
                c.drawText("+", r.centerX() - tw / 2f, r.centerY() - (p.ascent() + p.descent()) / 2f, p)
                continue
            }
            val id = s.id
            val spent = id != null && (s.count == 0 || ItemCd.dim(id))
            UiKit.slot(c, Icons.getOrUnknown(s.icon), x, y, S, 0, s.countShown ?: 0, dim = s.queued || s.cell == null || spent)
            if (id != null) {
                val len = ItemCd.len(id); val left = ItemCd.left(id)
                if (len > 0.0 && left > 0.0) {
                    val k = (left / len).toFloat().coerceIn(0f, 1f)
                    c.save(); c.clipRect(r)
                    c.drawArc(RectF(r.left - S, r.top - S, r.right + S, r.bottom + S), -90f, -360f * k, true, pSweep)
                    c.restore()
                    sweeping = true
                }
            }
            if (i == removing) {
                c.drawRect(r, pRemove)
                val p = UiKit.bodyPaint(26f, Color.WHITE)
                val word = Tr.t("Remove")
                c.drawText(word, r.centerX() - p.measureText(word) / 2f, r.centerY() + 9f, p)
            }
        }
        val hint = if (removing >= 0) "Tap Remove to take it out" else "Tap to use · Hold to remove · + to add"
        c.drawText(Tr.t(hint), inner.left + 16f, card.bottom - 30f, UiKit.bodyPaint(22f, Theme.textDim))
        if (sweeping) postInvalidateDelayed(100L)
    }

    private fun drawChoice(c: Canvas) {
        val w = 640f; val h = 70f + 2 * 104f + 30f
        val l = (width - w) / 2f; val t = maxOf(20f, (height - h) / 2f)
        card = RectF(l, t, l + w, t + h)
        val inner = UiKit.menu(c, card, solid = true)
        c.drawText(Tr.t("Slot ${choiceSlot + 1}: what goes here?"), inner.left + 16f, inner.top + 44f, UiKit.titlePaint(30f))
        for ((k, label) in listOf("Ability, item or macro", "Item pouch").withIndex()) {
            val rr = RectF(inner.left, inner.top + 66f + k * 104f, inner.right, inner.top + 66f + k * 104f + 100f)
            UiKit.menuRow(c, rr, label, k == downRow, size = 32f)
            rowsR.add(rr to k)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (mode == Mode.CLOSED) return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downOut = !card.contains(e.x, e.y)
                downTile = tiles.firstOrNull { it.first.contains(e.x, e.y) }?.second ?: -1
                downRow = rowsR.firstOrNull { it.first.contains(e.x, e.y) }?.second ?: -1
                justHeld = false
                if (downTile >= 0 && downTile != removing) ui.postDelayed(holdRun, HOLD_MS)
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                if (downTile >= 0 && tiles.firstOrNull { it.second == downTile }?.first?.contains(e.x, e.y) != true) {
                    ui.removeCallbacks(holdRun); downTile = -1
                }
            }
            MotionEvent.ACTION_UP -> {
                ui.removeCallbacks(holdRun)
                val tile = tiles.firstOrNull { it.first.contains(e.x, e.y) }?.second ?: -1
                val row = rowsR.firstOrNull { it.first.contains(e.x, e.y) }?.second ?: -1
                when {
                    downOut && !card.contains(e.x, e.y) -> close()
                    mode == Mode.CHOICE && row >= 0 && row == downRow -> {
                        val slot = choiceSlot
                        close(); onChoose?.invoke(slot, row == 1)
                    }
                    mode == Mode.POUCH && justHeld -> justHeld = false                    // the hold's own release: Remove stays up
                    mode == Mode.POUCH && removing >= 0 -> {
                        val r = removing
                        removing = -1
                        if (tile == r && downTile == r) onRemove?.invoke(r)                 // a fresh tap on Remove; anywhere else cancels
                    }
                    mode == Mode.POUCH && tile >= 0 && tile == downTile -> {
                        val s = barNow()?.pouch?.getOrNull(tile)
                        if (s?.filled == true) { close(); onUse?.invoke(tile) } else onAdd?.invoke(tile)
                    }
                }
                downTile = -1; downRow = -1; downOut = false
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> { ui.removeCallbacks(holdRun); downTile = -1; downRow = -1; invalidate() }
        }
        return true
    }
}
