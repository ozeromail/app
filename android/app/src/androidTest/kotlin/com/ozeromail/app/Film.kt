package com.ozeromail.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.PixelCopy
import android.view.View
import android.view.Window
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.services.storage.TestStorage
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

/**
 * A gesture filmed frame by frame with the animation clock stopped: where each tracked node is
 * on every frame, and a picture of every [every]th. [save] writes the frames as JSON and the
 * pictures as one contact sheet, which the CI job keeps.
 */
class Film(private val rule: ComposeTestRule, private val window: Window, val name: String, private val every: Int = 2) {
    class Frame(val ms: Long, val finger: Offset?, val at: Map<String, Rect?>, val meter: Float? = null)

    private val tracks = linkedMapOf<String, SemanticsMatcher>()
    val frames = mutableListOf<Frame>()
    private val pictures = mutableListOf<Pair<Int, Bitmap>>()
    private var finger: Offset? = null
    private val main = Handler(Looper.getMainLooper())

    /** Pictures are slow; a stretch that must pass quickly, as before Undo, goes without. */
    var shooting = true

    /** Read from each picture as it is taken, as a number kept with its frame. */
    var meter: ((Bitmap) -> Float)? = null

    fun track(label: String, matcher: SemanticsMatcher) {
        tracks[label] = matcher
    }

    /** Where [label] is on the last frame, or null if it was not on screen. */
    fun last(label: String): Rect? = frames.lastOrNull()?.at?.get(label)

    /** The next frame. */
    fun frame() {
        rule.mainClock.advanceTimeByFrame()
        record()
    }

    fun frames(count: Int) = repeat(count) { frame() }

    /** The screen as it is now, at full size, kept beside the film as `<name>-<label>.png`. */
    fun still(label: String) {
        val shot = shoot()
        TestStorage().openOutputFile("films/$name-$label.png").use { shot.compress(Bitmap.CompressFormat.PNG, 100, it) }
        shot.recycle()
    }

    /** Frames until [done], at most [max]; whether it came. */
    fun until(max: Int, done: () -> Boolean): Boolean {
        repeat(max) {
            if (done()) return true
            frame()
        }
        return done()
    }

    fun down(at: Offset) {
        rule.onRoot().performTouchInput { down(at) }
        finger = at
        frame()
    }

    fun moveTo(to: Offset) {
        rule.onRoot().performTouchInput { moveTo(to) }
        finger = to
        frame()
    }

    fun up() {
        rule.onRoot().performTouchInput { up() }
        finger = null
        frame()
    }

    /** A finger down at [from], drawn to [to] over [ms] at an even pace, and held there. */
    fun drag(from: Offset, to: Offset, ms: Int) {
        down(from)
        val steps = (ms / FRAME_MS).coerceAtLeast(1)
        for (step in 1..steps) moveTo(lerp(from, to, step.toFloat() / steps))
    }

    /** A drag let go at its end: a swipe or a fling. */
    fun swipe(from: Offset, to: Offset, ms: Int) {
        drag(from, to, ms)
        up()
    }

    private fun record() {
        // Not boundsInRoot: that is cut to the screen, so a row swiped off would seem to stay.
        val at = tracks.mapValues { (_, matcher) ->
            rule.onAllNodes(matcher).fetchSemanticsNodes().firstOrNull()?.let { Rect(it.positionInRoot, it.size.toSize()) }
        }
        val index = frames.size
        val shot = if (shooting && index % every == 0) shoot() else null
        frames += Frame(rule.mainClock.currentTime, finger, at, shot?.let { meter?.invoke(it) })
        if (shot != null) {
            pictures += index to Bitmap.createScaledBitmap(shot, shot.width / SCALE, shot.height / SCALE, true)
            shot.recycle()
        }
    }

    /**
     * The window as drawn now. captureToImage gives a frame only 2 s to draw, and a cold first
     * frame of a screen on the CI emulator, drawn in software, can take longer. Re-invalidating
     * every [NUDGE_MS] recovers if the first invalidate is coalesced without a frame commit.
     */
    private fun shoot(): Bitmap {
        val view = window.decorView
        val drawn = CountDownLatch(1)
        val done = Runnable { drawn.countDown() }
        val from = SystemClock.elapsedRealtime()
        val deadline = from + DRAW_MS
        try {
            while (drawn.count > 0) {
                val left = deadline - SystemClock.elapsedRealtime()
                check(left > 0) { "No frame was drawn in $DRAW_MS ms" }
                view.post {
                    if (drawn.count == 0L) return@post
                    val observer = view.viewTreeObserver
                    if (observer.isAlive) {
                        observer.unregisterFrameCommitCallback(done)
                        observer.registerFrameCommitCallback(done)
                    }
                    view.invalidate()
                    view.findViewById<View>(android.R.id.content)?.invalidate()
                }
                if (drawn.await(minOf(left, NUDGE_MS), TimeUnit.MILLISECONDS)) break
            }
        } finally {
            view.post {
                val observer = view.viewTreeObserver
                if (observer.isAlive) observer.unregisterFrameCommitCallback(done)
            }
        }
        val took = SystemClock.elapsedRealtime() - from
        if (took > SLOW_MS) Log.i("Film", "$name frame ${frames.size} took $took ms to draw")
        val shot = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val copied = CountDownLatch(1)
        var result = PixelCopy.ERROR_UNKNOWN
        PixelCopy.request(window, shot, { result = it; copied.countDown() }, main)
        check(copied.await(DRAW_MS, TimeUnit.MILLISECONDS) && result == PixelCopy.SUCCESS) { "The window was not copied: $result" }
        return shot
    }

