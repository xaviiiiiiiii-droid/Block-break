package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomLevel
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.UiState
import com.example.game.CustomLevelCodec
import com.example.game.CustomLevelMode
import com.example.game.LevelDefinition
import com.example.game.LevelGoalType
import com.example.game.NormalLevelsCatalog
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdventureLevelsScreen(
  statsState: UiState<PlayerStats>,
  levelsState: UiState<List<LevelProgress>>,
  unlockAllLevels: Boolean,
  customLevels: List<CustomLevel> = emptyList(),
  completedCustomLevelIds: List<String> = emptyList(),
  onPlayLevel: (levelNumber: Int, levelBestScore: Int) -> Unit,
  onPlayCustomLevel: (CustomLevel) -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val stats = (statsState as? UiState.Success)?.data ?: PlayerStats()
  val levelProgressList = (levelsState as? UiState.Success)?.data ?: emptyList()
  val progressByNumber =
    remember(levelProgressList) { levelProgressList.associateBy { it.levelNumber.toInt() } }
  val completedCount = remember(levelProgressList) { levelProgressList.count { it.completed } }
  val highestUnlocked =
    stats.highestUnlockedLevel.toInt().coerceIn(1, NormalLevelsCatalog.levels.size)

  val nowMillis = remember(customLevels) { System.currentTimeMillis() }
  val availableCustomLevels =
    remember(customLevels, nowMillis) {
      customLevels.filter { lvl ->
        lvl.active && (!lvl.limitedTime || lvl.expiresAtMillis == 0L || lvl.expiresAtMillis > nowMillis)
      }
    }
  val specialLevels = remember(availableCustomLevels) { availableCustomLevels.filter { it.limitedTime } }
  val adventureCustomLevels =
    remember(availableCustomLevels) {
      availableCustomLevels.filter { !it.limitedTime && it.placementCategory == "ADVENTURE" }
    }
  val normalCustomLevels =
    remember(availableCustomLevels) {
      availableCustomLevels.filter { !it.limitedTime && it.placementCategory == "NORMAL" }
    }
  val customCategoryLevels =
    remember(availableCustomLevels) {
      availableCustomLevels.filter {
        !it.limitedTime && it.placementCategory != "ADVENTURE" && it.placementCategory != "NORMAL"
      }
    }
  val adventureAfterZero =
    remember(adventureCustomLevels) { adventureCustomLevels.filter { it.unlockAfterLevel <= 0L } }
  val adventureByAfterLevel =
    remember(adventureCustomLevels) {
      adventureCustomLevels.filter { it.unlockAfterLevel > 0L }.groupBy { it.unlockAfterLevel.toInt() }
    }
  val adventureAfterCampaign =
    remember(adventureCustomLevels) {
      adventureCustomLevels.filter { it.unlockAfterLevel > NormalLevelsCatalog.levels.size.toLong() }
    }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val gridColumns = if (maxWidth >= 600.dp) 3 else 2

    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("adventure_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Text(
            text = stringResource(R.string.menu_adventure_mode),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.padding(end = 8.dp),
        ) {
          Text(
            text =
              stringResource(
                R.string.menu_levels_progress,
                completedCount,
                NormalLevelsCatalog.levels.size,
              ),
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldMint,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (specialLevels.isNotEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }, key = "header_special") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(top = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = GoldenAmber,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.adventure_special_levels),
                style = MaterialTheme.typography.titleMedium,
                color = GoldenAmber,
              )
            }
          }
          items(
            items = specialLevels,
            span = { GridItemSpan(maxLineSpan) },
            key = { "special_${it.levelId.ifBlank { it.id }}" },
          ) { lvl ->
            val keyId = lvl.levelId.ifBlank { lvl.id }
            CustomLevelCard(
              level = lvl,
              isCompleted = keyId in completedCustomLevelIds,
              isUnlocked = true,
              lockedReason = null,
              badgeOverride = "ESPECIAL",
              nowMillis = nowMillis,
              onClick = { onPlayCustomLevel(lvl) },
            )
          }
        }

        // Adventure campaign section (interleaving ADVENTURE-placed custom levels by unlockAfterLevel)
        item(span = { GridItemSpan(maxLineSpan) }, key = "header_classic") {
          Text(
            text = stringResource(R.string.adventure_classic_levels),
            style = MaterialTheme.typography.titleMedium,
            color = ElectricCyan,
            modifier = Modifier.padding(top = 6.dp),
          )
        }

        // Custom adventure levels with unlockAfterLevel == 0 appear FIRST and unlocked immediately
        if (adventureAfterZero.isNotEmpty()) {
          items(
            items = adventureAfterZero,
            span = { GridItemSpan(maxLineSpan) },
            key = { "adv0_${it.levelId.ifBlank { it.id }}" },
          ) { lvl ->
            val keyId = lvl.levelId.ifBlank { lvl.id }
            CustomLevelCard(
              level = lvl,
              isCompleted = keyId in completedCustomLevelIds,
              isUnlocked = true,
              lockedReason = null,
              badgeOverride = "NIVEL 0 · PRIMERO",
              nowMillis = nowMillis,
              onClick = { onPlayCustomLevel(lvl) },
            )
          }
        }

        // Built-in Adventure levels 1..6 with any custom levels unlocked after each level
        NormalLevelsCatalog.levels.forEach { level ->
          item(key = "builtin_${level.number}") {
            val progress = progressByNumber[level.number]
            val isUnlocked =
              unlockAllLevels || level.number <= highestUnlocked || (progress?.completed == true)
            LevelGridCard(
              level = level,
              progress = progress,
              isUnlocked = isUnlocked,
              onClick = {
                if (isUnlocked) {
                  onPlayLevel(level.number, progress?.bestScore?.toInt() ?: 0)
                }
              },
            )
          }

          val insertedAfter = adventureByAfterLevel[level.number].orEmpty()
          if (insertedAfter.isNotEmpty()) {
            items(
              items = insertedAfter,
              span = { GridItemSpan(maxLineSpan) },
              key = { "adv_${level.number}_${it.levelId.ifBlank { it.id }}" },
            ) { lvl ->
              val keyId = lvl.levelId.ifBlank { lvl.id }
              val prevDone = progressByNumber[level.number]?.completed == true
              val isAdvUnlocked =
                unlockAllLevels || prevDone || highestUnlocked > level.number || keyId in completedCustomLevelIds
              CustomLevelCard(
                level = lvl,
                isCompleted = keyId in completedCustomLevelIds,
                isUnlocked = isAdvUnlocked,
                lockedReason = "Completa el Nivel ${level.number} para desbloquear",
                badgeOverride = "AVENTURA · TRAS NV.${level.number}",
                nowMillis = nowMillis,
                onClick = { if (isAdvUnlocked) onPlayCustomLevel(lvl) },
              )
            }
          }
        }

        if (adventureAfterCampaign.isNotEmpty()) {
          items(
            items = adventureAfterCampaign,
            span = { GridItemSpan(maxLineSpan) },
            key = { "adv_post_${it.levelId.ifBlank { it.id }}" },
          ) { lvl ->
            val keyId = lvl.levelId.ifBlank { lvl.id }
            val lastLevelNum = NormalLevelsCatalog.levels.size
            val lastDone = progressByNumber[lastLevelNum]?.completed == true
            val isAdvUnlocked = unlockAllLevels || lastDone || keyId in completedCustomLevelIds
            CustomLevelCard(
              level = lvl,
              isCompleted = keyId in completedCustomLevelIds,
              isUnlocked = isAdvUnlocked,
              lockedReason = "Completa el Nivel $lastLevelNum para desbloquear",
              badgeOverride = "AVENTURA EXTRA",
              nowMillis = nowMillis,
              onClick = { if (isAdvUnlocked) onPlayCustomLevel(lvl) },
            )
          }
        }

        if (normalCustomLevels.isNotEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }, key = "header_normal_custom") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(top = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = EmeraldMint,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.adventure_normal_levels),
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldMint,
              )
            }
          }
          items(
            items = normalCustomLevels,
            span = { GridItemSpan(maxLineSpan) },
            key = { "normal_${it.levelId.ifBlank { it.id }}" },
          ) { lvl ->
            val keyId = lvl.levelId.ifBlank { lvl.id }
            CustomLevelCard(
              level = lvl,
              isCompleted = keyId in completedCustomLevelIds,
              isUnlocked = true,
              lockedReason = null,
              badgeOverride = "NORMAL",
              nowMillis = nowMillis,
              onClick = { onPlayCustomLevel(lvl) },
            )
          }
        }

        if (customCategoryLevels.isNotEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }, key = "header_custom") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(top = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = RoyalViolet,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.adventure_custom_levels),
                style = MaterialTheme.typography.titleMedium,
                color = RoyalViolet,
              )
            }
          }
          items(
            items = customCategoryLevels,
            span = { GridItemSpan(maxLineSpan) },
            key = { "custom_${it.levelId.ifBlank { it.id }}" },
          ) { lvl ->
            val keyId = lvl.levelId.ifBlank { lvl.id }
            CustomLevelCard(
              level = lvl,
              isCompleted = keyId in completedCustomLevelIds,
              isUnlocked = true,
              lockedReason = null,
              badgeOverride = null,
              nowMillis = nowMillis,
              onClick = { onPlayCustomLevel(lvl) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CustomLevelCard(
  level: CustomLevel,
  isCompleted: Boolean,
  isUnlocked: Boolean,
  lockedReason: String?,
  badgeOverride: String?,
  nowMillis: Long,
  onClick: () -> Unit,
) {
  val modeEnum = CustomLevelMode.fromId(level.mode)
  val goalSummary = CustomLevelCodec.formatGoalSummary(level.goalType, level.goalTarget.toInt())
  val remainingLabel =
    remember(level.limitedTime, level.expiresAtMillis, nowMillis) {
      if (!level.limitedTime || level.expiresAtMillis <= nowMillis) null
      else {
        val diffHours = ((level.expiresAtMillis - nowMillis) / 3_600_000L).coerceAtLeast(1L)
        if (diffHours >= 24L) "${diffHours / 24L}d ${diffHours % 24L}h"
        else "${diffHours}h restantes"
      }
    }
  val accentColor =
    when {
      !isUnlocked -> SurfaceBoardBorder
      isCompleted -> EmeraldMint
      level.limitedTime -> GoldenAmber
      else -> ElectricCyan
    }
  val levelKey = level.levelId.ifBlank { level.id }

  Surface(
    color =
      when {
        !isUnlocked -> NightBgTop.copy(alpha = 0.7f)
        level.limitedTime -> CardGlassElevated
        else -> CardGlass
      },
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .border(1.5.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
        .clickable(enabled = isUnlocked, onClick = onClick)
        .testTag("custom_level_card_$levelKey"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      MiniTilemapPreview(
        tilemapData = level.tilemapData,
        boardSize = level.boardSize.toInt(),
        modifier = Modifier.size(68.dp),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              color =
                when {
                  !isUnlocked -> SurfaceBoardBorder.copy(alpha = 0.55f)
                  level.limitedTime -> GoldenAmber
                  badgeOverride == "NORMAL" -> EmeraldMint
                  else -> RoyalViolet
                },
              shape = RoundedCornerShape(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (!isUnlocked) {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.menu_level_locked),
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp),
                  )
                }
                Text(
                  text =
                    badgeOverride
                      ?: if (level.limitedTime) "ESPECIAL" else modeEnum.displayName.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    when {
                      !isUnlocked -> TextMuted
                      level.limitedTime || badgeOverride == "NORMAL" -> NightBgTop
                      else -> TextPrimary
                    },
                )
              }
            }
            if (remainingLabel != null) {
              Text(
                text = remainingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = CoralFlame,
              )
            }
          }

          if (isCompleted) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Completado",
              tint = EmeraldMint,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Text(
          text = level.name,
          style = MaterialTheme.typography.titleMedium,
          color = if (isUnlocked) TextPrimary else TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text =
            if (!isUnlocked && lockedReason != null) lockedReason
            else level.subtitle.ifBlank { "${modeEnum.displayName} · $goalSummary" },
          style = MaterialTheme.typography.bodySmall,
          color = if (isUnlocked) TextSecondary else TextMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(
              imageVector = Icons.Rounded.MonetizationOn,
              contentDescription = null,
              tint = GoldenAmber,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "+${level.rewardCoins}",
              style = MaterialTheme.typography.labelSmall,
              color = GoldenAmber,
            )
          }
          if (level.rewardChest) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = CoralFlame,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Cofre",
                style = MaterialTheme.typography.labelSmall,
                color = CoralFlame,
              )
            }
          }
          if (level.rewardSkinId.isNotBlank()) {
            Text(
              text = "+ Objeto",
              style = MaterialTheme.typography.labelSmall,
              color = RoyalViolet,
            )
          }
          if (level.timeLimitSec > 0L) {
            Spacer(modifier = Modifier.width(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${level.timeLimitSec}s",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LevelGridCard(
  level: LevelDefinition,
  progress: LevelProgress?,
  isUnlocked: Boolean,
  onClick: () -> Unit,
) {
  val stars = progress?.stars?.toInt() ?: 0
  val isCompleted = progress?.completed == true
  val containerColor =
    when {
      isCompleted -> CardGlassElevated
      isUnlocked -> CardGlass
      else -> NightBgTop.copy(alpha = 0.65f)
    }
  val borderColor =
    when {
      isCompleted -> EmeraldMint.copy(alpha = 0.65f)
      isUnlocked -> ElectricCyan.copy(alpha = 0.55f)
      else -> SurfaceBoardBorder.copy(alpha = 0.45f)
    }

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
        .clickable(enabled = isUnlocked, onClick = onClick)
        .testTag("level_card_${level.number}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color =
            when {
              !isUnlocked -> SurfaceBoardBorder.copy(alpha = 0.5f)
              level.goalType == LevelGoalType.GEMS -> RoyalViolet
              else -> ElectricCyan
            },
          shape = RoundedCornerShape(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (!isUnlocked) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = stringResource(R.string.menu_level_locked),
                tint = TextMuted,
                modifier = Modifier.size(14.dp),
              )
            } else if (level.goalType == LevelGoalType.GEMS) {
              Icon(
                imageVector = Icons.Rounded.Diamond,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(14.dp),
              )
            }
            Text(
              text = stringResource(R.string.menu_level_card_title, level.number),
              style = MaterialTheme.typography.labelSmall,
              color = if (isUnlocked) NightBgTop else TextMuted,
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          for (i in 1..3) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = if (i <= stars) GoldenAmber else TextMuted.copy(alpha = 0.35f),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Text(
        text = level.title,
        style = MaterialTheme.typography.titleMedium,
        color = if (isUnlocked) TextPrimary else TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = if (isUnlocked) level.subtitle else stringResource(R.string.menu_level_locked),
        style = MaterialTheme.typography.bodyMedium,
        color = if (isUnlocked) TextSecondary else TextMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      if (progress != null && progress.bestScore > 0) {
        Text(
          text = "Mejor: ${progress.bestScore} pts",
          style = MaterialTheme.typography.labelSmall,
          color = GoldenAmber,
        )
      }
    }
  }
}
