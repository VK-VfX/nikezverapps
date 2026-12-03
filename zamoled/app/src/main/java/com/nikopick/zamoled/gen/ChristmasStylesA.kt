package com.nikopick.zamoled.gen

import android.graphics.Color
import android.graphics.Path
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Christmas 2026, first six styles: pitch black, no emoji and no text in the art. The top fifth and the last tenth stay quiet
 * (star dust only). Every one honours Detail (how much falls), Palette, and the Scatter / Drift / Frame arrangement.
 */
val christmasStylesA: List<Style> = listOf(
    ChristmasSnowfall, ChristmasCrystals, ChristmasStar, ChristmasSnowfallRich, ChristmasCrystalsRich, ChristmasFrostedCrystal,
)

private const val K = Xmas.K

/** Flakes and dots that fall. Plain: white dots and outline flakes, over 93% of the screen switched off. */
object ChristmasSnowfall : Style("christmas-snowfall", "Snowfall", Category.CHRISTMAS) {
    override val autoPalettes = listOf("ice", "ice", "mono", "teal")
    override val bloom: Float get() = 0.25f

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        // flakes first, so they keep apart; then the dots over everything
        val n = s.count(17)
        val radii = List(n) { s.f(9f, 16f) * K * fit }
        val rots = List(n) { s.f(0f, 59f) }
        val at = Xmas.place(s, mode, radii.map { it * 1.1f })
        for (i in 0 until n) {
            val col = if (i % 4 == 3) s.color(1) else s.color(0)
            Xmas.lineFlake(s, at[i][0], at[i][1], radii[i], rots[i], col, 1.2f * K * fit)
        }
        repeat(s.count(78)) { i ->
            val p = Xmas.point(s, mode, Xmas.top(s), s.h * 0.92f)
            val r = s.f(0.8f, 3.2f) * K * fit
            val a = s.f(0.35f, 1f)
            val col = if (i % 7 == 6) Xmas.blend(s.color(1), Color.WHITE, 0.5f) else s.color(0)
            s.canvas.drawCircle(p[0], p[1], r, s.fill(col, (a * 255f).toInt()))
        }
    }
}

/** A few big outline snowflakes with branches, and a little dust. */
object ChristmasCrystals : Style("christmas-crystals", "Crystals", Category.CHRISTMAS) {
    override val autoPalettes = listOf("ice", "ice", "teal", "gold", "holly")
    override val bloom: Float get() = 0.25f

    private val sizes = listOf(86f, 52f, 40f, 22f, 18f)

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        val n = s.count(5)
        val radii = List(n) { i -> (if (i < sizes.size) sizes[i] else s.f(14f, 30f)) * K * fit * (if (mode == 2) 0.85f else 1f) }
        val rots = List(n) { s.f(0f, 59f) }
        val at = Xmas.place(s, mode, radii.map { it * 1.05f })
        for (i in 0 until n) {
            val col = if (i % 2 == 0) s.color(0) else s.color(1)
            val width = (1f + radii[i] / K * 0.012f) * K
            Xmas.lineFlake(s, at[i][0], at[i][1], radii[i], rots[i], col, width)
        }
        repeat(s.count(30)) {
            val p = Xmas.point(s, 0, 0f, s.h)
            s.canvas.drawCircle(p[0], p[1], 1.2f * K, s.fill(Xmas.WHITE, 150))
        }
    }
}

/** An eight-point gold star outline with a bright core, rays and a field of sparkles. */
object ChristmasStar : Style("christmas-star", "Star of Night", Category.CHRISTMAS) {
    override val autoPalettes = listOf("gold", "gold", "gold", "xmas", "ice")
    override val bloom: Float get() = 0.25f

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        val cx = s.w / 2f
        val cy = s.h * (430f / 780f)
        val gold = s.color(0)
        val c = s.canvas
        // rays first: four long ones on the axes, four short on the diagonals
        for (a in 0 until 360 step 45) {
            val axis = a % 90 == 0
            val rad = Math.toRadians(a.toDouble())
            val r0 = 130f * K * fit
            val r1 = (if (axis) 190f else 150f) * K * fit
            c.drawLine(
                cx + (r0 * cos(rad)).toFloat(), cy + (r0 * sin(rad)).toFloat(),
                cx + (r1 * cos(rad)).toFloat(), cy + (r1 * sin(rad)).toFloat(),
                s.stroke(gold, (if (axis) 1.6f else 1f) * K, 178),
            )
        }
        val star = Path()
        for (i in 0 until 16) {
            val ang = Math.toRadians(i * 22.5 - 90.0)
            val r = (if (i % 2 == 0) 120f else 34f) * K * fit
            val x = cx + (r * cos(ang)).toFloat()
            val y = cy + (r * sin(ang)).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        c.drawPath(star, s.stroke(gold, 2.4f * K))
        c.drawCircle(cx, cy, 14f * K * fit, s.fill(gold))
        // sparkles around the star, never on it
        repeat(s.count(14)) { i ->
            var p = Xmas.point(s, mode)
            for (t in 0 until 6) {
                if (hypot(p[0] - cx, p[1] - cy) > 150f * K * fit) break
                p = Xmas.point(s, mode)
            }
            val r = s.f(4f, 9f) * K
            val a = s.f(0.5f, 1f)
            val col = if (i % 3 == 2) Xmas.blend(s.color(1), Color.WHITE, 0.4f) else Xmas.WHITE
            Xmas.sparkle(s, p[0], p[1], r, col, 0, a)
        }
        repeat(s.count(40)) {
            val p = Xmas.point(s, 0, 0f, s.h)
            c.drawCircle(p[0], p[1], 1f * K, s.fill(Xmas.WHITE, 153))
        }
    }
}

