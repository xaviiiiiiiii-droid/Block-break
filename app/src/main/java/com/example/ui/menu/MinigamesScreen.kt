package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.South
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomGameMode
import com.example.data.PlayerWallet
import com.example.game.parseHexColor
import com.example.ui.game.MinigameType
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MinigamesScreen(
  wallet: PlayerWallet,
  blitzDurationSec: Int = 60,
  customGameModes: List<CustomGameMode> = emptyList(),
  onStartBossRush: () -> Unit,
  onStartMinigame: (MinigameType) -> Unit,
  onStartCustomGameMode: (CustomGameMode) -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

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
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("minigames_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = GoldenAmber,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = stringResource(R.string.minigames_title),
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

      // Summary stats card
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          MiniStat(label = "Jugados", value = wallet.minigamesPlayed.toString(), color = ElectricCyan)
          MiniStat(label = "Jefes", value = wallet.bossesDefeated.toString(), color = CoralFlame)
          MiniStat(label = "Cofres", value = wallet.chestsOpened.toString(), color = GoldenAmber)
        }
      }

      // Owner-created custom game modes (Global or Personal)
      customGameModes.forEach { mode ->
        val modeId = mode.modeId.ifBlank { mode.id }
        val accent = parseHexColor(mode.accentHex, RulesCrimsonBright)
        val specs = buildList {
          add("${mode.boardSize}×${mode.boardSize}")
          if (mode.gravityEnabled) add("Gravedad")
          if (mode.allowRotation) add("Rotación 90°")
          if (mode.bombsEnabled) add("Bombas")
          if (mode.scoreMultiplier > 1) add("×${mode.scoreMultiplier} pts")
          if (mode.timeLimitSec > 0) add("${mode.timeLimitSec}s")
        }.joinToString(" · ")
        MinigameCard(
          title = mode.name.ifBlank { "Modo Propio" },
          description = mode.subtitle.ifBlank { "Modo especial creado en Panel de reglas" },
          statBadge = specs,
          tagBadge = if (mode.visibilityScope == "PERSONAL") "SOLO VOS" else "MODO PROPIO",
          icon = Icons.Rounded.AutoAwesome,
          accentColor = accent,
          tag = "custom_mode_card_$modeId",
          onClick = { onStartCustomGameMode(mode) },
        )
      }

      // Featured: Modo Jefe (Boss Rush) — now inside Minigames!
      MinigameCard(
        title = stringResource(R.string.menu_boss_rush),
        description = stringResource(R.string.menu_boss_rush_subtitle),
        statBadge =
          if (wallet.bestBossRound > 0 || wallet.bossesDefeated > 0) {
            "Récord: Ronda ${wallet.bestBossRound} · ${wallet.bossesDefeated} vencidos"
          } else {
            "¡Dispara bloques a jefes épicos!"
          },
        tagBadge = "DESTACADO",
        icon = Icons.Rounded.Shield,
        accentColor = CoralFlame,
        tag = "minigame_boss_rush_button",
        onClick = onStartBossRush,
      )

      // NEW 1: Desactivar Bombas
      MinigameCard(
        title = stringResource(R.string.minigame_bombs_title),
        description = stringResource(R.string.minigame_bombs_desc),
        statBadge = "Récord Bombas: ${wallet.bestBombDefusalScore} pts",
        tagBadge = "NUEVO",
        icon = Icons.Rounded.LocalFireDepartment,
        accentColor = Color(0xFFFF6B4A),
        tag = "minigame_bombs_button",
        onClick = { onStartMinigame(MinigameType.BOMB_DEFUSAL) },
      )

      // NEW 2: Gravedad Loca
      MinigameCard(
        title = stringResource(R.string.minigame_gravity_title),
        description = stringResource(R.string.minigame_gravity_desc),
        statBadge = "Récord Gravedad: ${wallet.bestGravityScore} pts",
        tagBadge = "NUEVO",
        icon = Icons.Rounded.South,
        accentColor = ElectricCyan,
        tag = "minigame_gravity_button",
        onClick = { onStartMinigame(MinigameType.GRAVITY_DROP) },
      )

      // NEW 2b: Gravedad Cambiante
      MinigameCard(
        title = stringResource(R.string.minigame_shifting_gravity_title),
        description = stringResource(R.string.minigame_shifting_gravity_desc),
        statBadge = "Gira ↓ ← ↑ → cada 5 jugadas",
        tagBadge = "NUEVO",
        icon = Icons.Rounded.Sync,
        accentColor = RoyalViolet,
        tag = "minigame_shifting_gravity_button",
        onClick = { onStartMinigame(MinigameType.SHIFTING_GRAVITY) },
      )

      // NEW 3: Caos Gigante 10x10
      MinigameCard(
        title = stringResource(R.string.minigame_chaos_title),
        description = stringResource(R.string.minigame_chaos_desc),
        statBadge = "Récord 10×10: ${wallet.bestChaosScore} pts · ×2",
        tagBadge = "NUEVO",
        icon = Icons.Rounded.AutoAwesome,
        accentColor = EmeraldMint,
        tag = "minigame_chaos_button",
        onClick = { onStartMinigame(MinigameType.MEGA_CHAOS) },
      )

      MinigameCard(
        title = "${stringResource(R.string.minigame_blitz_title)} (${blitzDurationSec}s)",
        description = stringResource(R.string.minigame_blitz_desc),
        statBadge = "Récord: ${wallet.bestBlitzScore} pts",
        icon = Icons.Rounded.Timer,
        accentColor = CoralFlame,
        tag = "minigame_blitz_button",
        onClick = { onStartMinigame(MinigameType.BLITZ_60) },
      )

      MinigameCard(
        title = stringResource(R.string.minigame_gems_title),
        description = stringResource(R.string.minigame_gems_desc),
        statBadge = "Victorias: ${wallet.gemRushWins}",
        icon = Icons.Rounded.Diamond,
        accentColor = GoldenAmber,
        tag = "minigame_gems_button",
        onClick = { onStartMinigame(MinigameType.GEM_HUNTER) },
      )

      MinigameCard(
        title = stringResource(R.string.minigame_mini6_title),
        description = stringResource(R.string.minigame_mini6_desc),
        statBadge = "Récord 6×6: ${wallet.bestComboModeScore} pts",
        icon = Icons.Rounded.GridOn,
        accentColor = RoyalViolet,
        tag = "minigame_mini6_button",
        onClick = { onStartMinigame(MinigameType.MINI_6X6) },
      )

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = MaterialTheme.typography.titleLarge, color = color)
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
  }
}

@Composable
private fun MinigameCard(
  title: String,
  description: String,
  statBadge: String,
  icon: ImageVector,
  accentColor: Color,
  tag: String,
  tagBadge: String? = null,
  onClick: () -> Unit,
) {
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(24.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .border(1.5.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        .clickable(onClick = onClick)
        .testTag(tag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = accentColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.padding(14.dp).size(30.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (tagBadge != null) {
            Surface(
              color = accentColor,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = tagBadge,
                style = MaterialTheme.typography.labelSmall,
                color = NightBgTop,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Surface(
          color = accentColor.copy(alpha = 0.16f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = statBadge,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Surface(
        color = accentColor,
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = "Jugar",
          tint = NightBgTop,
          modifier = Modifier.padding(10.dp).size(24.dp),
        )
      }
    }
  }
}
