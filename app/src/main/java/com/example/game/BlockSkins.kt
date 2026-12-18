package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.CustomSkin
import com.example.ui.theme.BlockPalettes
import com.example.ui.theme.BlockVisualPalette
import java.io.ByteArrayOutputStream
import kotlin.random.Random

enum class BuiltInSkinStyle {
  CLASSIC,
  NEON,
  CRYSTAL,
  LAVA,
  GALAXY,
  GOLD,
}

data class BuiltInSkinDef(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val style: BuiltInSkinStyle,
  val palettes: List<BlockVisualPalette>,
  val exclusive: Boolean = false,
)

object BuiltInSkinsCatalog {
  val all: List<BuiltInSkinDef> =
    listOf(
      BuiltInSkinDef(
        id = "classic",
        name = "Clásico",
        description = "Bloques brillantes originales de Block Blast.",
        priceCoins = 0,
        style = BuiltInSkinStyle.CLASSIC,
        palettes = BlockPalettes,
      ),
      BuiltInSkinDef(
        id = "neon",
        name = "Neón Cyber",
        description = "Centro oscuro con bordes de neón luminoso.",
        priceCoins = 80,
        style = BuiltInSkinStyle.NEON,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFF0A1426), Color(0xFF00F5D4), Color(0xFF00A896)),
            BlockVisualPalette(Color(0xFF1A0926), Color(0xFFFF2A85), Color(0xFFB5175B)),
            BlockVisualPalette(Color(0xFF091B2A), Color(0xFF00BBF9), Color(0xFF0077B6)),
            BlockVisualPalette(Color(0xFF161A09), Color(0xFFB5FF2A), Color(0xFF6DA800)),
            BlockVisualPalette(Color(0xFF1A0B2E), Color(0xFFC77DFF), Color(0xFF7B2CBF)),
            BlockVisualPalette(Color(0xFF261209), Color(0xFFFF9E00), Color(0xFFB55D00)),
            BlockVisualPalette(Color(0xFF082026), Color(0xFF56CFE1), Color(0xFF2196A8)),
          ),
      ),
      BuiltInSkinDef(
        id = "crystal",
        name = "Cristal Real",
        description = "Facetas de diamante translúcidas con brillo helado.",
        priceCoins = 150,
        style = BuiltInSkinStyle.CRYSTAL,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFF4CC9F0), Color(0xFFE0FBFC), Color(0xFF2B7A9E)),
            BlockVisualPalette(Color(0xFF90E0EF), Color(0xFFFFFFFF), Color(0xFF4895EF)),
            BlockVisualPalette(Color(0xFFBDB2FF), Color(0xFFF3F0FF), Color(0xFF6D5BD0)),
            BlockVisualPalette(Color(0xFF80FFDB), Color(0xFFE6FFF8), Color(0xFF36B396)),
            BlockVisualPalette(Color(0xFFFFC6FF), Color(0xFFFFF0FF), Color(0xFFB565B5)),
            BlockVisualPalette(Color(0xFFFDFFB6), Color(0xFFFFFFEE), Color(0xFFC4C764)),
            BlockVisualPalette(Color(0xFFA0C4FF), Color(0xFFEDF4FF), Color(0xFF5176B5)),
          ),
      ),
      BuiltInSkinDef(
        id = "lava",
        name = "Magma Volcánico",
        description = "Roca volcánica incandescente con núcleo de fuego.",
        priceCoins = 220,
        style = BuiltInSkinStyle.LAVA,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFFD00000), Color(0xFFFFBA08), Color(0xFF6A040F)),
            BlockVisualPalette(Color(0xFFE85D04), Color(0xFFFFD166), Color(0xFF9D0208)),
            BlockVisualPalette(Color(0xFFF48C06), Color(0xFFFFF3B0), Color(0xFF9A4400)),
            BlockVisualPalette(Color(0xFF9D0208), Color(0xFFFF758F), Color(0xFF4A0004)),
            BlockVisualPalette(Color(0xFFDC2F02), Color(0xFFFFAE42), Color(0xFF7D1100)),
            BlockVisualPalette(Color(0xFFFFAA00), Color(0xFFFFFFB3), Color(0xFFAA5500)),
            BlockVisualPalette(Color(0xFF8C1C13), Color(0xFFFF8866), Color(0xFF470B06)),
          ),
      ),
      BuiltInSkinDef(
        id = "galaxy",
        name = "Galaxia Estelar",
        description = "Nebulosas cósmicas con destellos de estrellas.",
        priceCoins = 300,
        style = BuiltInSkinStyle.GALAXY,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFF3C096C), Color(0xFFE0AAFF), Color(0xFF1D023B)),
            BlockVisualPalette(Color(0xFF240046), Color(0xFF9D4EDD), Color(0xFF10002B)),
            BlockVisualPalette(Color(0xFF1D2D6E), Color(0xFF72EFDD), Color(0xFF0B1338)),
            BlockVisualPalette(Color(0xFF5A189A), Color(0xFFFF99C8), Color(0xFF2E0854)),
            BlockVisualPalette(Color(0xFF0F3460), Color(0xFF00D2FF), Color(0xFF061A36)),
            BlockVisualPalette(Color(0xFF7209B7), Color(0xFFF72585), Color(0xFF3A0461)),
            BlockVisualPalette(Color(0xFF2B2D7A), Color(0xFFA9DEF9), Color(0xFF131445)),
          ),
      ),
      BuiltInSkinDef(
        id = "gold",
        name = "Oro Puro",
        description = "Lingotes dorados de lujo con brillo 24K.",
        priceCoins = 450,
        style = BuiltInSkinStyle.GOLD,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFFFFB703), Color(0xFFFFF3B0), Color(0xFF9C6600)),
            BlockVisualPalette(Color(0xFFFCA311), Color(0xFFFFE599), Color(0xFF9A5C00)),
            BlockVisualPalette(Color(0xFFFFC300), Color(0xFFFFFFCC), Color(0xFFA67C00)),
            BlockVisualPalette(Color(0xFFE09F3E), Color(0xFFFFE0A3), Color(0xFF8C5A14)),
            BlockVisualPalette(Color(0xFFD4AF37), Color(0xFFFFF4C2), Color(0xFF826812)),
            BlockVisualPalette(Color(0xFFFFD166), Color(0xFFFFFFFF), Color(0xFFAA8224)),
            BlockVisualPalette(Color(0xFFCC9900), Color(0xFFFFE680), Color(0xFF7A5900)),
          ),
      ),
      BuiltInSkinDef(
        id = "diamond_royale",
        name = "Diamante Real",
        description = "Exclusiva de cofres y regalos: gemas zafiro y diamante puro.",
        priceCoins = 0,
        style = BuiltInSkinStyle.CRYSTAL,
        exclusive = true,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF0077B6)),
            BlockVisualPalette(Color(0xFF5390D9), Color(0xFFE0FBFC), Color(0xFF2B2D7A)),
            BlockVisualPalette(Color(0xFF7400B8), Color(0xFFF3C4FB), Color(0xFF3C096C)),
            BlockVisualPalette(Color(0xFF48BFE3), Color(0xFFE8FAFF), Color(0xFF1D6A96)),
            BlockVisualPalette(Color(0xFF80FFDB), Color(0xFFFFFFFF), Color(0xFF1F9D88)),
            BlockVisualPalette(Color(0xFFFF5D8F), Color(0xFFFFE5EC), Color(0xFF9E1946)),
            BlockVisualPalette(Color(0xFF64DFDF), Color(0xFFF0FFFF), Color(0xFF247B7B)),
          ),
      ),
      BuiltInSkinDef(
        id = "cosmic_gold",
        name = "Oro Cósmico",
        description = "Exclusiva de cofres y regalos: oro estelar forjado en nebulosas.",
        priceCoins = 0,
        style = BuiltInSkinStyle.GALAXY,
        exclusive = true,
        palettes =
          listOf(
            BlockVisualPalette(Color(0xFFB67E00), Color(0xFFFFF1A8), Color(0xFF3D2400)),
            BlockVisualPalette(Color(0xFF8C4A00), Color(0xFFFFD166), Color(0xFF2D1600)),
            BlockVisualPalette(Color(0xFF5E239D), Color(0xFFFFE066), Color(0xFF210840)),
            BlockVisualPalette(Color(0xFFD4A017), Color(0xFFFFFFFF), Color(0xFF5C4200)),
            BlockVisualPalette(Color(0xFF3B1F6E), Color(0xFFFFB703), Color(0xFF14082E)),
            BlockVisualPalette(Color(0xFFE09F3E), Color(0xFFFFF3B0), Color(0xFF6B3E00)),
            BlockVisualPalette(Color(0xFF9E2A2B), Color(0xFFFFD166), Color(0xFF3B090A)),
          ),
      ),
    )

  fun findById(id: String): BuiltInSkinDef = all.firstOrNull { it.id == id } ?: all.first()
}

