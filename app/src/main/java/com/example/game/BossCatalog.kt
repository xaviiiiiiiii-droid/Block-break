package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.CustomBoss
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet
import java.io.ByteArrayOutputStream
import org.json.JSONArray
import org.json.JSONObject

enum class BossStyle {
  GOLEM,
  SPECTER,
  TITAN,
  SKULL,
  EMPEROR,
}

enum class BossAttackType(val id: String, val label: String, val shortDesc: String) {
  SPAWN_BLOCKS("SPAWN_BLOCKS", "Lanzar bloques", "Pone bloques enemigos en casillas vacías"),
  DELETE_BLOCKS("DELETE_BLOCKS", "Borrar bloques", "Elimina tus bloques del tablero"),
  FREEZE_BLOCKS("FREEZE_BLOCKS", "Congelar hielo", "Congela tus bloques con escarcha"),
  SPAWN_BOMBS("SPAWN_BOMBS", "Invocar bombas", "Lanza bombas con cuenta regresiva"),
  SPAWN_STONE("SPAWN_STONE", "Muros de piedra", "Coloca bloques de piedra indestructibles");

  companion object {
    fun fromId(id: String): BossAttackType = entries.firstOrNull { it.id == id } ?: SPAWN_BLOCKS
  }
}

data class BossAttackPreset(
  val id: String,
  val name: String,
  val description: String,
  val attackType: BossAttackType,
  val attackIntervalMoves: Int,
  val attackBlockCount: Int,
  val timedAttackIntervalSec: Int,
  val timedDeleteMin: Int,
  val timedDeleteMax: Int,
  val halfHpEnrageEnabled: Boolean,
  val nearDeathEnrageEnabled: Boolean,
  val nearDeathPointPenalty: Int,
  val nearDeathArmorPercent: Int,
  val suggestedHp: Int,
  val suggestedDamagePerLine: Int,
  val suggestedStyle: BossStyle,
  val suggestedAccentHex: String,
)

enum class BossScreamSoundPreset(
  val id: String,
  val label: String,
  val description: String,
) {
  SKULL_SHRIEK("SKULL_SHRIEK", "Grito Calavera", "Alarido agudo infernal"),
  DEMON_ROAR("DEMON_ROAR", "Rugido Demoníaco", "Rugido grave de jefe final"),
  GHOST_WAIL("GHOST_WAIL", "Lamento Espectral", "Grito fantasmagórico con eco"),
  EVIL_LAUGH("EVIL_LAUGH", "Risa Malvada", "Carcajada tenebrosa de jefe"),
  ABYSS_THUNDER("ABYSS_THUNDER", "Trueno Abismal", "Estruendo sísmico explosivo"),
  TOXIC_SCREECH("TOXIC_SCREECH", "Chirrido Tóxico", "Chillido ácido de fuego verde"),
  CUSTOM_AUDIO("CUSTOM_AUDIO", "Sonido Importado", "Tu propio archivo de audio");

  companion object {
    val builtInPresets: List<BossScreamSoundPreset> =
      entries.filter { it != CUSTOM_AUDIO }

    fun fromId(id: String): BossScreamSoundPreset =
      entries.firstOrNull { it.id == id } ?: SKULL_SHRIEK
  }
}

data class BossAnimationDef(
  val name: String,
  val frameDurationMs: Int = 220,
  val framesBase64: List<String> = emptyList(),
)

data class BossScreamTrigger(
  val id: String,
  val triggerHp: Int,
  val soundPresetId: String = BossScreamSoundPreset.SKULL_SHRIEK.id,
  val customAudioUri: String = "",
  val customAudioLabel: String = "",
  val animationName: String = "",
)

