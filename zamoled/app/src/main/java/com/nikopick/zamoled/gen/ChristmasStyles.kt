package com.nikopick.zamoled.gen

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.MaskFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * When the Christmas category is shown. One pure rule, so the app and the tests agree: the category is in the picker up to and
 * including 3 January 2027 (local date) and hidden after that. There is no start date and no unlock of any kind. Hidden only means
 * not listed: [Styles.byId] and [Styles.known] still resolve the styles, so saved favourites and shared links keep opening.
 */
object ChristmasWindow {
    val LAST_DAY: LocalDate = LocalDate.of(2027, 1, 3)

    /** Today's local date; tests replace it to look at the app on another day. */
    @Volatile
    var today: () -> LocalDate = { LocalDate.now() }

    fun visibleOn(date: LocalDate): Boolean = !date.isAfter(LAST_DAY)

    fun visibleNow(): Boolean = visibleOn(today())
}

/** Every Christmas style. Z2's set lives in ChristmasStylesB.kt, the first six in ChristmasStylesA.kt. */
object ChristmasStyles {
    val all: List<Style> = christmasStylesA + christmasStylesB
}

/**
 * Shared drawing helpers for the Christmas styles. Everything works in the Scene's virtual units (1000 wide), draws only from
 * `s.rnd` in a fixed order, and so repeats exactly at any resolution. The art was designed on a 360 x 780 sheet; [K] converts.
 */
object Xmas {
    /** Virtual units per unit of the 360 wide design sheet. */
    const val K = 1000f / 360f

    const val WHITE = 0xFFF4F4F6.toInt()
    const val ICE = 0xFF9EDBFF.toInt()

    /** Arrangement modes the Christmas styles offer: 0 Scatter, 1 Drift (diagonal), 2 Frame (edges). */
    fun mode(s: Scene): Int = when (s.layout) {
        DoodleLayout.DIAGONAL -> 1
        DoodleLayout.FRAME -> 2
        else -> 0
    }

    /** Top of the picture: the top fifth stays quiet for the clock and widgets. */
    fun top(s: Scene): Float = s.h * 0.22f

    /** Bottom of the picture: the last tenth stays quiet. */
    fun bottom(s: Scene): Float = s.h * 0.89f

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    /** One random point for [mode] inside the picture area. Scatter is uniform, Drift hugs the lower-left to upper-right diagonal, Frame hugs the edges. */
    fun point(s: Scene, mode: Int, y0: Float = top(s), y1: Float = bottom(s)): FloatArray {
        val w = s.w
        when (mode) {
            1 -> {
                if (!s.chance(0.18f)) {
                    val x0 = w * 0.04f
                    val x1 = w * 0.96f
                    val t = s.f()
                    val dx = x1 - x0
                    val dy = y0 - y1
                    val len = hypot(dx, dy)
                    val off = s.gauss() * w * 0.2f
                    val x = lerp(x0, x1, t) + (-dy / len) * off
                    val y = lerp(y1, y0, t) + (dx / len) * off
                    return floatArrayOf(x.coerceIn(w * 0.02f, w * 0.98f), y.coerceIn(y0, y1))
                }
            }
            2 -> {
                val depth = s.f() * w * 0.2f
                val hh = y1 - y0
                val along = s.f() * (2f * w + 2f * hh)
                val (x, y) = when {
                    along < w -> along to y0 + depth
                    along < w + hh -> (w - depth) to (y0 + (along - w))
                    along < 2f * w + hh -> (w - (along - w - hh)) to (y1 - depth)
                    else -> depth to (y1 - (along - 2f * w - hh))
                }
                return floatArrayOf(x.coerceIn(0f, w), y.coerceIn(y0, y1))
            }
        }
        return floatArrayOf(s.f(w * 0.02f, w * 0.98f), s.f(y0, y1))
    }

