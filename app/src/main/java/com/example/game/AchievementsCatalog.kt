package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.CustomAchievement
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.data.WorldLeaderboardEntry
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet

enum class AchievementTier(
  val label: String,
  val color: Color,
) {
  BRONZE("Bronce", Color(0xFFE59A64)),
  SILVER("Plata", Color(0xFFD6E2FF)),
  GOLD("Oro", GoldenAmber),
  MYTHIC("Mítico", RoyalViolet);

  companion object {
    fun fromName(name: String): AchievementTier =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: GOLD
  }
}

enum class BadgeIconKind(val labelEs: String) {
  STAR("Estrella"),
  BOLT("Rayo"),
  FLAME("Fuego"),
  CROWN("Corona"),
  GEM("Gema"),
  SHIELD("Escudo"),
  TROPHY("Trofeo"),
  ROCKET("Cohete"),
  MEDAL("Medalla"),
  SKULL("Calavera"),
  FAVORITE("Corazón"),
  AUTO_AWESOME("Destello");

  companion object {
    fun fromName(name: String): BadgeIconKind =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: STAR
  }
}

enum class EmblemShape(val labelEs: String) {
  CIRCLE("Círculo"),
  SHIELD("Escudo"),
  DIAMOND("Diamante"),
  HEXAGON("Hexágono"),
  STAR_BURST("Estrella");

  companion object {
    fun fromName(name: String): EmblemShape =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CIRCLE
  }
}

enum class AchievementConditionType(
  val labelEs: String,
  val unitLabel: String,
  val defaultTarget: Int,
  val hintEs: String,
) {
  LINES_CLEARED(
    labelEs = "Llegar a filas",
    unitLabel = "filas",
    defaultTarget = 100,
    hintEs = "Cantidad total de filas/líneas que tenés que romper.",
  ),
  HIGH_SCORE(
    labelEs = "Puntuación máxima",
    unitLabel = "pts",
    defaultTarget = 3000,
    hintEs = "Puntuación máxima a alcanzar en Modo Normal.",
  ),
  COMPLETE_LEVEL(
    labelEs = "Completar nivel",
    unitLabel = "nivel",
    defaultTarget = 3,
    hintEs = "Número de nivel de Aventura (1 a 6) que hay que completar.",
  ),
  LEVELS_COMPLETED(
    labelEs = "Completar niveles",
    unitLabel = "niveles",
    defaultTarget = 4,
    hintEs = "Cantidad total de niveles de Aventura completados.",
  ),
  REACH_RANK(
    labelEs = "Conseguir rango",
    unitLabel = "LP",
    defaultTarget = 900,
    hintEs = "Elegí un rango de Liga (o sus puntos LP requeridos).",
  ),
  COMBO_STREAK(
    labelEs = "Racha de combo",
    unitLabel = "combo",
    defaultTarget = 5,
    hintEs = "Combo consecutivo máximo logrado en una partida.",
  ),
  DEFEAT_BOSSES(
    labelEs = "Derrotar jefes",
    unitLabel = "jefes",
    defaultTarget = 2,
    hintEs = "Jefes derrotados en Modo Jefe (Boss Rush).",
  ),
  OPEN_CHESTS(
    labelEs = "Abrir cofres",
    unitLabel = "cofres",
    defaultTarget = 10,
    hintEs = "Cantidad de cofres abiertos en total.",
  ),
  PLAY_GAMES(
    labelEs = "Jugar partidas",
    unitLabel = "partidas",
    defaultTarget = 15,
    hintEs = "Cantidad de partidas jugadas en cualquier modo.",
  ),
  COLLECT_COSMETICS(
    labelEs = "Coleccionar cosméticos",
    unitLabel = "objetos",
    defaultTarget = 8,
    hintEs = "Skins, estelas, explosiones o fondos desbloqueados.",
  ),
  MINIGAME_BLITZ_SCORE(
    labelEs = "Récord Contrarreloj",
    unitLabel = "pts",
    defaultTarget = 1500,
    hintEs = "Puntuación máxima en el modo Contrarreloj.",
  ),
  MINIGAME_GRAVITY_SCORE(
    labelEs = "Récord Gravedad",
    unitLabel = "pts",
    defaultTarget = 1500,
    hintEs = "Puntuación máxima en Gravedad Loca o Cambiante.",
  ),
  OWN_COINS(
    labelEs = "Acumular monedas",
    unitLabel = "monedas",
    defaultTarget = 1000,
    hintEs = "Cantidad de monedas guardadas en tu billetera.",
  );

  companion object {
    fun fromName(name: String): AchievementConditionType =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LINES_CLEARED
  }
}

