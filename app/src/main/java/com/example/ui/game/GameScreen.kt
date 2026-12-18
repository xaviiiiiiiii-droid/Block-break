package com.example.ui.game

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.South
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ActiveBlockSkin
import com.example.game.ActiveBoardBackground
import com.example.game.BlockBlastEngine
import com.example.game.BlockShape
import com.example.game.BlockShapesCatalog
import com.example.game.BoardBackgroundStyle
import com.example.game.CustomLevelGoalTemplate
import com.example.game.CustomLevelMode
import com.example.game.ExplosionEffectStyle
import com.example.game.LevelGoalType
import com.example.game.NormalLevelsCatalog
import com.example.game.TrailStyle
import com.example.game.TrayPiece
import com.example.share.RecordCardSharer
import com.example.ui.theme.BlockPalettes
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
private fun triggerLineClearVibration(context: Context, linesCleared: Int, combo: Int) {
  try {
    val vibrator =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
      } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      } ?: return
    if (!vibrator.hasVibrator()) return

    val intensityBoost = ((linesCleared - 1).coerceAtLeast(0) * 35 + (combo - 1).coerceAtLeast(0) * 20)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val amplitude = (170 + intensityBoost).coerceIn(140, 255)
      if (linesCleared >= 2 || combo >= 2) {
        val timings = longArrayOf(0, 48, 36, 78)
        val amplitudes = intArrayOf(0, (amplitude * 0.75f).toInt(), 0, amplitude)
        vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
      } else {
        vibrator.vibrate(VibrationEffect.createOneShot(58L, amplitude))
      }
    } else {
      vibrator.vibrate(if (linesCleared >= 2) 110L else 55L)
    }
  } catch (_: Throwable) {
    // Ignore on devices/emulators without vibrator hardware
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GameScreen(
  uiState: GameUiState,
  playerName: String,
  activeSkin: ActiveBlockSkin,
  activeBackground: ActiveBoardBackground,
  activeEffect: ExplosionEffectStyle,
  activeTrail: TrailStyle = TrailStyle.NONE,
  activeEffectPrimaryColor: Color? = null,
  activeEffectSecondaryColor: Color? = null,
  activeTrailPrimaryColor: Color? = null,
  activeTrailSecondaryColor: Color? = null,
  isAdmin: Boolean,
  hapticsEnabled: Boolean,
  onGrabBlockSound: () -> Unit,
  onLineClearSound: (comboCount: Int) -> Unit,
  onGameOverSound: () -> Unit,
  onBossScreamSound: (presetId: String, customAudioUri: String) -> Unit = { _, _ -> },
  onSelectPiece: (Long?) -> Unit,
  onRotatePiece: (Long) -> Unit = {},
  onPlacePiece: (pieceUid: Long, row: Int, col: Int) -> Boolean,
  onRestart: () -> Unit,
  onNextLevel: (nextLevelNumber: Int) -> Unit,
  onNextBoss: () -> Unit = {},
  onSetAdminMultiplier: (Int) -> Unit,
  onSetTrayShape: (slotIndex: Int, shape: BlockShape) -> Unit,
  onSetTrayAllThree: (BlockShape, BlockShape, BlockShape, Boolean) -> Unit = { _, _, _, _ -> },
  onSetWeightedPool: (Map<String, Int>) -> Unit = {},
  onClearPieceOverrides: () -> Unit = {},
  onToggleGodMode: (Boolean) -> Unit = {},
  onToggleLiveGravity: (Boolean) -> Unit = {},
  onAdminSetCombo: (Int) -> Unit = {},
  onAdminAddPoints: (Int) -> Unit,
  onAdminSpawnGold: () -> Unit = {},
  onAdminMeltIce: () -> Unit = {},
  onAdminInstantChest: () -> Unit = {},
  onAdminRescueDotTray: () -> Unit = {},
  onAdminRefreshTray: () -> Unit = {},
  onAdminClearBoard: () -> Unit,
  onAdminCompleteLevel: () -> Unit,
  onAdminDamageBoss: () -> Unit = {},
  onAdminDefuseBombs: () -> Unit = {},
  onAdminAddBlitzTime: () -> Unit = {},
  onExitToMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onExitToMenu() }

  val gridSize = uiState.board.size.coerceAtLeast(1)
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val density = LocalDensity.current
  val fingerLiftPx = with(density) { 68.dp.toPx() }

  var arenaCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
  var boardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
  var bossTargetCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

  var draggingPiece by remember { mutableStateOf<TrayPiece?>(null) }
  var dragRootOffset by remember { mutableStateOf(Offset.Zero) }
  val dragTrailPoints = remember { mutableStateListOf<Offset>() }
  var hoverAnchor by remember { mutableStateOf<Pair<Int, Int>?>(null) }
  var showAdminSheet by remember { mutableStateOf(false) }
  var selectedAdminSlot by remember { mutableIntStateOf(0) }

  val shakeX = remember { Animatable(0f) }
  val shakeY = remember { Animatable(0f) }
  val boardScale = remember { Animatable(1f) }
  val scorePopProgress = remember { Animatable(1f) }

  var showCallout by remember { mutableStateOf(false) }
  LaunchedEffect(uiState.calloutKey) {
    if (uiState.calloutKey > 0 && uiState.calloutText != null) {
      showCallout = true
      delay(1150L)
      showCallout = false
    }
  }

  LaunchedEffect(uiState.blastAnimKey) {
    if (uiState.blastAnimKey > 0) {
      onLineClearSound(uiState.comboCount)
      if (hapticsEnabled) {
        triggerLineClearVibration(context, uiState.lastClearCount, uiState.comboCount)
      }
      val baseAmpDp =
        (6f + (uiState.lastClearCount - 1).coerceAtLeast(0) * 4.5f +
            (uiState.comboCount - 1).coerceAtLeast(0) * 2f)
          .coerceAtMost(18f)
      val ampPx = with(density) { baseAmpDp.dp.toPx() }

      launch {
        val pattern =
          listOf(
            1.0f to -0.65f,
            -0.9f to 0.75f,
            0.72f to 0.45f,
            -0.55f to -0.45f,
            0.35f to 0.28f,
            -0.18f to -0.15f,
            0f to 0f,
          )
        for ((fx, fy) in pattern) {
          launch { shakeX.animateTo(ampPx * fx, animationSpec = tween(durationMillis = 38)) }
          shakeY.animateTo(ampPx * fy, animationSpec = tween(durationMillis = 38))
        }
      }
      launch {
        boardScale.snapTo(1f)
        boardScale.animateTo(1.038f, animationSpec = tween(durationMillis = 70))
        boardScale.animateTo(
          1f,
          animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
        )
      }
      launch {
        scorePopProgress.snapTo(0f)
        scorePopProgress.animateTo(1f, animationSpec = tween(durationMillis = 760))
      }
    }
  }

  LaunchedEffect(uiState.bossScreamAnimKey) {
    if (uiState.bossScreamAnimKey > 0) {
      val finalPhase = uiState.bossPhase >= 2
      onBossScreamSound(uiState.lastBossScreamPreset, uiState.lastBossScreamAudioUri)
      if (hapticsEnabled) {
        triggerLineClearVibration(context, if (finalPhase) 5 else 3, if (finalPhase) 5 else 3)
      }
      val ampPx = with(density) { (if (finalPhase) 18f else 13f).dp.toPx() }
      val pattern =
        listOf(
          1.0f to -0.8f,
          -1.0f to 0.8f,
          0.9f to 0.6f,
          -0.8f to -0.6f,
          0.6f to -0.5f,
          -0.5f to 0.4f,
          0.3f to 0.2f,
          0f to 0f,
        )
      for ((fx, fy) in pattern) {
        launch { shakeX.animateTo(ampPx * fx, animationSpec = tween(durationMillis = 48)) }
        shakeY.animateTo(ampPx * fy, animationSpec = tween(durationMillis = 48))
      }
    }
  }

  LaunchedEffect(uiState.gameStatus) {
    if (uiState.gameStatus == GameStatus.GAME_OVER) {
      onGameOverSound()
    }
  }

  val animatedScore by
    animateIntAsState(
      targetValue = uiState.currentScore,
      animationSpec = tween(durationMillis = 260),
      label = "current_score_anim",
    )
  val animatedBest by
    animateIntAsState(
      targetValue = uiState.bestScore,
      animationSpec = tween(durationMillis = 260),
      label = "game_best_score_anim",
    )

  fun computeHoverAnchor(piece: TrayPiece, pointerRoot: Offset): Pair<Int, Int>? {
    val coords = boardCoords ?: return null
    if (!coords.isAttached) return null
    val bounds = coords.boundsInRoot()
    val paddingPx = with(density) { 8.dp.toPx() }
    val innerLeft = bounds.left + paddingPx
    val innerTop = bounds.top + paddingPx
    val innerWidth = (bounds.width - paddingPx * 2f).coerceAtLeast(1f)
    val cellPx = innerWidth / gridSize

    val pieceCenterRoot = Offset(pointerRoot.x, pointerRoot.y - fingerLiftPx)
    val pieceWidthPx = piece.shape.cols * cellPx
    val pieceHeightPx = piece.shape.rows * cellPx
    val pieceTopLeftX = pieceCenterRoot.x - pieceWidthPx / 2f
    val pieceTopLeftY = pieceCenterRoot.y - pieceHeightPx / 2f

    val col = ((pieceTopLeftX - innerLeft) / cellPx).roundToInt()
    val row = ((pieceTopLeftY - innerTop) / cellPx).roundToInt()

    return if (BlockBlastEngine.canPlace(uiState.board, piece.shape, row, col)) {
      row to col
    } else {
      null
    }
  }

  // Compute preview cells and potential line clears when hovering a valid anchor
  val previewCells =
    remember(draggingPiece, hoverAnchor) {
      val piece = draggingPiece
      val anchor = hoverAnchor
      if (piece != null && anchor != null) {
        piece.shape.offsets.map { (anchor.first + it.row) to (anchor.second + it.col) }.toSet()
      } else {
        emptySet()
      }
    }

  val (previewClearRows, previewClearCols) =
    remember(uiState.board, draggingPiece, hoverAnchor) {
      val piece = draggingPiece
      val anchor = hoverAnchor
      if (piece != null && anchor != null) {
        BlockBlastEngine.previewClears(uiState.board, piece.shape, anchor.first, anchor.second)
      } else {
        emptySet<Int>() to emptySet()
      }
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .onGloballyPositioned { arenaCoords = it },
    contentAlignment = Alignment.TopCenter,
  ) {
    BoardBackgroundView(
      background = activeBackground,
      modifier = Modifier.fillMaxSize(),
    )
    Column(
      modifier =
        Modifier.fillMaxSize()
          .safeDrawingPadding()
          .widthIn(max = 560.dp)
          .graphicsLayer {
            translationX = shakeX.value
            translationY = shakeY.value
          }
          .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // 1. Top Navigation & Mode Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onExitToMenu,
          modifier = Modifier.testTag("game_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.game_back),
            tint = TextPrimary,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          val modeTitle =
            when (val m = uiState.mode) {
              GameMode.Endless -> stringResource(R.string.menu_normal_mode)
              is GameMode.NormalLevel -> stringResource(R.string.menu_level_card_title, m.levelNumber)
              is GameMode.Minigame ->
                when (m.type) {
                  MinigameType.BLITZ_60 -> stringResource(R.string.minigame_blitz_title)
                  MinigameType.GEM_HUNTER -> stringResource(R.string.minigame_gems_title)
                  MinigameType.MINI_6X6 -> stringResource(R.string.minigame_mini6_title)
                  MinigameType.BOMB_DEFUSAL -> stringResource(R.string.minigame_bombs_title)
                  MinigameType.GRAVITY_DROP -> stringResource(R.string.minigame_gravity_title)
                  MinigameType.SHIFTING_GRAVITY -> stringResource(R.string.minigame_shifting_gravity_title)
                  MinigameType.MEGA_CHAOS -> stringResource(R.string.minigame_chaos_title)
                }
              GameMode.BossRush -> stringResource(R.string.menu_boss_rush)
              is GameMode.CustomLevelPlay -> m.level.name
              is GameMode.CustomModePlay -> m.customMode.name.ifBlank { "Modo Propio" }
              is GameMode.CustomMatchPlay -> m.spec.title.ifBlank { "Partida Personalizada" }
            }
          Text(
            text = modeTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (uiState.levelDef != null) {
              Text(
                text = uiState.levelDef.title,
                style = MaterialTheme.typography.bodyMedium,
                color = ElectricCyan,
              )
            } else if (uiState.customLevel != null) {
              Text(
                text = CustomLevelMode.fromId(uiState.customLevel.mode).displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (uiState.customLevel.limitedTime) GoldenAmber else ElectricCyan,
              )
            } else if (uiState.activeDifficultyName != "Normal") {
              Text(
                text = "Dificultad: ${uiState.activeDifficultyName}",
                style = MaterialTheme.typography.bodyMedium,
                color = GoldenAmber,
              )
            }
            if (uiState.adminMultiplier > 1) {
              Surface(
                color = RoyalViolet,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = "x${uiState.adminMultiplier}",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            if (uiState.eventScoreMultiplier > 1 || uiState.activeCoinMultiplier > 1) {
              Surface(
                color = GoldenAmber.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text =
                    buildString {
                      if (uiState.eventScoreMultiplier > 1) append("Pts x${uiState.eventScoreMultiplier}")
                      if (uiState.eventScoreMultiplier > 1 && uiState.activeCoinMultiplier > 1) append(" · ")
                      if (uiState.activeCoinMultiplier > 1) append("Mon x${uiState.activeCoinMultiplier}")
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldenAmber,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (isAdmin) {
            IconButton(
              onClick = { showAdminSheet = true },
              modifier = Modifier.testTag("in_game_admin_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = stringResource(R.string.game_admin_button),
                tint = RoyalViolet,
              )
            }
          }
          IconButton(
            onClick = onRestart,
            modifier = Modifier.testTag("game_restart_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.game_restart),
              tint = TextPrimary,
            )
          }
        }
      }

      // 2. Score Counters (Current Score + Best Score) & Level Objective
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Current Score Card
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier.weight(1f)
                .border(1.5.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.game_current_score),
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
              )
              Text(
                text = animatedScore.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                modifier = Modifier.testTag("game_current_score_text"),
              )
            }
          }

          // Best Score Card
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier.weight(1f)
                .border(1.5.dp, GoldenAmber.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.EmojiEvents,
                  contentDescription = null,
                  tint = GoldenAmber,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = stringResource(R.string.game_best_score),
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldenAmber,
                )
              }
              Text(
                text = animatedBest.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                modifier = Modifier.testTag("game_best_score_text"),
              )
            }
          }
        }

        // Active Modifiers & Rules Strip (Admin modifiers + Owner-configured active rules)
        val hasRulePills =
          uiState.allowPieceRotation ||
            uiState.activeRules.globalGravityEnabled ||
            uiState.activeRules.autoRescueEnabled ||
            uiState.activeRules.keepComboOnNoClear
        val hasAdminPills =
          isAdmin &&
            (uiState.godModeEnabled ||
              uiState.liveGravityEnabled ||
              uiState.autoRepeatTrayShapes != null ||
              uiState.weightedSpawnConfig.isNotEmpty())
        if (hasRulePills || hasAdminPills) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (uiState.allowPieceRotation) {
              Surface(color = ElectricCyan.copy(alpha = 0.22f), shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "ROTACIÓN 90°",
                  style = MaterialTheme.typography.labelSmall,
                  color = ElectricCyan,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (uiState.activeRules.globalGravityEnabled && !uiState.liveGravityEnabled) {
              Surface(color = ElectricCyan.copy(alpha = 0.22f), shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "GRAVEDAD",
                  style = MaterialTheme.typography.labelSmall,
                  color = ElectricCyan,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (uiState.activeRules.keepComboOnNoClear) {
              Surface(color = CoralFlame.copy(alpha = 0.25f), shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "COMBO FIJO",
                  style = MaterialTheme.typography.labelSmall,
                  color = CoralFlame,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (uiState.activeRules.autoRescueEnabled && !uiState.godModeEnabled) {
              Surface(color = EmeraldMint.copy(alpha = 0.24f), shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "AUTO-RESCATE",
                  style = MaterialTheme.typography.labelSmall,
                  color = EmeraldMint,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (isAdmin && uiState.godModeEnabled) {
              Surface(color = GoldenAmber, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "MODO DIOS",
                  style = MaterialTheme.typography.labelSmall,
                  color = NightBgTop,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (isAdmin && uiState.liveGravityEnabled) {
              Surface(color = ElectricCyan, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "GRAVEDAD ON",
                  style = MaterialTheme.typography.labelSmall,
                  color = NightBgTop,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (isAdmin && uiState.autoRepeatTrayShapes != null) {
              Surface(color = EmeraldMint, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "AUTO 3 FIJO",
                  style = MaterialTheme.typography.labelSmall,
                  color = NightBgTop,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (isAdmin && uiState.weightedSpawnConfig.isNotEmpty()) {
              Surface(color = RoyalViolet, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "RANDOM % (${uiState.weightedSpawnConfig.size})",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }

        // Level goal bar, Boss Rush HUD or Combo badge row
        val levelDef = uiState.levelDef
        if (uiState.mode == GameMode.BossRush) {
          BossArenaHud(
            uiState = uiState,
            onBossAvatarPositioned = { bossTargetCoords = it },
          )
          if (uiState.comboCount >= 2) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              ComboPill(combo = uiState.comboCount)
            }
          }
        } else if (levelDef != null) {
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (levelDef.goalType == LevelGoalType.GEMS) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Diamond,
                      contentDescription = null,
                      tint = GoldenAmber,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text =
                        stringResource(
                          R.string.game_goal_gems,
                          uiState.gemsCollected.coerceAtMost(uiState.targetGems),
                          uiState.targetGems,
                        ),
                      style = MaterialTheme.typography.labelLarge,
                      color = TextPrimary,
                    )
                  }
                }
                if (levelDef.targetScore > 0) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Flag,
                      contentDescription = null,
                      tint = EmeraldMint,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = stringResource(R.string.game_goal_score, levelDef.targetScore),
                      style = MaterialTheme.typography.labelLarge,
                      color = EmeraldMint,
                    )
                  }
                }
                if (uiState.comboCount >= 2) {
                  ComboPill(combo = uiState.comboCount)
                }
              }

              val progress =
                when (levelDef.goalType) {
                  LevelGoalType.GEMS ->
                    (uiState.gemsCollected.toFloat() / levelDef.targetGems.coerceAtLeast(1)).coerceIn(0f, 1f)
                  LevelGoalType.SCORE ->
                    (uiState.currentScore.toFloat() / levelDef.targetScore.coerceAtLeast(1)).coerceIn(0f, 1f)
                }
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = if (levelDef.goalType == LevelGoalType.GEMS) GoldenAmber else EmeraldMint,
                trackColor = NightBgTop,
                strokeCap = StrokeCap.Round,
              )
            }
          }
        } else if (uiState.customLevel != null) {
          val cl = uiState.customLevel
          val goalTemplate = CustomLevelGoalTemplate.fromId(cl.goalType)
          val (goalLabel, progressRatio, barColor) =
            when (goalTemplate) {
              CustomLevelGoalTemplate.GEMS -> {
                val cur = uiState.gemsCollected.coerceAtMost(uiState.targetGems)
                Triple("Gemas: $cur / ${uiState.targetGems}", cur.toFloat() / uiState.targetGems.coerceAtLeast(1), GoldenAmber)
              }
              CustomLevelGoalTemplate.SCORE -> {
                val cur = uiState.currentScore.coerceAtMost(uiState.targetScore)
                Triple("Meta: $cur / ${uiState.targetScore} pts", cur.toFloat() / uiState.targetScore.coerceAtLeast(1), EmeraldMint)
              }
              CustomLevelGoalTemplate.LINES -> {
                val cur = uiState.linesClearedTotal.coerceAtMost(uiState.targetLines)
                Triple("Líneas: $cur / ${uiState.targetLines}", cur.toFloat() / uiState.targetLines.coerceAtLeast(1), ElectricCyan)
              }
              CustomLevelGoalTemplate.BOMBS -> {
                val cur = uiState.bombsDefusedCount.coerceAtMost(uiState.targetBombs)
                Triple("Bombas: $cur / ${uiState.targetBombs}", cur.toFloat() / uiState.targetBombs.coerceAtLeast(1), CoralFlame)
              }
              CustomLevelGoalTemplate.ICE -> {
                val cur = uiState.iceMeltedCount.coerceAtMost(uiState.targetIce)
                Triple("Hielo roto: $cur / ${uiState.targetIce}", cur.toFloat() / uiState.targetIce.coerceAtLeast(1), ElectricCyan)
              }
              CustomLevelGoalTemplate.CLEAR_ALL -> {
                val remaining = uiState.board.sumOf { row -> row.count { it.isOccupied && !it.isStone } }
                Triple(
                  if (remaining == 0) "¡Tablero limpio!" else "Bloques restantes: $remaining",
                  if (remaining == 0) 1f else 0.15f,
                  RoyalViolet,
                )
              }
            }
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, barColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = goalLabel,
                  style = MaterialTheme.typography.labelLarge,
                  color = TextPrimary,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (uiState.timeRemainingSec != null) {
                    val tColor = if (uiState.timeRemainingSec <= 10) CoralFlame else ElectricCyan
                    Text(
                      text = "⏱ ${uiState.timeRemainingSec}s",
                      style = MaterialTheme.typography.labelLarge,
                      color = tColor,
                    )
                  }
                  if (uiState.movesRemaining != null) {
                    Text(
                      text = "Jugadas: ${uiState.movesRemaining}",
                      style = MaterialTheme.typography.labelLarge,
                      color = GoldenAmber,
                    )
                  }
                  if (uiState.comboCount >= 2) {
                    ComboPill(combo = uiState.comboCount)
                  }
                }
              }
              LinearProgressIndicator(
                progress = { progressRatio.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = NightBgTop,
                strokeCap = StrokeCap.Round,
              )
            }
          }
        } else if (
          (uiState.mode is GameMode.CustomModePlay || uiState.mode is GameMode.CustomMatchPlay) &&
            (uiState.targetScore > 0 || uiState.targetGems > 0 || uiState.targetLines > 0 || uiState.timeRemainingSec != null || uiState.movesRemaining != null)
        ) {
          val goalParts = buildList {
            if (uiState.targetScore > 0) add("Meta: ${uiState.currentScore.coerceAtMost(uiState.targetScore)}/${uiState.targetScore}")
            if (uiState.targetGems > 0) add("Gemas: ${uiState.gemsCollected.coerceAtMost(uiState.targetGems)}/${uiState.targetGems}")
            if (uiState.targetLines > 0) add("Líneas: ${uiState.linesClearedTotal.coerceAtMost(uiState.targetLines)}/${uiState.targetLines}")
          }
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, CoralFlame.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = goalParts.joinToString(" · ").ifBlank { uiState.customMatchTitle ?: "Partida" },
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (uiState.timeRemainingSec != null) {
                  Text(
                    text = "⏱ ${uiState.timeRemainingSec}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (uiState.timeRemainingSec <= 10) CoralFlame else ElectricCyan,
                  )
                }
                if (uiState.movesRemaining != null) {
                  Text(
                    text = "Jugadas: ${uiState.movesRemaining}",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldenAmber,
                  )
                }
                if (uiState.comboCount >= 2) {
                  ComboPill(combo = uiState.comboCount)
                }
              }
            }
          }
        } else if (uiState.timeRemainingSec != null) {
          val sec = uiState.timeRemainingSec
          val timerColor = if (sec <= 10) CoralFlame else ElectricCyan
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = timerColor,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Tiempo restante: ${sec}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = timerColor,
                  )
                }
                if (uiState.comboCount >= 2) {
                  ComboPill(combo = uiState.comboCount)
                }
              }
              LinearProgressIndicator(
                progress = { (sec.toFloat() / uiState.blitzTotalDurationSec.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = timerColor,
                trackColor = NightBgTop,
                strokeCap = StrokeCap.Round,
              )
            }
          }
        } else if (uiState.mode == GameMode.Minigame(MinigameType.BOMB_DEFUSAL)) {
          val danger = (uiState.minBombTurns ?: 99) <= 2
          val accent = if (danger) CoralFlame else GoldenAmber
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalFireDepartment,
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text =
                    "Bombas: ${uiState.activeBombsCount}" +
                      (uiState.minBombTurns?.let { " · Mín: ${it} turnos" } ?: ""),
                  style = MaterialTheme.typography.labelLarge,
                  color = accent,
                )
              }
              Text(
                text = "Desactivadas: ${uiState.bombsDefusedCount}",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldMint,
              )
            }
          }
        } else if (uiState.mode == GameMode.Minigame(MinigameType.GRAVITY_DROP)) {
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.South,
                  contentDescription = null,
                  tint = ElectricCyan,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "GRAVEDAD ACTIVA",
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCyan,
                )
              }
              Text(
                text = "Cascadas: ${uiState.gravityCascadeCount}",
                style = MaterialTheme.typography.labelLarge,
                color = GoldenAmber,
              )
            }
          }
        } else if (uiState.mode == GameMode.Minigame(MinigameType.SHIFTING_GRAVITY)) {
          val dir = uiState.gravityDirection
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, RoyalViolet.copy(alpha = 0.75f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Sync,
                  contentDescription = null,
                  tint = RoyalViolet,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "GRAVEDAD ${dir.arrow} ${dir.labelEs.uppercase()}",
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCyan,
                )
              }
              Text(
                text = "Cambia en ${uiState.movesUntilGravityShift} · Cascadas: ${uiState.gravityCascadeCount}",
                style = MaterialTheme.typography.labelMedium,
                color = GoldenAmber,
              )
            }
          }
        } else if (uiState.mode == GameMode.Minigame(MinigameType.MEGA_CHAOS)) {
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.5.dp, EmeraldMint.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = EmeraldMint,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "CAOS 10×10 · PUNTOS ×2",
                  style = MaterialTheme.typography.labelLarge,
                  color = EmeraldMint,
                )
              }
              if (uiState.comboCount >= 2) {
                ComboPill(combo = uiState.comboCount)
              }
            }
          }
        } else if (uiState.mode == GameMode.Minigame(MinigameType.GEM_HUNTER)) {
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = null,
                    tint = GoldenAmber,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text =
                      stringResource(
                        R.string.game_goal_gems,
                        uiState.gemsCollected.coerceAtMost(uiState.targetGems),
                        uiState.targetGems,
                      ),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                  )
                }
                Text(
                  text = "Jugadas: ${uiState.movesRemaining ?: 0}",
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCyan,
                )
              }
              LinearProgressIndicator(
                progress = {
                  (uiState.gemsCollected.toFloat() / uiState.targetGems.coerceAtLeast(1)).coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = GoldenAmber,
                trackColor = NightBgTop,
                strokeCap = StrokeCap.Round,
              )
            }
          }
        } else if (uiState.comboCount >= 2) {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ComboPill(combo = uiState.comboCount)
          }
        }
      }

      // 3. Board Arena (supports tap-to-place when a piece is selected + drag drop target)
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
        contentAlignment = Alignment.Center,
      ) {
        val boardMaxSide = minOf(maxWidth, 420.dp)
        Box(contentAlignment = Alignment.Center) {
          BlockBoardView(
            board = uiState.board,
            previewCells = previewCells,
            previewColorIndex = draggingPiece?.shape?.colorIndex,
            previewClearRows = previewClearRows,
            previewClearCols = previewClearCols,
            blastAnimKey = uiState.blastAnimKey,
            lastClearedRows = uiState.lastClearedRows,
            lastClearedCols = uiState.lastClearedCols,
            gridSize = gridSize,
            activeSkin = activeSkin,
            explosionEffect = activeEffect,
            effectPrimaryColor = activeEffectPrimaryColor,
            effectSecondaryColor = activeEffectSecondaryColor,
            gravityFallAnimKey = uiState.gravityFallAnimKey,
            fallingBlocks = uiState.fallingBlocks,
            modifier =
              Modifier.width(boardMaxSide)
                .graphicsLayer {
                  scaleX = boardScale.value
                  scaleY = boardScale.value
                }
                .onGloballyPositioned { boardCoords = it }
                .pointerInput(uiState.selectedPieceUid, uiState.trayPieces, uiState.board, uiState.gameStatus) {
                  detectTapGestures { tapOffset ->
                    val selectedUid = uiState.selectedPieceUid ?: return@detectTapGestures
                    val piece = uiState.trayPieces.firstOrNull { it.uid == selectedUid && !it.placed }
                      ?: return@detectTapGestures
                    val paddingPx = with(density) { 8.dp.toPx() }
                    val innerWidth = (size.width - paddingPx * 2f).coerceAtLeast(1f)
                    val cellPx = innerWidth / gridSize
                    val col = ((tapOffset.x - paddingPx) / cellPx).toInt() - piece.shape.cols / 2
                    val row = ((tapOffset.y - paddingPx) / cellPx).toInt() - piece.shape.rows / 2
                    if (onPlacePiece(selectedUid, row, col) && hapticsEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                  }
                }
                .testTag("game_board"),
          )

          // Floating Callout Banner ("¡DOBLE BLAST!", "¡COMBO x3!")
          androidx.compose.animation.AnimatedVisibility(
            visible = showCallout && uiState.calloutText != null,
            enter = scaleIn(spring()) + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            Surface(
              color = GoldenAmber,
              shape = RoundedCornerShape(18.dp),
              shadowElevation = 10.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = NightBgTop,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = uiState.calloutText.orEmpty(),
                  style = MaterialTheme.typography.titleLarge,
                  color = NightBgTop,
                )
              }
            }
          }

          // Floating "+XXX" burst score popup
          if (uiState.blastAnimKey > 0 && uiState.lastPointsEarned > 0 && scorePopProgress.value < 0.98f) {
            val t = scorePopProgress.value
            val risePx = with(density) { (42f + 64f * t).dp.toPx() }
            val popAlpha = (1f - (t - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
            val popScale = 0.85f + 0.35f * kotlin.math.sin((t.coerceAtMost(0.5f) / 0.5f) * (Math.PI.toFloat() / 2f))
            Surface(
              color = ElectricCyan,
              shape = RoundedCornerShape(14.dp),
              shadowElevation = 8.dp,
              modifier =
                Modifier.graphicsLayer {
                  translationY = -risePx
                  alpha = popAlpha
                  scaleX = popScale
                  scaleY = popScale
                },
            ) {
              Text(
                text = "+${uiState.lastPointsEarned}",
                style = MaterialTheme.typography.titleLarge,
                color = NightBgTop,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // 4. 3-Piece Tray Dock
      Surface(
        color = SurfaceBoard.copy(alpha = 0.85f),
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(24.dp)),
      ) {
        Column(
          modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().height(104.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            uiState.trayPieces.forEachIndexed { index, piece ->
              val isDraggingThis = draggingPiece?.uid == piece.uid
              val isSelected = uiState.selectedPieceUid == piece.uid
              var slotCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(98.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .then(
                      if (isSelected && !piece.placed)
                        Modifier.background(ElectricCyan.copy(alpha = 0.14f))
                          .border(1.5.dp, ElectricCyan, RoundedCornerShape(16.dp))
                      else Modifier
                    )
                    .onGloballyPositioned { slotCoords = it }
                    .pointerInput(piece, uiState.gameStatus, uiState.allowPieceRotation) {
                      if (!piece.placed && uiState.gameStatus == GameStatus.PLAYING) {
                        detectTapGestures(
                          onTap = {
                            onGrabBlockSound()
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (uiState.allowPieceRotation) {
                              onRotatePiece(piece.uid)
                            } else {
                              onSelectPiece(piece.uid)
                            }
                          }
                        )
                      }
                    }
                    .pointerInput(piece, uiState.board, uiState.gameStatus) {
                      if (!piece.placed && uiState.gameStatus == GameStatus.PLAYING) {
                        detectDragGestures(
                          onDragStart = { localOffset ->
                            val coords = slotCoords ?: return@detectDragGestures
                            val rootPos = coords.localToRoot(localOffset)
                            draggingPiece = piece
                            dragRootOffset = rootPos
                            dragTrailPoints.clear()
                            dragTrailPoints.add(rootPos)
                            hoverAnchor = computeHoverAnchor(piece, rootPos)
                            onGrabBlockSound()
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          },
                          onDrag = { change, _ ->
                            change.consume()
                            val coords = slotCoords ?: return@detectDragGestures
                            val rootPos = coords.localToRoot(change.position)
                            dragRootOffset = rootPos
                            dragTrailPoints.add(rootPos)
                            if (dragTrailPoints.size > 16) {
                              dragTrailPoints.removeAt(0)
                            }
                            val newAnchor = computeHoverAnchor(piece, rootPos)
                            if (newAnchor != null && newAnchor != hoverAnchor && hapticsEnabled) {
                              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            hoverAnchor = newAnchor
                          },
                          onDragEnd = {
                            val anchor = hoverAnchor
                            val current = draggingPiece
                            if (current != null && anchor != null) {
                              val placed = onPlacePiece(current.uid, anchor.first, anchor.second)
                              if (placed && hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                              }
                            }
                            draggingPiece = null
                            hoverAnchor = null
                            dragTrailPoints.clear()
                          },
                          onDragCancel = {
                            draggingPiece = null
                            hoverAnchor = null
                            dragTrailPoints.clear()
                          },
                        )
                      }
                    }
                    .testTag("tray_slot_$index"),
                contentAlignment = Alignment.Center,
              ) {
                if (!piece.placed && !isDraggingThis) {
                  val maxDim = maxOf(piece.shape.rows, piece.shape.cols)
                  val cellDp =
                    when {
                      maxDim >= 7 -> 10.dp
                      maxDim == 6 -> 12.dp
                      maxDim == 5 -> 14.dp
                      maxDim == 4 -> 17.dp
                      maxDim == 3 -> 21.dp
                      else -> 25.dp
                    }
                  PieceShapeCanvas(
                    shape = piece.shape,
                    cellSize = cellDp,
                    activeSkin = activeSkin,
                  )
                }
              }
            }
          }

          Text(
            text =
              if (uiState.allowPieceRotation) "Toca una pieza para rotar 90° · Arrastra al tablero"
              else stringResource(R.string.game_tap_hint),
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.allowPieceRotation) ElectricCyan else TextMuted,
          )
        }
      }
    }

    // 5. Drag Trail + Floating Dragged Piece Overlay (matches board cell size & lifted above finger)
    val activeDragPiece = draggingPiece
    val bCoords = boardCoords
    val aCoords = arenaCoords
    if (activeDragPiece != null && bCoords != null && aCoords != null && bCoords.isAttached && aCoords.isAttached) {
      val arenaOriginRoot = aCoords.boundsInRoot().topLeft
      val boardWidthPx = bCoords.boundsInRoot().width - with(density) { 16.dp.toPx() }
      val boardCellDp = with(density) { (boardWidthPx / gridSize).toDp() }
      val pieceWidthPx = with(density) { (boardCellDp * activeDragPiece.shape.cols).toPx() }
      val pieceHeightPx = with(density) { (boardCellDp * activeDragPiece.shape.rows).toPx() }

      if (activeTrail != TrailStyle.NONE && dragTrailPoints.size >= 2) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val count = dragTrailPoints.size
          for (i in 1 until count) {
            val fraction = i.toFloat() / count.toFloat()
            val prev = Offset(
              dragTrailPoints[i - 1].x - arenaOriginRoot.x,
              dragTrailPoints[i - 1].y - arenaOriginRoot.y - fingerLiftPx,
            )
            val curr = Offset(
              dragTrailPoints[i].x - arenaOriginRoot.x,
              dragTrailPoints[i].y - arenaOriginRoot.y - fingerLiftPx,
            )
            val strokeW = (24.dp.toPx() * fraction).coerceAtLeast(3f)
            when (activeTrail) {
              TrailStyle.NONE -> Unit
              TrailStyle.SPARKLE -> {
                drawCircle(
                  color = (activeTrailPrimaryColor ?: GoldenAmber).copy(alpha = fraction * 0.72f),
                  radius = strokeW * 0.45f,
                  center = curr,
                )
                drawCircle(
                  color = (activeTrailSecondaryColor ?: Color.White).copy(alpha = fraction * 0.85f),
                  radius = strokeW * 0.2f,
                  center = curr + Offset((i % 3 - 1) * 8f, ((i * 2) % 3 - 1) * 8f),
                )
              }
              TrailStyle.NEON -> {
                drawLine(
                  color = (activeTrailPrimaryColor ?: ElectricCyan).copy(alpha = fraction * 0.75f),
                  start = prev,
                  end = curr,
                  strokeWidth = strokeW * 0.75f,
                  cap = StrokeCap.Round,
                )
                drawLine(
                  color = (activeTrailSecondaryColor ?: Color.White).copy(alpha = fraction * 0.9f),
                  start = prev,
                  end = curr,
                  strokeWidth = strokeW * 0.28f,
                  cap = StrokeCap.Round,
                )
              }
              TrailStyle.FIRE -> {
                val fireCol =
                  if (i % 2 == 0) (activeTrailPrimaryColor ?: CoralFlame)
                  else (activeTrailSecondaryColor ?: GoldenAmber)
                drawCircle(
                  color = fireCol.copy(alpha = fraction * 0.75f),
                  radius = strokeW * 0.65f,
                  center = curr,
                )
              }
              TrailStyle.RAINBOW -> {
                val rainbow =
                  if (activeTrailPrimaryColor != null && activeTrailSecondaryColor != null) {
                    if (i % 2 == 0) activeTrailPrimaryColor else activeTrailSecondaryColor
                  } else {
                    BlockPalettes[i.mod(BlockPalettes.size)].highlight
                  }
                drawLine(
                  color = rainbow.copy(alpha = fraction * 0.85f),
                  start = prev,
                  end = curr,
                  strokeWidth = strokeW * 0.85f,
                  cap = StrokeCap.Round,
                )
              }
              TrailStyle.GALAXY -> {
                val galaxyCol =
                  if (i % 2 == 0) (activeTrailPrimaryColor ?: RoyalViolet)
                  else (activeTrailSecondaryColor ?: ElectricCyan)
                drawCircle(
                  color = galaxyCol.copy(alpha = fraction * 0.7f),
                  radius = strokeW * 0.65f,
                  center = curr,
                )
                if (i % 2 == 0) {
                  drawCircle(
                    color = Color.White.copy(alpha = fraction * 0.9f),
                    radius = 3.dp.toPx(),
                    center = curr + Offset(10f, -10f),
                  )
                }
              }
            }
          }
        }
      }

      val drawX = (dragRootOffset.x - arenaOriginRoot.x - pieceWidthPx / 2f).roundToInt()
      val drawY = (dragRootOffset.y - arenaOriginRoot.y - fingerLiftPx - pieceHeightPx / 2f).roundToInt()

      Box(
        modifier =
          Modifier.align(Alignment.TopStart)
            .offset { IntOffset(drawX, drawY) }
      ) {
        PieceShapeCanvas(
          shape = activeDragPiece.shape,
          cellSize = boardCellDp,
          alpha = 0.92f,
          activeSkin = activeSkin,
        )
      }
    }

    // 5b. Boss Rush flying block projectiles
    if (uiState.mode == GameMode.BossRush) {
      BossProjectileOverlay(
        blastAnimKey = uiState.blastAnimKey,
        clearedRows = uiState.lastClearedRows,
        clearedCols = uiState.lastClearedCols,
        gridSize = gridSize,
        bossRound = uiState.bossRound,
        bossAccentColor = uiState.activeBoss?.accentColor ?: CoralFlame,
        activeSkin = activeSkin,
        arenaCoords = arenaCoords,
        boardCoords = boardCoords,
        bossCoords = bossTargetCoords,
      )
    }

    // 6. End-of-Game / Level Complete Modal Overlay
    if (uiState.gameStatus != GameStatus.PLAYING) {
      GameEndOverlay(
        uiState = uiState,
        playerName = playerName,
        onRestart = onRestart,
        onNextLevel = onNextLevel,
        onNextBoss = onNextBoss,
        onExitToMenu = onExitToMenu,
      )
    }

    // 7. In-Game Admin Tools Bottom Sheet (Admin Only)
    if (isAdmin && showAdminSheet) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      ModalBottomSheet(
        onDismissRequest = { showAdminSheet = false },
        sheetState = sheetState,
        containerColor = SurfaceBoard,
        contentColor = TextPrimary,
      ) {
        InGameAdminSheetContent(
          uiState = uiState,
          selectedSlot = selectedAdminSlot,
          onSelectSlot = { selectedAdminSlot = it },
          onSetMultiplier = onSetAdminMultiplier,
          onSelectShapeManual = { shape ->
            onSetTrayShape(selectedAdminSlot, shape)
            showAdminSheet = false
          },
          onApplyAutoTrio = { s0, s1, s2, repeat ->
            onSetTrayAllThree(s0, s1, s2, repeat)
            showAdminSheet = false
          },
          onApplyWeightedRandom = { weights ->
            onSetWeightedPool(weights)
            showAdminSheet = false
          },
          onClearPieceOverrides = onClearPieceOverrides,
          onToggleGodMode = onToggleGodMode,
          onToggleLiveGravity = onToggleLiveGravity,
          onSetCombo = onAdminSetCombo,
          onAddPoints = { pts ->
            onAdminAddPoints(pts)
            showAdminSheet = false
          },
          onSpawnGoldBlocks = {
            onAdminSpawnGold()
            showAdminSheet = false
          },
          onMeltAllIce = {
            onAdminMeltIce()
            showAdminSheet = false
          },
          onRollInstantChest = {
            onAdminInstantChest()
            showAdminSheet = false
          },
          onRescueDotTray = {
            onAdminRescueDotTray()
            showAdminSheet = false
          },
          onRefreshTray = {
            onAdminRefreshTray()
            showAdminSheet = false
          },
          onClearBoard = {
            onAdminClearBoard()
            showAdminSheet = false
          },
          onCompleteLevel = {
            onAdminCompleteLevel()
            showAdminSheet = false
          },
          onDamageBoss = {
            onAdminDamageBoss()
            showAdminSheet = false
          },
          onDefuseBombs = {
            onAdminDefuseBombs()
            showAdminSheet = false
          },
          onAddBlitzTime = {
            onAdminAddBlitzTime()
            showAdminSheet = false
          },
        )
      }
    }
  }
}