    /**
     * Places pieces of the given [radii] (in order, biggest first) with [mode], trying to keep them apart. A big piece is kept far
     * enough from the edges and the quiet top that most of it stays in the picture. Returns one (x, y) per radius.
     */
    fun place(s: Scene, mode: Int, radii: List<Float>, y0: Float = top(s), y1: Float = bottom(s)): List<FloatArray> {
        val out = ArrayList<FloatArray>(radii.size)
        for ((i, r) in radii.withIndex()) {
            var best: FloatArray? = null
            var bestSlack = -1e9f
            for (attempt in 0 until 40) {
                val p = point(s, mode, y0, y1)
                p[0] = clampRange(p[0], r * 0.4f, s.w - r * 0.4f)
                p[1] = clampRange(p[1], y0 + r * 1.05f, y1 - r * 1.05f)
                var slack = 1e9f
                for (j in out.indices) {
                    val d = hypot(p[0] - out[j][0], p[1] - out[j][1]) - (r + radii[j]) * 0.85f
                    if (d < slack) slack = d
                }
                if (slack > bestSlack) {
                    best = p
                    bestSlack = slack
                }
                if (slack >= 0f) break
            }
            out.add(best!!)
        }
        return out
    }

    private fun clampRange(v: Float, lo: Float, hi: Float): Float = if (hi <= lo) (lo + hi) / 2f else v.coerceIn(lo, hi)

    /** Specks of star dust across the whole screen (the quiet zones may hold these and nothing else). */
    fun dust(s: Scene, n: Int, alphaMax: Float, rMaxDraft: Float = 1f, y0: Float = 0f, y1: Float = s.h) {
        for (i in 0 until n) {
            val x = s.f(s.w * 0.01f, s.w * 0.99f)
            val y = s.f(y0, y1)
            val r = s.f(0.3f, rMaxDraft) * K
            val a = s.f(0.12f, alphaMax)
            val col = when (i % 4) {
                1 -> blend(s.color(0), ICE, 0.5f)
                3 -> s.color(1)
                else -> WHITE
            }
            s.canvas.drawCircle(x, y, r, s.fill(col, (a * 255f).toInt()))
        }
    }

    fun blend(a: Int, b: Int, t: Float): Int = mix(a, b, t)

    /** A four-point sparkle with an optional soft glow behind it. [r] is the arm length. */
    fun sparkle(s: Scene, x: Float, y: Float, r: Float, color: Int, glow: Int = 0, alpha: Float = 1f) {
        val k = r * 0.14f
        val p = Path().apply {
            moveTo(x, y - r)
            quadTo(x + k, y - k, x + r, y)
            quadTo(x + k, y + k, x, y + r)
            quadTo(x - k, y + k, x - r, y)
            quadTo(x - k, y - k, x, y - r)
            close()
        }
        if (glow != 0) s.canvas.drawCircle(x, y, r * 0.5f, s.fill(glow, (alpha * 0.6f * 255f).toInt(), max(2f, r * 0.9f)))
        s.canvas.drawPath(p, s.fill(color, (alpha * 255f).toInt()))
        s.canvas.drawCircle(x, y, max(1.6f, r * 0.09f), s.fill(Color.WHITE, (alpha * 255f).toInt()))
    }

    /** A thin diamond shard, [size] is the half length across the short axis. */
    fun shard(s: Scene, x: Float, y: Float, size: Float, rot: Float, color: Int, alpha: Float) {
        val c = s.canvas
        c.save()
        c.translate(x, y)
        c.rotate(rot)
        val p = Path().apply {
            moveTo(0f, -size * 1.5f)
            lineTo(size * 0.6f, 0f)
            lineTo(0f, size * 1.5f)
            lineTo(-size * 0.6f, 0f)
            close()
        }
        c.drawPath(p, s.fill(color, (alpha * 255f).toInt()))
        c.restore()
    }