object BossStudioJsonCodec {
  fun encodeAnimations(animations: List<BossAnimationDef>): String {
    if (animations.isEmpty()) return ""
    return try {
      val arr = JSONArray()
      animations.take(12).forEach { anim ->
        val cleanName = anim.name.trim().take(40)
        if (cleanName.isNotEmpty() && anim.framesBase64.isNotEmpty()) {
          val obj = JSONObject()
          obj.put("name", cleanName)
          obj.put("frameDurationMs", anim.frameDurationMs.coerceIn(60, 2000))
          val framesArr = JSONArray()
          anim.framesBase64.take(16).forEach { frame ->
            if (frame.isNotBlank()) framesArr.put(frame)
          }
          obj.put("frames", framesArr)
          arr.put(obj)
        }
      }
      val encoded = arr.toString()
      if (encoded.length <= 440_000) encoded else ""
    } catch (_: Throwable) {
      ""
    }
  }

  fun decodeAnimations(json: String): List<BossAnimationDef> {
    if (json.isBlank()) return emptyList()
    return try {
      val arr = JSONArray(json)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val name = obj.optString("name", "").trim()
          if (name.isEmpty()) continue
          val dur = obj.optInt("frameDurationMs", 220).coerceIn(60, 2000)
          val framesArr = obj.optJSONArray("frames") ?: JSONArray()
          val frames =
            buildList {
              for (f in 0 until framesArr.length()) {
                val b64 = framesArr.optString(f, "")
                if (b64.isNotBlank()) add(b64)
              }
            }
          if (frames.isNotEmpty()) {
            add(BossAnimationDef(name = name, frameDurationMs = dur, framesBase64 = frames))
          }
        }
      }
    } catch (_: Throwable) {
      emptyList()
    }
  }

  fun encodeScreamTriggers(triggers: List<BossScreamTrigger>): String {
    if (triggers.isEmpty()) return ""
    return try {
      val arr = JSONArray()
      triggers.take(24).forEach { trig ->
        val obj = JSONObject()
        obj.put("id", trig.id.ifBlank { "scream_${System.nanoTime()}" }.take(40))
        obj.put("triggerHp", trig.triggerHp.coerceIn(1, 100_000_000))
        obj.put("soundPresetId", BossScreamSoundPreset.fromId(trig.soundPresetId).id)
        obj.put("customAudioUri", trig.customAudioUri.trim().take(500))
        obj.put("customAudioLabel", trig.customAudioLabel.trim().take(80))
        obj.put("animationName", trig.animationName.trim().take(40))
        arr.put(obj)
      }
      val encoded = arr.toString()
      if (encoded.length <= 195_000) encoded else ""
    } catch (_: Throwable) {
      ""
    }
  }

  fun decodeScreamTriggers(json: String): List<BossScreamTrigger> {
    if (json.isBlank()) return emptyList()
    return try {
      val arr = JSONArray(json)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id", "scream_$i").ifBlank { "scream_$i" }
          val hp = obj.optInt("triggerHp", 0)
          if (hp <= 0) continue
          val soundId = BossScreamSoundPreset.fromId(obj.optString("soundPresetId", "SKULL_SHRIEK")).id
          val uri = obj.optString("customAudioUri", "")
          val label = obj.optString("customAudioLabel", "")
          val animName = obj.optString("animationName", "").trim()
          add(
            BossScreamTrigger(
              id = id,
              triggerHp = hp.coerceIn(1, 100_000_000),
              soundPresetId = soundId,
              customAudioUri = uri,
              customAudioLabel = label,
              animationName = animName,
            )
          )
        }
      }
    } catch (_: Throwable) {
      emptyList()
    }
  }
}

data class BossDef(
  val id: String,
  val round: Int,
  val name: String,
  val subtitle: String,
  val maxHp: Int,
  val damagePerLineBase: Int = 0,
  val attackType: BossAttackType = BossAttackType.SPAWN_BLOCKS,
  val attackInterval: Int = 5,
  val hazardBlocks: Int = 2,
  val timedAttackIntervalSec: Int = 0,
  val timedDeleteMin: Int = 1,
  val timedDeleteMax: Int = 2,
  val halfHpEnrageEnabled: Boolean = false,
  val nearDeathEnrageEnabled: Boolean = false,
  val nearDeathPointPenalty: Int = 0,
  val nearDeathArmorPercent: Int = 0,
  val rewardCoins: Int = 100,
  val accentColor: Color,
  val style: BossStyle,
  val faceImageBase64: String = "",
  val screamsEnabled: Boolean = true,
  val animations: List<BossAnimationDef> = emptyList(),
  val screamTriggers: List<BossScreamTrigger> = emptyList(),
  val isCustom: Boolean = false,
  val isFinalBuiltIn: Boolean = false,
  val visibilityScope: String = "GLOBAL",
)

