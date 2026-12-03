import com.nikopick.zamoled.gen.Category
import com.nikopick.zamoled.gen.ChristmasStyles
import com.nikopick.zamoled.gen.ChristmasWindow
import com.nikopick.zamoled.gen.DoodleLayout
import android.graphics.Bitmap
import com.nikopick.zamoled.gen.Palettes
import com.nikopick.zamoled.gen.Renderer
import com.nikopick.zamoled.gen.Styles
import com.nikopick.zamoled.gen.WallpaperSpec
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.LocalDate

/** The Christmas category window (docs/FESTIVE.md): listed up to and including 3 January 2027, resolvable always. */
@RunWith(RobolectricTestRunner::class)
class ChristmasTest {
    @After
    fun resetClock() {
        ChristmasWindow.today = { LocalDate.now() }
    }

    @Test
    fun windowEndsAfterThirdOfJanuary() {
        assertTrue(ChristmasWindow.visibleOn(LocalDate.of(2026, 12, 3)))
        assertTrue(ChristmasWindow.visibleOn(LocalDate.of(2026, 12, 25)))
        assertTrue(ChristmasWindow.visibleOn(LocalDate.of(2027, 1, 3)))
        assertFalse(ChristmasWindow.visibleOn(LocalDate.of(2027, 1, 4)))
        assertFalse(ChristmasWindow.visibleOn(LocalDate.of(2027, 6, 1)))
    }

    /** Same dates as the shared festive vectors: the category is on for every one up to 3 Jan 2027 (it has no start date) and off after. */
    @Test
    fun sharedVectorDates() {
        val cases = JSONObject(File("../../../docs/festive-vectors.json").readText()).getJSONArray("cases")
        for (i in 0 until cases.length()) {
            val date = LocalDate.parse(cases.getJSONObject(i).getString("date"))
            assertEquals(date.toString(), !date.isAfter(LocalDate.of(2027, 1, 3)), ChristmasWindow.visibleOn(date))
        }
    }

    @Test
    fun listedInsideTheWindowHiddenAfterButStillOpens() {
        val ids = ChristmasStyles.all.map { it.id }
        assertTrue(ids.size >= 6)
        ChristmasWindow.today = { LocalDate.of(2027, 1, 3) }
        assertTrue(Styles.categories.contains(Category.CHRISTMAS))
        assertEquals(ids.toSet(), Styles.of(Category.CHRISTMAS).map { it.id }.toSet())
        ChristmasWindow.today = { LocalDate.of(2027, 1, 4) }
        assertFalse(Styles.categories.contains(Category.CHRISTMAS))
        assertTrue(Styles.all.none { it.category == Category.CHRISTMAS })
        for (id in ids) {
            assertTrue(id, Styles.known(id))
            assertEquals(id, Styles.byId(id).id)
            // a saved favourite and a shared link both go through fromKey
            val spec = WallpaperSpec(id, 42L, "ice", 1.2f, "diagonal")
            assertEquals(spec.key, WallpaperSpec.fromKey(spec.key)?.key)
        }
        // the Design row still lists the siblings of a Christmas style that was opened from a favourite
        assertEquals(ids.toSet(), Styles.designsOf(Category.CHRISTMAS).map { it.id }.toSet())
    }

    @Test
    fun everyControlIsAvailableAndNothingIsLocked() {
        for (st in ChristmasStyles.all) {
            assertTrue(st.id, st.id.startsWith("christmas-"))
            assertEquals(Category.CHRISTMAS, st.category)
            assertTrue(st.id, st.usesDetail)
            assertTrue(st.id, st.usesPalette)
            assertEquals(st.id, 0f, st.minBlack, 0f)
            assertEquals(st.id, listOf("auto", "scatter", "diagonal", "frame"), st.arrangements?.map { it.id })
            assertEquals("Drift", st.arrangementLabel(DoodleLayout.DIAGONAL))
        }
        val ids = Palettes.choicesFor(ChristmasStyles.all[0]).map { it.id }
        for (p in listOf("ice", "holly", "teal", "xmas", "gold")) assertTrue(p, p in ids)
        // other worlds keep exactly the palettes they had
        assertEquals(Palettes.choices.map { it.id }, Palettes.choicesFor(Styles.byId("sticker_bomb")).map { it.id })
    }

