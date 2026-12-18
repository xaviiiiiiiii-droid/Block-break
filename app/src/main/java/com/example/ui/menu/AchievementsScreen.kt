package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomAchievement
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.data.WorldLeaderboardEntry
import com.example.game.AchievementDef
import com.example.game.AchievementsCatalog
import com.example.game.BadgeIconKind
import com.example.game.EmblemShape
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

fun badgeIconVector(kind: BadgeIconKind): ImageVector =
  when (kind) {
    BadgeIconKind.STAR -> Icons.Rounded.Star
    BadgeIconKind.BOLT -> Icons.Rounded.Bolt
    BadgeIconKind.FLAME -> Icons.Rounded.LocalFireDepartment
    BadgeIconKind.CROWN -> Icons.Rounded.WorkspacePremium
    BadgeIconKind.GEM -> Icons.Rounded.Diamond
    BadgeIconKind.SHIELD -> Icons.Rounded.Shield
    BadgeIconKind.TROPHY -> Icons.Rounded.EmojiEvents
    BadgeIconKind.ROCKET -> Icons.Rounded.RocketLaunch
    BadgeIconKind.MEDAL -> Icons.Rounded.MilitaryTech
    BadgeIconKind.SKULL -> Icons.Rounded.Whatshot
    BadgeIconKind.FAVORITE -> Icons.Rounded.Favorite
    BadgeIconKind.AUTO_AWESOME -> Icons.Rounded.AutoAwesome
  }

@Composable
fun EmblemBadgeArtwork(
  def: AchievementDef,
  unlocked: Boolean,
  size: Dp = 52.dp,
  modifier: Modifier = Modifier,
) {
  val primary = def.accentColor
  val secondary = def.secondaryColor
  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height
      val cx = w / 2f
      val cy = h / 2f
      val pad = w * 0.06f
      val r = (minOf(w, h) / 2f) - pad

      val fillBrush =
        if (unlocked) {
          Brush.linearGradient(
            colors = listOf(primary.copy(alpha = 0.38f), secondary.copy(alpha = 0.24f)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
          )
        } else {
          Brush.linearGradient(
            colors = listOf(NightBgTop.copy(alpha = 0.85f), NightBgBottom.copy(alpha = 0.7f)),
          )
        }

      val strokeBrush =
        if (unlocked) {
          Brush.linearGradient(listOf(primary, secondary))
        } else {
          Brush.linearGradient(listOf(SurfaceBoardBorder, SurfaceBoardBorder))
        }
      val strokeStyle = Stroke(width = (w * 0.055f).coerceAtLeast(2f), join = StrokeJoin.Round)

      when (def.emblemShape) {
        EmblemShape.CIRCLE -> {
          drawCircle(brush = fillBrush, radius = r, center = Offset(cx, cy))
          drawCircle(brush = strokeBrush, radius = r, center = Offset(cx, cy), style = strokeStyle)
        }
        EmblemShape.SHIELD -> {
          val path =
            Path().apply {
              moveTo(cx, pad)
              lineTo(w - pad * 1.4f, pad + h * 0.16f)
              lineTo(w - pad * 1.6f, cy + h * 0.12f)
              quadraticTo(w - pad * 2f, h - pad * 2.2f, cx, h - pad)
              quadraticTo(pad * 2f, h - pad * 2.2f, pad * 1.6f, cy + h * 0.12f)
              lineTo(pad * 1.4f, pad + h * 0.16f)
              close()
            }
          drawPath(path = path, brush = fillBrush)
          drawPath(path = path, brush = strokeBrush, style = strokeStyle)
        }
        EmblemShape.DIAMOND -> {
          val path =
            Path().apply {
              moveTo(cx, pad)
              lineTo(w - pad, cy)
              lineTo(cx, h - pad)
              lineTo(pad, cy)
              close()
            }
          drawPath(path = path, brush = fillBrush)
          drawPath(path = path, brush = strokeBrush, style = strokeStyle)
        }
        EmblemShape.HEXAGON -> {
          val path =
            Path().apply {
              for (i in 0 until 6) {
                val angle = (-90.0 + i * 60.0) * PI / 180.0
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
              }
              close()
            }
          drawPath(path = path, brush = fillBrush)
          drawPath(path = path, brush = strokeBrush, style = strokeStyle)
        }
        EmblemShape.STAR_BURST -> {
          val points = 8
          val innerR = r * 0.72f
          val path =
            Path().apply {
              for (i in 0 until points * 2) {
                val angle = (-90.0 + i * (360.0 / (points * 2))) * PI / 180.0
                val rad = if (i % 2 == 0) r else innerR
                val px = cx + (rad * cos(angle)).toFloat()
                val py = cy + (rad * sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
              }
              close()
            }
          drawPath(path = path, brush = fillBrush)
          drawPath(path = path, brush = strokeBrush, style = strokeStyle)
        }
      }
    }
    Icon(
      imageVector = if (unlocked) badgeIconVector(def.iconKind) else Icons.Rounded.Lock,
      contentDescription = def.badgeName,
      tint = if (unlocked) primary else TextMuted,
      modifier = Modifier.size(size * 0.48f),
    )
  }
}