object BossAttackPresetsCatalog {
  val all: List<BossAttackPreset> =
    listOf(
      BossAttackPreset(
        id = "ROCA",
        name = "Lluvia de Rocas",
        description = "Coloca 2 bloques enemigos cada 5 jugadas",
        attackType = BossAttackType.SPAWN_BLOCKS,
        attackIntervalMoves = 5,
        attackBlockCount = 2,
        timedAttackIntervalSec = 0,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = false,
        nearDeathEnrageEnabled = false,
        nearDeathPointPenalty = 0,
        nearDeathArmorPercent = 0,
        suggestedHp = 300,
        suggestedDamagePerLine = 0,
        suggestedStyle = BossStyle.GOLEM,
        suggestedAccentHex = "#FF6B6B",
      ),
      BossAttackPreset(
        id = "GLACIAL",
        name = "Tormenta Glacial",
        description = "Congela 2 bloques con hielo cada 4 jugadas",
        attackType = BossAttackType.FREEZE_BLOCKS,
        attackIntervalMoves = 4,
        attackBlockCount = 2,
        timedAttackIntervalSec = 0,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = false,
        nearDeathEnrageEnabled = false,
        nearDeathPointPenalty = 0,
        nearDeathArmorPercent = 0,
        suggestedHp = 450,
        suggestedDamagePerLine = 0,
        suggestedStyle = BossStyle.SPECTER,
        suggestedAccentHex = "#00E5FF",
      ),
      BossAttackPreset(
        id = "BOMBARDERO",
        name = "Bombardero Volcánico",
        description = "Invoca 2 bombas explosivas cada 4 jugadas + furia al 50%",
        attackType = BossAttackType.SPAWN_BOMBS,
        attackIntervalMoves = 4,
        attackBlockCount = 2,
        timedAttackIntervalSec = 0,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = true,
        nearDeathEnrageEnabled = false,
        nearDeathPointPenalty = 0,
        nearDeathArmorPercent = 20,
        suggestedHp = 700,
        suggestedDamagePerLine = 0,
        suggestedStyle = BossStyle.TITAN,
        suggestedAccentHex = "#FFB703",
      ),
      BossAttackPreset(
        id = "DESTRUCTOR",
        name = "Destructor Rápido",
        description = "Borra 4 bloques cada 3 jugadas y 1-2 bloques cada 25s",
        attackType = BossAttackType.DELETE_BLOCKS,
        attackIntervalMoves = 3,
        attackBlockCount = 4,
        timedAttackIntervalSec = 25,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = false,
        nearDeathEnrageEnabled = false,
        nearDeathPointPenalty = 0,
        nearDeathArmorPercent = 0,
        suggestedHp = 1200,
        suggestedDamagePerLine = 58,
        suggestedStyle = BossStyle.SKULL,
        suggestedAccentHex = "#9B5DE5",
      ),
      BossAttackPreset(
        id = "MURO_PIEDRA",
        name = "Fortaleza de Piedra",
        description = "Coloca bloques de piedra indestructibles cada 4 jugadas",
        attackType = BossAttackType.SPAWN_STONE,
        attackIntervalMoves = 4,
        attackBlockCount = 2,
        timedAttackIntervalSec = 30,
        timedDeleteMin = 1,
        timedDeleteMax = 1,
        halfHpEnrageEnabled = true,
        nearDeathEnrageEnabled = false,
        nearDeathPointPenalty = 15,
        nearDeathArmorPercent = 30,
        suggestedHp = 1000,
        suggestedDamagePerLine = 50,
        suggestedStyle = BossStyle.EMPEROR,
        suggestedAccentHex = "#10B981",
      ),
      BossAttackPreset(
        id = "CALAVERA_INFERNAL",
        name = "Calavera Infernal",
        description = "2000 HP · Borra 4 cada 3 turnos · 1-2 cada 25s · Fases fuego naranja y verde (-25 pts)",
        attackType = BossAttackType.DELETE_BLOCKS,
        attackIntervalMoves = 3,
        attackBlockCount = 4,
        timedAttackIntervalSec = 25,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = true,
        nearDeathEnrageEnabled = true,
        nearDeathPointPenalty = 25,
        nearDeathArmorPercent = 40,
        suggestedHp = 2000,
        suggestedDamagePerLine = 58,
        suggestedStyle = BossStyle.SKULL,
        suggestedAccentHex = "#FF3B5C",
      ),
    )

