package com.jrees.wowcompanion

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/**
 * rb1 THE RUMBLE TILES' PICTURES (Settings > Controller > Rumble): on the left what sets the buzz off (a heart for low health, crossed
 * swords for a player's hit, a skull, bubbles, a stun's stars, a mana drop, a fight's "!", an hourglass, two heads, a portal, a speech
 * bubble; the switch's tile a handheld with its buzz), on the right the chosen pattern drawn as its rhythm: each step a bar as tall as
 * its strength, as long as its time (Off = a flat line). In the band ([t] > 0) a playhead runs along it. Vector only, in the
 * picture's own space (ControllerPictures: [w] x [h]).
 */
object RumblePictures {
    val IDS: Set<String> = setOf(ControllerTiles.RB_MAIN) + Rumble.Trigger.values().map { it.id }

    private val pF = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pS = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val path = Path()

    private val GOLD = Color.rgb(255, 205, 80)
    private val DIM = Color.rgb(110, 104, 92)

    fun picture(c: Canvas, id: String, w: Float, h: Float, pattern: Int, on: Boolean, t: Float) {
        val cx = 50f; val cy = h / 2f
        glyph(c, id, cx, cy)
        wave(c, Rumble.Pattern.values().getOrNull(pattern), 98f, w - 12f, cy, on, t)
    }

    private fun wave(c: Canvas, p: Rumble.Pattern?, x0: Float, x1: Float, cy: Float, on: Boolean, t: Float) {
        val span = x1 - x0
        if (p == null) {
            pS.color = DIM; pS.strokeWidth = 3f
            c.drawLine(x0, cy, x1, cy, pS)
            return
        }
        val total = p.ms.coerceAtLeast(1L).toFloat()
        var x = x0
        val maxH = 34f
        for (i in p.timings.indices) {
            val len = p.timings[i] / total * span
            val a = p.amps[i] / 255f
            if (a > 0f) {
                pF.color = if (on) GOLD else DIM
                c.drawRoundRect(RectF(x, cy - maxH * a, x + len.coerceAtLeast(3f), cy + maxH * a), 3f, 3f, pF)
            }
            x += len
        }
        pS.color = Color.argb(120, 255, 255, 255); pS.strokeWidth = 1.5f
        c.drawLine(x0, cy, x1, cy, pS)
        if (t > 0f && on) {
            val loop = (total + 500f) / 1000f
            val px = x0 + ((t % loop) * 1000f / total).coerceIn(0f, 1f) * span
            pS.color = Color.WHITE; pS.strokeWidth = 2.5f
            c.drawLine(px, cy - maxH - 6f, px, cy + maxH + 6f, pS)
        }
    }

    private fun glyph(c: Canvas, id: String, cx: Float, cy: Float) {
        when (id) {
            ControllerTiles.RB_MAIN -> handheld(c, cx, cy)
            Rumble.Trigger.LOW_HP.id -> heart(c, cx, cy, Color.rgb(220, 40, 40))
            Rumble.Trigger.PVP.id -> swords(c, cx, cy)
            Rumble.Trigger.DEATH.id -> skull(c, cx, cy)
            Rumble.Trigger.BREATH.id -> bubbles(c, cx, cy)
            Rumble.Trigger.LOSS_OF_CONTROL.id -> stun(c, cx, cy)
            Rumble.Trigger.LOW_MANA.id -> drop(c, cx, cy)
            Rumble.Trigger.COMBAT.id -> alert(c, cx, cy)
            Rumble.Trigger.QUEUE.id -> hourglass(c, cx, cy)
            Rumble.Trigger.INVITE.id -> heads(c, cx, cy)
            Rumble.Trigger.SUMMON.id -> portal(c, cx, cy)
            Rumble.Trigger.WHISPER.id -> bubble(c, cx, cy)
        }
    }

