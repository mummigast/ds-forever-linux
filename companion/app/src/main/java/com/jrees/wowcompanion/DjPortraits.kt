package com.jrees.wowcompanion

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.LruCache
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors

/**
 * BOSS PORTRAITS, READ FROM THE PLAYER'S OWN ADD-ON (feat/dungeon-journal; the user's pick, 2026-12-10: "Read them from the add-on").
 * The third-party journal add-on keeps its boss pictures as TGA files in its own folder; the game runs inside DS Forever's own container
 * on the device, so that folder is right here: the game's Interface/AddOns (the folder ThirdPartyAddons / ImportedAddons install into:
 * [LauncherHooks.flavorRoot]). NOTHING of the add-on is in the APK or the repo: our Quests.lua (q85) sends, per boss, the path the
 * add-on ITSELF uses for that boss's picture (from its own tables at runtime), relative to AddOns; this reads that file, decodes it
 * ([TgaFile]) and keeps the bitmap in memory. Missing add-on / file / a bad picture: null - the page draws our own skull instead.
 *
 * Read only: nothing is written, nothing is copied out of the add-on's folder. A path from the game is taken only when it is plainly a
 * file under AddOns ([safe]: no "..", no absolute path, plain names). Reads run off the UI thread ([want]); the page redraws when one is
 * ready ([onReady]).
 */
object DjPortraits {
    /** the game's AddOns folder now (null: no game folder picked yet); the off-device tests set their own */
    @Volatile var root: () -> File? = { LauncherHooks.flavorRoot()?.let { File(it, "Interface/AddOns") } }
    /**
     * feat/dj-portraits (the user, 2026-12-15: boss portraits show only a skull on the stream): the STREAMING EDITION runs the game and
     * the Dungeon Journal add-on on the PC, so [root] on the Thor has none of the add-on's portrait files. [cacheRoot] is where portraits
     * fetched from the PC are written (an app-private folder); [fetch] asks the PC for one that is in neither place (the bridge's
     * "dj_portrait_get"). Both null on the local edition, where [root] alone has them.
     */
    @Volatile var cacheRoot: () -> File? = { null }
    @Volatile var fetch: ((String) -> Unit)? = null
    /**
     * feat/dj-portraits (the user, 2026-12-15): boss portraits BUNDLED IN THE APK, keyed by creature npc id. Captured once from the
     * Forever client (its own SetPortraitTextureFromCreatureDisplayID render) and shipped as assets/companion/dj-portraits/<npc>.tga, so
     * the streaming edition - where the add-on's own picture files are on the PC, not the device - still draws a real portrait. This
     * returns the AssetManager that holds them (null: not wired yet). [getByNpc] reads them; the add-on path ([get]) stays as a fallback.
     */
    @Volatile var assets: () -> AssetManager? = { null }
    /** decode on the caller's thread (the off-device renders) */
    @Volatile var sync = false
    /** a picture read and decoded: the rooms showing the journal redraw */
    val onReady = CopyOnWriteArrayList<() -> Unit>()

