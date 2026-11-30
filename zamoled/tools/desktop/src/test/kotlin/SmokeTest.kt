import com.nikopick.zamoled.desktop.Engine
import com.nikopick.zamoled.gen.CodeSource
import com.nikopick.zamoled.gen.Styles
import com.nikopick.zamoled.gen.WallpaperSpec
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import javax.imageio.ImageIO

/** Draws a handful of wallpapers on this machine's own graphics stack and checks they are not blank. */
@RunWith(RobolectricTestRunner::class)
class SmokeTest {
    @Test
    fun draws() {
        CodeSource.init(File(System.getProperty("zamoled.code")!!))
        val out = File(System.getProperty("zamoled.out")!!).apply { mkdirs() }
        val ids = listOf("wet_street", "source_code", "words_bold", "pixel_planet", "fire_camp", "gatti", "data_rain")
        for ((k, id) in ids.withIndex()) {
            val r = Engine.render(WallpaperSpec(id, 1234L + k, text = "start before you're ready"), 960, 540)
            val lit = (0 until r.image.height step 4).sumOf { y -> (0 until r.image.width step 4).count { x -> (r.image.getRGB(x, y) and 0xFFFFFF) != 0 } }
            ImageIO.write(r.image, "png", File(out, "$id.png"))
            println("drew $id: $lit lit samples, ${(r.blackShare * 100).toInt()}% black")
            assertTrue("$id came out blank", lit > 50)
        }
        assertTrue(Styles.all.size > 40)
    }

    /** The finishing glow must never touch the always-on style: more than 99% of its pixels stay off. */
    @Test
    fun glanceStaysDark() {
        CodeSource.init(File(System.getProperty("zamoled.code")!!))
        val r = Engine.render(WallpaperSpec("glance", 99L), 360, 640)
        assertTrue("Glance should stay over 99% black, was ${(r.blackShare * 100)}", r.blackShare > 0.99f)
    }

    /** The glow adds light only near bright parts: a mostly dark style keeps most of its true black. */
    @Test
    fun glowKeepsBlack() {
        CodeSource.init(File(System.getProperty("zamoled.code")!!))
        for (id in listOf("one_line", "line_constellation", "orbits", "space_comet")) {
            val plain = Engine.render(WallpaperSpec(id, 5L), 360, 640, finish = false).blackShare
            val glowed = Engine.render(WallpaperSpec(id, 5L), 360, 640).blackShare
            assertTrue("$id lost too much black: ${(plain * 100)}% -> ${(glowed * 100)}%", plain - glowed < 0.03f)
        }
    }
}

@RunWith(RobolectricTestRunner::class)
class AllStylesSheet {
    /** With -Dzamoled.all=1, draws every style at desktop shape so the whole catalogue can be looked over. */
    @Test
    fun everything() {
        if (System.getProperty("zamoled.all").isNullOrEmpty()) return
        CodeSource.init(File(System.getProperty("zamoled.code")!!))
                // -Dzamoled.sheet=<name> picks the folder, so a before and an after run can sit side by side.
        val sheet = System.getProperty("zamoled.sheet").orEmpty().ifEmpty { "all" }
        val dir = File(System.getProperty("zamoled.out")!!, sheet).apply { mkdirs() }
        val finish = System.getProperty("zamoled.finish") != "0"
        for (style in Styles.all) {
            val r = Engine.render(WallpaperSpec(style.id, 7L, text = ""), 360, 640, finish = finish)
            ImageIO.write(r.image, "png", File(dir, "${style.category.name}_${style.id}.png"))
        }
    }
}