data class ActiveBlockSkin(
  val id: String = "classic",
  val style: BuiltInSkinStyle = BuiltInSkinStyle.CLASSIC,
  val palettes: List<BlockVisualPalette> = BlockPalettes,
  val bitmaps: List<ImageBitmap> = emptyList(),
) {
  companion object {
    val Classic = ActiveBlockSkin()
  }
}

object SkinBitmapCache {
  private val cache = LruCache<String, ImageBitmap>(48)

  fun decodeBase64(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    val key = base64.hashCode().toString() + "_" + base64.length
    cache.get(key)?.let { return it }
    return try {
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
      val img = bmp.asImageBitmap()
      cache.put(key, img)
      img
    } catch (_: Throwable) {
      null
    }
  }
}

fun resolveActiveBlockSkin(
  equippedSkinId: String,
  customSkins: List<CustomSkin>,
  hiddenSkinIds: List<String> = emptyList(),
  nowMillis: Long = System.currentTimeMillis(),
): ActiveBlockSkin {
  if (equippedSkinId !in hiddenSkinIds) {
    val custom = customSkins.firstOrNull { it.skinId == equippedSkinId && it.active }
    if (custom != null && (!custom.limitedTime || custom.expiresAtMillis > nowMillis)) {
      val bitmaps = custom.imageBase64s.mapNotNull { SkinBitmapCache.decodeBase64(it) }
      if (bitmaps.isNotEmpty()) {
        return ActiveBlockSkin(
          id = custom.skinId,
          style = BuiltInSkinStyle.CLASSIC,
          palettes = BlockPalettes,
          bitmaps = bitmaps,
        )
      }
    }
    val builtIn = BuiltInSkinsCatalog.findById(equippedSkinId)
    return ActiveBlockSkin(
      id = builtIn.id,
      style = builtIn.style,
      palettes = builtIn.palettes,
      bitmaps = emptyList(),
    )
  }
  val fallback = BuiltInSkinsCatalog.all.first()
  return ActiveBlockSkin(
    id = fallback.id,
    style = fallback.style,
    palettes = fallback.palettes,
    bitmaps = emptyList(),
  )
}

