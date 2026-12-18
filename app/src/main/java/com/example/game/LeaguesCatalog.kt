package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.data.WorldLeaderboardEntry
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet

enum class LeagueTier(
  val id: String,
  val displayName: String,
  val minLp: Int,
  val nextTierLp: Int?,
  val primaryColor: Color,
  val secondaryColor: Color,
  val rewardCoins: Int,
  val tagline: String,
) {
  BRONZE(
    id = "league_bronze",
    displayName = "Bronce",
    minLp = 0,
    nextTierLp = 300,
    primaryColor = Color(0xFFE59A64),
    secondaryColor = Color(0xFF8C5327),
    rewardCoins = 50,
    tagline = "Iniciación competitiva",
  ),
  SILVER(
    id = "league_silver",
    displayName = "Plata",
    minLp = 300,
    nextTierLp = 900,
    primaryColor = Color(0xFFD6E2FF),
    secondaryColor = Color(0xFF7D92B8),
    rewardCoins = 100,
    tagline = "Dominio constante",
  ),
  GOLD(
    id = "league_gold",
    displayName = "Oro",
    minLp = 900,
    nextTierLp = 2000,
    primaryColor = GoldenAmber,
    secondaryColor = Color(0xFFD47B00),
    rewardCoins = 180,
    tagline = "Estratega de combos",
  ),
  PLATINUM(
    id = "league_platinum",
    displayName = "Platino",
    minLp = 2000,
    nextTierLp = 4000,
    primaryColor = ElectricCyan,
    secondaryColor = Color(0xFF1F80A8),
    rewardCoins = 280,
    tagline = "Élite del tablero",
  ),
  DIAMOND(
    id = "league_diamond",
    displayName = "Diamante",
    minLp = 4000,
    nextTierLp = 7500,
    primaryColor = Color(0xFF73B9FF),
    secondaryColor = RoyalViolet,
    rewardCoins = 420,
    tagline = "Maestro imbatible",
  ),
  MYTHIC(
    id = "league_mythic",
    displayName = "Mítico",
    minLp = 7500,
    nextTierLp = null,
    primaryColor = RoyalViolet,
    secondaryColor = CoralFlame,
    rewardCoins = 650,
    tagline = "Leyenda suprema global",
  ),
}

data class RankTierDef(
  val id: String,
  val displayName: String,
  val minLp: Int,
  val nextTierLp: Int?,
  val primaryColor: Color,
  val secondaryColor: Color,
  val rewardCoins: Int,
  val tagline: String,
  val isCustom: Boolean = false,
  val visibilityScope: String = "GLOBAL",
)

fun LeagueTier.toRankTierDef(): RankTierDef =
  RankTierDef(
    id = id,
    displayName = displayName,
    minLp = minLp,
    nextTierLp = nextTierLp,
    primaryColor = primaryColor,
    secondaryColor = secondaryColor,
    rewardCoins = rewardCoins,
    tagline = tagline,
    isCustom = false,
  )

data class LeagueRankInfo(
  val tier: LeagueTier,
  val tierDef: RankTierDef = tier.toRankTierDef(),
  val divisionLabel: String,
  val leaguePoints: Int,
  val progressToNext: Float,
  val nextRankLabel: String?,
  val lpToNextRank: Int,
) {
  val fullTitle: String
    get() = if (divisionLabel.isBlank()) tierDef.displayName else "${tierDef.displayName} $divisionLabel"
}

object LeaguesCatalog {
  val allTiers: List<LeagueTier> = LeagueTier.entries

  fun combineTiers(customRanks: List<com.example.data.CustomRank> = emptyList()): List<RankTierDef> {
    val combined =
      (LeagueTier.entries.map { it.toRankTierDef() } +
        customRanks
          .filter { it.active }
          .map { r ->
            RankTierDef(
              id = r.rankId,
              displayName = r.name,
              minLp = r.minLp.toInt().coerceAtLeast(0),
              nextTierLp = null,
              primaryColor = parseHexColor(r.primaryHex, ElectricCyan),
              secondaryColor = parseHexColor(r.secondaryHex, RoyalViolet),
              rewardCoins = r.rewardCoins.toInt().coerceAtLeast(0),
              tagline = r.tagline.ifBlank { "Rango personalizado" },
              isCustom = true,
              visibilityScope = r.visibilityScope,
            )
          })
        .sortedBy { it.minLp }

    return combined.mapIndexed { idx, def ->
      val nextMin = combined.getOrNull(idx + 1)?.minLp
      def.copy(nextTierLp = if (nextMin != null && nextMin > def.minLp) nextMin else null)
    }
  }