/** Snowfall with depth: soft far snow, glowing mid flakes, a few faceted ice flakes, sparkles and out-of-focus colour. */
object ChristmasSnowfallRich : Style("christmas-snowfall-rich", "Snowfall Rich", Category.CHRISTMAS) {
    override val autoPalettes = listOf("ice", "ice", "teal", "holly", "xmas")
    override val bloom: Float get() = 0.25f

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        val y0 = Xmas.top(s)
        val y1 = Xmas.bottom(s)
        val c = s.canvas
        // far snow, tiny and dim, over the whole screen
        repeat(s.count(130)) {
            val p = Xmas.point(s, 0, 0f, s.h)
            c.drawCircle(p[0], p[1], s.f(0.3f, 0.9f) * K, s.fill(if (s.chance(0.25f)) Xmas.ICE else Xmas.WHITE, (s.f(0.2f, 0.6f) * 255f).toInt()))
        }
        // nearer snow, softly blurred
        repeat(s.count(40)) {
            val p = Xmas.point(s, mode, y0, y1)
            c.drawCircle(p[0], p[1], s.f(1f, 1.8f) * K, s.fill(if (s.chance(0.3f)) Xmas.ICE else Xmas.WHITE, (s.f(0.4f, 0.85f) * 255f).toInt(), 1.6f * K))
        }
        // flake sizes in design units: four faceted (big first), then the small glowing ones
        val big = listOf(40f, 34f, 24f, 22f)
        val nBig = s.count(4)
        val nMini = s.count(7)
        val bigR = List(nBig) { i -> (if (i < big.size) big[i] else s.f(18f, 30f)) * K * fit }
        val miniR = List(nMini) { s.f(9f, 16f) * K * fit }
        val at = Xmas.place(s, mode, bigR.map { it * 1.2f } + miniR.map { it * 1.1f })
        // out-of-focus colour, soft and without a rim
        repeat(s.count(5)) {
            val p = Xmas.point(s, mode, y0, y1)
            val r = s.f(9f, 22f) * K
            Xmas.halo(s, p[0], p[1], r, s.color(1), 70)
        }
        val idx = intArrayOf(0, 1, 0, 0)
        for (i in 0 until nBig) {
            val base = s.color(if (i < idx.size) idx[i] else 0)
            val branches = if (i < 2) listOf(0.4f to 0.32f, 0.68f to 0.22f) else listOf(0.5f to 0.34f)
            Xmas.facetFlake(
                s, at[i][0], at[i][1], bigR[i], s.f(0f, 40f), base, branches,
                w = if (i < 2) 0.08f else 0.1f, glow = if (i < 2) 0.55f else 0.4f,
            )
        }
        for (i in 0 until nMini) {
            val col = if (s.chance(0.5f)) s.color(0) else s.color(2)
            Xmas.miniFlake(s, at[nBig + i][0], at[nBig + i][1], miniR[i], s.f(0f, 60f), col, s.f(0.7f, 1f))
        }
        repeat(s.count(14)) {
            val p = Xmas.point(s, mode, y0, y1)
            Xmas.sparkle(s, p[0], p[1], s.f(3f, 5.5f) * K, Xmas.WHITE, Xmas.ICE, 0.85f)
        }
        // a few big soft flakes close to the lens
        repeat(s.count(6)) {
            val p = Xmas.point(s, mode, y0, y1)
            c.drawCircle(p[0], p[1], s.f(8f, 16f) * K, s.fill(Xmas.WHITE, (s.f(0.15f, 0.3f) * 255f).toInt(), 10f * K))
        }
    }
}