    /** A flat snowflake drawn with strokes: six arms, each with two pairs of side branches. */
    fun lineFlake(s: Scene, cx: Float, cy: Float, r: Float, rot: Float, color: Int, width: Float, alpha: Int = 255) {
        val arm = Path().apply {
            moveTo(0f, 0f); lineTo(0f, -r)
            moveTo(0f, -r * 0.45f); rLineTo(r * 0.22f, -r * 0.2f)
            moveTo(0f, -r * 0.45f); rLineTo(-r * 0.22f, -r * 0.2f)
            moveTo(0f, -r * 0.72f); rLineTo(r * 0.16f, -r * 0.15f)
            moveTo(0f, -r * 0.72f); rLineTo(-r * 0.16f, -r * 0.15f)
        }
        val paint = s.stroke(color, width, alpha)
        val c = s.canvas
        c.save()
        c.translate(cx, cy)
        c.rotate(rot)
        for (k in 0 until 6) {
            c.drawPath(arm, paint)
            c.rotate(60f)
        }
        c.restore()
    }

    /** A small filled six-arm snowflake with tapered arms, a soft glow copy behind it and a white core. */
    fun miniFlake(s: Scene, cx: Float, cy: Float, r: Float, rot: Float, color: Int, alpha: Float) {
        val arm = Path().apply {
            moveTo(0f, 0f); lineTo(-r * 0.09f, -r * 0.15f); lineTo(0f, -r); lineTo(r * 0.09f, -r * 0.15f); close()
            for ((p, fr) in listOf(0.45f to 0.36f, 0.72f to 0.26f)) for (sg in listOf(-1f, 1f)) {
                moveTo(0f, -r * p + r * 0.04f)
                lineTo(sg * r * fr * 0.8f, -r * p - r * fr * 0.55f)
                lineTo(0f, -r * p - r * 0.05f)
                close()
            }
        }
        val c = s.canvas
        for (pass in 0 until 2) {
            val paint = s.fill(color, if (pass == 0) (alpha * 0.7f * 255f).toInt() else (alpha * 255f).toInt(), if (pass == 0) max(3f, r * 0.45f) else 0f)
            c.save()
            c.translate(cx, cy)
            c.rotate(rot)
            for (k in 0 until 6) {
                c.drawPath(arm, paint)
                c.rotate(60f)
            }
            c.restore()
        }
        c.drawCircle(cx, cy, r * 0.12f, s.fill(Color.WHITE, (alpha * 255f).toInt()))
    }

    /** The four tones of one faceted ice flake, from a single palette colour. */
    class Facets(base: Int) {
        val light: Int
        val mid: Int
        val dark: Int
        val deep: Int

        init {
            val hsv = FloatArray(3)
            Color.colorToHSV(base, hsv)
            val neutral = hsv[1] < 0.2f
            val hue = if (neutral) 205f else hsv[0]
            val sat = if (neutral) 0.45f else hsv[1]
            light = mix(base, Color.WHITE, 0.78f)
            mid = if (neutral) mix(base, ICE, 0.5f) else base
            dark = Color.HSVToColor(floatArrayOf(hue, min(1f, sat * 1.8f), hsv[2] * 0.78f))
            deep = Color.HSVToColor(floatArrayOf(hue, min(1f, sat * 1.8f + 0.1f), hsv[2] * 0.33f))
        }
    }