  fun findById(id: String): BossAttackPreset = all.firstOrNull { it.id == id } ?: all.first()
}

object BossCatalog {
  const val CALAVERA_BOSS_ID = "boss_4_calavera"

  val builtInBosses: List<BossDef> =
    listOf(
      BossDef(
        id = "boss_1",
        round = 1,
        name = "Gólem de Obsidiana",
        subtitle = "Lanza 2 bloques de roca cada 5 jugadas",
        maxHp = 180,
        damagePerLineBase = 0,
        attackType = BossAttackType.SPAWN_BLOCKS,
        attackInterval = 5,
        hazardBlocks = 2,
        rewardCoins = 80,
        accentColor = CoralFlame,
        style = BossStyle.GOLEM,
      ),
      BossDef(
        id = "boss_2",
        round = 2,
        name = "Espectro Glacial",
        subtitle = "Congela 2 bloques con hielo cada 4 jugadas",
        maxHp = 280,
        damagePerLineBase = 0,
        attackType = BossAttackType.FREEZE_BLOCKS,
        attackInterval = 4,
        hazardBlocks = 2,
        rewardCoins = 130,
        accentColor = ElectricCyan,
        style = BossStyle.SPECTER,
      ),
      BossDef(
        id = "boss_3",
        round = 3,
        name = "Titán Volcánico",
        subtitle = "Invoca 2 bombas volcánicas cada 4 jugadas",
        maxHp = 460,
        damagePerLineBase = 0,
        attackType = BossAttackType.SPAWN_BOMBS,
        attackInterval = 4,
        hazardBlocks = 2,
        rewardCoins = 200,
        accentColor = GoldenAmber,
        style = BossStyle.TITAN,
      ),
      BossDef(
        id = CALAVERA_BOSS_ID,
        round = 4,
        name = "Calavera Boss",
        subtitle = "Borra 4 bloques cada 3 jugadas · 1-2 cada 25s · Fases Fuego y Piedra",
        maxHp = 2000,
        damagePerLineBase = 58,
        attackType = BossAttackType.DELETE_BLOCKS,
        attackInterval = 3,
        hazardBlocks = 4,
        timedAttackIntervalSec = 25,
        timedDeleteMin = 1,
        timedDeleteMax = 2,
        halfHpEnrageEnabled = true,
        nearDeathEnrageEnabled = true,
        nearDeathPointPenalty = 25,
        nearDeathArmorPercent = 40,
        rewardCoins = 600,
        accentColor = Color(0xFFFF3B5C),
        style = BossStyle.SKULL,
        isFinalBuiltIn = true,
      ),
    )

