package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerStats(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "Jugador",
  val bestEndlessScore: Long = 0L,
  val totalGamesPlayed: Long = 0L,
  val totalLinesCleared: Long = 0L,
  val highestUnlockedLevel: Long = 1L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LevelProgress(
  @DocumentId val id: String = "",
  val levelNumber: Long = 1L,
  val completed: Boolean = false,
  val bestScore: Long = 0L,
  val stars: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminEmail(
  @DocumentId val id: String = "",
  val email: String = "",
  val addedBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameConfig(
  @DocumentId val id: String = "",
  val defaultMultiplier: Long = 1L,
  val unlockAllLevels: Boolean = false,
  val hiddenSkinIds: List<String> = emptyList(),
  val hiddenBackgroundIds: List<String> = emptyList(),
  val eventName: String = "",
  val coinMultiplier: Long = 1L,
  val chestDenominator: Long = 15L,
  val eventScoreMultiplier: Long = 1L,
  val announcementText: String = "",
  val bossHpPercent: Long = 100L,
  val blitzDurationSec: Long = 60L,
  val startingCombo: Long = 0L,
  val customPiecesEnabled: Boolean = true,
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WorldLeaderboardEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "Jugador",
  val published: Boolean = true,
  val bestEndlessScore: Long = 0L,
  val bestLineClear: Long = 0L,
  val bestMatchLines: Long = 0L,
  val bestCombo: Long = 0L,
  val totalLinesCleared: Long = 0L,
  val totalGamesPlayed: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlayerWallet(
  @DocumentId val id: String = "",
  val coins: Long = 0L,
  val ownedSkinIds: List<String> = listOf("classic"),
  val equippedSkinId: String = "classic",
  val ownedEffectIds: List<String> = listOf("fx_classic"),
  val equippedEffectId: String = "fx_classic",
  val ownedTrailIds: List<String> = listOf("trail_none"),
  val equippedTrailId: String = "trail_none",
  val ownedBackgroundIds: List<String> = listOf("bg_classic"),
  val equippedBackgroundId: String = "bg_classic",
  val chestsOpened: Long = 0L,
  val minigamesPlayed: Long = 0L,
  val bestBlitzScore: Long = 0L,
  val bestComboModeScore: Long = 0L,
  val gemRushWins: Long = 0L,
  val bestBombDefusalScore: Long = 0L,
  val bestGravityScore: Long = 0L,
  val bestChaosScore: Long = 0L,
  val unlockedAchievementIds: List<String> = emptyList(),
  val equippedBadgeId: String = "",
  val bossesDefeated: Long = 0L,
  val bestBossRound: Long = 0L,
  val completedCustomLevelIds: List<String> = emptyList(),
  val completedBossIds: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GiftedChest(
  @DocumentId val id: String = "",
  val chestId: String = "",
  val recipientEmail: String = "",
  val tier: String = "JACKPOT",
  val coins: Long = 0L,
  val skinId: String = "",
  val effectId: String = "",
  val trailId: String = "",
  val backgroundId: String = "",
  val unlockedSummary: String = "",
  val note: String = "",
  val sentByEmail: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomSkin(
  @DocumentId val id: String = "",
  val skinId: String = "",
  val name: String = "",
  val priceCoins: Long = 100L,
  val active: Boolean = true,
  val limitedTime: Boolean = false,
  val expiresAtMillis: Long = 0L,
  val packMode: Boolean = false,
  val imageBase64s: List<String> = emptyList(),
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomBackground(
  @DocumentId val id: String = "",
  val backgroundId: String = "",
  val name: String = "",
  val priceCoins: Long = 120L,
  val active: Boolean = true,
  val limitedTime: Boolean = false,
  val expiresAtMillis: Long = 0L,
  val imageBase64: String = "",
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomLevel(
  @DocumentId val id: String = "",
  val levelId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val mode: String = "CLASSIC",
  val boardSize: Long = 8L,
  val goalType: String = "GEMS",
  val goalTarget: Long = 6L,
  val timeLimitSec: Long = 0L,
  val moveLimit: Long = 0L,
  val rewardCoins: Long = 150L,
  val rewardChest: Boolean = false,
  val rewardSkinId: String = "",
  val rewardCosmeticKind: String = "",
  val limitedTime: Boolean = false,
  val expiresAtMillis: Long = 0L,
  val tilemapData: String = "",
  val placementCategory: String = "CUSTOM",
  val unlockAfterLevel: Long = 0L,
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomPiece(
  @DocumentId val id: String = "",
  val pieceId: String = "",
  val name: String = "",
  val colorIndex: Long = 0L,
  val scale: Long = 1L,
  val rows: Long = 1L,
  val cols: Long = 1L,
  val cellsData: String = "",
  val includeInNormalPool: Boolean = true,
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameRulesConfig(
  @DocumentId val id: String = "",
  val personalOverrideEnabled: Boolean = false,
  val customGameTitle: String = "",
  val musicTrackId: String = "CLASSIC",
  val musicTempoPercent: Long = 100L,
  val musicVolumePercent: Long = 70L,
  val sfxPitchPercent: Long = 100L,
  val defaultBoardSize: Long = 8L,
  val traySize: Long = 3L,
  val pointsPerBlock: Long = 5L,
  val pointsPerLine: Long = 25L,
  val emptyBoardBonus: Long = 250L,
  val comboScalePercent: Long = 100L,
  val keepComboOnNoClear: Boolean = false,
  val globalGravityEnabled: Boolean = false,
  val allowPieceRotation: Boolean = false,
  val autoRescueEnabled: Boolean = false,
  val maxPieceDimension: Long = 10L,
  val coinsPerLine: Long = 1L,
  val goldBlockChancePercent: Long = 0L,
  val bombSpawnEnabled: Boolean = false,
  val bombSpawnIntervalMoves: Long = 5L,
  val activeMapId: String = "",
  val activeDifficultyId: String = "normal",
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomGameMode(
  @DocumentId val id: String = "",
  val modeId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val accentHex: String = "#FF3B5C",
  val boardSize: Long = 8L,
  val mapId: String = "",
  val difficultyId: String = "normal",
  val gravityEnabled: Boolean = false,
  val allowRotation: Boolean = false,
  val bombsEnabled: Boolean = false,
  val keepCombo: Boolean = false,
  val autoRescue: Boolean = false,
  val traySize: Long = 3L,
  val timeLimitSec: Long = 0L,
  val moveLimit: Long = 0L,
  val targetScore: Long = 0L,
  val targetGems: Long = 0L,
  val targetLines: Long = 0L,
  val scoreMultiplier: Long = 1L,
  val coinMultiplier: Long = 1L,
  val pointsPerBlock: Long = 5L,
  val pointsPerLine: Long = 25L,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomDifficulty(
  @DocumentId val id: String = "",
  val difficultyId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val accentHex: String = "#FF4D6D",
  val smartFitPercent: Long = 70L,
  val scoreMultiplier: Long = 1L,
  val coinMultiplier: Long = 1L,
  val maxPieceDim: Long = 10L,
  val startingTrashBlocks: Long = 0L,
  val bombTurns: Long = 0L,
  val gravityEnabled: Boolean = false,
  val timeLimitSec: Long = 0L,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomMap(
  @DocumentId val id: String = "",
  val mapId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val boardSize: Long = 8L,
  val tilemapData: String = "",
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomTrail(
  @DocumentId val id: String = "",
  val trailId: String = "",
  val name: String = "",
  val description: String = "",
  val baseStyle: String = "NEON",
  val primaryHex: String = "#00E5FF",
  val secondaryHex: String = "#9B5DE5",
  val priceCoins: Long = 150L,
  val exclusive: Boolean = false,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomEffect(
  @DocumentId val id: String = "",
  val effectId: String = "",
  val name: String = "",
  val description: String = "",
  val baseStyle: String = "SUPERNOVA",
  val primaryHex: String = "#FFD166",
  val secondaryHex: String = "#FF3B5C",
  val priceCoins: Long = 180L,
  val exclusive: Boolean = false,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomRank(
  @DocumentId val id: String = "",
  val rankId: String = "",
  val name: String = "",
  val tagline: String = "",
  val minLp: Long = 10000L,
  val primaryHex: String = "#00F5D4",
  val secondaryHex: String = "#9B5DE5",
  val rewardCoins: Long = 800L,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomBoss(
  @DocumentId val id: String = "",
  val bossId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val accentHex: String = "#FF3B5C",
  val baseStyle: String = "SKULL",
  val faceImageBase64: String = "",
  val maxHp: Long = 600L,
  val damagePerLineBase: Long = 0L,
  val attackPreset: String = "ROCA",
  val attackType: String = "SPAWN_BLOCKS",
  val attackIntervalMoves: Long = 4L,
  val attackBlockCount: Long = 3L,
  val timedAttackIntervalSec: Long = 0L,
  val timedDeleteMin: Long = 1L,
  val timedDeleteMax: Long = 2L,
  val halfHpEnrageEnabled: Boolean = false,
  val nearDeathEnrageEnabled: Boolean = false,
  val nearDeathPointPenalty: Long = 25L,
  val nearDeathArmorPercent: Long = 35L,
  val rewardCoins: Long = 250L,
  val screamsEnabled: Boolean = true,
  val animationsJson: String = "",
  val screamEventsJson: String = "",
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomChest(
  @DocumentId val id: String = "",
  val chestId: String = "",
  val name: String = "",
  val subtitle: String = "",
  val priceCoins: Long = 100L,
  val gradientStartHex: String = "#FF2E4C",
  val gradientEndHex: String = "#22C55E",
  val gradientDirection: String = "DIAGONAL",
  val imageBase64: String = "",
  val limitedTime: Boolean = false,
  val expiresAtMillis: Long = 0L,
  val lootItemsJson: String = "",
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomAchievement(
  @DocumentId val id: String = "",
  val achievementId: String = "",
  val title: String = "",
  val description: String = "",
  val badgeName: String = "",
  val tier: String = "GOLD",
  val iconKind: String = "STAR",
  val accentHex: String = "#FFD166",
  val secondaryHex: String = "#9B5DE5",
  val emblemShape: String = "CIRCLE",
  val conditionType: String = "LINES_CLEARED",
  val targetValue: Long = 50L,
  val targetMeta: String = "",
  val rewardCoins: Long = 150L,
  val visibilityScope: String = "GLOBAL",
  val active: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}
