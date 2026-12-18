package com.example.ui.game

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Base64
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.ChestFlashRarity
import com.example.game.ChestReward
import com.example.game.ChestTier
import com.example.game.CustomChestCodec
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

private enum class ChestOpeningPhase {
  TREMBLING,
  FLASHING,
  ROULETTE,
  REVEALED,
}

@Composable
fun ChestRewardDialog(
  chestReward: ChestReward,
  onRouletteClickSound: (pitchFactor: Float) -> Unit = {},
  onFlashBurstSound: (rarityIndex: Int) -> Unit = {},
  onCollect: () -> Unit,
) {
  val reward = chestReward
  val context = LocalContext.current
  val rarity = reward.rarity
  val rarityIdx = when (rarity) {
    ChestFlashRarity.COMMON -> 0
    ChestFlashRarity.RARE -> 1
    ChestFlashRarity.SKIN -> 2
    ChestFlashRarity.MEGA_SURPRISE -> 3
  }

  val (defaultStartHex, defaultEndHex) = remember(reward.tier, rarity) {
    when {
      !reward.gradientStartHex.isNullOrBlank() && !reward.gradientEndHex.isNullOrBlank() ->
        reward.gradientStartHex to reward.gradientEndHex
      rarity == ChestFlashRarity.MEGA_SURPRISE -> "#7C3AED" to "#EC4899"
      rarity == ChestFlashRarity.SKIN -> "#F59E0B" to "#FDE047"
      reward.tier == ChestTier.JACKPOT -> "#F59E0B" to "#F97316"
      reward.tier == ChestTier.MEDIUM -> "#38BDF8" to "#6366F1"
      else -> "#92400E" to "#D97706"
    }
  }

  val flashAccentColor = remember(rarity, reward.rarityColorHex) {
    when (rarity) {
      ChestFlashRarity.COMMON -> Color.White
      ChestFlashRarity.RARE -> CustomChestCodec.parseColor(reward.rarityColorHex, Color(0xFFBAE6FD))
      ChestFlashRarity.SKIN -> Color(0xFFFFD166)
      ChestFlashRarity.MEGA_SURPRISE -> Color(0xFFB517FF)
    }
  }

  val cardBorderColor = remember(rarity, reward.rarityColorHex) {
    when (rarity) {
      ChestFlashRarity.COMMON -> Color(0xFFE2E8F0)
      ChestFlashRarity.RARE -> CustomChestCodec.parseColor(reward.rarityColorHex, ElectricCyan)
      ChestFlashRarity.SKIN -> GoldenAmber
      ChestFlashRarity.MEGA_SURPRISE -> Color(0xFFC026D3)
    }
  }

  val roulettePool = remember(reward) {
    val base = reward.rouletteCandidates.ifEmpty {
      CustomChestCodec.buildDefaultRouletteLabels(reward.coins.toLong(), reward.unlockedItemName)
    }
    if (base.size >= 5) base else listOf("30 🪙", "40 🪙", "50 🪙", "60 🪙", "70 🪙", "90 🪙", "120 🪙")
  }

  val finalPrizeSquareText = remember(reward) {
    when {
      !reward.unlockedItemName.isNullOrBlank() && reward.coins > 0 ->
        "${reward.unlockedItemName}\n+${reward.coins} 🪙"
      !reward.unlockedItemName.isNullOrBlank() -> reward.unlockedItemName
      else -> "+${reward.coins} 🪙"
    }
  }

  var phase by remember(reward) { mutableStateOf(ChestOpeningPhase.TREMBLING) }
  var shakeX by remember(reward) { mutableFloatStateOf(0f) }
  var shakeY by remember(reward) { mutableFloatStateOf(0f) }
  var shakeRot by remember(reward) { mutableFloatStateOf(0f) }
  var trembleProgress by remember(reward) { mutableFloatStateOf(0f) }
  var rouletteText by remember(reward) { mutableStateOf(roulettePool.first()) }
  var rouletteTick by remember(reward) { mutableIntStateOf(0) }
  var rouletteLanded by remember(reward) { mutableStateOf(false) }
  var skipped by remember(reward) { mutableStateOf(false) }

  val flashProgress = remember(reward) { Animatable(0f) }
  val pointerFlick = remember(reward) { Animatable(0f) }
  val revealBurstProgress = remember(reward) { Animatable(0f) }

  // Smooth spring for chest sway so trembling looks heavy & physical rather than frantic jitter
  val animShakeX by animateFloatAsState(
    targetValue = shakeX,
    animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
    label = "chest_shake_x",
  )
  val animShakeY by animateFloatAsState(
    targetValue = shakeY,
    animationSpec = spring(dampingRatio = 0.5f, stiffness = 340f),
    label = "chest_shake_y",
  )
  val animShakeRot by animateFloatAsState(
    targetValue = shakeRot,
    animationSpec = spring(dampingRatio = 0.48f, stiffness = 320f),
    label = "chest_shake_rot",
  )
  val lidOpenProgress by animateFloatAsState(
    targetValue = if (phase == ChestOpeningPhase.TREMBLING) 0f else 1f,
    animationSpec = spring(dampingRatio = 0.58f, stiffness = 170f),
    label = "chest_lid_open",
  )

  val infiniteTransition = rememberInfiniteTransition(label = "chest_ambient_loop")
  val rayAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(tween(9500, easing = LinearEasing), RepeatMode.Restart),
    label = "chest_ray_rotation",
  )
  val sparkPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
    label = "chest_spark_phase",
  )
  val haloPulse by infiniteTransition.animateFloat(
    initialValue = 0.94f,
    targetValue = 1.06f,
    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "chest_halo_pulse",
  )

  DisposableEffect(reward) {
    onDispose {
      cancelVibration(context)
    }
  }

  LaunchedEffect(reward, skipped) {
    if (skipped) {
      cancelVibration(context)
      shakeX = 0f
      shakeY = 0f
      shakeRot = 0f
      trembleProgress = 1f
      rouletteText = finalPrizeSquareText
      rouletteLanded = true
      phase = ChestOpeningPhase.REVEALED
      revealBurstProgress.snapTo(1f)
      return@LaunchedEffect
    }

    // Phase 1: Longer, slower, weightier trembling (~2.95 seconds) with rhythmic phone vibration!
    phase = ChestOpeningPhase.TREMBLING
    triggerSlowChestTrembleVibration(context)
    val trembleSteps = 26
    for (step in 0 until trembleSteps) {
      val progress = (step + 1).toFloat() / trembleSteps
      trembleProgress = progress
      val intensity = 0.45f + progress * 1.15f
      val sign = if (step % 2 == 0) 1f else -1f
      shakeX = sign * (8.5f * intensity)
      shakeY = (if (step % 4 == 0) -1f else 0.6f) * (4.5f * intensity)
      shakeRot = sign * (7.2f * intensity)
      // Slower cadence: starts at 130ms per sway, gently tightens to 90ms right before popping
      val stepDelay = (130L - (progress * 40f).toLong()).coerceAtLeast(88L)
      delay(stepDelay)
    }
    // Brief suspenseful inhale right before bursting open
    shakeX = 0f
    shakeY = 5f
    shakeRot = 0f
    delay(220L)
    shakeY = 0f

    // Phase 2: Chest opens + longer, fuller rarity flash ("destello")!
    phase = ChestOpeningPhase.FLASHING
    triggerChestBurstVibration(context, rarity)
    onFlashBurstSound(rarityIdx)
    val flashDurationMs = when (rarity) {
      ChestFlashRarity.COMMON -> 760
      ChestFlashRarity.RARE -> 1080
      ChestFlashRarity.SKIN -> 1320
      ChestFlashRarity.MEGA_SURPRISE -> 1560
    }
    flashProgress.snapTo(0f)
    flashProgress.animateTo(1f, animationSpec = tween(flashDurationMs, easing = FastOutSlowInEasing))
    delay(160L)

    // Phase 3: Realistic, slower roulette wheel cycling with a crisp "click" on every single change!
    phase = ChestOpeningPhase.ROULETTE
    rouletteLanded = false
    val totalRounds = if (rarity == ChestFlashRarity.RARE) 2 else 1

    for (round in 1..totalRounds) {
      val tickDelays =
        if (round == 1 && totalRounds == 2) {
          // First round of a RARE chest: builds suspense and slows down before the bigger second flash
          longArrayOf(115L, 120L, 130L, 145L, 165L, 195L, 235L, 290L, 360L, 440L)
        } else {
          // Main realistic wheel deceleration curve (~4.2 seconds total!)
          longArrayOf(
            105L, 110L, 115L, 122L, 132L, 145L, 160L, 180L,
            205L, 235L, 270L, 315L, 365L, 425L, 495L, 580L,
          )
        }

      for (i in tickDelays.indices) {
        val nextLabel = roulettePool[(i + round * 3) % roulettePool.size]
        rouletteText = nextLabel
        rouletteTick++

        // Crisp mechanical roulette click sound on every reward change!
        val pitchProgress = i.toFloat() / tickDelays.size
        val pitchFactor = 1.14f - pitchProgress * 0.22f
        onRouletteClickSound(pitchFactor)

        // Subtle tactile click on the final slow suspense ticks
        if (i >= tickDelays.size - 4) {
          triggerSubtleTickVibration(context)
        }

        // Physical pointer needle flick
        pointerFlick.snapTo(-26f)
        pointerFlick.animateTo(0f, animationSpec = tween(durationMillis = (tickDelays[i] * 0.65f).toInt().coerceIn(55, 220)))

        val remainingWait = (tickDelays[i] * 0.35f).toLong().coerceAtLeast(25L)
        delay(remainingWait)
      }

      if (round < totalRounds) {
        // Second larger flash before repeating the cycling square!
        delay(220L)
        triggerChestBurstVibration(context, ChestFlashRarity.RARE)
        onFlashBurstSound(1)
        flashProgress.snapTo(0f)
        flashProgress.animateTo(1f, animationSpec = tween(920, easing = FastOutSlowInEasing))
        delay(140L)
      }
    }

    // Final landing click onto the real won prize!
    rouletteText = finalPrizeSquareText
    rouletteTick++
    rouletteLanded = true
    onRouletteClickSound(1.26f)
    triggerChestBurstVibration(context, rarity)
    pointerFlick.snapTo(-30f)
    pointerFlick.animateTo(0f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 350f))
    delay(640L)

    // Phase 4: Final prize reveal celebration!
    phase = ChestOpeningPhase.REVEALED
    onFlashBurstSound(rarityIdx)
    revealBurstProgress.snapTo(0f)
    revealBurstProgress.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
  }

  val rewardItemBitmap = remember(reward.rewardItemImageBase64) {
    decodeBase64Image(reward.rewardItemImageBase64)
  }

  val chestHeadline = reward.headline
    ?: reward.customChestName
    ?: reward.tier.title

  Dialog(
    onDismissRequest = {
      if (phase == ChestOpeningPhase.REVEALED) onCollect()
    },
    properties = DialogProperties(
      dismissOnBackPress = phase == ChestOpeningPhase.REVEALED,
      dismissOnClickOutside = false,
      usePlatformDefaultWidth = false,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Full-screen rarity flash ("destello") behind & around the card
      val fp = flashProgress.value
      if (fp > 0f && fp < 1f) {
        RarityFlashOverlay(
          rarity = rarity,
          accentColor = flashAccentColor,
          progress = fp,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("chest_reward_dialog"),
        shape = RoundedCornerShape(30.dp),
        color = CardGlassElevated,
        border = BorderStroke(
          width = if (rarity == ChestFlashRarity.MEGA_SURPRISE || rarity == ChestFlashRarity.SKIN) 2.5.dp else 1.8.dp,
          brush = CustomChestCodec.gradientBrush(
            startHex = defaultStartHex,
            endHex = defaultEndHex,
            direction = reward.gradientDirection,
            fallbackStart = cardBorderColor,
            fallbackEnd = ElectricCyan,
          ),
        ),
        shadowElevation = 24.dp,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(
                  flashAccentColor.copy(alpha = if (phase == ChestOpeningPhase.REVEALED) 0.18f else 0.08f),
                  CardGlassElevated,
                  NightBgTop,
                )
              )
            ),
        ) {
          // Ambient rising sparkles & spinning radiant rays inside the card
          ChestAtmosphereBackdrop(
            accentColor = flashAccentColor,
            secondaryColor = CustomChestCodec.parseColor(defaultStartHex, GoldenAmber),
            rayAngle = rayAngle,
            sparkPhase = sparkPhase,
            showRays = phase != ChestOpeningPhase.TREMBLING,
            intensity = when (phase) {
              ChestOpeningPhase.TREMBLING -> 0.35f + trembleProgress * 0.65f
              ChestOpeningPhase.FLASHING -> 1.2f
              ChestOpeningPhase.ROULETTE -> 0.85f
              ChestOpeningPhase.REVEALED -> 1.0f
            },
            revealBurst = revealBurstProgress.value,
            modifier = Modifier.matchParentSize(),
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            // Only show rarity / limited badges AFTER reveal (no narrating text during opening!)
            if (phase == ChestOpeningPhase.REVEALED) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = flashAccentColor.copy(alpha = 0.20f),
                  border = BorderStroke(1.dp, flashAccentColor.copy(alpha = 0.7f)),
                ) {
                  Text(
                    text = (reward.rarityLabel ?: rarity.labelEs).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.1.sp,
                    color = if (rarity == ChestFlashRarity.COMMON) Color.White else flashAccentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  )
                }

                if (reward.limitedTimeBadge) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFF2E4C).copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFFFF2E4C).copy(alpha = 0.7f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFFF8FA3),
                        modifier = Modifier.size(13.dp),
                      )
                      Text(
                        text = "LIMITADO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFD6DD),
                      )
                    }
                  }
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
            }

            // Clean chest title only
            Text(
              text = chestHeadline,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Black,
              color = Color.White,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Chest Visual (slow heavy tremble + glowing seam cracks -> opens!)
            Box(
              modifier = Modifier
                .size(152.dp)
                .offset { IntOffset(animShakeX.roundToInt(), animShakeY.roundToInt()) }
                .rotate(animShakeRot)
                .scale(
                  if (phase == ChestOpeningPhase.TREMBLING) {
                    1f + trembleProgress * 0.09f
                  } else {
                    haloPulse * 0.96f
                  }
                ),
              contentAlignment = Alignment.Center,
            ) {
              GradientChestArtwork(
                gradientStartHex = defaultStartHex,
                gradientEndHex = defaultEndHex,
                gradientDirection = reward.gradientDirection,
                imageBase64 = reward.chestImageBase64,
                lidOpenProgress = lidOpenProgress,
                seamGlow = if (phase == ChestOpeningPhase.TREMBLING) trembleProgress else 1f,
                glowColor = flashAccentColor,
                size = 142.dp,
              )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Purely visual center stage (zero status/narration messages!)
            when (phase) {
              ChestOpeningPhase.TREMBLING,
              ChestOpeningPhase.FLASHING -> {
                Spacer(modifier = Modifier.height(54.dp))
              }

              ChestOpeningPhase.ROULETTE -> {
                // Physical roulette pointer needle + glowing prize square
                Box(
                  contentAlignment = Alignment.TopCenter,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  // Cycling reward square
                  Surface(
                    modifier = Modifier
                      .padding(top = 14.dp)
                      .size(width = 216.dp, height = 122.dp)
                      .scale(if (rouletteLanded) 1.07f else 1f)
                      .testTag("chest_roulette_square"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF12192E),
                    border = BorderStroke(
                      width = if (rouletteLanded) 3.dp else 2.2.dp,
                      brush = Brush.linearGradient(
                        listOf(
                          flashAccentColor,
                          Color.White.copy(alpha = 0.85f),
                          flashAccentColor,
                        )
                      ),
                    ),
                    shadowElevation = if (rouletteLanded) 20.dp else 12.dp,
                  ) {
                    Box(
                      modifier = Modifier
                        .fillMaxSize()
                        .background(
                          Brush.radialGradient(
                            listOf(
                              flashAccentColor.copy(alpha = if (rouletteLanded) 0.36f else 0.22f),
                              Color.Transparent,
                            )
                          )
                        )
                        .padding(14.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      AnimatedContent(
                        targetState = rouletteTick to rouletteText,
                        transitionSpec = {
                          (scaleIn(initialScale = 0.82f, animationSpec = tween(75)) + fadeIn(tween(65)))
                            .togetherWith(fadeOut(tween(55)))
                        },
                        label = "roulette_square_flip",
                      ) { (_, label) ->
                        Text(
                          text = label,
                          style = MaterialTheme.typography.headlineSmall,
                          fontWeight = FontWeight.Black,
                          color = if (rouletteLanded) GoldenAmber else Color.White,
                          textAlign = TextAlign.Center,
                          maxLines = 2,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }

                  // Mechanical top wheel pointer triangle that flicks on every click!
                  Canvas(
                    modifier = Modifier
                      .size(28.dp)
                      .rotate(pointerFlick.value),
                  ) {
                    val path = Path().apply {
                      moveTo(size.width * 0.5f, size.height * 0.92f)
                      lineTo(size.width * 0.14f, size.height * 0.14f)
                      lineTo(size.width * 0.86f, size.height * 0.14f)
                      close()
                    }
                    drawPath(path, color = GoldenAmber)
                    drawPath(path, color = Color.White, style = Stroke(width = 2.5f))
                  }
                }
              }

              ChestOpeningPhase.REVEALED -> {
                // Final Surprise Card
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chest_final_prize_card"),
                  shape = RoundedCornerShape(22.dp),
                  color = Color(0xFF131A2F),
                  border = BorderStroke(2.dp, flashAccentColor.copy(alpha = 0.9f)),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .background(
                        Brush.verticalGradient(
                          listOf(flashAccentColor.copy(alpha = 0.20f), Color.Transparent)
                        )
                      )
                      .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    if (rewardItemBitmap != null) {
                      Image(
                        bitmap = rewardItemBitmap.asImageBitmap(),
                        contentDescription = reward.unlockedItemName ?: "Premio",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .size(78.dp)
                          .clip(RoundedCornerShape(16.dp))
                          .border(2.dp, flashAccentColor, RoundedCornerShape(16.dp)),
                      )
                      Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (reward.coins > 0) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.MonetizationOn,
                          contentDescription = null,
                          tint = GoldenAmber,
                          modifier = Modifier.size(30.dp),
                        )
                        Text(
                          text = "+${reward.coins} monedas",
                          style = MaterialTheme.typography.headlineSmall,
                          fontWeight = FontWeight.Black,
                          color = GoldenAmber,
                        )
                      }
                    }

                    if (!reward.unlockedItemName.isNullOrBlank()) {
                      Spacer(modifier = Modifier.height(8.dp))
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.AutoAwesome,
                          contentDescription = null,
                          tint = flashAccentColor,
                          modifier = Modifier.size(18.dp),
                        )
                        Text(
                          text = reward.unlockedItemName,
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.ExtraBold,
                          color = Color.White,
                          textAlign = TextAlign.Center,
                        )
                      }
                    }

                    if (!reward.senderNote.isNullOrBlank()) {
                      Spacer(modifier = Modifier.height(8.dp))
                      Text(
                        text = reward.senderNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                      )
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (phase == ChestOpeningPhase.REVEALED) {
              Button(
                onClick = onCollect,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("chest_collect_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = when (rarity) {
                    ChestFlashRarity.MEGA_SURPRISE -> Color(0xFFA855F7)
                    ChestFlashRarity.SKIN -> GoldenAmber
                    ChestFlashRarity.RARE -> ElectricCyan
                    ChestFlashRarity.COMMON -> ElectricCyan
                  },
                  contentColor = if (rarity == ChestFlashRarity.MEGA_SURPRISE) {
                    Color.White
                  } else {
                    NightBgTop
                  },
                ),
              ) {
                Text(
                  text = "¡Reclamar recompensa!",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                )
              }
            } else {
              TextButton(
                onClick = { skipped = true },
                modifier = Modifier
                  .height(48.dp)
                  .testTag("chest_skip_anim_button"),
              ) {
                Text(
                  text = "Saltar",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White.copy(alpha = 0.55f),
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Ambient sparkles, spinning radiant rays, and reveal burst particles drawn behind the chest.
 */
@Composable
private fun ChestAtmosphereBackdrop(
  accentColor: Color,
  secondaryColor: Color,
  rayAngle: Float,
  sparkPhase: Float,
  showRays: Boolean,
  intensity: Float,
  revealBurst: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.36f
    val maxR = size.minDimension * 0.68f

    // Rotating subtle starburst rays behind the opened chest
    if (showRays) {
      rotate(degrees = rayAngle, pivot = Offset(cx, cy)) {
        val count = 10
        for (i in 0 until count) {
          val a = (2.0 * PI * i / count)
          val x2 = cx + (cos(a) * maxR).toFloat()
          val y2 = cy + (sin(a) * maxR).toFloat()
          drawLine(
            brush = Brush.linearGradient(
              colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
              start = Offset(cx, cy),
              end = Offset(x2, y2),
            ),
            start = Offset(cx, cy),
            end = Offset(x2, y2),
            strokeWidth = 22f,
            cap = StrokeCap.Round,
          )
        }
      }
    }

    // Floating rising sparkles around the chest
    val sparkCount = 16
    for (i in 0 until sparkCount) {
      val seed = i * 0.6180339f
      val localT = (sparkPhase + seed) % 1f
      val xFrac = ((i * 73 % 100) / 100f) * 0.84f + 0.08f
      val px = size.width * xFrac + sin((localT * 2.0 * PI + i).toDouble()).toFloat() * 14f
      val py = size.height * (0.88f - localT * 0.80f)
      val alpha = (sin(localT * PI).toFloat() * 0.72f * intensity).coerceIn(0f, 0.85f)
      val radius = (2.8f + (i % 3) * 1.6f) * (0.7f + 0.3f * intensity)
      val color = if (i % 2 == 0) accentColor else secondaryColor
      drawCircle(
        color = color.copy(alpha = alpha),
        radius = radius,
        center = Offset(px, py),
      )
    }

    // Reveal radial celebration sparks
    if (revealBurst > 0.01f && revealBurst < 0.99f) {
      val fade = (1f - revealBurst).coerceIn(0f, 1f)
      val burstCount = 20
      for (i in 0 until burstCount) {
        val angle = 2.0 * PI * i / burstCount + 0.15
        val dist = size.minDimension * (0.14f + revealBurst * 0.46f)
        val px = cx + (cos(angle) * dist).toFloat()
        val py = cy + (sin(angle) * dist).toFloat()
        drawCircle(
          color = (if (i % 3 == 0) Color.White else if (i % 3 == 1) accentColor else GoldenAmber).copy(alpha = fade),
          radius = (6.5f * fade + 2f),
          center = Offset(px, py),
        )
      }
    }
  }
}

/**
 * Reusable gradient treasure chest visual used in ChestRewardDialog, ShopScreen, and ChestEditorScreen.
 * Supports arbitrary start/end gradient colors (e.g. Red -> Green), glowing seam cracks, and optional custom chest image.
 */
@Composable
fun GradientChestArtwork(
  gradientStartHex: String?,
  gradientEndHex: String?,
  gradientDirection: String = "DIAGONAL",
  imageBase64: String = "",
  lidOpenProgress: Float = 0f,
  seamGlow: Float = 0f,
  glowColor: Color = GoldenAmber,
  size: Dp = 84.dp,
  modifier: Modifier = Modifier,
) {
  val customBitmap = remember(imageBase64) { decodeBase64Image(imageBase64) }
  val startColor = remember(gradientStartHex) {
    CustomChestCodec.parseColor(gradientStartHex, Color(0xFFFF2E4C))
  }
  val brush = remember(gradientStartHex, gradientEndHex, gradientDirection) {
    CustomChestCodec.gradientBrush(gradientStartHex, gradientEndHex, gradientDirection)
  }

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    // Soft ambient halo intensifying with seamGlow & lidOpenProgress
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            glowColor.copy(alpha = (0.26f + seamGlow * 0.24f + lidOpenProgress * 0.25f).coerceAtMost(0.85f)),
            startColor.copy(alpha = 0.16f),
            Color.Transparent,
          ),
          center = center,
          radius = this.size.minDimension * 0.58f,
        ),
        radius = this.size.minDimension * 0.58f,
        center = center,
      )
    }

    if (customBitmap != null) {
      val openScale = 1f + lidOpenProgress * 0.08f
      Box(
        modifier = Modifier
          .size(size * 0.84f)
          .scale(openScale)
          .clip(RoundedCornerShape(22.dp))
          .background(brush)
          .border(3.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), GoldenAmber)), RoundedCornerShape(22.dp))
          .padding(5.dp),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          bitmap = customBitmap.asImageBitmap(),
          contentDescription = "Imagen del cofre",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(17.dp)),
        )
      }
    } else {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = this.size.width
        val h = this.size.height
        val bodyLeft = w * 0.14f
        val bodyWidth = w * 0.72f
        val bodyTop = h * 0.44f
        val bodyHeight = h * 0.42f

        // Light beam emerging from inside when lid opens
        if (lidOpenProgress > 0.05f) {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.95f * lidOpenProgress),
                glowColor.copy(alpha = 0.80f * lidOpenProgress),
                Color.Transparent,
              ),
              center = Offset(w * 0.5f, bodyTop),
              radius = w * (0.38f + lidOpenProgress * 0.20f),
            ),
            center = Offset(w * 0.5f, bodyTop),
            radius = w * (0.38f + lidOpenProgress * 0.20f),
          )
        }

        // Chest lower base with custom gradient
        drawRoundRect(
          brush = brush,
          topLeft = Offset(bodyLeft, bodyTop),
          size = Size(bodyWidth, bodyHeight),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        // Subtle inner bottom shadow
        drawRoundRect(
          color = Color.Black.copy(alpha = 0.24f),
          topLeft = Offset(bodyLeft, bodyTop + bodyHeight * 0.58f),
          size = Size(bodyWidth, bodyHeight * 0.42f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Metallic border on base
        drawRoundRect(
          color = Color(0xFFFFD166).copy(alpha = 0.92f),
          topLeft = Offset(bodyLeft, bodyTop),
          size = Size(bodyWidth, bodyHeight),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
          style = Stroke(width = w * 0.036f),
        )

        // Vertical straps on base
        val strapW = w * 0.065f
        drawRect(
          color = Color(0xFFFFE599).copy(alpha = 0.85f),
          topLeft = Offset(bodyLeft + bodyWidth * 0.16f, bodyTop),
          size = Size(strapW, bodyHeight),
        )
        drawRect(
          color = Color(0xFFFFE599).copy(alpha = 0.85f),
          topLeft = Offset(bodyLeft + bodyWidth * 0.84f - strapW, bodyTop),
          size = Size(strapW, bodyHeight),
        )

        // Glowing pressure light leaking through the lid seam right before it opens!
        if (seamGlow > 0.12f && lidOpenProgress < 0.35f) {
          drawLine(
            brush = Brush.horizontalGradient(
              listOf(Color.Transparent, Color.White.copy(alpha = seamGlow), glowColor.copy(alpha = seamGlow), Color.Transparent)
            ),
            start = Offset(bodyLeft, bodyTop + h * 0.01f),
            end = Offset(bodyLeft + bodyWidth, bodyTop + h * 0.01f),
            strokeWidth = w * (0.025f + seamGlow * 0.045f),
            cap = StrokeCap.Round,
          )
        }

        // Chest lid (lifts up & tilts open as lidOpenProgress goes 0 -> 1)
        val lidLift = h * 0.23f * lidOpenProgress
        val lidHeight = h * 0.26f * (1f - lidOpenProgress * 0.25f)
        val lidTop = bodyTop - lidHeight + h * 0.03f - lidLift
        drawRoundRect(
          brush = brush,
          topLeft = Offset(bodyLeft - w * 0.03f, lidTop),
          size = Size(bodyWidth + w * 0.06f, lidHeight),
          cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
        )
        // Top highlight gloss on lid
        drawRoundRect(
          color = Color.White.copy(alpha = 0.28f),
          topLeft = Offset(bodyLeft + w * 0.03f, lidTop + h * 0.035f),
          size = Size(bodyWidth - w * 0.06f, lidHeight * 0.34f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        drawRoundRect(
          color = Color(0xFFFFD166),
          topLeft = Offset(bodyLeft - w * 0.03f, lidTop),
          size = Size(bodyWidth + w * 0.06f, lidHeight),
          cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
          style = Stroke(width = w * 0.036f),
        )

        // Center golden lock clasp
        val claspW = w * 0.16f
        val claspH = h * 0.17f
        val claspTop = bodyTop - claspH * 0.32f - lidLift * 0.35f
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B))),
          topLeft = Offset(w * 0.5f - claspW * 0.5f, claspTop),
          size = Size(claspW, claspH),
          cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawCircle(
          color = Color(0xFF1E1B4B),
          radius = w * 0.026f,
          center = Offset(w * 0.5f, claspTop + claspH * 0.48f),
        )
      }
    }
  }
}

