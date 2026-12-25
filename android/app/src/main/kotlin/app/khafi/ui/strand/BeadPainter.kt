package app.khafi.ui.strand

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import app.khafi.data.Material
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** A handful of beads cut from the same material, no two alike. */
@Immutable
class BeadSet(val beads: List<ImageBitmap>, val shadow: ImageBitmap) {
    operator fun get(index: Int) = beads[Math.floorMod(index * 7 + index / 5, beads.size)]
}

/**
 * Shades beads pixel by pixel: a lit sphere with a stone or wood pattern inside.
 * It runs once per material and the results are kept.
 */
object BeadPainter {
    private const val SIZE = 200
    private const val VARIANTS = 5
    private val cache = ConcurrentHashMap<Pair<Material, Boolean>, BeadSet>()

    /** Only onyx changes with the theme: black beads by day, white ones in the dark. */
    private fun key(material: Material, dark: Boolean) = material to (dark && material == Material.Onyx)

    fun cached(material: Material, dark: Boolean): BeadSet? = cache[key(material, dark)]

    suspend fun load(material: Material, dark: Boolean): BeadSet = cached(material, dark) ?: withContext(Dispatchers.Default) {
        val key = key(material, dark)
        cache.getOrPut(key) {
            val stone = if (key.second) whiteOnyx else stones.getValue(material)
            BeadSet(List(VARIANTS) { bead(stone, material, it) }, shadow())
        }
    }

    private fun bead(stone: Stone, material: Material, variant: Int): ImageBitmap {
        val pixels = IntArray(SIZE * SIZE)
        val radius = SIZE / 2f - 1.5f
        val center = (SIZE - 1) / 2f
        val seed = 155f + material.ordinal * 31f + variant * 9.7f
        for (y in 0 until SIZE) for (x in 0 until SIZE) {
            val nx = (x - center) / radius
            val ny = (y - center) / radius
            val rr = nx * nx + ny * ny
            val edge = ((1f - sqrt(rr)) * radius + 0.5f).coerceIn(0f, 1f)
            if (edge <= 0f) continue
            val nz = sqrt(max(0f, 1f - rr))

            val light = nx * LX + ny * LY + nz * LZ
            val wrap = (light * 0.5f + 0.5f).coerceIn(0f, 1f)
            val rim = (1f - nz).pow(3)
            val inside = max(0f, -(nx * LX + ny * LY)).pow(1.6f) * (0.35f + 0.65f * nz)

            val rgb = stone.pattern(nx, ny, nz, seed)
            val shade = 0.26f + 0.92f * wrap.pow(1.5f)
            val glow = stone.glow * inside
            val gloss = max(0f, nx * HX + ny * HY + nz * HZ).pow(stone.gloss) * stone.shine
            // A soft window reflected on the upper left.
            val wx = nx * 0.8f - ny * 0.6f + 0.02f
            val wy = nx * 0.6f + ny * 0.8f + 0.62f
            val window = smooth(0.2f, 0.12f, abs(wx)) * smooth(0.13f, 0.06f, abs(wy)) * stone.shine * 0.35f
            // The drilled hole, seen from the side.
            val hole = smooth(0.2f, 0.05f, abs(nx)) * smooth(0.86f, 0.97f, abs(ny)) * 0.5f

            var argb = (edge * 255).toInt() shl 24
            for (c in 0..2) {
                var v = rgb[c] * shade * (1f - 0.42f * rim)
                v += stone.inner[c] * glow
                v += rim * 0.10f
                v = v * (1f - hole) + gloss + window
                argb = argb or ((v.coerceIn(0f, 1f) * edge * 255).toInt() shl (16 - c * 8))
            }
            pixels[y * SIZE + x] = argb
        }
        // Pixels above are premultiplied, which is what the raw buffer wants.
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val swapped = IntArray(pixels.size) { i ->
            val p = pixels[i]
            (p and -0xff0100) or ((p shr 16) and 0xff) or ((p and 0xff) shl 16)
        }
        bitmap.copyPixelsFromBuffer(java.nio.IntBuffer.wrap(swapped))
        return bitmap.asImageBitmap().also { it.prepareToDraw() }
    }