data class EmblemPresetTemplate(
  val id: String,
  val label: String,
  val title: String,
  val badgeName: String,
  val tier: AchievementTier,
  val iconKind: BadgeIconKind,
  val shape: EmblemShape,
  val accentHex: String,
  val secondaryHex: String,
  val conditionType: AchievementConditionType,
  val targetValue: Int,
  val targetMeta: String = "",
  val rewardCoins: Int,
)

data class AchievementDef(
  val id: String,
  val title: String,
  val description: String,
  val badgeName: String,
  val tier: AchievementTier,
  val iconKind: BadgeIconKind,
  val rewardCoins: Int,
  val targetProgress: Int,
  val conditionType: AchievementConditionType? = null,
  val targetMeta: String = "",
  val accentColorOverride: Color? = null,
  val secondaryColorOverride: Color? = null,
  val emblemShape: EmblemShape = EmblemShape.CIRCLE,
  val isCustom: Boolean = false,
  val visibilityScope: String = "GLOBAL",
) {
  val accentColor: Color
    get() = accentColorOverride ?: tier.color

  val secondaryColor: Color
    get() = secondaryColorOverride ?: accentColor
}

object AchievementsCatalog {
  val emblemPresets: List<EmblemPresetTemplate> =
    listOf(
      EmblemPresetTemplate(
        id = "preset_lines",
        label = "Rompefilas",
        title = "Demoledor de Filas",
        badgeName = "Demoledor",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.FLAME,
        shape = EmblemShape.SHIELD,
        accentHex = "#FF6B4A",
        secondaryHex = "#FFD166",
        conditionType = AchievementConditionType.LINES_CLEARED,
        targetValue = 150,
        rewardCoins = 200,
      ),
      EmblemPresetTemplate(
        id = "preset_score",
        label = "Rey Puntaje",
        title = "Maestro del Puntaje",
        badgeName = "Puntaje Pro",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.TROPHY,
        shape = EmblemShape.DIAMOND,
        accentHex = "#FFD166",
        secondaryHex = "#FF3EC9",
        conditionType = AchievementConditionType.HIGH_SCORE,
        targetValue = 3500,
        rewardCoins = 250,
      ),
      EmblemPresetTemplate(
        id = "preset_level",
        label = "Conquistador",
        title = "Conquistador de Nivel",
        badgeName = "Aventurero",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.ROCKET,
        shape = EmblemShape.HEXAGON,
        accentHex = "#00E5FF",
        secondaryHex = "#3B82F6",
        conditionType = AchievementConditionType.COMPLETE_LEVEL,
        targetValue = 4,
        targetMeta = "Nivel 4",
        rewardCoins = 180,
      ),
      EmblemPresetTemplate(
        id = "preset_rank",
        label = "Élite Rango",
        title = "Ascenso a Oro",
        badgeName = "Élite Oro",
        tier = AchievementTier.MYTHIC,
        iconKind = BadgeIconKind.CROWN,
        shape = EmblemShape.STAR_BURST,
        accentHex = "#FFD166",
        secondaryHex = "#9B5DE5",
        conditionType = AchievementConditionType.REACH_RANK,
        targetValue = 900,
        targetMeta = "Oro",
        rewardCoins = 350,
      ),
      EmblemPresetTemplate(
        id = "preset_boss",
        label = "Cazacalaveras",
        title = "Azote de Jefes",
        badgeName = "Cazajefes",
        tier = AchievementTier.MYTHIC,
        iconKind = BadgeIconKind.SKULL,
        shape = EmblemShape.SHIELD,
        accentHex = "#FF2E4C",
        secondaryHex = "#A855F7",
        conditionType = AchievementConditionType.DEFEAT_BOSSES,
        targetValue = 4,
        rewardCoins = 450,
      ),
      EmblemPresetTemplate(
        id = "preset_combo",
        label = "Furia Combo",
        title = "Tormenta de Combos",
        badgeName = "Relámpago",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.BOLT,
        shape = EmblemShape.DIAMOND,
        accentHex = "#00F5D4",
        secondaryHex = "#FFD166",
        conditionType = AchievementConditionType.COMBO_STREAK,
        targetValue = 5,
        rewardCoins = 220,
      ),
      EmblemPresetTemplate(
        id = "preset_chests",
        label = "Tesorero",
        title = "Señor de los Cofres",
        badgeName = "Millonario",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.GEM,
        shape = EmblemShape.HEXAGON,
        accentHex = "#22C55E",
        secondaryHex = "#00E5FF",
        conditionType = AchievementConditionType.OPEN_CHESTS,
        targetValue = 10,
        rewardCoins = 200,
      ),
      EmblemPresetTemplate(
        id = "preset_mythic",
        label = "Emblema Mítico",
        title = "Leyenda Suprema",
        badgeName = "Supremo",
        tier = AchievementTier.MYTHIC,
        iconKind = BadgeIconKind.AUTO_AWESOME,
        shape = EmblemShape.STAR_BURST,
        accentHex = "#B517FF",
        secondaryHex = "#00E5FF",
        conditionType = AchievementConditionType.HIGH_SCORE,
        targetValue = 10000,
        rewardCoins = 1000,
      ),
    )