    private fun handheld(c: Canvas, cx: Float, cy: Float) {
        pF.color = Color.rgb(60, 62, 70)
        c.drawRoundRect(RectF(cx - 30f, cy - 18f, cx + 30f, cy + 18f), 12f, 12f, pF)
        pF.color = Color.rgb(20, 24, 30); c.drawRect(cx - 14f, cy - 12f, cx + 14f, cy + 8f, pF)
        pF.color = Color.rgb(200, 200, 210); c.drawCircle(cx - 22f, cy, 4f, pF); c.drawCircle(cx + 22f, cy, 4f, pF)
        pS.color = GOLD; pS.strokeWidth = 3f
        for (s in listOf(-1f, 1f)) {
            c.drawArc(RectF(cx + s * 34f - 6f, cy - 12f, cx + s * 34f + 6f, cy + 12f), if (s < 0) 120f else -60f, 120f, false, pS)
            c.drawArc(RectF(cx + s * 40f - 8f, cy - 18f, cx + s * 40f + 8f, cy + 18f), if (s < 0) 120f else -60f, 120f, false, pS)
        }
    }

    private fun heart(c: Canvas, cx: Float, cy: Float, col: Int) {
        path.reset()
        path.moveTo(cx, cy + 24f)
        path.cubicTo(cx - 34f, cy, cx - 22f, cy - 28f, cx, cy - 12f)
        path.cubicTo(cx + 22f, cy - 28f, cx + 34f, cy, cx, cy + 24f)
        pF.color = col; c.drawPath(path, pF)
        pS.color = Color.WHITE; pS.strokeWidth = 3f
        path.reset(); path.moveTo(cx - 22f, cy); path.lineTo(cx - 8f, cy); path.lineTo(cx - 3f, cy - 9f); path.lineTo(cx + 3f, cy + 8f)
        path.lineTo(cx + 8f, cy); path.lineTo(cx + 22f, cy); c.drawPath(path, pS)
    }

    private fun swords(c: Canvas, cx: Float, cy: Float) {
        for (s in listOf(-1f, 1f)) {
            pS.color = Color.rgb(210, 214, 222); pS.strokeWidth = 6f
            c.drawLine(cx - s * 22f, cy + 22f, cx + s * 20f, cy - 20f, pS)
            pS.color = Color.rgb(170, 120, 50); pS.strokeWidth = 5f
            c.drawLine(cx - s * 26f, cy + 12f, cx - s * 12f, cy + 26f, pS)
        }
        pF.color = Color.rgb(200, 40, 40); c.drawCircle(cx, cy - 26f, 5f, pF)
    }

    private fun skull(c: Canvas, cx: Float, cy: Float) {
        pF.color = Color.rgb(230, 226, 214)
        c.drawCircle(cx, cy - 4f, 22f, pF)
        c.drawRoundRect(RectF(cx - 13f, cy + 8f, cx + 13f, cy + 24f), 4f, 4f, pF)
        pF.color = Color.rgb(20, 20, 24)
        c.drawCircle(cx - 8f, cy - 4f, 6f, pF); c.drawCircle(cx + 8f, cy - 4f, 6f, pF)
        path.reset(); path.moveTo(cx, cy + 4f); path.lineTo(cx - 4f, cy + 11f); path.lineTo(cx + 4f, cy + 11f); path.close(); c.drawPath(path, pF)
    }

    private fun bubbles(c: Canvas, cx: Float, cy: Float) {
        pF.color = Color.rgb(30, 80, 140); c.drawRect(cx - 34f, cy + 14f, cx + 34f, cy + 30f, pF)
        pS.color = Color.rgb(170, 220, 255); pS.strokeWidth = 3f
        c.drawCircle(cx - 10f, cy + 4f, 9f, pS); c.drawCircle(cx + 9f, cy - 10f, 7f, pS); c.drawCircle(cx - 2f, cy - 24f, 5f, pS)
    }

    private fun stun(c: Canvas, cx: Float, cy: Float) {
        pS.color = Color.rgb(200, 200, 210); pS.strokeWidth = 3f
        c.drawOval(RectF(cx - 28f, cy - 10f, cx + 28f, cy + 10f), pS)
        pF.color = GOLD
        for (i in 0 until 3) {
            val a = Math.toRadians(i * 120.0 - 30.0)
            star(c, cx + 26f * cos(a).toFloat(), cy + 9f * sin(a).toFloat() - 6f, 8f)
        }
    }