    private fun shadow(): ImageBitmap {
        val pixels = IntArray(SIZE * SIZE)
        val c = (SIZE - 1) / 2f
        for (y in 0 until SIZE) for (x in 0 until SIZE) {
            val d = sqrt((x - c) * (x - c) + (y - c) * (y - c)) / c
            val a = (1f - d).coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
            pixels[y * SIZE + x] = (a * 255).toInt() shl 24
        }
        return Bitmap.createBitmap(pixels, SIZE, SIZE, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    // Light from the upper left, and the halfway vector towards the viewer.
    private const val LX = -0.46f
    private const val LY = -0.62f
    private const val LZ = 0.635f
    private const val HX = -0.254f
    private const val HY = -0.343f
    private const val HZ = 0.904f

    private class Stone(
        val glow: Float,
        val inner: FloatArray,
        val gloss: Float,
        val shine: Float,
        val pattern: (Float, Float, Float, Float) -> FloatArray,
    )

    private val stones: Map<Material, Stone> = mapOf(
        Material.Jade to Stone(0.42f, rgb(0x8FE3B4), 70f, 0.85f) { x, y, z, s ->
            mix(rgb(0x1E7F55), rgb(0x79C79D), fbm(x * 1.7f + s, y * 1.7f, z * 1.7f).pow(1.4f))
        },
        Material.Amber to Stone(0.95f, rgb(0xFFB43A), 90f, 0.95f) { x, y, z, s ->
            val cloud = fbm(x * 1.5f + s, y * 1.5f, z * 1.5f + s)
            val fleck = smooth(0.70f, 0.80f, fbm(x * 6f + s, y * 6f, z * 6f))
            mix(mix(rgb(0xB24A05), rgb(0xF09A1E), cloud), rgb(0xFFE09A), fleck * 0.55f)
        },
        Material.Carnelian to Stone(0.7f, rgb(0xFF6A3A), 90f, 0.9f) { x, y, z, s ->
            val band = 0.5f + 0.5f * sin((y * 1.2f + x * 0.5f + fbm(x + s, y, z) * 1.6f) * 7f + s)
            mix(rgb(0x97200E), rgb(0xD84A26), band * 0.75f)
        },
        Material.Turquoise to Stone(0.08f, rgb(0x9AF0EA), 45f, 0.6f) { x, y, z, s ->
            val vein = smooth(0.035f, 0.008f, abs(fbm(x * 1.9f + s, y * 1.9f, z * 1.9f + s) - 0.5f))
            val stone = mix(rgb(0x139A9C), rgb(0x4CC7C2), fbm(x * 2.4f, y * 2.4f + s, z * 2.4f))
            mix(stone, rgb(0x3F2A1C), vein * 0.8f)
        },
        Material.Olive to Stone(0f, rgb(0), 16f, 0.22f) { x, y, z, s ->
            val warp = fbm(x * 1.1f + s, y * 0.5f, z * 1.1f) * 1.3f
            val ring = 0.5f + 0.5f * sin((sqrt((x + 0.7f).pow(2) + (z - 0.3f).pow(2)) + warp) * 16f)
            val pore = fbm(x * 11f + s, y * 2.2f, z * 11f)
            mix(mix(rgb(0x7E5126), rgb(0xD3A663), ring), rgb(0x55330F), smooth(0.62f, 0.78f, pore) * 0.5f)
        },
        Material.Onyx to onyx(rgb(0x17171C), rgb(0xD9D2C6), shine = 1f),
        Material.Rose to Stone(0.5f, rgb(0xFFD9E2), 80f, 0.85f) { x, y, z, s ->
            mix(rgb(0xD0708B), rgb(0xF7C6D2), fbm(x * 1.6f + s, y * 1.6f, z * 1.6f).pow(1.2f))
        },
        Material.Lapis to Stone(0.1f, rgb(0x6F8DF2), 60f, 0.75f) { x, y, z, s ->
            val blue = mix(rgb(0x142A8C), rgb(0x3E63D8), fbm(x * 2.2f + s, y * 2.2f, z * 2.2f))
            val calcite = smooth(0.66f, 0.8f, fbm(x * 2.8f, y * 2.8f + s, z * 2.8f))
            val gold = smooth(0.72f, 0.78f, fbm(x * 9f + s, y * 9f, z * 9f))
            mix(mix(blue, rgb(0xB9C6EE), calcite * 0.5f), rgb(0xE9C35B), gold)
        },
    )

    private val whiteOnyx = onyx(rgb(0xEDEDF0), rgb(0x26262C), shine = 0.5f)

    /** One vein across a plain stone. */
    private fun onyx(stone: FloatArray, vein: FloatArray, shine: Float) = Stone(0f, rgb(0), 130f, shine) { x, y, z, s ->
        val line = y * 0.92f + x * 0.38f + (fbm(x + s, y, z) - 0.5f) * 0.35f + ((s * 3.1f) % 1f - 0.5f) * 0.9f
        mix(stone, vein, smooth(0.05f, 0.02f, abs(line)) * 0.85f)
    }

    private fun rgb(hex: Int) = floatArrayOf((hex shr 16 and 255) / 255f, (hex shr 8 and 255) / 255f, (hex and 255) / 255f)

    private fun mix(a: FloatArray, b: FloatArray, t: Float) = FloatArray(3) { a[it] + (b[it] - a[it]) * t.coerceIn(0f, 1f) }

    private fun smooth(from: Float, to: Float, v: Float): Float {
        val t = ((v - from) / (to - from)).coerceIn(0f, 1f)
        return t * t * (3 - 2 * t)
    }

    /** Layered value noise, roughly 0..1 and centred on 0.5. */
    private fun fbm(x: Float, y: Float, z: Float): Float {
        val v = noise(x, y, z) * 0.55f + noise(x * 2.1f, y * 2.1f, z * 2.1f) * 0.29f + noise(x * 4.3f, y * 4.3f, z * 4.3f) * 0.16f
        return ((v - 0.5f) * 1.5f + 0.5f).coerceIn(0f, 1f)
    }

    private fun noise(x: Float, y: Float, z: Float): Float {
        val ix = floor(x).toInt(); val iy = floor(y).toInt(); val iz = floor(z).toInt()
        val fx = ease(x - ix); val fy = ease(y - iy); val fz = ease(z - iz)
        fun row(j: Int, k: Int) = hash(ix, iy + j, iz + k).let { a -> a + (hash(ix + 1, iy + j, iz + k) - a) * fx }
        fun face(k: Int) = row(0, k).let { a -> a + (row(1, k) - a) * fy }
        return face(0).let { a -> a + (face(1) - a) * fz }
    }

    private fun ease(t: Float) = t * t * (3 - 2 * t)

    private fun hash(x: Int, y: Int, z: Int): Float {
        var h = x * 374761393 + y * 668265263 + z * 1274126177
        h = (h xor (h ushr 13)) * 1103515245
        return ((h xor (h ushr 16)) and 0xffff) / 65535f
    }
}

@Composable
fun rememberBeads(material: Material = Khafi.colors.material): BeadSet? {
    val dark = Khafi.colors.dark
    val beads by produceState(BeadPainter.cached(material, dark), material, dark) { value = BeadPainter.load(material, dark) }
    return beads
}