  val all: List<AchievementDef> =
    listOf(
      AchievementDef(
        id = "ach_first_game",
        title = "Primer Paso",
        description = "Completa tu primera partida en cualquier modo.",
        badgeName = "Novato",
        tier = AchievementTier.BRONZE,
        iconKind = BadgeIconKind.STAR,
        rewardCoins = 40,
        targetProgress = 1,
        conditionType = AchievementConditionType.PLAY_GAMES,
      ),
      AchievementDef(
        id = "ach_score_500",
        title = "Rompe Bloques",
        description = "Supera 500 puntos en Modo Normal.",
        badgeName = "Chispa",
        tier = AchievementTier.BRONZE,
        iconKind = BadgeIconKind.BOLT,
        rewardCoins = 60,
        targetProgress = 500,
        conditionType = AchievementConditionType.HIGH_SCORE,
      ),
      AchievementDef(
        id = "ach_lines_50",
        title = "Limpiador Veloz",
        description = "Completa 50 líneas acumuladas en el tablero.",
        badgeName = "Rayo",
        tier = AchievementTier.BRONZE,
        iconKind = BadgeIconKind.FLAME,
        rewardCoins = 60,
        targetProgress = 50,
        conditionType = AchievementConditionType.LINES_CLEARED,
      ),
      AchievementDef(
        id = "ach_combo_3",
        title = "Rey del Combo",
        description = "Alcanza un Combo ×3 o superior en una partida.",
        badgeName = "Furia ×3",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.FLAME,
        rewardCoins = 100,
        targetProgress = 3,
        conditionType = AchievementConditionType.COMBO_STREAK,
      ),
      AchievementDef(
        id = "ach_chests_5",
        title = "Cazatesoros",
        description = "Abre 5 cofres de recompensa.",
        badgeName = "Pirata",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.GEM,
        rewardCoins = 110,
        targetProgress = 5,
        conditionType = AchievementConditionType.OPEN_CHESTS,
      ),
      AchievementDef(
        id = "ach_adventure_3",
        title = "Explorador",
        description = "Completa 3 niveles en Modo Aventura.",
        badgeName = "Explorador",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.ROCKET,
        rewardCoins = 120,
        targetProgress = 3,
        conditionType = AchievementConditionType.LEVELS_COMPLETED,
      ),
      AchievementDef(
        id = "ach_collector_5",
        title = "Coleccionista",
        description = "Desbloquea 5 cosméticos (skins, trails, efectos o fondos).",
        badgeName = "Estilo Pro",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.STAR,
        rewardCoins = 120,
        targetProgress = 5,
        conditionType = AchievementConditionType.COLLECT_COSMETICS,
      ),
      AchievementDef(
        id = "ach_score_2000",
        title = "Maestro del Tablero",
        description = "Alcanza 2,000 puntos en Modo Normal.",
        badgeName = "Maestro",
        tier = AchievementTier.SILVER,
        iconKind = BadgeIconKind.TROPHY,
        rewardCoins = 140,
        targetProgress = 2000,
        conditionType = AchievementConditionType.HIGH_SCORE,
      ),
      AchievementDef(
        id = "ach_lines_300",
        title = "Destructor Total",
        description = "Completa 300 líneas acumuladas en total.",
        badgeName = "Titán",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.BOLT,
        rewardCoins = 180,
        targetProgress = 300,
        conditionType = AchievementConditionType.LINES_CLEARED,
      ),
      AchievementDef(
        id = "ach_boss_1",
        title = "Matagigantes",
        description = "Derrota a tu primer Jefe en Modo Jefe (Boss Rush).",
        badgeName = "Cazajefes",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.SHIELD,
        rewardCoins = 160,
        targetProgress = 1,
        conditionType = AchievementConditionType.DEFEAT_BOSSES,
      ),
      AchievementDef(
        id = "ach_score_5000",
        title = "Leyenda Block",
        description = "Supera 5,000 puntos en Modo Normal.",
        badgeName = "Leyenda",
        tier = AchievementTier.GOLD,
        iconKind = BadgeIconKind.CROWN,
        rewardCoins = 250,
        targetProgress = 5000,
        conditionType = AchievementConditionType.HIGH_SCORE,
      ),
      AchievementDef(
        id = "ach_boss_3",
        title = "Campeón Supremo",
        description = "Derrota a 3 Jefes en Modo Jefe (Boss Rush).",
        badgeName = "Inmortal",
        tier = AchievementTier.MYTHIC,
        iconKind = BadgeIconKind.CROWN,
        rewardCoins = 320,
        targetProgress = 3,
        conditionType = AchievementConditionType.DEFEAT_BOSSES,
      ),
    )