  fun fromCustomBoss(custom: CustomBoss, stageNumber: Int): BossDef {
    val parsedStyle =
      BossStyle.entries.firstOrNull { it.name == custom.baseStyle } ?: BossStyle.SKULL
    val parsedAttack = BossAttackType.fromId(custom.attackType)
    val defaultSubtitle =
      buildString {
        append(
          when (parsedAttack) {
            BossAttackType.DELETE_BLOCKS -> "Borra ${custom.attackBlockCount} bloques cada ${custom.attackIntervalMoves} jugadas"
            BossAttackType.FREEZE_BLOCKS -> "Congela ${custom.attackBlockCount} bloques cada ${custom.attackIntervalMoves} jugadas"
            BossAttackType.SPAWN_BOMBS -> "Lanza ${custom.attackBlockCount} bombas cada ${custom.attackIntervalMoves} jugadas"
            BossAttackType.SPAWN_STONE -> "Invoca ${custom.attackBlockCount} piedras cada ${custom.attackIntervalMoves} jugadas"
            BossAttackType.SPAWN_BLOCKS -> "Pone ${custom.attackBlockCount} bloques cada ${custom.attackIntervalMoves} jugadas"
          }
        )
        if (custom.timedAttackIntervalSec > 0) {
          append(" · Cada ${custom.timedAttackIntervalSec}s borra ${custom.timedDeleteMin}-${custom.timedDeleteMax}")
        }
        if (custom.halfHpEnrageEnabled || custom.nearDeathEnrageEnabled) {
          append(" · Multifase")
        }
      }
    val decodedAnimations = BossStudioJsonCodec.decodeAnimations(custom.animationsJson)
    val decodedScreams = BossStudioJsonCodec.decodeScreamTriggers(custom.screamEventsJson)
    val safeMin = custom.timedDeleteMin.toInt().coerceIn(0, 144)
    val safeMax = custom.timedDeleteMax.toInt().coerceIn(safeMin, 144)
    return BossDef(
      id = custom.bossId.ifBlank { custom.id },
      round = stageNumber,
      name = custom.name.ifBlank { "Jefe Personalizado" },
      subtitle = custom.subtitle.ifBlank { defaultSubtitle },
      maxHp = custom.maxHp.toInt().coerceIn(1, 100_000_000),
      damagePerLineBase = custom.damagePerLineBase.toInt().coerceIn(0, 10_000_000),
      attackType = parsedAttack,
      attackInterval = custom.attackIntervalMoves.toInt().coerceIn(1, 999),
      hazardBlocks = custom.attackBlockCount.toInt().coerceIn(1, 144),
      timedAttackIntervalSec = custom.timedAttackIntervalSec.toInt().coerceIn(0, 3600),
      timedDeleteMin = safeMin,
      timedDeleteMax = safeMax,
      halfHpEnrageEnabled = custom.halfHpEnrageEnabled,
      nearDeathEnrageEnabled = custom.nearDeathEnrageEnabled,
      nearDeathPointPenalty = custom.nearDeathPointPenalty.toInt().coerceIn(0, 1_000_000),
      nearDeathArmorPercent = custom.nearDeathArmorPercent.toInt().coerceIn(0, 95),
      rewardCoins = custom.rewardCoins.toInt().coerceIn(0, 1_000_000),
      accentColor = parseHexColor(custom.accentHex, CoralFlame),
      style = parsedStyle,
      faceImageBase64 = custom.faceImageBase64,
      screamsEnabled = custom.screamsEnabled,
      animations = decodedAnimations,
      screamTriggers = decodedScreams,
      isCustom = true,
      visibilityScope = custom.visibilityScope,
    )
  }

  fun allCampaignBosses(customBosses: List<CustomBoss> = emptyList()): List<BossDef> {
    val customDefs =
      customBosses.mapIndexed { idx, cb ->
        fromCustomBoss(cb, stageNumber = builtInBosses.size + idx + 1)
      }
    return builtInBosses + customDefs
  }

  fun bossForRound(round: Int, customBosses: List<CustomBoss> = emptyList()): BossDef {
    val all = allCampaignBosses(customBosses)
    val safeRound = round.coerceAtLeast(1)
    all.firstOrNull { it.round == safeRound }?.let { return it }
    return BossDef(
      id = "boss_$safeRound",
      round = safeRound,
      name = "Emperador Cósmico Nv.${safeRound - 4}",
      subtitle = "Invoca 4 bloques oscuros cada 3 jugadas",
      maxHp = 700 + (safeRound - 4) * 180,
      attackType = BossAttackType.SPAWN_BLOCKS,
      attackInterval = 3,
      hazardBlocks = 4,
      rewardCoins = 260 + (safeRound - 4) * 60,
      accentColor = if (safeRound % 2 == 0) RoyalViolet else EmeraldMint,
      style = BossStyle.EMPEROR,
    )
  }