    /** One tapered arm: a lit half and a shaded half with a bright spine, the way the faceted ice art is built. */
    private class Arm(val len: Float, val width: Float, f: Facets) {
        private val left = Path().apply {
            moveTo(0f, 0f); lineTo(-width, -0.14f * len); lineTo(-0.72f * width, -0.78f * len); lineTo(0f, -len); close()
        }
        private val right = Path().apply {
            moveTo(0f, 0f); lineTo(width, -0.14f * len); lineTo(0.72f * width, -0.78f * len); lineTo(0f, -len); close()
        }
        private val lit = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, -len, f.mid, f.light, Shader.TileMode.CLAMP)
        }
        private val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, -len, intArrayOf(f.deep, f.dark, f.mid), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        }
        private val spine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 190
            style = Paint.Style.STROKE
            strokeWidth = max(1.1f, width * 0.09f)
        }

        fun blur(m: MaskFilter?) {
            lit.maskFilter = m
            shade.maskFilter = m
            spine.maskFilter = m
        }

        fun draw(c: Canvas, spineOn: Boolean = true) {
            c.drawPath(left, lit)
            c.drawPath(right, shade)
            if (spineOn) c.drawLine(0f, -0.05f * len, 0f, -0.96f * len, spine)
        }
    }

    /**
     * A faceted ice snowflake: six arms, each lit on one side and shaded on the other with a spine highlight, branches, gem tips,
     * a hexagonal core and a soft copy of itself behind it. [branches] are (position along the arm 0..1, length as a share of the arm).
     * The soft glow is a blurred copy of the flake; the finishing bloom pass adds the rest.
     */
    fun facetFlake(
        s: Scene, cx: Float, cy: Float, r: Float, rot: Float, base: Int, branches: List<Pair<Float, Float>>,
        w: Float = 0.07f, glow: Float = 0.5f, tipGem: Boolean = true, hexR: Float = 0.16f,
    ) {
        val f = Facets(base)
        val main = Arm(r, w * r, f)
        val subs = branches.map { (_, fr) -> Arm(fr * r, w * r * 0.62f, f) }
        val c = s.canvas
        val gem = Path().apply {
            moveTo(0f, -r); lineTo(w * r * 0.7f, -r * 1.07f); lineTo(0f, -r * 1.16f); lineTo(-w * r * 0.7f, -r * 1.07f); close()
        }
        val gemPaint = s.fill(f.light)

        fun armWhole(spine: Boolean) {
            main.draw(c, spine)
            for ((i, b) in branches.withIndex()) for (sg in listOf(-1f, 1f)) {
                c.save()
                c.translate(0f, -b.first * r)
                c.rotate(58f * sg)
                subs[i].draw(c, spine)
                c.restore()
            }
            if (tipGem) c.drawPath(gem, gemPaint)
        }

        c.save()
        c.translate(cx, cy)
        c.rotate(rot)
        if (glow > 0f) {
            val blur = BlurMaskFilter(max(6f, min(22f, r * 0.08f + 8f)), BlurMaskFilter.Blur.NORMAL)
            main.blur(blur)
            subs.forEach { it.blur(blur) }
            gemPaint.maskFilter = blur
            val reach = r * 1.4f
            val layer = c.saveLayerAlpha(-reach, -reach, reach, reach, (glow * 255f).toInt())
            for (k in 0 until 6) {
                c.save()
                c.rotate(60f * k)
                armWhole(false)
                c.restore()
            }
            c.restoreToCount(layer)
            main.blur(null)
            subs.forEach { it.blur(null) }
            gemPaint.maskFilter = null
        }
        for (k in 0 until 6) {
            c.save()
            c.rotate(60f * k)
            armWhole(true)
            c.restore()
        }
        // hexagonal core, six facets
        val hr = hexR * r
        val hex = FloatArray(12) { i ->
            val k = i / 2
            val a = Math.toRadians(60.0 * k)
            if (i % 2 == 0) (hr * sin(a)).toFloat() else (-hr * cos(a)).toFloat()
        }
        for (k in 0 until 6) {
            val n = (k + 1) % 6
            val tri = Path().apply {
                moveTo(0f, 0f); lineTo(hex[k * 2], hex[k * 2 + 1]); lineTo(hex[n * 2], hex[n * 2 + 1]); close()
            }
            c.drawPath(tri, s.fill(if (k % 2 == 0) f.light else f.mid, if (k % 3 != 2) 255 else 204))
        }
        c.drawCircle(0f, 0f, hr * 0.7f, s.fill(Color.WHITE, 178, 8f))
        c.drawCircle(0f, 0f, hr * 0.28f, s.fill(Color.WHITE, 230))
        c.restore()
    }

    /** A soft round glow of [color] fading to nothing at [r]. */
    fun halo(s: Scene, x: Float, y: Float, r: Float, color: Int, alpha: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(x, y, r, withAlpha(color, alpha), withAlpha(color, 0), Shader.TileMode.CLAMP)
        }
        s.canvas.drawCircle(x, y, r, p)
    }
}