  fun computeLeaguePoints(
    bestScore: Long,
    totalLinesCleared: Long,
    bestCombo: Long,
    bossesDefeated: Long,
    gamesOrMinigames: Long,
  ): Int {
    val scoreLp = (bestScore.coerceAtLeast(0L) / 3L)
    val linesLp = (totalLinesCleared.coerceAtLeast(0L) * 2L)
    val comboLp = (bestCombo.coerceAtLeast(0L) * 40L)
    val bossLp = (bossesDefeated.coerceAtLeast(0L) * 180L)
    val activityLp = (gamesOrMinigames.coerceAtLeast(0L) * 15L)
    return (scoreLp + linesLp + comboLp + bossLp + activityLp).coerceAtMost(999_999L).toInt()
  }

  fun computePlayerRank(
    stats: PlayerStats,
    wallet: PlayerWallet,
    myLeaderboard: WorldLeaderboardEntry?,
    customRanks: List<com.example.data.CustomRank> = emptyList(),
  ): LeagueRankInfo {
    val bestCombo = myLeaderboard?.bestCombo ?: 0L
    val lp =
      computeLeaguePoints(
        bestScore = maxOf(stats.bestEndlessScore, myLeaderboard?.bestEndlessScore ?: 0L),
        totalLinesCleared = maxOf(stats.totalLinesCleared, myLeaderboard?.totalLinesCleared ?: 0L),
        bestCombo = bestCombo,
        bossesDefeated = wallet.bossesDefeated,
        gamesOrMinigames = stats.totalGamesPlayed + wallet.minigamesPlayed,
      )
    return rankForPoints(lp, customRanks)
  }

  fun computeLeaderboardRank(
    entry: WorldLeaderboardEntry,
    customRanks: List<com.example.data.CustomRank> = emptyList(),
  ): LeagueRankInfo {
    val lp =
      computeLeaguePoints(
        bestScore = entry.bestEndlessScore,
        totalLinesCleared = entry.totalLinesCleared,
        bestCombo = entry.bestCombo,
        bossesDefeated = 0L,
        gamesOrMinigames = entry.totalGamesPlayed,
      )
    return rankForPoints(lp, customRanks)
  }

  fun rankForPoints(
    lp: Int,
    customRanks: List<com.example.data.CustomRank> = emptyList(),
  ): LeagueRankInfo {
    val safeLp = lp.coerceAtLeast(0)
    val allCombined = combineTiers(customRanks)
    val builtInFallback =
      LeagueTier.entries.lastOrNull { safeLp >= it.minLp } ?: LeagueTier.BRONZE
    val tierIdx = allCombined.indexOfLast { safeLp >= it.minLp }.coerceAtLeast(0)
    val tierDef = allCombined[tierIdx]
    val nextTierLp = tierDef.nextTierLp
    if (nextTierLp == null) {
      return LeagueRankInfo(
        tier = builtInFallback,
        tierDef = tierDef,
        divisionLabel = "★",
        leaguePoints = safeLp,
        progressToNext = 1f,
        nextRankLabel = null,
        lpToNextRank = 0,
      )
    }

    val span = (nextTierLp - tierDef.minLp).coerceAtLeast(3)
    val divStep = span / 3
    val offset = safeLp - tierDef.minLp
    val (divLabel, divStart, divEnd, nextLabel) =
      when {
        offset < divStep ->
          Quad("III", tierDef.minLp, tierDef.minLp + divStep, "${tierDef.displayName} II")
        offset < divStep * 2 ->
          Quad("II", tierDef.minLp + divStep, tierDef.minLp + divStep * 2, "${tierDef.displayName} I")
        else -> {
          val nextTierDef = allCombined.getOrNull(tierIdx + 1)
          val nextName = nextTierDef?.displayName ?: "Mítico"
          val nextDiv = if (nextTierDef?.nextTierLp == null) "★" else "III"
          Quad("I", tierDef.minLp + divStep * 2, nextTierLp, "$nextName $nextDiv")
        }
      }

    val divSpan = (divEnd - divStart).coerceAtLeast(1)
    val progress = ((safeLp - divStart).toFloat() / divSpan.toFloat()).coerceIn(0f, 1f)
    return LeagueRankInfo(
      tier = builtInFallback,
      tierDef = tierDef,
      divisionLabel = divLabel,
      leaguePoints = safeLp,
      progressToNext = progress,
      nextRankLabel = nextLabel,
      lpToNextRank = (divEnd - safeLp).coerceAtLeast(0),
    )
  }

  fun unclaimedLeagueRewardsCount(
    currentRank: LeagueRankInfo,
    unlockedAchievementIds: List<String>,
    customRanks: List<com.example.data.CustomRank> = emptyList(),
  ): Int {
    return combineTiers(customRanks).count { tier ->
      currentRank.leaguePoints >= tier.minLp && tier.id !in unlockedAchievementIds
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
