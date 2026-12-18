package com.example.ui.menu

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomAchievement
import com.example.data.GameConfig
import com.example.data.GameRulesConfig
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.UiState
import com.example.game.AchievementsCatalog
import com.example.game.LeagueRankInfo
import com.example.game.LeaguesCatalog
import com.example.game.NormalLevelsCatalog
import com.example.share.RecordCardSharer
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoard
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
  displayName: String,
  isAdmin: Boolean,
  isOwner: Boolean = false,
  coins: Long,
  equippedBadgeId: String = "",
  customAchievements: List<CustomAchievement> = emptyList(),
  leagueRank: LeagueRankInfo = LeaguesCatalog.rankForPoints(0),
  unclaimedLeaguesCount: Int = 0,
  unclaimedAchievementsCount: Int = 0,
  gameConfig: GameConfig = GameConfig(),
  effectiveRules: GameRulesConfig = GameRulesConfig(),
  activeDifficultyName: String = "Normal",
  personalRulesActive: Boolean = false,
  customModesCount: Int = 0,
  statsState: UiState<PlayerStats>,
  levelsState: UiState<List<LevelProgress>>,
  onPlayNormalMode: (bestScore: Int) -> Unit,
  onOpenAdventureMode: () -> Unit,
  onOpenMinigames: () -> Unit,
  onOpenLeagues: () -> Unit,
  onOpenAchievements: () -> Unit,
  onOpenShop: () -> Unit,
  onOpenInventory: () -> Unit,
  onOpenWorldLeaderboard: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  onOpenRulesPanel: () -> Unit = {},
  onRetrySync: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val stats = (statsState as? UiState.Success)?.data ?: PlayerStats(displayName = displayName)
  val levelProgressList = (levelsState as? UiState.Success)?.data ?: emptyList()
  val completedCount = remember(levelProgressList) { levelProgressList.count { it.completed } }
  val totalCompetitiveBadges = unclaimedLeaguesCount + unclaimedAchievementsCount

  var showCompetitiveSheet by remember { mutableStateOf(false) }

  val animatedBestScore by
    animateIntAsState(
      targetValue = stats.bestEndlessScore.toInt(),
      animationSpec = tween(durationMillis = 500),
      label = "best_score_anim",
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom))),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 560.dp)
          .statusBarsPadding()
          .displayCutoutPadding(),
    ) {
      // Main scrollable content (compact enough to fit cleanly on most phones without scrolling)
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // 1. Compact Header: Avatar + Player/League + Coins + Admin + Settings
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LeagueAvatarFrame(
            displayName = displayName,
            primaryColor = leagueRank.tierDef.primaryColor,
            secondaryColor = leagueRank.tierDef.secondaryColor,
            size = 46.dp,
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val headerTitle =
              effectiveRules.customGameTitle.trim().ifBlank { stringResource(R.string.app_name) }.uppercase()
            Text(
              text = headerTitle,
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                color = leagueRank.tierDef.primaryColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .border(
                      1.dp,
                      leagueRank.tierDef.primaryColor.copy(alpha = 0.6f),
                      RoundedCornerShape(8.dp),
                    )
                    .clickable(onClick = onOpenLeagues)
                    .testTag("menu_league_pill"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = leagueRank.tierDef.primaryColor,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = leagueRank.fullTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = leagueRank.tierDef.primaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .border(1.dp, GoldenAmber.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenShop)
                .testTag("menu_coins_pill"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = GoldenAmber,
                modifier = Modifier.size(17.dp),
              )
              Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
              )
            }
          }

          if (isOwner) {
            IconButton(
              onClick = onOpenRulesPanel,
              modifier = Modifier.testTag("rules_panel_button"),
            ) {
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RulesCrimson)
                    .border(1.5.dp, RulesCrimsonBright, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                  contentDescription = stringResource(R.string.menu_rules_panel),
                  tint = TextPrimary,
                  modifier = Modifier.size(21.dp),
                )
              }
            }
          }

          if (isAdmin) {
            IconButton(
              onClick = onOpenAdminPanel,
              modifier = Modifier.testTag("admin_panel_button"),
            ) {
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalViolet.copy(alpha = 0.24f))
                    .border(1.dp, RoyalViolet.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AdminPanelSettings,
                  contentDescription = stringResource(R.string.menu_admin_panel),
                  tint = RoyalViolet,
                  modifier = Modifier.size(21.dp),
                )
              }
            }
          }

          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("settings_button"),
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(CardGlassElevated)
                  .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(12.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.menu_settings),
                tint = TextPrimary,
                modifier = Modifier.size(21.dp),
              )
            }
          }
        }

        // Optional status / announcement / event banners (only shown when active)
        if (statsState is UiState.Error || levelsState is UiState.Error) {
          val errorMsg =
            (statsState as? UiState.Error)?.message
              ?: (levelsState as? UiState.Error)?.message
              ?: "Error de conexión"
          Surface(
            color = CoralFlame.copy(alpha = 0.16f),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, CoralFlame.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
              )
              IconButton(onClick = onRetrySync) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = stringResource(R.string.menu_retry),
                  tint = GoldenAmber,
                )
              }
            }
          }
        }

        if (gameConfig.announcementText.isNotBlank()) {
          Surface(
            color = ElectricCyan.copy(alpha = 0.14f),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .testTag("menu_announcement_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = gameConfig.announcementText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        val hasActiveEvent =
          gameConfig.eventName.isNotBlank() ||
            gameConfig.coinMultiplier > 1 ||
            gameConfig.chestDenominator < 15 ||
            gameConfig.eventScoreMultiplier > 1
        if (hasActiveEvent) {
          SeasonalEventBanner(gameConfig = gameConfig)
        }

        // 2. Hero Best Score Card (Sleek, compact artwork & stats)
        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(24.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(24.dp)),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(104.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_menu_hero_1797442698922),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(
                          NightBgTop.copy(alpha = 0.25f),
                          CardGlass.copy(alpha = 0.96f),
                        )
                      )
                    )
              )

              val equippedBadge =
                remember(equippedBadgeId, customAchievements) {
                  AchievementsCatalog.findById(equippedBadgeId, customAchievements)
                }
              if (equippedBadge != null) {
                Surface(
                  color = NightBgTop.copy(alpha = 0.72f),
                  shape = RoundedCornerShape(10.dp),
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .padding(10.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .border(
                        1.dp,
                        equippedBadge.accentColor.copy(alpha = 0.7f),
                        RoundedCornerShape(10.dp),
                      )
                      .clickable(onClick = onOpenAchievements)
                      .testTag("menu_equipped_badge_pill"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = badgeIconVector(equippedBadge.iconKind),
                      contentDescription = null,
                      tint = equippedBadge.accentColor,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = equippedBadge.badgeName,
                      style = MaterialTheme.typography.labelSmall,
                      color = equippedBadge.accentColor,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              Row(
                modifier =
                  Modifier.align(Alignment.BottomStart)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.EmojiEvents,
                  contentDescription = null,
                  tint = GoldenAmber,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.menu_best_score_label),
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldenAmber,
                )
              }
            }

            Row(
              modifier =
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              if (statsState is UiState.Loading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(28.dp),
                  color = GoldenAmber,
                  strokeWidth = 3.dp,
                )
              } else {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = animatedBestScore.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary,
                    modifier = Modifier.testTag("menu_best_score_text"),
                  )
                  if (stats.bestEndlessScore > 0) {
                    IconButton(
                      onClick = {
                        RecordCardSharer.shareRecordCard(
                          context = context,
                          playerName = displayName,
                          modeLabel = "Modo normal",
                          score = stats.bestEndlessScore.toInt(),
                          bestScore = stats.bestEndlessScore.toInt(),
                          linesCleared = stats.totalLinesCleared.toInt(),
                          bestCombo = 1,
                          isNewRecord = true,
                        )
                      },
                      modifier = Modifier.testTag("menu_share_best_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Compartir mejor récord",
                        tint = GoldenAmber,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniPill(
                  label = stringResource(R.string.menu_lines_cleared_label),
                  value = stats.totalLinesCleared.toString(),
                  accentColor = ElectricCyan,
                )
                StatMiniPill(
                  label = stringResource(R.string.menu_games_played_label),
                  value = stats.totalGamesPlayed.toString(),
                  accentColor = EmeraldMint,
                )
              }
            }
          }
        }

        // 3. Primary Play CTA: Modo normal (Big, unmistakable starting action)
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(
                Brush.linearGradient(listOf(ElectricCyan, Color(0xFF3A7BD5), RoyalViolet))
              )
              .clickable { onPlayNormalMode(stats.bestEndlessScore.toInt()) }
              .padding(horizontal = 20.dp, vertical = 22.dp)
              .testTag("normal_mode_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Surface(
                color = NightBgTop.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AllInclusive,
                  contentDescription = null,
                  tint = TextPrimary,
                  modifier = Modifier.padding(12.dp).size(28.dp),
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = stringResource(R.string.menu_normal_mode),
                  style = MaterialTheme.typography.headlineMedium,
                  color = TextPrimary,
                )
                Text(
                  text =
                    buildString {
                      val customBits = buildList {
                        if (effectiveRules.defaultBoardSize != 8L) add("${effectiveRules.defaultBoardSize}×${effectiveRules.defaultBoardSize}")
                        if (activeDifficultyName != "Normal") add(activeDifficultyName)
                        if (effectiveRules.allowPieceRotation) add("Rotación 90°")
                        if (effectiveRules.globalGravityEnabled) add("Gravedad")
                        if (personalRulesActive) add("Solo vos")
                      }
                      if (customBits.isNotEmpty()) {
                        append(customBits.joinToString(" · "))
                      } else {
                        append(stringResource(R.string.menu_normal_mode_subtitle))
                      }
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextPrimary.copy(alpha = 0.9f),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
              color = GoldenAmber,
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.menu_play_now),
                tint = NightBgTop,
                modifier = Modifier.padding(10.dp).size(26.dp),
              )
            }
          }
        }

        // 4. Secondary Play Modes: 2 Clean Side-by-Side Cards (Aventura & Minijuegos)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CompactModeCard(
            title = stringResource(R.string.menu_adventure_mode),
            subtitle = "Niveles y especiales",
            badgeText = "$completedCount / ${NormalLevelsCatalog.levels.size}",
            icon = Icons.Rounded.Explore,
            accentColor = EmeraldMint,
            onClick = onOpenAdventureMode,
            testTag = "adventure_mode_button",
            modifier = Modifier.weight(1f),
          )
          CompactModeCard(
            title = stringResource(R.string.menu_minigames),
            subtitle = "Jefe, Bombas y más",
            badgeText = "${7 + customModesCount} modos",
            icon = Icons.Rounded.Bolt,
            accentColor = CoralFlame,
            onClick = onOpenMinigames,
            testTag = "minigames_button",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 5. Pinned Bottom Navigation Dock (3 crystal-clear hubs with safe navigationBarsPadding)
      Surface(
        color = SurfaceBoard.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.dp,
              SurfaceBoardBorder.copy(alpha = 0.8f),
              RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            ),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MenuDockItem(
            label = stringResource(R.string.menu_tab_shop),
            icon = Icons.Rounded.ShoppingBag,
            accentColor = GoldenAmber,
            badgeCount = 0,
            onClick = onOpenShop,
            testTag = "shop_button",
            modifier = Modifier.weight(1f),
          )
          MenuDockItem(
            label = stringResource(R.string.menu_tab_inventory),
            icon = Icons.Rounded.Backpack,
            accentColor = RoyalViolet,
            badgeCount = 0,
            onClick = onOpenInventory,
            testTag = "inventory_button",
            modifier = Modifier.weight(1f),
          )
          MenuDockItem(
            label = stringResource(R.string.menu_tab_competitive),
            icon = Icons.Rounded.EmojiEvents,
            accentColor = ElectricCyan,
            badgeCount = totalCompetitiveBadges,
            onClick = { showCompetitiveSheet = true },
            testTag = "competitive_hub_button",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  // Organized Bottom Sheet for Competitive & Progress (Liga, Logros, Ranking Mundial)
  if (showCompetitiveSheet) {
    ModalBottomSheet(
      onDismissRequest = { showCompetitiveSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
      containerColor = NightBgTop,
      contentColor = TextPrimary,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.menu_competitive_sheet_title),
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
        )
        Text(
          text = stringResource(R.string.menu_competitive_sheet_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )

        Spacer(modifier = Modifier.height(2.dp))

        CompetitiveHubRow(
          title = stringResource(R.string.menu_leagues),
          subtitle = "${leagueRank.fullTitle} · ${leagueRank.leaguePoints} LP",
          icon = Icons.Rounded.WorkspacePremium,
          accentColor = leagueRank.tierDef.primaryColor,
          badgeCount = unclaimedLeaguesCount,
          testTag = "leagues_button",
          onClick = {
            showCompetitiveSheet = false
            onOpenLeagues()
          },
        )

        CompetitiveHubRow(
          title = stringResource(R.string.menu_achievements),
          subtitle = stringResource(R.string.menu_achievements_subtitle),
          icon = Icons.Rounded.MilitaryTech,
          accentColor = GoldenAmber,
          badgeCount = unclaimedAchievementsCount,
          testTag = "achievements_button",
          onClick = {
            showCompetitiveSheet = false
            onOpenAchievements()
          },
        )

        CompetitiveHubRow(
          title = stringResource(R.string.menu_world_leaderboard),
          subtitle = stringResource(R.string.menu_world_leaderboard_subtitle),
          icon = Icons.Rounded.Public,
          accentColor = ElectricCyan,
          badgeCount = 0,
          testTag = "world_leaderboard_button",
          onClick = {
            showCompetitiveSheet = false
            onOpenWorldLeaderboard()
          },
        )
      }
    }
  }
}

