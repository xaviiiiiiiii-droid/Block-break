package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.CustomRank
import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.data.WorldLeaderboardEntry
import com.example.game.LeagueRankInfo
import com.example.game.LeagueTier
import com.example.game.LeaguesCatalog
import com.example.game.RankTierDef
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun LeagueAvatarFrame(
  displayName: String,
  tier: LeagueTier,
  size: Dp = 48.dp,
  modifier: Modifier = Modifier,
) {
  LeagueAvatarFrame(
    displayName = displayName,
    primaryColor = tier.primaryColor,
    secondaryColor = tier.secondaryColor,
    size = size,
    modifier = modifier,
  )
}

@Composable
fun LeagueAvatarFrame(
  displayName: String,
  primaryColor: Color,
  secondaryColor: Color,
  size: Dp = 48.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)))
        .padding(3.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .clip(CircleShape)
          .background(Brush.linearGradient(listOf(NightBgTop, secondaryColor.copy(alpha = 0.65f))))
          .border(1.dp, primaryColor.copy(alpha = 0.8f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = displayName.firstOrNull()?.uppercase() ?: "J",
        style = if (size >= 60.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
        color = primaryColor,
      )
    }
  }
}

@Composable
fun LeaguesScreen(
  displayName: String,
  stats: PlayerStats,
  wallet: PlayerWallet,
  myLeaderboard: WorldLeaderboardEntry?,
  customRanks: List<CustomRank> = emptyList(),
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onClaimLeagueReward: (leagueId: String, rewardCoins: Int) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(2500L)
      onClearFeedback()
    }
  }

  val allTiers: List<RankTierDef> =
    remember(customRanks) { LeaguesCatalog.combineTiers(customRanks) }
  val rankInfo: LeagueRankInfo =
    remember(stats, wallet, myLeaderboard, customRanks) {
      LeaguesCatalog.computePlayerRank(stats, wallet, myLeaderboard, customRanks)
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 580.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("leagues_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = rankInfo.tierDef.primaryColor,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = stringResource(R.string.leagues_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.border(1.dp, GoldenAmber.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MonetizationOn,
              contentDescription = null,
              tint = GoldenAmber,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = wallet.coins.toString(),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
        }
      }

      if (feedbackMessage != null) {
        Surface(
          color = EmeraldMint.copy(alpha = 0.18f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = feedbackMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = EmeraldMint,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      // Hero Rank Showcase Card
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(2.dp, rankInfo.tierDef.primaryColor.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
            .testTag("league_current_rank_card"),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            LeagueAvatarFrame(
              displayName = displayName,
              primaryColor = rankInfo.tierDef.primaryColor,
              secondaryColor = rankInfo.tierDef.secondaryColor,
              size = 66.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "TU DIVISIÓN ACTUAL",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
              Text(
                text = rankInfo.fullTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = rankInfo.tierDef.primaryColor,
                modifier = Modifier.testTag("league_current_title"),
              )
              Text(
                text = "${rankInfo.leaguePoints} LP · ${rankInfo.tierDef.tagline}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }

          LinearProgressIndicator(
            progress = { rankInfo.progressToNext },
            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
            color = rankInfo.tierDef.primaryColor,
            trackColor = NightBgTop,
            strokeCap = StrokeCap.Round,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                if (rankInfo.nextRankLabel != null) {
                  "Siguiente ascenso: ${rankInfo.nextRankLabel}"
                } else {
                  "¡Rango máximo alcanzado!"
                },
              style = MaterialTheme.typography.labelLarge,
              color = TextPrimary,
            )
            if (rankInfo.nextRankLabel != null) {
              Text(
                text = "Faltan ${rankInfo.lpToNextRank} LP",
                style = MaterialTheme.typography.labelLarge,
                color = rankInfo.tierDef.primaryColor,
              )
            }
          }
        }
      }

      // How LP works card
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(18.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "¿Cómo ganar Puntos de Liga (LP)?",
            style = MaterialTheme.typography.titleMedium,
            color = ElectricCyan,
          )
          Text(
            text = "• Supera tu récord en Modo Normal (+1 LP cada 3 pts)\n• Completa líneas (+2 LP por línea) y combos (+40 LP por combo máx)\n• Derrota Jefes en Boss Rush (+180 LP por jefe) y juega Minijuegos (+15 LP)",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      Text(
        text = "Todas las Ligas y Premios de Ascenso",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )

      allTiers.forEach { tier ->
        val reached = rankInfo.leaguePoints >= tier.minLp
        val isCurrent = rankInfo.tierDef.id == tier.id
        val claimed = tier.id in wallet.unlockedAchievementIds
        val borderColor =
          when {
            isCurrent -> tier.primaryColor
            reached && !claimed -> GoldenAmber
            reached -> tier.primaryColor.copy(alpha = 0.45f)
            else -> SurfaceBoardBorder.copy(alpha = 0.65f)
          }

        Surface(
          color = if (isCurrent) CardGlassElevated else CardGlass,
          shape = RoundedCornerShape(20.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(if (isCurrent) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(20.dp))
              .testTag("league_tier_card_${tier.id}"),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = tier.primaryColor.copy(alpha = if (reached) 0.22f else 0.1f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp).border(1.5.dp, tier.primaryColor.copy(alpha = if (reached) 0.8f else 0.3f), RoundedCornerShape(14.dp)),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  Icon(
                    imageVector = if (reached) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (reached) tier.primaryColor else TextMuted,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }

              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = tier.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (reached) tier.primaryColor else TextPrimary,
                  )
                  if (tier.isCustom) {
                    Surface(
                      color = tier.secondaryColor.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(6.dp),
                    ) {
                      Text(
                        text = if (tier.visibilityScope == "PERSONAL") "PERSONAL" else "CUSTOM",
                        style = MaterialTheme.typography.labelSmall,
                        color = tier.primaryColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  if (isCurrent) {
                    Surface(
                      color = tier.primaryColor,
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = "ACTUAL · ${rankInfo.divisionLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NightBgTop,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                Text(
                  text =
                    if (tier.nextTierLp != null) {
                      "Divisiones III · II · I  (${tier.minLp} - ${tier.nextTierLp - 1} LP)"
                    } else {
                      "División Leyenda ★  (${tier.minLp}+ LP)"
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MonetizationOn,
                  contentDescription = null,
                  tint = GoldenAmber,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Premio de ascenso: +${tier.rewardCoins} monedas + Marco ${tier.displayName}",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldenAmber,
                )
              }
            }

            when {
              reached && !claimed -> {
                Button(
                  onClick = { onClaimLeagueReward(tier.id, tier.rewardCoins) },
                  colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_league_${tier.id}"),
                ) {
                  Icon(imageVector = Icons.Rounded.MonetizationOn, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Reclamar +${tier.rewardCoins} monedas", style = MaterialTheme.typography.labelLarge)
                }
              }
              claimed -> {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldMint,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Premio reclamado · Marco desbloqueado",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldMint,
                  )
                }
              }
              else -> {
                Text(
                  text = "Alcanza ${tier.minLp} LP para desbloquear esta liga",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextMuted,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