    private val cache = object : LruCache<String, Bitmap>(4 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    private val missing = HashMap<String, Long>()
    private val loading = HashSet<String>()
    private val noPc = HashSet<String>()
    private const val CACHE_FILES = 300
    private val io by lazy { Executors.newSingleThreadExecutor { r -> Thread(r, "dj-portraits").apply { isDaemon = true } } }
    private val main by lazy { Handler(Looper.getMainLooper()) }
    /** a file not there is asked for again after this (the add-on installed meanwhile) */
    private const val RETRY_MS = 60_000L

    init { MemWatch.source("djportraits") { cache.snapshot().values.sumOf { it.byteCount.toLong() } } }

    /**
     * pure: [rel] (the add-on's own path, "/" or "\" separated, relative to AddOns, its ".tga" optional) as a safe relative file path,
     * or null when it is not plainly a picture file under AddOns
     */
    fun safe(rel: String?): String? {
        val s = rel?.trim()?.replace('\\', '/')?.trim('/') ?: return null
        if (s.isEmpty() || s.length > 200) return null
        val parts = s.split('/')
        if (parts.size < 2 || parts.size > 8) return null
        for (p in parts) if (p.isEmpty() || p == "." || p == ".." || !Regex("""[A-Za-z0-9 _.'()\-]+""").matches(p)) return null
        val last = parts.last()
        val ext = last.substringAfterLast('.', "")
        return when {
            ext.equals("tga", ignoreCase = true) -> s
            last.contains('.') && ext.isNotEmpty() && !ext.all { it.isDigit() } -> null       // another kind of file
            else -> "$s.tga"
        }
    }

    /** the decoded picture of [rel] if it is in memory; else null, and it is read in the background ([onReady] when it is there) */
    fun get(rel: String?): Bitmap? {
        val s = safe(rel) ?: return null
        cache.get(s)?.let { return it }
        synchronized(this) {
            missing[s]?.let { if (SystemClock.uptimeMillis() - it < RETRY_MS) return null else missing.remove(s) }
            if (sync) return readNow(s)
            if (!loading.add(s)) return null
        }
        io.execute {
            val ok = readNow(s) != null
            synchronized(this) { loading.remove(s) }
            if (ok) main.post { for (l in onReady) runCatching { l() } }
        }
        return null
    }

    /**
     * feat/dj-portraits: the bundled portrait for creature [npc] (assets/companion/dj-portraits/<npc>.tga), decoded and cached, or null
     * when none is shipped for it. Same background-read + [onReady] redraw as [get]; the cache key "@npc/<id>" never clashes with a path.
     */
    fun getByNpc(npc: Int): Bitmap? {
        if (npc <= 0) return null
        val s = "@npc/$npc"
        cache.get(s)?.let { return it }
        synchronized(this) {
            missing[s]?.let { if (SystemClock.uptimeMillis() - it < RETRY_MS) return null else missing.remove(s) }
            if (sync) return readNpcNow(s, npc)
            if (!loading.add(s)) return null
        }
        io.execute {
            val ok = readNpcNow(s, npc) != null
            synchronized(this) { loading.remove(s) }
            if (ok) main.post { for (l in onReady) runCatching { l() } }
        }
        return null
    }

    private fun readNpcNow(s: String, npc: Int): Bitmap? {
        val bmp = runCatching {
            assets()?.open("companion/dj-portraits/$npc.tga")?.use { it.readBytes() }
        }.getOrNull()?.let { TgaFile.decode(it) }?.let { Bitmap.createBitmap(it.argb, it.w, it.h, Bitmap.Config.ARGB_8888) }
        synchronized(this) { if (bmp == null) missing[s] = SystemClock.uptimeMillis() else cache.put(s, bmp) }
        return bmp
    }

    private fun readNow(s: String): Bitmap? {
        // the local AddOns first (the local edition has them there); then the PC-fetched cache (the streaming edition)
        val bmp = decodeUnder(root(), s) ?: decodeUnder(cacheRoot(), s)
        synchronized(this) { if (bmp == null) missing[s] = SystemClock.uptimeMillis() else cache.put(s, bmp) }
        // streaming edition: neither place had it - ask the PC (the missing mark + loading set throttle the repeat for RETRY_MS)
        if (bmp == null && synchronized(this) { s !in noPc }) fetch?.let { runCatching { it(s) } }
        return bmp
    }

    /** decode the portrait [s] under [dir], a file plainly inside it only (a link out of it is not followed); null if absent / bad */
    private fun decodeUnder(dir: File?, s: String): Bitmap? {
        dir ?: return null
        return runCatching {
            val f = File(dir, s)
            if (!f.isFile || f.length() > MAX_BYTES || !f.canonicalPath.startsWith(dir.canonicalPath + File.separator)) null
            else TgaFile.decode(f.readBytes())?.let { Bitmap.createBitmap(it.argb, it.w, it.h, Bitmap.Config.ARGB_8888) }
        }.getOrNull()
    }

    /** feat/dj-portraits: a portrait fetched from the PC. [rel] its add-on path, [bytes] the .tga file: written into [cacheRoot], then
     *  the miss is dropped and the journal rooms redraw. A path not plainly inside the cache, or no cache set, is ignored. */
    fun receive(rel: String?, bytes: ByteArray) {
        val s = safe(rel) ?: return
        if (bytes.isEmpty() || bytes.size > MAX_BYTES) return         // review 2026-12-16: never a non-portrait onto the disk
        val dir = cacheRoot() ?: return
        val ok = runCatching {
            val f = File(dir, s)
            if (!f.canonicalPath.startsWith(dir.canonicalPath + File.separator)) return
            f.parentFile?.mkdirs(); f.writeBytes(bytes); trim(dir); true
        }.getOrDefault(false)
        if (!ok) return
        synchronized(this) { missing.remove(s); cache.remove(s); loading.remove(s) }
        main.post { for (l in onReady) runCatching { l() } }
    }

    /** review 2026-12-16: the PC said it has no such file ("dj_portrait_err"): not asked again this run (was: every RETRY_MS, forever) */
    fun notOnPc(rel: String?) { val s = safe(rel) ?: return; synchronized(this) { noPc.add(s); loading.remove(s) } }

    /** review 2026-12-16: the PC-fetched cache stays small - past [CACHE_FILES] files the oldest go */
    private fun trim(dir: File) {
        val all = dir.walkTopDown().filter { it.isFile }.toList()
        if (all.size <= CACHE_FILES) return
        all.sortedBy { it.lastModified() }.take(all.size - CACHE_FILES).forEach { runCatching { it.delete() } }
    }

    /** everything forgotten (the tests; a new add-on install) */
    @Synchronized fun clear() { cache.evictAll(); missing.clear(); noPc.clear() }

    /** a portrait file larger than this is not a portrait (128 x 128 x 4 is 64 KB) */
    private const val MAX_BYTES = 1L shl 20
}
