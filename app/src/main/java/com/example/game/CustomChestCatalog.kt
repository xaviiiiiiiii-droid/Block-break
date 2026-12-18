package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.CustomChest
import com.example.data.PlayerWallet
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

/**
 * Visual flash & animation rarity tiers for chest openings:
 * - COMMON: Very small white flash + cycling square reveal.
 * - RARE: Noticeably larger flash + repeated cycling square reveal.
 * - SKIN: Radiant golden flash!
 * - MEGA_SURPRISE: Dramatic purple flash!
 */
enum class ChestFlashRarity(
  val id: String,
  val labelEs: String,
  val flashLabelEs: String,
  val defaultColorHex: String,
) {
  COMMON("COMMON", "Normal", "Destello blanco pequeño", "#FFFFFF"),
  RARE("RARE", "Raro", "Destello grande + doble giro", "#38BDF8"),
  SKIN("SKIN", "Skin", "Destello dorado", "#FFD166"),
  MEGA_SURPRISE("MEGA_SURPRISE", "Gran Sorpresa", "Destello púrpura épico", "#B517FF");

  companion object {
    fun fromId(id: String?): ChestFlashRarity =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: COMMON

    fun infer(tier: ChestTier, unlockedItemName: String?, coins: Int): ChestFlashRarity =
      when {
        unlockedItemName != null && unlockedItemName.contains("Skin", ignoreCase = true) -> SKIN
        tier == ChestTier.JACKPOT || coins >= 180 -> MEGA_SURPRISE
        tier == ChestTier.MEDIUM || unlockedItemName != null || coins >= 60 -> RARE
        else -> COMMON
      }
  }
}

data class CustomChestLootItem(
  val id: String,
  val name: String,
  val rarityId: String = ChestFlashRarity.COMMON.id,
  val colorHex: String = "#FFFFFF",
  val coins: Long = 50L,
  val cosmeticKind: String = "", // "", "SKIN", "EFFECT", "TRAIL", "BACKGROUND"
  val cosmeticId: String = "",
  val weight: Int = 40,
  val limitedTime: Boolean = false,
  val imageBase64: String = "",
) {
  val rarity: ChestFlashRarity
    get() = ChestFlashRarity.fromId(rarityId)
}

object CustomChestCodec {
  val defaultGradientSwatches: List<Pair<String, String>> = listOf(
    "#FF2E4C" to "Rojo",
    "#22C55E" to "Verde",
    "#FFD166" to "Dorado",
    "#B517FF" to "Púrpura",
    "#00E5FF" to "Cian",
    "#FF7A00" to "Naranja",
    "#FF3EC9" to "Rosa",
    "#3B82F6" to "Azul",
    "#FFFFFF" to "Blanco",
    "#181B2C" to "Oscuro",
  )

  fun defaultLootTemplate(): List<CustomChestLootItem> = listOf(
    CustomChestLootItem(
      id = "loot_common_1",
      name = "50 Monedas",
      rarityId = ChestFlashRarity.COMMON.id,
      colorHex = "#FFFFFF",
      coins = 50L,
      weight = 48,
      limitedTime = false,
    ),
    CustomChestLootItem(
      id = "loot_rare_1",
      name = "Bolsa Rara · 90 Monedas",
      rarityId = ChestFlashRarity.RARE.id,
      colorHex = "#38BDF8",
      coins = 90L,
      weight = 28,
      limitedTime = false,
    ),
    CustomChestLootItem(
      id = "loot_skin_1",
      name = "Skin Especial Dorada",
      rarityId = ChestFlashRarity.SKIN.id,
      colorHex = "#FFD166",
      coins = 120L,
      cosmeticKind = CosmeticKind.SKIN.name,
      cosmeticId = "skin_gold",
      weight = 16,
      limitedTime = false,
    ),
    CustomChestLootItem(
      id = "loot_mega_1",
      name = "Mega Sorpresa Púrpura",
      rarityId = ChestFlashRarity.MEGA_SURPRISE.id,
      colorHex = "#B517FF",
      coins = 300L,
      cosmeticKind = CosmeticKind.EFFECT.name,
      cosmeticId = "fx_supernova",
      weight = 8,
      limitedTime = true,
    ),
  )