@Composable
private fun CompactModeCard(
  title: String,
  subtitle: String,
  badgeText: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(22.dp),
    modifier =
      modifier
        .clip(RoundedCornerShape(22.dp))
        .border(1.5.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = accentColor.copy(alpha = 0.2f),
          shape = RoundedCornerShape(13.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.padding(9.dp).size(24.dp),
          )
        }
        Surface(
          color = NightBgTop.copy(alpha = 0.65f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun MenuDockItem(
  label: String,
  icon: ImageVector,
  accentColor: Color,
  badgeCount: Int,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(16.dp),
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accentColor,
            modifier = Modifier.size(24.dp),
          )
          if (badgeCount > 0) {
            Box(
              modifier =
                Modifier.align(Alignment.TopEnd)
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(GoldenAmber),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = badgeCount.coerceAtMost(9).toString(),
                style = MaterialTheme.typography.labelSmall,
                color = NightBgTop,
              )
            }
          }
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun CompetitiveHubRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  badgeCount: Int,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          color = accentColor.copy(alpha = 0.2f),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.padding(10.dp).size(22.dp),
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (badgeCount > 0) {
          Surface(
            color = GoldenAmber,
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "$badgeCount",
              style = MaterialTheme.typography.labelLarge,
              color = NightBgTop,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = accentColor,
        )
      }
    }
  }
}

@Composable
private fun StatMiniPill(
  label: String,
  value: String,
  accentColor: Color,
) {
  Surface(
    color = NightBgTop.copy(alpha = 0.55f),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = accentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
    }
  }
}