  fun isBossDefeated(boss: BossDef, completedBossIds: List<String>, bestBossRound: Int): Boolean {
    if (boss.id in completedBossIds) return true
    if (!boss.isCustom && bestBossRound >= boss.round) return true
    return false
  }

  fun isBossUnlocked(
    boss: BossDef,
    completedBossIds: List<String>,
    bestBossRound: Int,
    unlockAll: Boolean,
  ): Boolean {
    if (unlockAll || boss.isCustom || boss.round <= 1) return true
    val prevBoss = builtInBosses.firstOrNull { it.round == boss.round - 1 } ?: return true
    return isBossDefeated(prevBoss, completedBossIds, bestBossRound)
  }
}

object BossFaceImageCodec {
  private const val FACE_SIZE_PX = 160
  private val bitmapCache = LinkedHashMap<String, ImageBitmap>(32, 0.75f, true)

  fun encodeBitmapToFaceBase64(bitmap: Bitmap): String? {
    return try {
      val scaled = Bitmap.createScaledBitmap(bitmap, FACE_SIZE_PX, FACE_SIZE_PX, true)
      val pngOut = ByteArrayOutputStream()
      scaled.compress(Bitmap.CompressFormat.PNG, 90, pngOut)
      val bytes =
        if (pngOut.size() <= 75_000) {
          pngOut.toByteArray()
        } else {
          val jpgOut = ByteArrayOutputStream()
          scaled.compress(Bitmap.CompressFormat.JPEG, 78, jpgOut)
          jpgOut.toByteArray()
        }
      if (scaled !== bitmap) scaled.recycle()
      val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
      if (b64.length > 115_000) null else b64
    } catch (_: Throwable) {
      null
    }
  }

  fun encodeUriToFaceBase64(context: Context, uri: Uri): String? {
    return try {
      val input = context.contentResolver.openInputStream(uri) ?: return null
      val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return null
      val side = minOf(decoded.width, decoded.height).coerceAtLeast(1)
      val x = ((decoded.width - side) / 2).coerceAtLeast(0)
      val y = ((decoded.height - side) / 2).coerceAtLeast(0)
      val square = Bitmap.createBitmap(decoded, x, y, side, side)
      if (square !== decoded) decoded.recycle()
      val result = encodeBitmapToFaceBase64(square)
      square.recycle()
      result
    } catch (_: Throwable) {
      null
    }
  }

  fun encodeBitmapToAnimFrameBase64(bitmap: Bitmap): String? {
    return try {
      val scaled = Bitmap.createScaledBitmap(bitmap, 112, 112, true)
      val jpgOut = ByteArrayOutputStream()
      scaled.compress(Bitmap.CompressFormat.JPEG, 72, jpgOut)
      val bytes = jpgOut.toByteArray()
      if (scaled !== bitmap) scaled.recycle()
      val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
      if (b64.length > 28_000) null else b64
    } catch (_: Throwable) {
      null
    }
  }

  fun encodeUriToAnimFrameBase64(context: Context, uri: Uri): String? {
    return try {
      val input = context.contentResolver.openInputStream(uri) ?: return null
      val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return null
      val side = minOf(decoded.width, decoded.height).coerceAtLeast(1)
      val x = ((decoded.width - side) / 2).coerceAtLeast(0)
      val y = ((decoded.height - side) / 2).coerceAtLeast(0)
      val square = Bitmap.createBitmap(decoded, x, y, side, side)
      if (square !== decoded) decoded.recycle()
      val result = encodeBitmapToAnimFrameBase64(square)
      square.recycle()
      result
    } catch (_: Throwable) {
      null
    }
  }

  fun decodeFaceBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    synchronized(bitmapCache) {
      bitmapCache[base64]?.let { return it }
    }
    return try {
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
      val img = bmp.asImageBitmap()
      synchronized(bitmapCache) {
        if (bitmapCache.size >= 30) {
          val firstKey = bitmapCache.keys.firstOrNull()
          if (firstKey != null) bitmapCache.remove(firstKey)
        }
        bitmapCache[base64] = img
      }
      img
    } catch (_: Throwable) {
      null
    }
  }
}