/** Big faceted ice crystals in white, teal and gold, with ice shards and sparkles. */
object ChristmasCrystalsRich : Style("christmas-crystals-rich", "Crystals Rich", Category.CHRISTMAS) {
    override val autoPalettes = listOf("ice", "ice", "teal", "holly", "xmas")
    override val bloom: Float get() = 0.1f

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        val y0 = Xmas.top(s)
        val y1 = Xmas.bottom(s)
        val c = s.canvas
        Xmas.dust(s, s.count(90), 0.55f)
        // (size in design units, colour index, branches, arm width, glow, gem tips): big ones first so they get the room
        class Piece(val r: Float, val col: Int, val br: List<Pair<Float, Float>>, val w: Float, val glow: Float, val gem: Boolean)
        val pieces = listOf(
            Piece(100f, 0, listOf(0.3f to 0.28f, 0.55f to 0.26f, 0.78f to 0.16f), 0.058f, 0.45f, true),
            Piece(56f, 1, listOf(0.4f to 0.32f, 0.7f to 0.22f), 0.07f, 0.45f, true),
            Piece(34f, 3, listOf(0.45f to 0.34f), 0.1f, 0.5f, true),
            Piece(30f, 0, listOf(0.5f to 0.34f), 0.1f, 0.4f, true),
            Piece(26f, 1, listOf(0.5f to 0.3f), 0.1f, 0.3f, false),
            Piece(24f, 0, listOf(0.5f to 0.3f), 0.1f, 0.3f, false),
            Piece(20f, 0, listOf(0.5f to 0.3f), 0.1f, 0.3f, false),
        )
        val n = s.count(7)
        val list = List(n) { i -> if (i < pieces.size) pieces[i] else Piece(s.f(16f, 28f), s.i(0, 4), listOf(0.5f to 0.3f), 0.1f, 0.3f, false) }
        val radii = list.map { it.r * K * fit * (if (mode == 2) 0.76f else 0.82f) }
        val at = Xmas.place(s, mode, radii.map { it * 1.1f })
        // far, soft ones first so the big ones sit on top
        for (i in n - 1 downTo 0) {
            val p = list[i]
            Xmas.facetFlake(s, at[i][0], at[i][1], radii[i], s.f(0f, 45f), s.color(p.col), p.br, w = p.w, glow = p.glow, tipGem = p.gem)
        }
        repeat(s.count(10)) {
            val q = Xmas.point(s, mode, y0, y1)
            val col = when (s.i(0, 3)) { 0 -> Xmas.ICE; 1 -> s.color(1); else -> Xmas.WHITE }
            Xmas.shard(s, q[0], q[1], s.f(2.5f, 6f) * K, s.f(0f, 180f), col, s.f(0.4f, 0.9f))
        }
        repeat(s.count(4)) {
            val q = Xmas.point(s, mode, y0, y1)
            Xmas.sparkle(s, q[0], q[1], s.f(4f, 8f) * K, Xmas.WHITE, s.color(1), 0.9f)
        }
    }
}

/** One big faceted ice crystal in the middle with a teal glow behind it and ice shards drifting around. */
object ChristmasFrostedCrystal : Style("christmas-frosted-crystal", "Frosted Crystal", Category.CHRISTMAS) {
    override val autoPalettes = listOf("ice", "ice", "teal", "holly", "xmas", "gold")
    override val bloom: Float get() = 0.1f

    override fun draw(s: Scene) {
        val mode = Xmas.mode(s)
        val fit = s.fit()
        val cx = s.w / 2f
        val cy = s.h * (475f / 780f)
        val r = 116f * K * fit
        Xmas.dust(s, s.count(70), 0.6f)
        // soft backlight, kept small
        Xmas.halo(s, cx, cy, 44f * K, s.color(1), 90)
        Xmas.facetFlake(s, cx, cy, r, 0f, s.color(0), listOf(0.34f to 0.3f, 0.58f to 0.27f, 0.8f to 0.17f), w = 0.054f, glow = 0.45f)
        // frost shards around it
        val keepOut = r * 1.25f
        repeat(s.count(12)) {
            var x: Float
            var y: Float
            if (mode == 0) {
                val a = s.f(0f, TAU)
                val d = s.f(150f, 250f) * K * fit
                x = cx + d * cos(a) * 0.85f
                y = cy + d * sin(a) * 1.25f
                if (y < Xmas.top(s) || y > Xmas.bottom(s)) {
                    y = y.coerceIn(Xmas.top(s), Xmas.bottom(s))
                }
            } else {
                var q = Xmas.point(s, mode)
                for (t in 0 until 8) {
                    if (hypot(q[0] - cx, q[1] - cy) > keepOut) break
                    q = Xmas.point(s, mode)
                }
                x = q[0]; y = q[1]
            }
            val sz = s.f(3f, 8f) * K
            val rot = s.f(0f, 180f)
            val col = when (s.i(0, 3)) { 0 -> Xmas.ICE; 1 -> s.color(1); else -> Xmas.WHITE }
            Xmas.shard(s, x, y, sz, rot, col, s.f(0.4f, 0.9f))
        }
        repeat(s.count(4)) {
            var q = Xmas.point(s, mode)
            for (t in 0 until 8) {
                if (hypot(q[0] - cx, q[1] - cy) > keepOut) break
                q = Xmas.point(s, mode)
            }
            Xmas.sparkle(s, q[0], q[1], s.f(4f, 7f) * K, Xmas.WHITE, s.color(1), 0.9f)
        }
    }
}