@Composable
private fun RarityFlashOverlay(
  rarity: ChestFlashRarity,
  accentColor: Color,
  progress: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.46f
    val maxDim = size.maxDimension
    // Slower sustain curve so the flash stays radiant longer before fading smoothly
    val fadeOut = when {
      progress < 0.25f -> (progress / 0.25f)
      else -> (1f - (progress - 0.25f) / 0.75f).coerceIn(0f, 1f)
    }
    val grow = (progress * 1.25f).coerceAtMost(1f)

    when (rarity) {
      ChestFlashRarity.COMMON -> {
        // Very small white flash
        val r = maxDim * 0.20f * grow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f * fadeOut), Color.Transparent),
            center = Offset(cx, cy),
            radius = r.coerceAtLeast(1f),
          ),
          center = Offset(cx, cy),
          radius = r,
        )
      }

      ChestFlashRarity.RARE -> {
        // Noticeably larger flash than common
        val r = maxDim * 0.46f * grow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color.White.copy(alpha = 0.94f * fadeOut),
              accentColor.copy(alpha = 0.72f * fadeOut),
              Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = r.coerceAtLeast(1f),
          ),
          center = Offset(cx, cy),
          radius = r,
        )
        drawCircle(
          color = accentColor.copy(alpha = 0.70f * fadeOut),
          radius = maxDim * 0.40f * progress,
          center = Offset(cx, cy),
          style = Stroke(width = 10f * fadeOut + 2f),
        )
      }

      ChestFlashRarity.SKIN -> {
        // Radiant GOLDEN flash with starburst rays!
        val r = maxDim * 0.66f * grow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFFFFFBEB).copy(alpha = 0.98f * fadeOut),
              Color(0xFFFFD166).copy(alpha = 0.88f * fadeOut),
              Color(0xFFF59E0B).copy(alpha = 0.48f * fadeOut),
              Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = r.coerceAtLeast(1f),
          ),
          center = Offset(cx, cy),
          radius = r,
        )
        drawCircle(
          color = Color(0xFFFFE580).copy(alpha = 0.75f * fadeOut),
          radius = maxDim * 0.50f * progress,
          center = Offset(cx, cy),
          style = Stroke(width = 12f * fadeOut + 2f),
        )
        val rayCount = 14
        for (i in 0 until rayCount) {
          val angle = (2.0 * PI * i / rayCount) + progress * 0.55
          val rayLen = maxDim * 0.60f * grow
          drawLine(
            color = Color(0xFFFFE580).copy(alpha = 0.88f * fadeOut),
            start = Offset(cx, cy),
            end = Offset(cx + (cos(angle) * rayLen).toFloat(), cy + (sin(angle) * rayLen).toFloat()),
            strokeWidth = 11f * fadeOut + 3f,
            cap = StrokeCap.Round,
          )
        }
      }

      ChestFlashRarity.MEGA_SURPRISE -> {
        // Massive PURPLE flash with triple shockwaves & electric violet beams!
        val r = maxDim * 0.90f * grow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFFFAF5FF).copy(alpha = 0.99f * fadeOut),
              Color(0xFFD946EF).copy(alpha = 0.92f * fadeOut),
              Color(0xFF9333EA).copy(alpha = 0.72f * fadeOut),
              Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = r.coerceAtLeast(1f),
          ),
          center = Offset(cx, cy),
          radius = r,
        )
        drawCircle(
          color = Color(0xFFE879F9).copy(alpha = 0.88f * fadeOut),
          radius = maxDim * 0.64f * progress,
          center = Offset(cx, cy),
          style = Stroke(width = 18f * fadeOut + 3f),
        )
        drawCircle(
          color = Color(0xFFA855F7).copy(alpha = 0.72f * fadeOut),
          radius = maxDim * 0.44f * progress,
          center = Offset(cx, cy),
          style = Stroke(width = 12f * fadeOut + 2f),
        )
        val rayCount = 18
        for (i in 0 until rayCount) {
          val angle = (2.0 * PI * i / rayCount) - progress * 0.75
          val rayLen = maxDim * 0.80f * grow
          drawLine(
            color = Color(0xFFF0ABFC).copy(alpha = 0.88f * fadeOut),
            start = Offset(cx, cy),
            end = Offset(cx + (cos(angle) * rayLen).toFloat(), cy + (sin(angle) * rayLen).toFloat()),
            strokeWidth = 13f * fadeOut + 3f,
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }
}

