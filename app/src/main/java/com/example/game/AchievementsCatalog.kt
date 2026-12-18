package com.example.game

import androidx.compose.ui.graphics.Color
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
  MYTHIC("Mítico", RoyalViolet),
}

enum class BadgeIconKind {
  STAR,
  BOLT,
  FLAME,
  CROWN,
  GEM,
  SHIELD,
  TROPHY,
  ROCKET,
}

data class AchievementDef(
  val id: String,
  val title: String,
  val description: String,
  val badgeName: String,
  val tier: AchievementTier,
  val iconKind: BadgeIconKind,
  val rewardCoins: Int,
  val targetProgress: Int,
)

object AchievementsCatalog {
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
      ),
    )

  fun findById(id: String): AchievementDef? = all.firstOrNull { it.id == id }

  fun computeProgress(
    def: AchievementDef,
    stats: PlayerStats,
    levels: List<LevelProgress>,
    wallet: PlayerWallet,
    myLeaderboard: WorldLeaderboardEntry?,
  ): Int {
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