  fun describeCondition(
    conditionType: AchievementConditionType,
    targetValue: Int,
    targetMeta: String = "",
  ): String {
    val safeTarget = targetValue.coerceAtLeast(1)
    return when (conditionType) {
      AchievementConditionType.LINES_CLEARED -> "Rompé $safeTarget filas/líneas acumuladas en el tablero."
      AchievementConditionType.HIGH_SCORE -> "Alcanzá $safeTarget puntos en Modo Normal."
      AchievementConditionType.COMPLETE_LEVEL -> {
        val lvlLabel = targetMeta.ifBlank { "Nivel $safeTarget" }
        "Completá el $lvlLabel en Modo Aventura."
      }
      AchievementConditionType.LEVELS_COMPLETED -> "Completá $safeTarget niveles en Modo Aventura."
      AchievementConditionType.REACH_RANK -> {
        if (targetMeta.isNotBlank()) "Alcanzá el rango $targetMeta ($safeTarget LP) en Liga."
        else "Alcanzá $safeTarget puntos de Liga (LP)."
      }
      AchievementConditionType.COMBO_STREAK -> "Lográ una racha de Combo ×$safeTarget en una partida."
      AchievementConditionType.DEFEAT_BOSSES -> "Derrotá a $safeTarget jefe(s) en Boss Rush."
      AchievementConditionType.OPEN_CHESTS -> "Abrí $safeTarget cofres de recompensa."
      AchievementConditionType.PLAY_GAMES -> "Jugá $safeTarget partidas en cualquier modo."
      AchievementConditionType.COLLECT_COSMETICS -> "Desbloqueá $safeTarget cosméticos (skins, trails, explosiones o fondos)."
      AchievementConditionType.MINIGAME_BLITZ_SCORE -> "Superá $safeTarget puntos en Contrarreloj."
      AchievementConditionType.MINIGAME_GRAVITY_SCORE -> "Superá $safeTarget puntos en modo Gravedad."
      AchievementConditionType.OWN_COINS -> "Acumulá $safeTarget monedas en tu cuenta."
    }
  }

  fun parseHexOrNull(hex: String): Color? {
    val cleaned = hex.trim().removePrefix("#")
    return runCatching {
      when (cleaned.length) {
        6 -> Color(("FF$cleaned").toLong(16))
        8 -> Color(cleaned.toLong(16))
        else -> null
      }
    }.getOrNull()
  }

  fun CustomAchievement.toAchievementDef(): AchievementDef {
    val cond = AchievementConditionType.fromName(conditionType)
    val safeTier = AchievementTier.fromName(tier)
    val safeTarget = targetValue.coerceIn(1L, 100_000_000L).toInt()
    val effectiveDesc = description.trim().ifBlank { describeCondition(cond, safeTarget, targetMeta) }
    val primary = parseHexOrNull(accentHex) ?: safeTier.color
    val secondary = parseHexOrNull(secondaryHex) ?: primary
    return AchievementDef(
      id = achievementId.ifBlank { id },
      title = title.ifBlank { "Logro Especial" },
      description = effectiveDesc,
      badgeName = badgeName.ifBlank { "Emblema" },
      tier = safeTier,
      iconKind = BadgeIconKind.fromName(iconKind),
      rewardCoins = rewardCoins.coerceIn(0L, 100_000L).toInt(),
      targetProgress = if (cond == AchievementConditionType.COMPLETE_LEVEL) 1 else safeTarget,
      conditionType = cond,
      targetMeta = if (cond == AchievementConditionType.COMPLETE_LEVEL) safeTarget.toString() else targetMeta,
      accentColorOverride = primary,
      secondaryColorOverride = secondary,
      emblemShape = EmblemShape.fromName(emblemShape),
      isCustom = true,
      visibilityScope = visibilityScope,
    )
  }