  fun encodeLootItems(items: List<CustomChestLootItem>): String {
    val array = JSONArray()
    items.take(24).forEach { item ->
      val obj = JSONObject()
      obj.put("id", item.id.ifBlank { "loot_${array.length() + 1}" })
      obj.put("name", item.name.trim().ifBlank { "Premio" }.take(40))
      obj.put("rarityId", ChestFlashRarity.fromId(item.rarityId).id)
      obj.put("colorHex", item.colorHex.ifBlank { item.rarity.defaultColorHex })
      obj.put("coins", item.coins.coerceIn(0L, 1_000_000L))
      obj.put("cosmeticKind", item.cosmeticKind.trim())
      obj.put("cosmeticId", item.cosmeticId.trim())
      obj.put("weight", item.weight.coerceIn(1, 1000))
      obj.put("limitedTime", item.limitedTime)
      obj.put("imageBase64", item.imageBase64)
      array.put(obj)
    }
    return array.toString()
  }

  fun decodeLootItems(json: String): List<CustomChestLootItem> {
    if (json.isBlank()) return defaultLootTemplate()
    return runCatching {
      val array = JSONArray(json)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val rarityId = ChestFlashRarity.fromId(obj.optString("rarityId", "COMMON")).id
          add(
            CustomChestLootItem(
              id = obj.optString("id", "loot_$i"),
              name = obj.optString("name", "Premio"),
              rarityId = rarityId,
              colorHex = obj.optString("colorHex", ChestFlashRarity.fromId(rarityId).defaultColorHex),
              coins = obj.optLong("coins", 50L).coerceAtLeast(0L),
              cosmeticKind = obj.optString("cosmeticKind", ""),
              cosmeticId = obj.optString("cosmeticId", ""),
              weight = obj.optInt("weight", 25).coerceAtLeast(1),
              limitedTime = obj.optBoolean("limitedTime", false),
              imageBase64 = obj.optString("imageBase64", ""),
            )
          )
        }
      }.ifEmpty { defaultLootTemplate() }
    }.getOrElse { defaultLootTemplate() }
  }

  fun parseColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
      Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrElse { fallback }
  }

  fun gradientBrush(
    startHex: String?,
    endHex: String?,
    direction: String = "DIAGONAL",
    fallbackStart: Color = Color(0xFFFF2E4C),
    fallbackEnd: Color = Color(0xFF22C55E),
  ): Brush {
    val c1 = parseColor(startHex, fallbackStart)
    val c2 = parseColor(endHex, fallbackEnd)
    return when (direction.uppercase()) {
      "HORIZONTAL" -> Brush.horizontalGradient(listOf(c1, c2))
      "VERTICAL" -> Brush.verticalGradient(listOf(c1, c2))
      else -> Brush.linearGradient(
        colors = listOf(c1, c2),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
      )
    }
  }

  fun isExpired(chest: CustomChest, nowMillis: Long = System.currentTimeMillis()): Boolean =
    chest.limitedTime && chest.expiresAtMillis > 0L && nowMillis > chest.expiresAtMillis

  fun remainingTimeLabel(chest: CustomChest, nowMillis: Long = System.currentTimeMillis()): String? {
    if (!chest.limitedTime || chest.expiresAtMillis <= 0L) return null
    val remaining = chest.expiresAtMillis - nowMillis
    if (remaining <= 0L) return "Expirado"
    val totalMinutes = remaining / 60_000L
    val days = totalMinutes / (60L * 24L)
    val hours = (totalMinutes % (60L * 24L)) / 60L
    val mins = totalMinutes % 60L
    return when {
      days > 0L -> "${days}d ${hours}h"
      hours > 0L -> "${hours}h ${mins}m"
      else -> "${mins.coerceAtLeast(1L)}m"
    }
  }

  fun buildDefaultRouletteLabels(targetCoins: Long, unlockedLabel: String?): List<String> {
    val baseCoins = listOf(30L, 40L, 50L, 60L, 70L, 90L, 120L, 180L, 250L)
    val items = baseCoins.map { "$it 🪙" }.toMutableList()
    if (targetCoins > 0L) {
      val targetStr = "$targetCoins 🪙"
      if (targetStr !in items) items.add(targetStr)
    }
    if (!unlockedLabel.isNullOrBlank()) {
      items.add("✨ $unlockedLabel")
      items.add("🎁 Sorpresa")
    }
    return items.distinct()
  }

  fun rollCustomChest(
    chest: CustomChest,
    wallet: PlayerWallet,
    random: Random = Random.Default,
  ): MysteryChestOutcome {
    val lootPool = decodeLootItems(chest.lootItemsJson)
    val totalWeight = lootPool.sumOf { it.weight.coerceAtLeast(1) }.coerceAtLeast(1)
    var pick = random.nextInt(totalWeight)
    var chosen = lootPool.first()
    for (item in lootPool) {
      val w = item.weight.coerceAtLeast(1)
      if (pick < w) {
        chosen = item
        break
      }
      pick -= w
    }

    val parsedKind = runCatching {
      if (chosen.cosmeticKind.isNotBlank()) CosmeticKind.valueOf(chosen.cosmeticKind.uppercase()) else null
    }.getOrNull()

    val resolvedCosmeticId = chosen.cosmeticId.trim().takeIf { it.isNotBlank() && parsedKind != null }
    val alreadyOwned = when (parsedKind) {
      CosmeticKind.SKIN -> resolvedCosmeticId != null && resolvedCosmeticId in wallet.ownedSkinIds
      CosmeticKind.EFFECT -> resolvedCosmeticId != null && resolvedCosmeticId in wallet.ownedEffectIds
      CosmeticKind.TRAIL -> resolvedCosmeticId != null && resolvedCosmeticId in wallet.ownedTrailIds
      CosmeticKind.BACKGROUND -> resolvedCosmeticId != null && resolvedCosmeticId in wallet.ownedBackgroundIds
      null -> false
    }

    val effectiveUnlockedKind = if (alreadyOwned) null else parsedKind
    val effectiveUnlockedId = if (alreadyOwned) null else resolvedCosmeticId
    val finalCoins = if (alreadyOwned && resolvedCosmeticId != null) {
      chosen.coins + 45L
    } else {
      chosen.coins
    }

    val resolvedRarity = when {
      chosen.rarity == ChestFlashRarity.SKIN || effectiveUnlockedKind == CosmeticKind.SKIN -> ChestFlashRarity.SKIN
      else -> chosen.rarity
    }
    val mappedTier = when (resolvedRarity) {
      ChestFlashRarity.MEGA_SURPRISE -> ChestTier.JACKPOT
      ChestFlashRarity.SKIN -> ChestTier.JACKPOT
      ChestFlashRarity.RARE -> ChestTier.MEDIUM
      ChestFlashRarity.COMMON -> ChestTier.SMALL
    }

    val roulettePool = buildList {
      lootPool.forEach { item ->
        if (item.coins > 0L) add("${item.coins} 🪙")
        if (item.name.isNotBlank()) add(item.name)
      }
      add("40 🪙")
      add("50 🪙")
      add("60 🪙")
      add("70 🪙")
    }.distinct()

    val displayName = chosen.name.ifBlank {
      if (finalCoins > 0L) "$finalCoins Monedas" else "Sorpresa Especial"
    }

    val reward = ChestReward(
      tier = mappedTier,
      coins = finalCoins.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
      unlockedItemName = displayName,
      rarity = resolvedRarity,
      customChestName = chest.name.ifBlank { "Cofre Personalizado" },
      gradientStartHex = chest.gradientStartHex,
      gradientEndHex = chest.gradientEndHex,
      gradientDirection = chest.gradientDirection,
      chestImageBase64 = chest.imageBase64,
      rewardItemImageBase64 = chosen.imageBase64,
      rarityColorHex = chosen.colorHex.ifBlank { resolvedRarity.defaultColorHex },
      rarityLabel = resolvedRarity.labelEs,
      limitedTimeBadge = chosen.limitedTime || chest.limitedTime,
      rouletteCandidates = roulettePool,
    )

    return MysteryChestOutcome(
      reward = reward,
      unlockedKind = effectiveUnlockedKind,
      unlockedId = effectiveUnlockedId,
    )
  }
}