object SkinImageEncoder {
  fun encodeUriToBlockBase64(context: Context, uri: Uri): String? {
    return try {
      val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOpts)
      }
      val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
      var sampleSize = 1
      while (maxDim / sampleSize > 256) {
        sampleSize *= 2
      }

      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

      // Center crop square
      val side = minOf(decoded.width, decoded.height)
      val x = (decoded.width - side) / 2
      val y = (decoded.height - side) / 2
      val cropped = Bitmap.createBitmap(decoded, x, y, side, side)
      val scaled = Bitmap.createScaledBitmap(cropped, 84, 84, true)
      if (cropped != decoded) decoded.recycle()
      if (scaled != cropped) cropped.recycle()

      val out = ByteArrayOutputStream()
      scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
      scaled.recycle()
      Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Throwable) {
      null
    }
  }
}

enum class ChestTier(val title: String, val subtitle: String) {
  SMALL("Cofre de Madera", "Pocas monedas"),
  MEDIUM("Cofre de Plata", "Buenas monedas"),
  JACKPOT("Cofre Legendario", "¡Muchas monedas!"),
}

data class ChestReward(
  val tier: ChestTier,
  val coins: Int,
  val unlockedItemName: String? = null,
  val headline: String? = null,
  val senderNote: String? = null,
  val rarity: ChestFlashRarity = ChestFlashRarity.infer(tier, unlockedItemName, coins),
  val customChestName: String? = null,
  val gradientStartHex: String? = null,
  val gradientEndHex: String? = null,
  val gradientDirection: String = "DIAGONAL",
  val chestImageBase64: String = "",
  val rewardItemImageBase64: String = "",
  val rarityColorHex: String? = null,
  val rarityLabel: String? = null,
  val limitedTimeBadge: Boolean = false,
  val rouletteCandidates: List<String> = emptyList(),
)

object ChestRewardRoller {
  const val CHEST_DENOMINATOR = 15

  fun maybeRollChest(random: Random): ChestReward? = maybeRollChest(CHEST_DENOMINATOR, random)

  fun maybeRollChest(
    denominator: Int = CHEST_DENOMINATOR,
    random: Random = Random.Default,
  ): ChestReward? {
    val safeDenom = denominator.coerceIn(1, 30)
    if (random.nextInt(safeDenom) != 0) return null
    return rollGuaranteedChest(random)
  }

  fun rollGuaranteedChest(random: Random = Random.Default): ChestReward {
    val roll = random.nextInt(100)
    return when {
      roll < 58 -> {
        val c = random.nextInt(15, 36)
        ChestReward(
          tier = ChestTier.SMALL,
          coins = c,
          rarity = ChestFlashRarity.COMMON,
          rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(c.toLong(), null),
        )
      }
      roll < 88 -> {
        val c = random.nextInt(55, 96)
        ChestReward(
          tier = ChestTier.MEDIUM,
          coins = c,
          rarity = ChestFlashRarity.RARE,
          rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(c.toLong(), null),
        )
      }
      else -> {
        val c = random.nextInt(150, 301)
        ChestReward(
          tier = ChestTier.JACKPOT,
          coins = c,
          rarity = ChestFlashRarity.MEGA_SURPRISE,
          rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(c.toLong(), null),
        )
      }
    }
  }
}
