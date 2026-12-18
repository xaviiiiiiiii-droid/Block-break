package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UiState
import com.example.data.WorldLeaderboardEntry
import com.example.game.LeagueTier
import com.example.game.LeaguesCatalog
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

enum class LeaderboardCategory(
  val labelRes: Int,
  val unitLabel: String,
  val icon: ImageVector,
  val accent: Color,
) {
  BEST_SCORE(
    labelRes = R.string.leaderboard_cat_best_score,
    unitLabel = "pts",
    icon = Icons.Rounded.EmojiEvents,
    accent = GoldenAmber,
  ),
  BEST_LINE(
    labelRes = R.string.leaderboard_cat_best_line,
    unitLabel = "lín/jugada",
    icon = Icons.Rounded.Bolt,
    accent = ElectricCyan,
  ),
  BEST_MATCH(
    labelRes = R.string.leaderboard_cat_best_match,
    unitLabel = "lín/partida",
    icon = Icons.Rounded.AutoAwesome,
    accent = EmeraldMint,
  ),
  TOTAL_LINES(
    labelRes = R.string.leaderboard_cat_total_lines,
    unitLabel = "líneas",
    icon = Icons.Rounded.Leaderboard,
    accent = RoyalViolet,
  ),
  GAMES_PLAYED(
    labelRes = R.string.leaderboard_cat_games,
    unitLabel = "partidas",
    icon = Icons.Rounded.SportsEsports,
    accent = CoralFlame,
  ),
}

private fun WorldLeaderboardEntry.metricValue(category: LeaderboardCategory): Long =
  when (category) {
    LeaderboardCategory.BEST_SCORE -> bestEndlessScore
    LeaderboardCategory.BEST_LINE -> bestLineClear
    LeaderboardCategory.BEST_MATCH -> bestMatchLines
    LeaderboardCategory.TOTAL_LINES -> totalLinesCleared
    LeaderboardCategory.GAMES_PLAYED -> totalGamesPlayed
  }

