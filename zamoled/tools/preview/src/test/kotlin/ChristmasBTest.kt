import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.nikopick.zamoled.gen.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.ByteBuffer
import kotlin.random.Random

/** Renders the seven Christmas B styles directly (they may not be registered yet), checks determinism and share of pure black. */
@RunWith(RobolectricTestRunner::class)
class ChristmasBTest {
    private fun p(id: String, vararg c: Long) = Palette(id, id, IntArray(c.size) { c[it].toInt() })
    private val palettes = mapOf(
        "mixed" to p("mixed", 0xFFFFD35C, 0xFF3DF5D0, 0xFFFF6B6B, 0xFF4ADE80, 0xFFBFE8FF),
        "gold" to p("gold", 0xFFFFD35C, 0xFFFFB627, 0xFFFFE8C2),
        "ice" to p("ice", 0xFFF4F4F6, 0xFF3DF5D0, 0xFF9EDBFF, 0xFFFFD34D),
        "holly" to p("holly", 0xFF4ADE80, 0xFFFF6B6B, 0xFFF4F4F6),
        "teal" to p("teal", 0xFF3DF5D0, 0xFF9BFFE8, 0xFFF4FCFF),
        "xmas" to p("xmas", 0xFFFF6B6B, 0xFF4ADE80, 0xFFFFD34D, 0xFFF4F4F6),
    )

    private fun render(style: Style, seed: Long, wpx: Int, hpx: Int, pal: Palette, density: Float, layout: DoodleLayout, safe: Boolean = false): Bitmap {
        val bmp = Bitmap.createBitmap(wpx, hpx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        val scale = wpx / 1000f
        val top = if (safe) (hpx * Renderer.SAFE_TOP).toInt() else 0
        canvas.save(); canvas.translate(0f, top.toFloat()); canvas.scale(scale, scale)
        style.draw(Scene(canvas, 1000f, (hpx - top) / scale, Random(seed), pal, density, Noise(seed), layout))
        canvas.restore()
        Renderer.bloom(bmp, style.bloom)
        val black = maxOf(0f, style.minBlack)
        if (black > 0.01f) Renderer.crush(bmp, black)
        return bmp
    }

    private fun off(b: Bitmap, thr: Int): Float {
        val w = b.width; val row = IntArray(w); var n = 0L
        for (y in 0 until b.height) { b.getPixels(row, 0, w, 0, y, w, 1); for (c in row) if ((c shr 16 and 255) <= thr && (c shr 8 and 255) <= thr && (c and 255) <= thr) n++ }
        return n.toFloat() / (w.toLong() * b.height)
    }

    private fun bytes(b: Bitmap): ByteArray { val bb = ByteBuffer.allocate(b.byteCount); b.copyPixelsToBuffer(bb); return bb.array() }

    @Test
    fun all() {
        val out = File(System.getProperty("preview.out")!!, "xmasb").apply { mkdirs() }
        val only = System.getProperty("preview.only").orEmpty().split(",").filter { it.isNotBlank() }
        val seeds = System.getProperty("preview.seed").orEmpty().split(",").mapNotNull { it.toLongOrNull() }.ifEmpty { listOf(1L) }
        val palIds = System.getProperty("preview.palette").orEmpty().split(",").filter { it.isNotBlank() && it != "auto" }.ifEmpty { listOf("mixed") }
        val density = System.getProperty("preview.density")?.toFloatOrNull() ?: 1f
        val layout = DoodleLayout.byId(System.getProperty("preview.layout").orEmpty().split(",").firstOrNull().orEmpty())
        val safe = System.getProperty("preview.safe") == "1"
        val sizes = listOf(360 to 780, 540 to 1170, 1080 to 2400)
        for (st in christmasStylesB) {
            if (only.isNotEmpty() && st.id !in only) continue
            for (seed in seeds) for (pid in palIds) {
                val pal = palettes[pid]!!
                for ((w, h) in sizes) {
                    val t0 = System.nanoTime()
                    val b = render(st, seed, w, h, pal, density, layout, safe)
                    val ms = (System.nanoTime() - t0) / 1_000_000
                    println("XMASB %s seed=%d pal=%s %dx%d off3=%.1f%% off8=%.1f%% %dms".format(st.id, seed, pid, w, h, off(b, 3) * 100, off(b, 8) * 100, ms))
                    if (w == 540 || only.isNotEmpty()) File(out, "${st.id}_s${seed}_${pid}_d${density}_${layout.id}_$w.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    if (w == 360 && pid == palIds[0]) {
                        val b2 = render(st, seed, w, h, pal, density, layout, safe)
                        assertEquals("deterministic ${st.id}", bytes(b).contentHashCode(), bytes(b2).contentHashCode())
                        b2.recycle()
                    }
                    b.recycle()
                }
            }
        }
    }
}