    private fun star(c: Canvas, x: Float, y: Float, r: Float) {
        path.reset()
        for (i in 0 until 10) {
            val rr = if (i % 2 == 0) r else r * 0.45f
            val a = Math.toRadians(-90.0 + i * 36.0)
            val px = x + rr * cos(a).toFloat(); val py = y + rr * sin(a).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close(); c.drawPath(path, pF)
    }

    private fun drop(c: Canvas, cx: Float, cy: Float) {
        path.reset()
        path.moveTo(cx, cy - 28f)
        path.cubicTo(cx + 8f, cy - 14f, cx + 22f, cy, cx + 22f, cy + 10f)
        path.cubicTo(cx + 22f, cy + 24f, cx - 22f, cy + 24f, cx - 22f, cy + 10f)
        path.cubicTo(cx - 22f, cy, cx - 8f, cy - 14f, cx, cy - 28f)
        pF.color = Color.rgb(50, 110, 230); c.drawPath(path, pF)
        pF.color = Color.argb(150, 255, 255, 255); c.drawCircle(cx - 8f, cy + 6f, 4f, pF)
    }

    private fun alert(c: Canvas, cx: Float, cy: Float) {
        pF.color = Color.rgb(200, 40, 40); c.drawCircle(cx, cy, 26f, pF)
        pF.color = Color.WHITE
        c.drawRoundRect(RectF(cx - 4f, cy - 17f, cx + 4f, cy + 5f), 3f, 3f, pF)
        c.drawCircle(cx, cy + 13f, 4.5f, pF)
    }

    private fun hourglass(c: Canvas, cx: Float, cy: Float) {
        pS.color = Color.rgb(170, 120, 50); pS.strokeWidth = 5f
        c.drawLine(cx - 18f, cy - 26f, cx + 18f, cy - 26f, pS); c.drawLine(cx - 18f, cy + 26f, cx + 18f, cy + 26f, pS)
        path.reset(); path.moveTo(cx - 14f, cy - 22f); path.lineTo(cx + 14f, cy - 22f); path.lineTo(cx, cy); path.close()
        pF.color = Color.argb(90, 200, 220, 255); c.drawPath(path, pF)
        path.reset(); path.moveTo(cx, cy); path.lineTo(cx + 14f, cy + 22f); path.lineTo(cx - 14f, cy + 22f); path.close()
        c.drawPath(path, pF)
        pF.color = GOLD
        path.reset(); path.moveTo(cx - 9f, cy + 22f); path.lineTo(cx + 9f, cy + 22f); path.lineTo(cx, cy + 10f); path.close(); c.drawPath(path, pF)
    }

    private fun heads(c: Canvas, cx: Float, cy: Float) {
        for ((dx, col) in listOf(-12f to Color.rgb(90, 150, 230), 12f to Color.rgb(120, 200, 120))) {
            pF.color = col
            c.drawCircle(cx + dx, cy - 10f, 9f, pF)
            c.drawRoundRect(RectF(cx + dx - 14f, cy + 2f, cx + dx + 14f, cy + 26f), 10f, 10f, pF)
        }
    }

    private fun portal(c: Canvas, cx: Float, cy: Float) {
        for (i in 0 until 4) {
            pS.color = Color.argb(255 - i * 45, 170, 90, 255); pS.strokeWidth = 4f
            val r = 26f - i * 6f
            c.drawOval(RectF(cx - r, cy - r * 1.1f, cx + r, cy + r * 1.1f), pS)
        }
    }

    private fun bubble(c: Canvas, cx: Float, cy: Float) {
        pF.color = Color.rgb(255, 128, 255)
        c.drawRoundRect(RectF(cx - 28f, cy - 20f, cx + 28f, cy + 12f), 12f, 12f, pF)
        path.reset(); path.moveTo(cx - 12f, cy + 10f); path.lineTo(cx - 18f, cy + 26f); path.lineTo(cx - 2f, cy + 10f); path.close()
        c.drawPath(path, pF)
        pF.color = Color.rgb(60, 20, 60)
        for (i in -1..1) c.drawCircle(cx + i * 13f, cy - 4f, 4f, pF)
    }
}