@Composable
fun WorldLeaderboardScreen(
  currentUserId: String,
  leaderboardState: UiState<List<WorldLeaderboardEntry>>,
  onRetry: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var selectedCategory by remember { mutableStateOf(LeaderboardCategory.BEST_SCORE) }
  var selectedLeagueFilter by remember { mutableStateOf<LeagueTier?>(null) }

  val entries = (leaderboardState as? UiState.Success)?.data ?: emptyList()
  val sortedEntries =
    remember(entries, selectedCategory, selectedLeagueFilter) {
      entries
        .filter { entry ->
          selectedLeagueFilter == null ||
            LeaguesCatalog.computeLeaderboardRank(entry).tier == selectedLeagueFilter
        }
        .sortedWith(
          compareByDescending<WorldLeaderboardEntry> { it.metricValue(selectedCategory) }
            .thenByDescending { it.bestEndlessScore }
            .thenBy { it.displayName.lowercase() }
        )
    }

  val myRankIndex = remember(sortedEntries, currentUserId) {
    sortedEntries.indexOfFirst { it.userId == currentUserId }
  }
  val myEntry = if (myRankIndex >= 0) sortedEntries[myRankIndex] else entries.firstOrNull { it.userId == currentUserId }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
    ) {
      // Top header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("leaderboard_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.Public,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(26.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.leaderboard_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        IconButton(
          onClick = onRetry,
          modifier = Modifier.testTag("leaderboard_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.menu_retry),
            tint = TextPrimary,
          )
        }
      }

      // Category chips
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        LeaderboardCategory.entries.forEach { category ->
          val isSelected = selectedCategory == category
          Surface(
            color = if (isSelected) category.accent else CardGlass,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .border(
                  1.dp,
                  if (isSelected) category.accent else SurfaceBoardBorder,
                  RoundedCornerShape(14.dp),
                )
                .clickable { selectedCategory = category }
                .testTag("leaderboard_tab_${category.name}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = if (isSelected) NightBgTop else category.accent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(category.labelRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) NightBgTop else TextPrimary,
              )
            }
          }
        }
      }

      // League division filter bar
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val allSelected = selectedLeagueFilter == null
        Surface(
          color = if (allSelected) GoldenAmber else CardGlass,
          shape = RoundedCornerShape(12.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .border(1.dp, if (allSelected) GoldenAmber else SurfaceBoardBorder, RoundedCornerShape(12.dp))
              .clickable { selectedLeagueFilter = null }
              .testTag("leaderboard_league_all"),
        ) {
          Text(
            text = "Todas las ligas",
            style = MaterialTheme.typography.labelLarge,
            color = if (allSelected) NightBgTop else TextPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
        LeagueTier.entries.reversed().forEach { tier ->
          val sel = selectedLeagueFilter == tier
          Surface(
            color = if (sel) tier.primaryColor else CardGlass,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .border(1.dp, if (sel) tier.primaryColor else tier.primaryColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .clickable { selectedLeagueFilter = tier }
                .testTag("leaderboard_league_${tier.name}"),
          ) {
            Text(
              text = tier.displayName,
              style = MaterialTheme.typography.labelLarge,
              color = if (sel) NightBgTop else tier.primaryColor,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Current player rank highlight
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp)
            .border(1.5.dp, selectedCategory.accent.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Text(
              text =
                if (myRankIndex >= 0) stringResource(R.string.leaderboard_your_rank, myRankIndex + 1)
                else stringResource(R.string.leaderboard_unranked),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            if (myEntry != null) {
              val myLeague = LeaguesCatalog.computeLeaderboardRank(myEntry)
              Text(
                text =
                  "${myLeague.fullTitle} (${myLeague.leaguePoints} LP) · Combo x${myEntry.bestCombo}",
                style = MaterialTheme.typography.bodyMedium,
                color = myLeague.tier.primaryColor,
              )
            }
          }
          if (myEntry != null) {
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = myEntry.metricValue(selectedCategory).toString(),
                style = MaterialTheme.typography.displayMedium,
                color = selectedCategory.accent,
              )
              Text(
                text = selectedCategory.unitLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      when (leaderboardState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = selectedCategory.accent)
          }
        }
        is UiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              color = CoralFlame.copy(alpha = 0.16f),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = leaderboardState.message,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        }
        is UiState.Success -> {
          if (sortedEntries.isEmpty()) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.leaderboard_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              itemsIndexed(
                items = sortedEntries,
                key = { _, entry -> entry.userId },
              ) { index, entry ->
                LeaderboardRowCard(
                  rank = index + 1,
                  entry = entry,
                  category = selectedCategory,
                  isCurrentUser = entry.userId == currentUserId,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LeaderboardRowCard(
  rank: Int,
  entry: WorldLeaderboardEntry,
  category: LeaderboardCategory,
  isCurrentUser: Boolean,
) {
  val rankColor =
    when (rank) {
      1 -> GoldenAmber
      2 -> Color(0xFFD6E2FF)
      3 -> Color(0xFFE59A64)
      else -> TextMuted
    }
  val borderColor =
    when {
      isCurrentUser -> category.accent.copy(alpha = 0.85f)
      rank <= 3 -> rankColor.copy(alpha = 0.55f)
      else -> SurfaceBoardBorder.copy(alpha = 0.7f)
    }

  Surface(
    color = if (isCurrentUser) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
        .testTag("leaderboard_row_$rank"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(CircleShape)
            .background(
              if (rank <= 3) rankColor.copy(alpha = 0.22f)
              else NightBgTop.copy(alpha = 0.55f)
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "#$rank",
          style = MaterialTheme.typography.labelLarge,
          color = rankColor,
        )
      }

      val entryLeague = remember(entry) { LeaguesCatalog.computeLeaderboardRank(entry) }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = entry.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Surface(
            color = entryLeague.tier.primaryColor.copy(alpha = 0.2f),
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = entryLeague.fullTitle,
              style = MaterialTheme.typography.labelSmall,
              color = entryLeague.tier.primaryColor,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          if (isCurrentUser) {
            Text(
              text = stringResource(R.string.leaderboard_you_tag),
              style = MaterialTheme.typography.labelSmall,
              color = category.accent,
            )
          }
        }
        Text(
          text =
            "${entryLeague.leaguePoints} LP · Récord ${entry.bestEndlessScore} · Combo x${entry.bestCombo}",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = entry.metricValue(category).toString(),
          style = MaterialTheme.typography.titleLarge,
          color = if (rank == 1) GoldenAmber else category.accent,
        )
        Text(
          text = category.unitLabel,
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
      }
    }
  }
}