  fun allWithCustom(customAchievements: List<CustomAchievement>): List<AchievementDef> {
    if (customAchievements.isEmpty()) return all
    val customDefs = customAchievements.filter { it.active }.map { it.toAchievementDef() }
    return customDefs + all
  }

  fun findById(
    id: String,
    customAchievements: List<CustomAchievement> = emptyList(),
  ): AchievementDef? {
    if (id.isBlank()) return null
    customAchievements.firstOrNull { (it.achievementId == id || it.id == id) && it.active }?.let {
      return it.toAchievementDef()
    }
    return all.firstOrNull { it.id == id }
  }

  fun computeProgress(
    def: AchievementDef,
    stats: PlayerStats,
    levels: List<LevelProgress>,
    wallet: PlayerWallet,
    myLeaderboard: WorldLeaderboardEntry?,
    leaguePoints: Int = 0,
  ): Int {
    val cond = def.conditionType
    if (cond != null) {
      return when (cond) {
        AchievementConditionType.LINES_CLEARED -> stats.totalLinesCleared.toInt()
        AchievementConditionType.HIGH_SCORE -> stats.bestEndlessScore.toInt()
        AchievementConditionType.COMPLETE_LEVEL -> {
          val requiredLevelNum = def.targetMeta.toIntOrNull() ?: def.targetProgress
          val done = levels.any { it.levelNumber.toInt() == requiredLevelNum && it.completed }
          if (done) 1 else 0
        }
        AchievementConditionType.LEVELS_COMPLETED -> levels.count { it.completed }
        AchievementConditionType.REACH_RANK -> leaguePoints
        AchievementConditionType.COMBO_STREAK -> (myLeaderboard?.bestCombo ?: 0L).toInt()
        AchievementConditionType.DEFEAT_BOSSES -> wallet.bossesDefeated.toInt()
        AchievementConditionType.OPEN_CHESTS -> wallet.chestsOpened.toInt()
        AchievementConditionType.PLAY_GAMES -> maxOf(stats.totalGamesPlayed, wallet.minigamesPlayed).toInt()
        AchievementConditionType.COLLECT_COSMETICS -> {
          (wallet.ownedSkinIds.size - 1).coerceAtLeast(0) +
            (wallet.ownedEffectIds.size - 1).coerceAtLeast(0) +
            (wallet.ownedTrailIds.size - 1).coerceAtLeast(0) +
            (wallet.ownedBackgroundIds.size - 1).coerceAtLeast(0)
        }
        AchievementConditionType.MINIGAME_BLITZ_SCORE -> wallet.bestBlitzScore.toInt()
        AchievementConditionType.MINIGAME_GRAVITY_SCORE -> wallet.bestGravityScore.toInt()
        AchievementConditionType.OWN_COINS -> wallet.coins.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
      }
    }
    return when (def.id) {
      "ach_first_game" -> maxOf(stats.totalGamesPlayed, wallet.minigamesPlayed).toInt()
      "ach_score_500", "ach_score_2000", "ach_score_5000" -> stats.bestEndlessScore.toInt()
      "ach_lines_50", "ach_lines_300" -> stats.totalLinesCleared.toInt()
      "ach_combo_3" -> (myLeaderboard?.bestCombo ?: 0L).toInt()
      "ach_adventure_3" -> levels.count { it.completed }
      "ach_chests_5" -> wallet.chestsOpened.toInt()
      "ach_collector_5" -> {
        (wallet.ownedSkinIds.size - 1).coerceAtLeast(0) +
          (wallet.ownedEffectIds.size - 1).coerceAtLeast(0) +
          (wallet.ownedTrailIds.size - 1).coerceAtLeast(0) +
          (wallet.ownedBackgroundIds.size - 1).coerceAtLeast(0)
      }
      "ach_boss_1", "ach_boss_3" -> wallet.bossesDefeated.toInt()
      else -> 0
    }
  }
}
