package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.example.data.CustomBackground
import com.example.data.CustomEffect
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.data.PlayerWallet
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import java.io.ByteArrayOutputStream
import kotlin.random.Random

enum class ExplosionEffectStyle {
  CLASSIC,
  LASER,
  FIREWORKS,
  PIXEL,
  CONFETTI,
  SUPERNOVA,
  BLACK_HOLE,
  RAINBOW_LIGHTNING,
}

data class BuiltInEffectDef(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val style: ExplosionEffectStyle,
  val accentColor: Color,
  val exclusive: Boolean = false,
)

object BuiltInEffectsCatalog {
  val all: List<BuiltInEffectDef> =
    listOf(
      BuiltInEffectDef(
        id = "fx_classic",
        name = "Brillo Clásico",
        description = "Onda expansiva dorada con destellos originales.",
        priceCoins = 0,
        style = ExplosionEffectStyle.CLASSIC,
        accentColor = GoldenAmber,
      ),
      BuiltInEffectDef(
        id = "fx_laser",
        name = "Rayos Láser",
        description = "Haces de energía neón cruzan las líneas despejadas.",
        priceCoins = 90,
        style = ExplosionEffectStyle.LASER,
        accentColor = ElectricCyan,
      ),
      BuiltInEffectDef(
        id = "fx_fireworks",
        name = "Fuegos Artificiales",
        description = "Estallidos de estrellas con anillos expansivos.",
        priceCoins = 160,
        style = ExplosionEffectStyle.FIREWORKS,
        accentColor = CoralFlame,
      ),
      BuiltInEffectDef(
        id = "fx_pixel",
        name = "Lluvia de Píxeles",
        description = "Cuadrados arcade retro explotan por todo el tablero.",
        priceCoins = 210,
        style = ExplosionEffectStyle.PIXEL,
        accentColor = EmeraldMint,
      ),
      BuiltInEffectDef(
        id = "fx_confetti",
        name = "Confeti Fiesta",
        description = "Cintas multicolor celebran cada explosión.",
        priceCoins = 260,
        style = ExplosionEffectStyle.CONFETTI,
        accentColor = RoyalViolet,
      ),
      BuiltInEffectDef(
        id = "fx_supernova",
        name = "Supernova Real",
        description = "Exclusiva: estallido estelar dorado con ondas solares.",
        priceCoins = 0,
        style = ExplosionEffectStyle.SUPERNOVA,
        accentColor = GoldenAmber,
        exclusive = true,
      ),
      BuiltInEffectDef(
        id = "fx_black_hole",
        name = "Agujero Negro",
        description = "Exclusiva: vórtice cósmico violeta con chispas de antimateria.",
        priceCoins = 0,
        style = ExplosionEffectStyle.BLACK_HOLE,
        accentColor = RoyalViolet,
        exclusive = true,
      ),
      BuiltInEffectDef(
        id = "fx_rainbow_lightning",
        name = "Relámpago Arcoíris",
        description = "Exclusiva: descargas eléctricas prismáticas en cada línea.",
        priceCoins = 0,
        style = ExplosionEffectStyle.RAINBOW_LIGHTNING,
        accentColor = ElectricCyan,
        exclusive = true,
      ),
    )

  fun findById(id: String): BuiltInEffectDef = all.firstOrNull { it.id == id } ?: all.first()

  fun parseStyle(raw: String): ExplosionEffectStyle =
    ExplosionEffectStyle.entries.firstOrNull { it.name == raw } ?: ExplosionEffectStyle.SUPERNOVA
}

data class ActiveEffectConfig(
  val id: String = "fx_classic",
  val style: ExplosionEffectStyle = ExplosionEffectStyle.CLASSIC,
  val primaryColor: Color? = null,
  val secondaryColor: Color? = null,
)

fun resolveActiveEffect(
  equippedEffectId: String,
  customEffects: List<CustomEffect> = emptyList(),
): ActiveEffectConfig {
  val custom = customEffects.firstOrNull { it.effectId == equippedEffectId && it.active }
  if (custom != null) {
    return ActiveEffectConfig(
      id = custom.effectId,
      style = BuiltInEffectsCatalog.parseStyle(custom.baseStyle),
      primaryColor = parseHexColor(custom.primaryHex, GoldenAmber),
      secondaryColor = parseHexColor(custom.secondaryHex, CoralFlame),
    )
  }
  val builtIn = BuiltInEffectsCatalog.findById(equippedEffectId)
  return ActiveEffectConfig(
    id = builtIn.id,
    style = builtIn.style,
    primaryColor = null,
    secondaryColor = null,
  )
}