private enum class AchievementFilter(val label: String) {
  ALL("Todos"),
  CLAIMABLE("Por reclamar"),
  UNLOCKED("Desbloqueados"),
}

@Composable
fun AchievementsScreen(
  stats: PlayerStats,
  levels: List<LevelProgress>,
  wallet: PlayerWallet,
  myLeaderboard: WorldLeaderboardEntry?,
  customAchievements: List<CustomAchievement> = emptyList(),
  leaguePoints: Int = 0,
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onClaimAchievement: (achievementId: String, rewardCoins: Int) -> Unit,
  onEquipBadge: (badgeId: String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var selectedFilter by remember { mutableStateOf(AchievementFilter.ALL) }

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(2500L)
      onClearFeedback()
    }
  }

  val allDefs =
    remember(customAchievements) { AchievementsCatalog.allWithCustom(customAchievements) }

  val itemsWithProgress =
    remember(allDefs, stats, levels, wallet, myLeaderboard, leaguePoints) {
      allDefs.map { def ->
        val progress =
          AchievementsCatalog.computeProgress(
            def = def,
            stats = stats,
            levels = levels,
            wallet = wallet,
            myLeaderboard = myLeaderboard,
            leaguePoints = leaguePoints,
          )
        val claimed = def.id in wallet.unlockedAchievementIds
        val readyToClaim = !claimed && progress >= def.targetProgress
        Triple(def, progress, claimed to readyToClaim)
      }
    }

  val claimedCount = itemsWithProgress.count { it.third.first }
  val claimableCount = itemsWithProgress.count { it.third.second }
  val equippedBadge =
    remember(wallet.equippedBadgeId, customAchievements) {
      AchievementsCatalog.findById(wallet.equippedBadgeId, customAchievements)
    }

  val filteredItems =
    remember(itemsWithProgress, selectedFilter) {
      when (selectedFilter) {
        AchievementFilter.ALL -> itemsWithProgress
        AchievementFilter.CLAIMABLE -> itemsWithProgress.filter { it.third.second }
        AchievementFilter.UNLOCKED -> itemsWithProgress.filter { it.third.first }
      }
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("achievements_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.MilitaryTech,
            contentDescription = null,
            tint = GoldenAmber,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = stringResource(R.string.achievements_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.border(1.dp, GoldenAmber.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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

      // Summary & Equipped Badge Banner
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, GoldenAmber.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Logros completados: $claimedCount / ${allDefs.size}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              Text(
                text =
                  if (equippedBadge != null) "Insignia activa: ${equippedBadge.badgeName} (${equippedBadge.tier.label})"
                  else "Desbloquea un logro para equipar tu insignia",
                style = MaterialTheme.typography.bodyMedium,
                color = equippedBadge?.accentColor ?: TextSecondary,
              )
            }
            if (equippedBadge != null) {
              EmblemBadgeArtwork(
                def = equippedBadge,
                unlocked = true,
                size = 50.dp,
              )
            }
          }
          LinearProgressIndicator(
            progress = { (claimedCount.toFloat() / allDefs.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = GoldenAmber,
            trackColor = NightBgTop,
            strokeCap = StrokeCap.Round,
          )
        }
      }

      // Filter Chips
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AchievementFilter.entries.forEach { filter ->
          val active = selectedFilter == filter
          val countSuffix =
            when (filter) {
              AchievementFilter.ALL -> " (${itemsWithProgress.size})"
              AchievementFilter.CLAIMABLE -> if (claimableCount > 0) " ($claimableCount)" else ""
              AchievementFilter.UNLOCKED -> " ($claimedCount)"
            }
          Surface(
            color = if (active) ElectricCyan else CardGlass,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                  1.dp,
                  if (active) ElectricCyan else SurfaceBoardBorder,
                  RoundedCornerShape(14.dp),
                )
                .clickable { selectedFilter = filter }
                .testTag("achievements_filter_${filter.name}"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
              Text(
                text = filter.label + countSuffix,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) NightBgTop else TextPrimary,
              )
            }
          }
        }
      }

      if (filteredItems.isEmpty()) {
        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MilitaryTech,
              contentDescription = null,
              tint = TextMuted,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "No hay logros en esta categoría todavía.",
              style = MaterialTheme.typography.bodyLarge,
              color = TextSecondary,
            )
          }
        }
      } else {
        filteredItems.forEach { (def, progress, state) ->
          val (isClaimed, isReadyToClaim) = state
          val isEquipped = wallet.equippedBadgeId == def.id
          AchievementCard(
            def = def,
            progress = progress,
            isClaimed = isClaimed,
            isReadyToClaim = isReadyToClaim,
            isEquipped = isEquipped,
            onClaim = { onClaimAchievement(def.id, def.rewardCoins) },
            onEquip = { onEquipBadge(def.id) },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun AchievementCard(
  def: AchievementDef,
  progress: Int,
  isClaimed: Boolean,
  isReadyToClaim: Boolean,
  isEquipped: Boolean,
  onClaim: () -> Unit,
  onEquip: () -> Unit,
) {
  val accent = def.accentColor
  val clamped = progress.coerceIn(0, def.targetProgress)
  val borderColor =
    when {
      isEquipped -> EmeraldMint
      isReadyToClaim -> GoldenAmber
      isClaimed -> accent.copy(alpha = 0.7f)
      else -> SurfaceBoardBorder.copy(alpha = 0.8f)
    }

  Surface(
    color = if (isClaimed || isReadyToClaim) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
        .testTag("achievement_card_${def.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        EmblemBadgeArtwork(
          def = def,
          unlocked = isClaimed || isReadyToClaim,
          size = 54.dp,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = def.title,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              color = accent.copy(alpha = 0.2f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "${def.tier.label} · ${def.badgeName}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
          Text(
            text = def.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Progress Bar
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Progreso: $clamped / ${def.targetProgress}",
            style = MaterialTheme.typography.labelSmall,
            color = if (clamped >= def.targetProgress) EmeraldMint else TextSecondary,
          )
          Text(
            text = "Premio: +${def.rewardCoins} monedas",
            style = MaterialTheme.typography.labelSmall,
            color = GoldenAmber,
          )
        }
        LinearProgressIndicator(
          progress = { (clamped.toFloat() / def.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
          color = if (isClaimed || isReadyToClaim) accent else ElectricCyan,
          trackColor = NightBgTop,
          strokeCap = StrokeCap.Round,
        )
      }

      // Action button
      when {
        isReadyToClaim -> {
          Button(
            onClick = onClaim,
            colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_achievement_${def.id}"),
          ) {
            Icon(imageVector = Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Reclamar insignia +${def.rewardCoins} monedas",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
        isEquipped -> {
          Surface(
            color = EmeraldMint.copy(alpha = 0.18f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Insignia equipada en tu perfil",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldMint,
              )
            }
          }
        }
        isClaimed -> {
          OutlinedButton(
            onClick = onEquip,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("equip_badge_${def.id}"),
          ) {
            Text(
              text = "Equipar insignia \"${def.badgeName}\"",
              style = MaterialTheme.typography.labelLarge,
              color = RoyalViolet,
            )
          }
        }
      }
    }
  }
}