@Composable
private fun ComboPill(combo: Int) {
  Surface(
    color = CoralFlame,
    shape = RoundedCornerShape(12.dp),
  ) {
    Text(
      text = stringResource(R.string.game_combo_badge, combo),
      style = MaterialTheme.typography.labelSmall,
      color = TextPrimary,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun GameEndOverlay(
  uiState: GameUiState,
  playerName: String,
  onRestart: () -> Unit,
  onNextLevel: (Int) -> Unit,
  onNextBoss: () -> Unit,
  onExitToMenu: () -> Unit,
) {
  val context = LocalContext.current
  val isWin = uiState.gameStatus == GameStatus.LEVEL_COMPLETE
  val levelNumber = (uiState.mode as? GameMode.NormalLevel)?.levelNumber
  val hasNextLevel = levelNumber != null && levelNumber < NormalLevelsCatalog.levels.size
  val modeLabel =
    when (val m = uiState.mode) {
      GameMode.Endless -> "Modo normal"
      is GameMode.NormalLevel -> "Nivel ${m.levelNumber}"
      is GameMode.Minigame ->
        when (m.type) {
          MinigameType.BLITZ_60 -> "Contrarreloj"
          MinigameType.GEM_HUNTER -> "Cazagemas Express"
          MinigameType.MINI_6X6 -> "Tablero 6×6"
          MinigameType.BOMB_DEFUSAL -> "Desactivar Bombas"
          MinigameType.GRAVITY_DROP -> "Gravedad Loca"
          MinigameType.SHIFTING_GRAVITY -> "Gravedad Cambiante"
          MinigameType.MEGA_CHAOS -> "Caos 10×10"
        }
      GameMode.BossRush -> "Boss ${uiState.bossRound} · ${uiState.bossName}"
      is GameMode.CustomLevelPlay -> m.level.name
      is GameMode.CustomModePlay -> m.customMode.name.ifBlank { "Modo Propio" }
      is GameMode.CustomMatchPlay -> m.spec.title.ifBlank { "Partida Personalizada" }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(NightBgTop.copy(alpha = 0.8f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = SurfaceBoard,
      shape = RoundedCornerShape(28.dp),
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 420.dp)
          .border(2.dp, if (isWin) EmeraldMint else CoralFlame, RoundedCornerShape(28.dp)),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (isWin && levelNumber != null) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..3) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (i <= uiState.earnedStars) GoldenAmber else TextMuted.copy(alpha = 0.3f),
                modifier = Modifier.size(40.dp),
              )
            }
          }
          Text(
            text = stringResource(R.string.level_complete_title, levelNumber),
            style = MaterialTheme.typography.headlineLarge,
            color = EmeraldMint,
            textAlign = TextAlign.Center,
          )
        } else if (isWin && uiState.customLevel != null) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..3) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GoldenAmber,
                modifier = Modifier.size(40.dp),
              )
            }
          }
          Text(
            text = "¡${uiState.customLevel.name} completado!",
            style = MaterialTheme.typography.headlineMedium,
            color = EmeraldMint,
            textAlign = TextAlign.Center,
          )
        } else if (isWin && uiState.mode == GameMode.BossRush) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..3) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GoldenAmber,
                modifier = Modifier.size(40.dp),
              )
            }
          }
          Text(
            text = "¡${uiState.bossName.ifBlank { "Jefe" }} DERROTADO!",
            style = MaterialTheme.typography.headlineMedium,
            color = EmeraldMint,
            textAlign = TextAlign.Center,
          )
        } else if (isWin) {
          Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = EmeraldMint,
            modifier = Modifier.size(46.dp),
          )
          Text(
            text = "¡Minijuego completado!",
            style = MaterialTheme.typography.headlineLarge,
            color = EmeraldMint,
            textAlign = TextAlign.Center,
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = GoldenAmber,
            modifier = Modifier.size(46.dp),
          )
          Text(
            text =
              when {
                uiState.bombExploded -> "¡Explotó una bomba!"
                uiState.timeRemainingSec == 0 -> "¡Tiempo agotado!"
                else -> stringResource(R.string.game_over_title)
              },
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center,
          )
        }

        if (uiState.isNewBest && (uiState.mode == GameMode.Endless || uiState.mode is GameMode.Minigame)) {
          Surface(
            color = GoldenAmber,
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = stringResource(R.string.game_over_new_record),
              style = MaterialTheme.typography.labelLarge,
              color = NightBgTop,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        if (uiState.coinsEarnedThisMatch > 0) {
          Surface(
            color = GoldenAmber.copy(alpha = 0.2f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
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
                text = "+${uiState.coinsEarnedThisMatch} monedas ganadas",
                style = MaterialTheme.typography.labelLarge,
                color = GoldenAmber,
              )
            }
          }
        }

        if (uiState.customRewardSummary != null) {
          Surface(
            color = RoyalViolet.copy(alpha = 0.25f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "¡Recompensa desbloqueada! ${uiState.customRewardSummary}",
              style = MaterialTheme.typography.labelLarge,
              color = TextPrimary,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        if (uiState.mode == GameMode.BossRush) {
          Surface(
            color = RoyalViolet.copy(alpha = 0.22f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "Boss ${uiState.bossRound} · Bloques disparados: ${uiState.bossBlocksThrown}",
              style = MaterialTheme.typography.labelLarge,
              color = TextPrimary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = stringResource(R.string.game_over_final_score),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
              Text(
                text = uiState.currentScore.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = ElectricCyan,
              )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = stringResource(R.string.game_best_score),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
              Text(
                text = uiState.bestScore.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = GoldenAmber,
              )
            }
          }
        }

        if (isWin && uiState.mode == GameMode.BossRush && uiState.bossHasNextStage) {
          Button(
            onClick = onNextBoss,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("next_boss_button"),
          ) {
            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Siguiente Jefe",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        } else if (isWin && hasNextLevel && levelNumber != null) {
          Button(
            onClick = { onNextLevel(levelNumber + 1) },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("next_level_button"),
          ) {
            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.level_complete_next),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        } else {
          Button(
            onClick = onRestart,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightBgTop),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("play_again_button"),
          ) {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                if (isWin) stringResource(R.string.level_complete_replay)
                else stringResource(R.string.game_over_play_again),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        OutlinedButton(
          onClick = {
            RecordCardSharer.shareRecordCard(
              context = context,
              playerName = playerName,
              modeLabel = modeLabel,
              score = uiState.currentScore,
              bestScore = uiState.bestScore,
              linesCleared = uiState.linesClearedTotal,
              bestCombo = uiState.bestComboInMatch.coerceAtLeast(1),
              isNewRecord = uiState.isNewBest,
            )
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_record_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Share, contentDescription = null, tint = GoldenAmber)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Compartir tarjeta de récord",
            style = MaterialTheme.typography.labelLarge,
            color = GoldenAmber,
          )
        }

        OutlinedButton(
          onClick = onExitToMenu,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("overlay_menu_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Home, contentDescription = null, tint = TextPrimary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.game_over_menu),
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun BoardBackgroundView(
  background: ActiveBoardBackground,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    val bmp = background.bitmap
    if (bmp != null) {
      Image(
        bitmap = bmp,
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
                  NightBgTop.copy(alpha = 0.56f),
                  NightBgBottom.copy(alpha = 0.68f),
                )
              )
            )
      )
    } else {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(background.topColor, background.bottomColor)))
      )
      Canvas(modifier = Modifier.fillMaxSize()) {
        when (background.style) {
          BoardBackgroundStyle.SPACE -> {
            drawCircle(
              color = background.accentColor.copy(alpha = 0.16f),
              radius = size.width * 0.55f,
              center = Offset(size.width * 0.25f, size.height * 0.2f),
            )
            drawCircle(
              color = ElectricCyan.copy(alpha = 0.1f),
              radius = size.width * 0.45f,
              center = Offset(size.width * 0.85f, size.height * 0.72f),
            )
            val starRng = kotlin.random.Random(1903)
            repeat(42) {
              val sx = starRng.nextFloat() * size.width
              val sy = starRng.nextFloat() * size.height
              val r = (1.5f + starRng.nextFloat() * 3.5f)
              drawCircle(
                color = Color.White.copy(alpha = 0.25f + starRng.nextFloat() * 0.55f),
                radius = r,
                center = Offset(sx, sy),
              )
            }
          }
          BoardBackgroundStyle.NEON_JUNGLE -> {
            val step = size.width / 8f
            var x = 0f
            while (x <= size.width) {
              drawLine(
                color = EmeraldMint.copy(alpha = 0.08f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2f,
              )
              x += step
            }
            drawCircle(
              color = EmeraldMint.copy(alpha = 0.14f),
              radius = size.width * 0.42f,
              center = Offset(size.width * 0.8f, size.height * 0.18f),
            )
          }
          BoardBackgroundStyle.RETRO_SUNSET -> {
            val sunCenter = Offset(size.width / 2f, size.height * 0.28f)
            val sunR = size.width * 0.34f
            drawCircle(
              brush = Brush.verticalGradient(listOf(GoldenAmber.copy(alpha = 0.34f), CoralFlame.copy(alpha = 0.18f))),
              radius = sunR,
              center = sunCenter,
            )
            val horizonY = size.height * 0.62f
            for (i in 0..8) {
              val y = horizonY + i * ((size.height - horizonY) / 8f)
              drawLine(
                color = CoralFlame.copy(alpha = 0.18f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2.5f,
              )
            }
          }
          BoardBackgroundStyle.OBSIDIAN -> {
            for (i in -2..6) {
              val startX = i * (size.width * 0.28f)
              drawLine(
                color = GoldenAmber.copy(alpha = 0.12f),
                start = Offset(startX, 0f),
                end = Offset(startX + size.width * 0.45f, size.height),
                strokeWidth = 4f,
              )
            }
          }
          BoardBackgroundStyle.CLASSIC -> Unit
        }
      }
    }
  }
}