private fun decodeBase64Image(base64: String) =
  if (base64.isBlank()) {
    null
  } else {
    runCatching {
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
  }

@Suppress("DEPRECATION")
private fun getSystemVibrator(context: Context): Vibrator? = runCatching {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    mgr?.defaultVibrator
  } else {
    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }
}.getOrNull()

@Suppress("DEPRECATION")
private fun triggerSlowChestTrembleVibration(context: Context) {
  runCatching {
    val vibrator = getSystemVibrator(context) ?: return
    if (!vibrator.hasVibrator()) return
    // Longer, slower, rhythmic rising rumble (~2.85 seconds) matching the heavier chest tremble
    val timings = longArrayOf(
      0, 140, 120, 150, 110, 165, 100, 180, 90, 200, 85, 220, 75, 250, 65, 280, 60, 320, 50, 200
    )
    val amplitudes = intArrayOf(
      0, 65, 0, 80, 0, 100, 0, 125, 0, 150, 0, 175, 0, 205, 0, 230, 0, 250, 0, 255
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    } else {
      vibrator.vibrate(timings, -1)
    }
  }
}

@Suppress("DEPRECATION")
private fun triggerSubtleTickVibration(context: Context) {
  runCatching {
    val vibrator = getSystemVibrator(context) ?: return
    if (!vibrator.hasVibrator()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator.vibrate(VibrationEffect.createOneShot(18L, 85))
    } else {
      vibrator.vibrate(18L)
    }
  }
}

@Suppress("DEPRECATION")
private fun triggerChestBurstVibration(context: Context, rarity: ChestFlashRarity) {
  runCatching {
    val vibrator = getSystemVibrator(context) ?: return
    if (!vibrator.hasVibrator()) return
    val duration = when (rarity) {
      ChestFlashRarity.COMMON -> 85L
      ChestFlashRarity.RARE -> 160L
      ChestFlashRarity.SKIN -> 250L
      ChestFlashRarity.MEGA_SURPRISE -> 360L
    }
    val amp = when (rarity) {
      ChestFlashRarity.COMMON -> 120
      ChestFlashRarity.RARE -> 185
      ChestFlashRarity.SKIN -> 240
      ChestFlashRarity.MEGA_SURPRISE -> 255
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
    } else {
      vibrator.vibrate(duration)
    }
  }
}

@Suppress("DEPRECATION")
private fun cancelVibration(context: Context) {
  runCatching {
    getSystemVibrator(context)?.cancel()
  }
}
