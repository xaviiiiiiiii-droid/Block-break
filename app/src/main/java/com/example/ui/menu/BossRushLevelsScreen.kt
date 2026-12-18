package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomBoss
import com.example.data.PlayerWallet
import com.example.game.BossAttackType
import com.example.game.BossCatalog
import com.example.game.BossDef
import com.example.ui.game.BossAvatarView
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
fun BossRushLevelsScreen(
  wallet: PlayerWallet,
  unlockAllLevels: Boolean,
  bossHpPercent: Int = 100,
  customBosses: List<CustomBoss> = emptyList(),
  onPlayBoss: (BossDef) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val allBosses =
    remember(customBosses) { BossCatalog.allCampaignBosses(customBosses) }
  val builtInBosses = remember(allBosses) { allBosses.filter { !it.isCustom } }
  val extraCustomBosses = remember(allBosses) { allBosses.filter { it.isCustom } }
  val defeatedBuiltInCount =
    remember(builtInBosses, wallet.completedBossIds, wallet.bestBossRound) {
      builtInBosses.count {
        BossCatalog.isBossDefeated(it, wallet.completedBossIds, wallet.bestBossRound.toInt())
      }
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF190B16), NightBgTop, NightBgBottom)))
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
      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("boss_levels_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = CoralFlame,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = "Boss Rush",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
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

      // Campaign Progress Hero Card
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, CoralFlame.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Campaña de Jefes",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Hacé líneas para disparar bloques y vencer cada Boss",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Surface(
              color = CoralFlame.copy(alpha = 0.22f),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "$defeatedBuiltInCount / ${builtInBosses.size}",
                style = MaterialTheme.typography.titleMedium,
                color = CoralFlame,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          LinearProgressIndicator(
            progress = {
              (defeatedBuiltInCount.toFloat() / builtInBosses.size.coerceAtLeast(1)).coerceIn(0f, 1f)
            },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = CoralFlame,
            trackColor = NightBgTop,
            strokeCap = StrokeCap.Round,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Total victorias: ${wallet.bossesDefeated}",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
            if (bossHpPercent != 100) {
              Text(
                text = "Vida global: $bossHpPercent%",
                style = MaterialTheme.typography.labelSmall,
                color = GoldenAmber,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Section: Built-in Campaign (Boss 1..4)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Shield,
          contentDescription = null,
          tint = GoldenAmber,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Niveles de Jefe (Boss 1 – Boss ${builtInBosses.size})",
          style = MaterialTheme.typography.titleMedium,
          color = GoldenAmber,
          fontWeight = FontWeight.Bold,
        )
      }

      builtInBosses.forEach { boss ->
        val defeated =
          BossCatalog.isBossDefeated(boss, wallet.completedBossIds, wallet.bestBossRound.toInt())
        val unlocked =
          BossCatalog.isBossUnlocked(
            boss = boss,
            completedBossIds = wallet.completedBossIds,
            bestBossRound = wallet.bestBossRound.toInt(),
            unlockAll = unlockAllLevels,
          )
        BossStageCard(
          boss = boss,
          scaledHp = ((boss.maxHp * bossHpPercent) / 100).coerceAtLeast(50),
          defeated = defeated,
          unlocked = unlocked,
          onPlay = { onPlayBoss(boss) },
        )
      }

      // Section: Custom Bosses (Owner created in Panel de Reglas -> Crear cosas)
      if (extraCustomBosses.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = RoyalViolet,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Jefes Personalizados (${extraCustomBosses.size})",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalViolet,
            fontWeight = FontWeight.Bold,
          )
        }
        extraCustomBosses.forEach { boss ->
          val defeated =
            BossCatalog.isBossDefeated(boss, wallet.completedBossIds, wallet.bestBossRound.toInt())
          BossStageCard(
            boss = boss,
            scaledHp = ((boss.maxHp * bossHpPercent) / 100).coerceAtLeast(50),
            defeated = defeated,
            unlocked = true,
            onPlay = { onPlayBoss(boss) },
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BossStageCard(
  boss: BossDef,
  scaledHp: Int,
  defeated: Boolean,
  unlocked: Boolean,
  onPlay: () -> Unit,
) {
  val isFinal = boss.isFinalBuiltIn
  val borderColor =
    when {
      !unlocked -> SurfaceBoardBorder
      isFinal -> Color(0xFFFF3B5C)
      defeated -> EmeraldMint
      else -> boss.accentColor
    }

  val cardBg =
    when {
      isFinal && unlocked -> Color(0xFF280D18)
      !unlocked -> CardGlass
      else -> CardGlassElevated
    }

  Surface(
    color = cardBg,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .alpha(if (unlocked) 1f else 0.62f)
        .clip(RoundedCornerShape(22.dp))
        .border(if (isFinal) 2.dp else 1.5.dp, borderColor.copy(alpha = if (unlocked) 0.85f else 0.45f), RoundedCornerShape(22.dp))
        .clickable(enabled = unlocked, onClick = onPlay)
        .testTag("boss_stage_card_${boss.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier.size(68.dp),
          contentAlignment = Alignment.Center,
        ) {
          BossAvatarView(
            style = boss.style,
            accentColor = boss.accentColor,
            faceImageBase64 = boss.faceImageBase64,
            phase = if (isFinal) 1 else 0,
            modifier = Modifier.fillMaxSize(),
          )
          if (!unlocked) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(RoundedCornerShape(16.dp))
                  .background(NightBgTop.copy(alpha = 0.72f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Bloqueado",
                tint = TextMuted,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              color = borderColor.copy(alpha = 0.24f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text =
                  when {
                    isFinal -> "BOSS ${boss.round} · JEFE FINAL"
                    boss.isCustom && boss.visibilityScope == "PERSONAL" -> "BOSS ${boss.round} · SOLO VOS"
                    boss.isCustom -> "BOSS ${boss.round} · PROPIO"
                    else -> "BOSS ${boss.round}"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = borderColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
            if (defeated) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Derrotado",
                tint = EmeraldMint,
                modifier = Modifier.size(16.dp),
              )
            }
          }

          Text(
            text = boss.name,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (unlocked) boss.subtitle
              else "Derrotá a Boss ${boss.round - 1} para desbloquear",
            style = MaterialTheme.typography.bodySmall,
            color = if (unlocked) TextSecondary else TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          color = if (unlocked) borderColor else NightBgTop,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (unlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
              contentDescription = if (unlocked) "Pelear contra ${boss.name}" else "Bloqueado",
              tint = if (unlocked) NightBgTop else TextMuted,
              modifier = Modifier.size(26.dp),
            )
          }
        }
      }

      // Spec pills row
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        BossSpecChip(text = "❤️ $scaledHp HP", color = CoralFlame)
        val atkText =
          when (boss.attackType) {
            BossAttackType.DELETE_BLOCKS -> "💀 Borra ${boss.hazardBlocks} c/${boss.attackInterval} mov"
            BossAttackType.FREEZE_BLOCKS -> "❄️ Congela ${boss.hazardBlocks} c/${boss.attackInterval} mov"
            BossAttackType.SPAWN_BOMBS -> "💣 ${boss.hazardBlocks} bombas c/${boss.attackInterval} mov"
            BossAttackType.SPAWN_STONE -> "🪨 ${boss.hazardBlocks} piedras c/${boss.attackInterval} mov"
            BossAttackType.SPAWN_BLOCKS -> "🧱 +${boss.hazardBlocks} bloques c/${boss.attackInterval} mov"
          }
        BossSpecChip(text = atkText, color = ElectricCyan)
        if (boss.timedAttackIntervalSec > 0) {
          BossSpecChip(
            text = "⏱ c/${boss.timedAttackIntervalSec}s borra ${boss.timedDeleteMin}-${boss.timedDeleteMax}",
            color = Color(0xFF39FF14),
          )
        }
        if (boss.halfHpEnrageEnabled || boss.nearDeathEnrageEnabled) {
          BossSpecChip(
            text = if (boss.halfHpEnrageEnabled && boss.nearDeathEnrageEnabled) "🔥 2 Fases Furia" else "🔥 Furia",
            color = GoldenAmber,
          )
        }
        BossSpecChip(text = "🪙 +${boss.rewardCoins}", color = GoldenAmber)
      }
    }
  }
}

@Composable
private fun BossSpecChip(text: String, color: Color) {
  Surface(
    color = color.copy(alpha = 0.16f),
    shape = RoundedCornerShape(8.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}