enum class TrailStyle {
  NONE,
  SPARKLE,
  NEON,
  FIRE,
  RAINBOW,
  GALAXY,
}

data class BuiltInTrailDef(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val style: TrailStyle,
  val accentColor: Color,
  val exclusive: Boolean = false,
)

object BuiltInTrailsCatalog {
  val all: List<BuiltInTrailDef> =
    listOf(
      BuiltInTrailDef(
        id = "trail_none",
        name = "Sin estela",
        description = "Arrastre limpio clásico sin estela adicional.",
        priceCoins = 0,
        style = TrailStyle.NONE,
        accentColor = ElectricCyan,
      ),
      BuiltInTrailDef(
        id = "trail_sparkle",
        name = "Polvo Estelar",
        description = "Chispas doradas brillantes siguen tus bloques al arrastrar.",
        priceCoins = 85,
        style = TrailStyle.SPARKLE,
        accentColor = GoldenAmber,
      ),
      BuiltInTrailDef(
        id = "trail_neon",
        name = "Estela Neón",
        description = "Trazo cian luminoso de alta energía al mover piezas.",
        priceCoins = 140,
        style = TrailStyle.NEON,
        accentColor = ElectricCyan,
      ),
      BuiltInTrailDef(
        id = "trail_fire",
        name = "Rastro de Fuego",
        description = "Burbujas incandescentes de lava y chispas detrás del bloque.",
        priceCoins = 210,
        style = TrailStyle.FIRE,
        accentColor = CoralFlame,
      ),
      BuiltInTrailDef(
        id = "trail_rainbow",
        name = "Estela Arcoíris",
        description = "Exclusiva: destellos prismáticos multicolor al arrastrar.",
        priceCoins = 0,
        style = TrailStyle.RAINBOW,
        accentColor = EmeraldMint,
        exclusive = true,
      ),
      BuiltInTrailDef(
        id = "trail_galaxy",
        name = "Vórtice Galáctico",
        description = "Exclusiva: nebulosa violeta y estrellas en órbita.",
        priceCoins = 0,
        style = TrailStyle.GALAXY,
        accentColor = RoyalViolet,
        exclusive = true,
      ),
    )

  fun findById(id: String): BuiltInTrailDef = all.firstOrNull { it.id == id } ?: all.first()

  fun parseStyle(raw: String): TrailStyle =
    TrailStyle.entries.firstOrNull { it.name == raw && it != TrailStyle.NONE } ?: TrailStyle.NEON
}

data class ActiveTrailConfig(
  val id: String = "trail_none",
  val style: TrailStyle = TrailStyle.NONE,
  val primaryColor: Color? = null,
  val secondaryColor: Color? = null,
)

fun resolveActiveTrail(
  equippedTrailId: String,
  customTrails: List<CustomTrail> = emptyList(),
): ActiveTrailConfig {
  val custom = customTrails.firstOrNull { it.trailId == equippedTrailId && it.active }
  if (custom != null) {
    return ActiveTrailConfig(
      id = custom.trailId,
      style = BuiltInTrailsCatalog.parseStyle(custom.baseStyle),
      primaryColor = parseHexColor(custom.primaryHex, ElectricCyan),
      secondaryColor = parseHexColor(custom.secondaryHex, RoyalViolet),
    )
  }
  val builtIn = BuiltInTrailsCatalog.findById(equippedTrailId)
  return ActiveTrailConfig(
    id = builtIn.id,
    style = builtIn.style,
    primaryColor = null,
    secondaryColor = null,
  )
}

enum class BoardBackgroundStyle {
  CLASSIC,
  SPACE,
  NEON_JUNGLE,
  RETRO_SUNSET,
  OBSIDIAN,
}

data class BuiltInBackgroundDef(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val style: BoardBackgroundStyle,
  val topColor: Color,
  val bottomColor: Color,
  val accentColor: Color,
)