    /** Frames where [label] came back after being off screen for a few frames: what the eye sees as a blink. */
    fun blinks(label: String, gap: Int = 5): List<String> {
        val found = mutableListOf<String>()
        var seen = false
        var missing = 0
        frames.forEachIndexed { index, frame ->
            if (frame.at[label] == null) {
                if (seen) missing++
                return@forEachIndexed
            }
            if (missing in 1..gap) found += "frame $index: $label came back after $missing frames off screen"
            seen = true
            missing = 0
        }
        return found
    }

    /**
     * Frames where [label], with no finger on it, at once changed speed by more than [jerk] px
     * per frame: what the eye sees as a jump.
     */
    fun jumps(label: String, jerk: Float, axis: (Rect) -> Float = { it.left }): List<String> {
        val found = mutableListOf<String>()
        var before: Float? = null
        var speed: Float? = null
        frames.forEachIndexed { index, frame ->
            val now = frame.at[label]?.let(axis)
            if (now == null) {
                before = null
                speed = null
                return@forEachIndexed
            }
            val was = before
            if (was != null) {
                val step = now - was
                val wasSpeed = speed
                if (frame.finger == null && wasSpeed != null && abs(step - wasSpeed) > jerk) {
                    found += "frame $index: $label went from ${wasSpeed.roundToInt()} to ${step.roundToInt()} px a frame"
                }
                speed = step
            }
            before = now
        }
        return found
    }

    /**
     * Frames where the [meter] read much more than it does at rest, as two lakes over each other,
     * or lost much of it in one frame, as a lake cut off.
     */
    fun flickers(): List<String> {
        // Only the frames that were pictured have a reading.
        val water = frames.withIndex().mapNotNull { (i, frame) -> frame.meter?.let { i to it } }
        // The value the lake shows longest.
        val still = water.map { it.second }.filter { it > 0f }.groupBy { it }.maxByOrNull { it.value.size }?.key ?: 0f
        check(still > 0f) { "Nothing was metered" }
        return water.indices.mapNotNull { k ->
            val (i, now) = water[k]
            val before = water.getOrNull(k - 1)?.second
            when {
                now > still * 1.25f -> "frame $i: ${now.toInt()} water against ${still.toInt()} at rest"
                before != null && before - now > still * 0.5f -> "frame $i: water fell from ${before.toInt()} to ${now.toInt()}"
                else -> null
            }
        }
    }

    fun save() {
        val storage = TestStorage()
        val json = JSONObject().put("name", name).put("frames", JSONArray(frames.map { frame ->
            JSONObject()
                .put("ms", frame.ms)
                .put("finger", frame.finger?.let { JSONArray(listOf(it.x.toDouble(), it.y.toDouble())) } ?: JSONObject.NULL)
                .put("at", JSONObject(frame.at.mapValues { (_, r) -> r?.let { JSONArray(listOf(it.left, it.top, it.right, it.bottom).map(Float::toDouble)) } ?: JSONObject.NULL }))
                .put("meter", frame.meter?.toDouble() ?: JSONObject.NULL)
        }))
        storage.openOutputFile("films/$name.json").use { it.write(json.toString(1).toByteArray()) }
        if (pictures.isEmpty()) return
        val (w, h) = pictures[0].second.let { it.width to it.height }
        val columns = COLUMNS.coerceAtMost(pictures.size)
        val rows = (pictures.size + columns - 1) / columns
        val sheet = Bitmap.createBitmap(columns * (w + GAP), rows * (h + LABEL + GAP), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(android.graphics.Color.DKGRAY)
        val paint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = LABEL * 0.8f
            isAntiAlias = true
        }
        val fingerPaint = Paint().apply {
            color = android.graphics.Color.RED
            alpha = 160
            isAntiAlias = true
        }
        pictures.forEachIndexed { i, (index, picture) ->
            val x = (i % columns) * (w + GAP).toFloat()
            val y = (i / columns) * (h + LABEL + GAP).toFloat()
            val frame = frames[index]
            canvas.drawText("#$index ${frame.ms - frames[0].ms}ms${if (frame.finger != null) " ●" else ""}", x + 4, y + LABEL * 0.8f, paint)
            canvas.drawBitmap(picture, x, y + LABEL, null)
            frame.finger?.let { canvas.drawCircle(x + it.x / SCALE, y + LABEL + it.y / SCALE, 6f, fingerPaint) }
        }
        storage.openOutputFile("films/$name.png").use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    companion object {
        const val FRAME_MS = 16
        /** Long enough for any frame of a working screen; a hung one still fails. */
        private const val DRAW_MS = 30_000L
        private const val NUDGE_MS = 2_000L
        private const val SLOW_MS = 1_000L
        private const val SCALE = 4
        private const val COLUMNS = 8
        private const val LABEL = 28
        private const val GAP = 6
    }
}