    @Test
    fun autoAndForeignArrangementsResolveInsideWhatChristmasOffers() {
        val st = ChristmasStyles.all[0]
        val offered = setOf(DoodleLayout.SCATTER, DoodleLayout.DIAGONAL, DoodleLayout.FRAME)
        for (seed in 0L until 60L) for (id in listOf("auto", "grid", "rings", "shape", "scatter")) assertTrue(st.resolveLayout(id, seed) in offered)
        assertEquals(DoodleLayout.FRAME, st.resolveLayout("frame", 5L))
    }

    private fun render(spec: WallpaperSpec, w: Int): Bitmap = Renderer.render(spec, w, w * 1170 / 540)

    private fun pixels(b: Bitmap): IntArray = IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }

    /** Same spec, same bitmap; and the picture at one size is the picture at another size (same layout, only sharper). */
    @Test
    fun deterministicAtAnyResolution() {
        for (st in ChristmasStyles.all) for (lay in listOf("auto", "scatter", "diagonal", "frame")) {
            val spec = WallpaperSpec(st.id, 20261225L, "auto", 1f, lay)
            val a = render(spec, 270)
            assertTrue(st.id + " " + lay, pixels(a).contentEquals(pixels(render(spec, 270))))
            val big = Bitmap.createScaledBitmap(render(spec, 540), 270, 585, true)
            val pa = pixels(a)
            val pb = pixels(big)
            var sum = 0L
            for (i in pa.indices) {
                sum += Math.abs((pa[i] shr 16 and 255) - (pb[i] shr 16 and 255)) + Math.abs((pa[i] shr 8 and 255) - (pb[i] shr 8 and 255)) + Math.abs((pa[i] and 255) - (pb[i] and 255))
            }
            val mean = sum / (3.0 * pa.size)
            assertTrue("${st.id} $lay differs between sizes by $mean", mean < 4.0)
        }
    }

    /** Every Detail control on every Christmas style: nothing throws, Black only ever adds black, and the thresholds the owner asked for hold. */
    @Test
    fun controlsAndPitchBlack() {
        val simple = setOf("christmas-snowfall", "christmas-crystals", "christmas-star")
        val rich = setOf("christmas-snowfall-rich", "christmas-crystals-rich", "christmas-frosted-crystal")
        for (st in ChristmasStyles.all) {
            for (p in Palettes.choicesFor(st)) for (lay in listOf("scatter", "diagonal", "frame")) {
                val b = render(WallpaperSpec(st.id, 7L, p.id, 1f, lay), 180)
                val off = Renderer.blackRatio(b)
                if (st.id in simple) assertTrue("${st.id} ${p.id} $lay $off", off >= 0.93f)
                if (st.id in rich) assertTrue("${st.id} ${p.id} $lay $off", off >= 0.875f)
            }
            for (d in listOf(0.4f, 1.8f)) render(WallpaperSpec(st.id, 9L, "auto", d, "auto"), 120)
            val base = Renderer.blackRatio(render(WallpaperSpec(st.id, 5L, "ice", 1f, "scatter"), 180))
            assertTrue(st.id, Renderer.blackRatio(render(WallpaperSpec(st.id, 5L, "ice", 1f, "scatter", black = 0.6f), 180)) >= base)
            for (z in 1..2) assertTrue(st.id, Renderer.blackRatio(render(WallpaperSpec(st.id, 5L, "ice", 1f, "scatter", zone = z), 180)) >= base - 0.02f)
            render(WallpaperSpec(st.id, 5L, "ice", 1f, "frame", safe = true), 180)
            // the top fifth stays quiet: only star dust, never a flake or a glow
            val q = render(WallpaperSpec(st.id, 5L, "ice", 1f, "auto"), 180)
            val top = IntArray(q.width * (q.height / 5))
            q.getPixels(top, 0, q.width, 0, 0, q.width, q.height / 5)
            val lit = top.count { maxOf(it shr 16 and 255, it shr 8 and 255, it and 255) > 40 }
            assertTrue("${st.id} top lit ${lit}/${top.size}", lit < top.size * 0.004)
        }
    }
}