object BuiltInBackgroundsCatalog {
  val all: List<BuiltInBackgroundDef> =
    listOf(
      BuiltInBackgroundDef(
        id = "bg_classic",
        name = "Noche Clásica",
        description = "Fondo oscuro elegante original de Block Blast.",
        priceCoins = 0,
        style = BoardBackgroundStyle.CLASSIC,
        topColor = NightBgTop,
        bottomColor = NightBgBottom,
        accentColor = ElectricCyan,
      ),
      BuiltInBackgroundDef(
        id = "bg_space",
        name = "Espacio Profundo",
        description = "Nebulosa cósmica oscura con estrellas titilantes.",
        priceCoins = 100,
        style = BoardBackgroundStyle.SPACE,
        topColor = Color(0xFF07091D),
        bottomColor = Color(0xFF190B33),
        accentColor = RoyalViolet,
      ),
      BuiltInBackgroundDef(
        id = "bg_neon_jungle",
        name = "Selva Neón",
        description = "Bruma esmeralda nocturna con reflejos cyber.",
        priceCoins = 150,
        style = BoardBackgroundStyle.NEON_JUNGLE,
        topColor = Color(0xFF061B1A),
        bottomColor = Color(0xFF0C2E2B),
        accentColor = EmeraldMint,
      ),
      BuiltInBackgroundDef(
        id = "bg_retro_sunset",
        name = "Atardecer Retro",
        description = "Horizonte synthwave violeta y naranja neón.",
        priceCoins = 200,
        style = BoardBackgroundStyle.RETRO_SUNSET,
        topColor = Color(0xFF210829),
        bottomColor = Color(0xFF3E1228),
        accentColor = CoralFlame,
      ),
      BuiltInBackgroundDef(
        id = "bg_obsidian",
        name = "Mármol Oscuro",
        description = "Piedra obsidiana de lujo con vetas doradas.",
        priceCoins = 250,
        style = BoardBackgroundStyle.OBSIDIAN,
        topColor = Color(0xFF111216),
        bottomColor = Color(0xFF1E1A14),
        accentColor = GoldenAmber,
      ),
    )

  fun findById(id: String): BuiltInBackgroundDef = all.firstOrNull { it.id == id } ?: all.first()
}

data class ActiveBoardBackground(
  val id: String = "bg_classic",
  val style: BoardBackgroundStyle = BoardBackgroundStyle.CLASSIC,
  val topColor: Color = NightBgTop,
  val bottomColor: Color = NightBgBottom,
  val accentColor: Color = ElectricCyan,
  val bitmap: ImageBitmap? = null,
) {
  companion object {
    val Classic = ActiveBoardBackground()
  }
}

fun resolveActiveBoardBackground(
  equippedBackgroundId: String,
  customBackgrounds: List<CustomBackground>,
  hiddenBackgroundIds: List<String> = emptyList(),
  nowMillis: Long = System.currentTimeMillis(),
): ActiveBoardBackground {
  if (equippedBackgroundId !in hiddenBackgroundIds) {
    val custom =
      customBackgrounds.firstOrNull { it.backgroundId == equippedBackgroundId && it.active }
    if (custom != null && (!custom.limitedTime || custom.expiresAtMillis > nowMillis)) {
      val bmp = SkinBitmapCache.decodeBase64(custom.imageBase64)
      if (bmp != null) {
        return ActiveBoardBackground(
          id = custom.backgroundId,
          style = BoardBackgroundStyle.CLASSIC,
          bitmap = bmp,
        )
      }
    }
    val builtIn = BuiltInBackgroundsCatalog.findById(equippedBackgroundId)
    return ActiveBoardBackground(
      id = builtIn.id,
      style = builtIn.style,
      topColor = builtIn.topColor,
      bottomColor = builtIn.bottomColor,
      accentColor = builtIn.accentColor,
      bitmap = null,
    )
  }
  val fallback = BuiltInBackgroundsCatalog.all.first()
  return ActiveBoardBackground(
    id = fallback.id,
    style = fallback.style,
    topColor = fallback.topColor,
    bottomColor = fallback.bottomColor,
    accentColor = fallback.accentColor,
    bitmap = null,
  )
}

object BackgroundImageEncoder {
  fun encodeUriToBackgroundBase64(context: Context, uri: Uri): String? {
    return try {
      val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOpts)
      }
      val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
      var sampleSize = 1
      while (maxDim / sampleSize > 540) {
        sampleSize *= 2
      }
      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

      val targetW = 360
      val targetH = 600
      val scale = maxOf(targetW.toFloat() / decoded.width, targetH.toFloat() / decoded.height)
      val scaledW = (decoded.width * scale).toInt().coerceAtLeast(targetW)
      val scaledH = (decoded.height * scale).toInt().coerceAtLeast(targetH)
      val scaled = Bitmap.createScaledBitmap(decoded, scaledW, scaledH, true)
      val cropX = ((scaled.width - targetW) / 2).coerceAtLeast(0)
      val cropY = ((scaled.height - targetH) / 2).coerceAtLeast(0)
      val cropped = Bitmap.createBitmap(scaled, cropX, cropY, targetW, targetH)
      if (scaled != decoded) decoded.recycle()
      if (cropped != scaled) scaled.recycle()

      val out = ByteArrayOutputStream()
      cropped.compress(Bitmap.CompressFormat.JPEG, 60, out)
      cropped.recycle()
      Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Throwable) {
      null
    }
  }

  /**
   * Generates a crisp 360x600 gradient + ambient glow JPEG background directly from custom colors
   * so owners can create themed board backgrounds even without selecting a gallery photo.
   */
  fun encodeGradientToBackgroundBase64(
    topColor: Color,
    bottomColor: Color,
    accentColor: Color,
    withStars: Boolean = true,
  ): String? {
    return try {
      val w = 360
      val h = 600
      val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bmp)
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader =
            LinearGradient(
              0f,
              0f,
              0f,
              h.toFloat(),
              topColor.toArgb(),
              bottomColor.toArgb(),
              Shader.TileMode.CLAMP,
            )
        }
      canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

      val glowPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader =
            RadialGradient(
              w * 0.5f,
              h * 0.34f,
              w * 0.72f,
              accentColor.copy(alpha = 0.38f).toArgb(),
              Color.Transparent.toArgb(),
              Shader.TileMode.CLAMP,
            )
        }
      canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glowPaint)

      if (withStars) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(topColor.toArgb() xor bottomColor.toArgb() xor accentColor.toArgb())
        repeat(42) {
          val sx = rng.nextFloat() * w
          val sy = rng.nextFloat() * h
          val sr = 1.2f + rng.nextFloat() * 2.6f
          starPaint.color =
            if (it % 3 == 0) accentColor.copy(alpha = 0.72f).toArgb()
            else Color.White.copy(alpha = 0.52f).toArgb()
          canvas.drawCircle(sx, sy, sr, starPaint)
        }
      }

      val out = ByteArrayOutputStream()
      bmp.compress(Bitmap.CompressFormat.JPEG, 72, out)
      bmp.recycle()
      Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Throwable) {
      null
    }
  }
}

enum class ShopMysteryChestType(
  val id: String,
  val title: String,
  val subtitle: String,
  val priceCoins: Int,
  val tier: ChestTier,
  val minCoins: Int,
  val maxCoins: Int,
  val cosmeticChancePercent: Int,
) {
  COMMON(
    id = "chest_common",
    title = "Cofre Común",
    subtitle = "20–75 monedas · 25% cosmético",
    priceCoins = 45,
    tier = ChestTier.SMALL,
    minCoins = 20,
    maxCoins = 75,
    cosmeticChancePercent = 25,
  ),
  EPIC(
    id = "chest_epic",
    title = "Cofre Épico",
    subtitle = "80–210 monedas · 55% cosmético",
    priceCoins = 120,
    tier = ChestTier.MEDIUM,
    minCoins = 80,
    maxCoins = 210,
    cosmeticChancePercent = 55,
  ),
  LEGENDARY(
    id = "chest_legendary",
    title = "Cofre Legendario",
    subtitle = "180–520 monedas · 90% cosmético",
    priceCoins = 260,
    tier = ChestTier.JACKPOT,
    minCoins = 180,
    maxCoins = 520,
    cosmeticChancePercent = 90,
  ),
}

enum class CosmeticKind {
  SKIN,
  EFFECT,
  TRAIL,
  BACKGROUND,
}

data class MysteryChestOutcome(
  val reward: ChestReward,
  val unlockedKind: CosmeticKind? = null,
  val unlockedId: String? = null,
)

object MysteryChestRoller {
  fun roll(
    chestType: ShopMysteryChestType,
    wallet: PlayerWallet,
    customSkins: List<CustomSkin>,
    customBackgrounds: List<CustomBackground>,
    hiddenSkinIds: List<String>,
    hiddenBackgroundIds: List<String>,
    customEffects: List<CustomEffect> = emptyList(),
    customTrails: List<CustomTrail> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
    random: Random = Random.Default,
  ): MysteryChestOutcome {
    val baseCoins = random.nextInt(chestType.minCoins, chestType.maxCoins + 1)
    val shouldRollCosmetic = random.nextInt(100) < chestType.cosmeticChancePercent
    if (!shouldRollCosmetic) {
      val noItemRarity = when (chestType) {
        ShopMysteryChestType.COMMON -> ChestFlashRarity.COMMON
        ShopMysteryChestType.EPIC -> ChestFlashRarity.RARE
        ShopMysteryChestType.LEGENDARY -> ChestFlashRarity.MEGA_SURPRISE
      }
      return MysteryChestOutcome(
        reward = ChestReward(
          tier = chestType.tier,
          coins = baseCoins,
          unlockedItemName = null,
          rarity = noItemRarity,
          rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(baseCoins.toLong(), null),
        )
      )
    }

    val allowExclusives = chestType != ShopMysteryChestType.COMMON
    val candidates = mutableListOf<Triple<CosmeticKind, String, String>>()
    BuiltInSkinsCatalog.all
      .filter {
        it.id !in hiddenSkinIds &&
          it.id !in wallet.ownedSkinIds &&
          (it.priceCoins > 0 || (it.exclusive && allowExclusives))
      }
      .forEach {
        val label = if (it.exclusive) "Skin Exclusiva: ${it.name}" else "Skin: ${it.name}"
        candidates += Triple(CosmeticKind.SKIN, it.id, label)
      }

    customSkins
      .filter {
        it.active &&
          (!it.limitedTime || it.expiresAtMillis > nowMillis) &&
          it.skinId !in wallet.ownedSkinIds
      }
      .forEach { candidates += Triple(CosmeticKind.SKIN, it.skinId, "Skin: ${it.name}") }

    BuiltInEffectsCatalog.all
      .filter {
        it.id !in wallet.ownedEffectIds &&
          (it.priceCoins > 0 || (it.exclusive && allowExclusives))
      }
      .forEach {
        val label = if (it.exclusive) "Explosión Exclusiva: ${it.name}" else "Efecto: ${it.name}"
        candidates += Triple(CosmeticKind.EFFECT, it.id, label)
      }

    customEffects
      .filter {
        it.active &&
          it.effectId !in wallet.ownedEffectIds &&
          (it.priceCoins > 0L || (it.exclusive && allowExclusives))
      }
      .forEach { candidates += Triple(CosmeticKind.EFFECT, it.effectId, "Explosión: ${it.name}") }

    BuiltInTrailsCatalog.all
      .filter {
        it.id !in wallet.ownedTrailIds &&
          (it.priceCoins > 0 || (it.exclusive && allowExclusives))
      }
      .forEach {
        val label = if (it.exclusive) "Estela Exclusiva: ${it.name}" else "Estela: ${it.name}"
        candidates += Triple(CosmeticKind.TRAIL, it.id, label)
      }

    customTrails
      .filter {
        it.active &&
          it.trailId !in wallet.ownedTrailIds &&
          (it.priceCoins > 0L || (it.exclusive && allowExclusives))
      }
      .forEach { candidates += Triple(CosmeticKind.TRAIL, it.trailId, "Estela: ${it.name}") }

    BuiltInBackgroundsCatalog.all
      .filter { it.id !in hiddenBackgroundIds && it.id !in wallet.ownedBackgroundIds && it.priceCoins > 0 }
      .forEach { candidates += Triple(CosmeticKind.BACKGROUND, it.id, "Fondo: ${it.name}") }

    customBackgrounds
      .filter {
        it.active &&
          (!it.limitedTime || it.expiresAtMillis > nowMillis) &&
          it.backgroundId !in wallet.ownedBackgroundIds
      }
      .forEach { candidates += Triple(CosmeticKind.BACKGROUND, it.backgroundId, "Fondo: ${it.name}") }

    if (candidates.isEmpty()) {
      // Bonus coins when player already owns everything
      val bonusTotal = baseCoins + 60
      val bonusRarity = if (chestType == ShopMysteryChestType.LEGENDARY) {
        ChestFlashRarity.MEGA_SURPRISE
      } else {
        ChestFlashRarity.RARE
      }
      return MysteryChestOutcome(
        reward = ChestReward(
          tier = chestType.tier,
          coins = bonusTotal,
          unlockedItemName = "¡Todo desbloqueado! +60 monedas extra",
          rarity = bonusRarity,
          rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(bonusTotal.toLong(), "Bonus +60"),
        )
      )
    }

    val chosen = candidates[random.nextInt(candidates.size)]
    val itemRarity = when {
      chosen.first == CosmeticKind.SKIN -> ChestFlashRarity.SKIN
      chestType == ShopMysteryChestType.LEGENDARY || chosen.third.contains("Exclusiv", ignoreCase = true) ->
        ChestFlashRarity.MEGA_SURPRISE
      else -> ChestFlashRarity.RARE
    }
    return MysteryChestOutcome(
      reward = ChestReward(
        tier = chestType.tier,
        coins = baseCoins,
        unlockedItemName = chosen.third,
        rarity = itemRarity,
        rouletteCandidates = CustomChestCodec.buildDefaultRouletteLabels(baseCoins.toLong(), chosen.third),
      ),
      unlockedKind = chosen.first,
      unlockedId = chosen.second,
    )
  }
}
