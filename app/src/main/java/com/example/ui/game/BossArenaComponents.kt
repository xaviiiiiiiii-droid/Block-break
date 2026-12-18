package com.example.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.ActiveBlockSkin
import com.example.game.BossCatalog
import com.example.game.BossFaceImageCodec
import com.example.game.BossStyle
import com.example.ui.theme.BlockPalettes
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val NeonGreenFire = Color(0xFF39FF14)
private val DeepCrimsonSkull = Color(0xFFD90429)
private val OrangeFire = Color(0xFFFF6D00)

@Composable
fun BossArenaHud(
  uiState: GameUiState,
  onBossAvatarPositioned: (LayoutCoordinates) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bossDef =
    remember(uiState.activeBoss, uiState.bossRound) {
      uiState.activeBoss ?: BossCatalog.bossForRound(uiState.bossRound)
    }
  val hitFlash = remember { Animatable(0f) }
  val shakeX = remember { Animatable(0f) }
  val damagePop = remember { Animatable(1f) }
  val screamPulse = remember { Animatable(0f) }

  LaunchedEffect(uiState.bossHitAnimKey) {
    if (uiState.bossHitAnimKey > 0) {
      delay(220L)
      launch {
        hitFlash.snapTo(1f)
        hitFlash.animateTo(0f, animationSpec = tween(durationMillis = 320))
      }
      launch {
        damagePop.snapTo(0f)
        damagePop.animateTo(1f, animationSpec = tween(durationMillis = 680))
      }
      val pattern = listOf(-10f, 10f, -7f, 6f, 0f)
      for (dx in pattern) {
        shakeX.animateTo(dx, animationSpec = tween(durationMillis = 42))
      }
    }
  }

  LaunchedEffect(uiState.bossScreamAnimKey) {
    if (uiState.bossScreamAnimKey > 0) {
      launch {
        screamPulse.snapTo(1f)
        screamPulse.animateTo(0f, animationSpec = tween(durationMillis = 1200))
      }
      val screamShake = listOf(-16f, 16f, -14f, 14f, -10f, 10f, -6f, 6f, 0f)
      for (dx in screamShake) {
        shakeX.animateTo(dx, animationSpec = tween(durationMillis = 55))
      }
    }
  }

  var activeAnimFrameBase64 by remember(bossDef.id) { mutableStateOf<String?>(null) }
  var playingAnimLabel by remember(bossDef.id) { mutableStateOf<String?>(null) }

  LaunchedEffect(uiState.activeBossAnimationKey, uiState.activeBossAnimationName, bossDef.id) {
    val targetName = uiState.activeBossAnimationName.trim()
    if (uiState.activeBossAnimationKey <= 0 || targetName.isEmpty()) {
      activeAnimFrameBase64 = null
      playingAnimLabel = null
      return@LaunchedEffect
    }
    val anim =
      bossDef.animations.firstOrNull { it.name.trim().equals(targetName, ignoreCase = true) }
    if (anim == null || anim.framesBase64.isEmpty()) {
      activeAnimFrameBase64 = null
      playingAnimLabel = null
      return@LaunchedEffect
    }
    playingAnimLabel = anim.name
    val frameMs = anim.frameDurationMs.coerceIn(60, 2000).toLong()
    val loops = if (anim.framesBase64.size <= 3) 3 else 2
    repeat(loops) {
      for (frame in anim.framesBase64) {
        activeAnimFrameBase64 = frame
        delay(frameMs)
      }
    }
    activeAnimFrameBase64 = null
    playingAnimLabel = null
  }

  val phase = uiState.bossPhase
  val activeAccent =
    when (phase) {
      2 -> NeonGreenFire
      1 -> OrangeFire
      else -> bossDef.accentColor
    }
  val borderTint =
    when (phase) {
      2 -> DeepCrimsonSkull
      1 -> OrangeFire
      else -> bossDef.accentColor
    }
  val dangerSoon = uiState.bossMovesUntilAttack <= 1
  val timedUrgent = (uiState.bossTimedSecondsLeft ?: 99) <= 5
  val hpFraction =
    (uiState.bossHp.toFloat() / uiState.bossMaxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

  Surface(
    color =
      when (phase) {
        2 -> Color(0xFF2B0B14)
        1 -> Color(0xFF2A140B)
        else -> CardGlassElevated
      },
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = if (phase > 0) 2.dp else 1.5.dp,
          color = borderTint.copy(alpha = 0.85f),
          shape = RoundedCornerShape(18.dp),
        )
        .testTag("boss_arena_hud"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Boss Avatar (supports drawn/photo face + Calavera Skull + animated orange/green fire)
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(66.dp)
            .graphicsLayer {
              translationX = shakeX.value
              val scale = 1f + screamPulse.value * 0.16f
              scaleX = scale
              scaleY = scale
            }
            .onGloballyPositioned(onBossAvatarPositioned),
      ) {
        BossAvatarView(
          style = bossDef.style,
          accentColor = bossDef.accentColor,
          faceImageBase64 = activeAnimFrameBase64 ?: bossDef.faceImageBase64,
          phase = phase,
          hitFlash = hitFlash.value,
          screamPulse = screamPulse.value,
          modifier = Modifier.fillMaxSize(),
        )
        if (playingAnimLabel != null) {
          Surface(
            color = GoldenAmber.copy(alpha = 0.92f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.align(Alignment.BottomCenter),
          ) {
            Text(
              text = playingAnimLabel.orEmpty(),
              style = MaterialTheme.typography.labelSmall,
              color = NightBgTop,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            )
          }
        }
        if (uiState.bossHitAnimKey > 0 && uiState.lastBossDamage > 0 && damagePop.value < 0.96f) {
          val t = damagePop.value
          Surface(
            color = CoralFlame,
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier.graphicsLayer {
                translationY = -14f - 28f * t
                alpha = (1f - t).coerceIn(0f, 1f)
              },
          ) {
            Text(
              text = "-${uiState.lastBossDamage}",
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = uiState.bossName.ifBlank { bossDef.name },
            style = MaterialTheme.typography.titleMedium,
            color = if (phase == 2) Color(0xFFFFCDD2) else TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Surface(
            color = activeAccent.copy(alpha = 0.22f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text =
                when {
                  phase == 2 -> "FURIA FINAL"
                  phase == 1 -> "EN LLAMAS"
                  bossDef.isFinalBuiltIn -> "JEFE FINAL"
                  else -> "Boss ${uiState.bossRound}"
                },
              style = MaterialTheme.typography.labelSmall,
              color = activeAccent,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        LinearProgressIndicator(
          progress = { hpFraction },
          modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
          color = activeAccent,
          trackColor = NightBgTop,
          strokeCap = StrokeCap.Round,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${uiState.bossHp} / ${uiState.bossMaxHp} HP",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.testTag("boss_hp_text"),
          )

          Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (uiState.bossTimedSecondsLeft != null) {
              Surface(
                color =
                  if (timedUrgent) CoralFlame.copy(alpha = 0.32f)
                  else NightBgTop.copy(alpha = 0.72f),
                shape = RoundedCornerShape(8.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = if (timedUrgent) CoralFlame else NeonGreenFire,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = "${uiState.bossTimedSecondsLeft}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (timedUrgent) CoralFlame else NeonGreenFire,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            Surface(
              color =
                if (dangerSoon) CoralFlame.copy(alpha = 0.28f)
                else NightBgTop.copy(alpha = 0.65f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector =
                    when {
                      phase > 0 -> Icons.Rounded.LocalFireDepartment
                      dangerSoon -> Icons.Rounded.Warning
                      else -> Icons.Rounded.Shield
                    },
                  contentDescription = null,
                  tint = if (dangerSoon) CoralFlame else GoldenAmber,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = "Ataque: ${uiState.bossMovesUntilAttack}",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (dangerSoon) CoralFlame else GoldenAmber,
                )
              }
            }

            if (phase >= 2 && bossDef.nearDeathArmorPercent > 0) {
              Surface(
                color = DeepCrimsonSkull.copy(alpha = 0.32f),
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = "🛡️",
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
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
fun BossAvatarView(
  style: BossStyle,
  accentColor: Color,
  faceImageBase64: String = "",
  phase: Int = 0,
  hitFlash: Float = 0f,
  screamPulse: Float = 0f,
  modifier: Modifier = Modifier,
) {
  val faceBitmap =
    remember(faceImageBase64) {
      if (faceImageBase64.isNotBlank()) BossFaceImageCodec.decodeFaceBitmap(faceImageBase64) else null
    }

  val fireAnim = rememberInfiniteTransition(label = "boss_fire")
  val flamePhase by
    fireAnim.animateFloat(
      initialValue = 0f,
      targetValue = (2.0 * PI).toFloat(),
      animationSpec = infiniteRepeatable(animation = tween(720, easing = LinearEasing), repeatMode = RepeatMode.Restart),
      label = "flame_phase",
    )

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    // Background fire / scream aura behind the face
    if (phase > 0 || screamPulse > 0.02f) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val outerFireColor = if (phase >= 2) NeonGreenFire else OrangeFire
        val innerFireColor = if (phase >= 2) Color(0xFFB9FBC0) else GoldenAmber

        // Animated flickering flame tongues around top & sides
        for (i in 0 until 7) {
          val angle = -PI.toFloat() * 0.92f + (i / 6f) * PI.toFloat() * 0.84f
          val flicker = 0.5f + 0.5f * sin(flamePhase + i * 1.15f)
          val baseR = w * 0.36f
          val tipR = w * (0.48f + 0.14f * flicker)
          val cx = w / 2f
          val cy = h * 0.52f
          val pLeft = Offset(cx + cos(angle - 0.18f) * baseR, cy + sin(angle - 0.18f) * baseR)
          val pRight = Offset(cx + cos(angle + 0.18f) * baseR, cy + sin(angle + 0.18f) * baseR)
          val pTip = Offset(cx + cos(angle) * tipR, cy + sin(angle) * tipR - h * 0.08f * flicker)
          val flamePath =
            Path().apply {
              moveTo(pLeft.x, pLeft.y)
              lineTo(pTip.x, pTip.y)
              lineTo(pRight.x, pRight.y)
              close()
            }
          drawPath(flamePath, color = outerFireColor.copy(alpha = 0.88f))
          val innerTip = Offset(cx + cos(angle) * (tipR * 0.82f), cy + sin(angle) * (tipR * 0.82f))
          val innerPath =
            Path().apply {
              moveTo(pLeft.x * 0.5f + cx * 0.5f, pLeft.y * 0.5f + cy * 0.5f)
              lineTo(innerTip.x, innerTip.y)
              lineTo(pRight.x * 0.5f + cx * 0.5f, pRight.y * 0.5f + cy * 0.5f)
              close()
            }
          drawPath(innerPath, color = innerFireColor.copy(alpha = 0.85f))
        }

        if (screamPulse > 0.02f) {
          val waveProgress = 1f - screamPulse
          drawCircle(
            color = outerFireColor.copy(alpha = screamPulse * 0.85f),
            radius = w * (0.38f + 0.45f * waveProgress),
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = 3.5.dp.toPx()),
          )
        }
      }
    }

    if (faceBitmap != null) {
      val frameColor =
        when (phase) {
          2 -> NeonGreenFire
          1 -> OrangeFire
          else -> accentColor
        }
      Box(
        modifier =
          Modifier.fillMaxSize(0.84f)
            .clip(RoundedCornerShape(16.dp))
            .background(NightBgTop)
            .border(2.dp, frameColor, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          bitmap = faceBitmap,
          contentDescription = "Cara del jefe",
          contentScale = ContentScale.Crop,
          colorFilter =
            when {
              hitFlash > 0.2f -> ColorFilter.tint(Color.White.copy(alpha = hitFlash * 0.55f), BlendMode.SrcAtop)
              phase >= 2 -> ColorFilter.tint(DeepCrimsonSkull.copy(alpha = 0.42f), BlendMode.SrcAtop)
              phase == 1 -> ColorFilter.tint(OrangeFire.copy(alpha = 0.25f), BlendMode.SrcAtop)
              else -> null
            },
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else {
      BossAvatarCanvas(
        style = style,
        accentColor = accentColor,
        phase = phase,
        hitFlash = hitFlash,
        screamPulse = screamPulse,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun BossAvatarCanvas(
  style: BossStyle,
  accentColor: Color,
  phase: Int,
  hitFlash: Float,
  screamPulse: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    if (style == BossStyle.SKULL) {
      // Calavera Boss custom skull art!
      // Normal: bone white; Phase 1: warm scorched bone; Phase 2: CRIMSON RED with GREEN eyes!
      val rawSkullColor =
        when (phase) {
          2 -> DeepCrimsonSkull
          1 -> Color(0xFFFFE5B4)
          else -> Color(0xFFF3F4F6)
        }
      val skullColor = lerp(rawSkullColor, Color.White, hitFlash)
      val socketColor = if (phase >= 2) Color(0xFF1A0005) else Color(0xFF141824)
      val eyeGlow =
        when (phase) {
          2 -> NeonGreenFire
          1 -> OrangeFire
          else -> CoralFlame
        }

      // Outer glow
      drawCircle(
        color = eyeGlow.copy(alpha = 0.26f + hitFlash * 0.4f),
        radius = w * 0.46f,
        center = Offset(w / 2f, h * 0.52f),
      )

      // Upper cranium dome
      drawOval(
        color = skullColor,
        topLeft = Offset(w * 0.16f, h * 0.16f),
        size = Size(w * 0.68f, h * 0.54f),
      )

      // Cheekbones + jaw (opens wider during scream!)
      val jawDrop = screamPulse * h * 0.08f
      drawRoundRect(
        color = skullColor,
        topLeft = Offset(w * 0.27f, h * 0.58f + jawDrop * 0.5f),
        size = Size(w * 0.46f, h * 0.26f + jawDrop * 0.4f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
      )

      // Skull outline crack on forehead
      val crack =
        Path().apply {
          moveTo(w * 0.54f, h * 0.18f)
          lineTo(w * 0.49f, h * 0.27f)
          lineTo(w * 0.55f, h * 0.33f)
        }
      drawPath(crack, color = socketColor.copy(alpha = 0.7f), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))

      // Deep menacing eye sockets
      val eyeY = h * 0.44f
      drawOval(
        color = socketColor,
        topLeft = Offset(w * 0.26f, eyeY - h * 0.075f),
        size = Size(w * 0.18f, h * 0.16f),
      )
      drawOval(
        color = socketColor,
        topLeft = Offset(w * 0.56f, eyeY - h * 0.075f),
        size = Size(w * 0.18f, h * 0.16f),
      )

      // Glowing pupils
      val pupilR = w * (if (phase > 0) 0.055f else 0.042f)
      drawCircle(color = eyeGlow, radius = pupilR, center = Offset(w * 0.36f, eyeY + h * 0.005f))
      drawCircle(color = eyeGlow, radius = pupilR, center = Offset(w * 0.64f, eyeY + h * 0.005f))
      drawCircle(color = Color.White, radius = pupilR * 0.45f, center = Offset(w * 0.36f, eyeY))
      drawCircle(color = Color.White, radius = pupilR * 0.45f, center = Offset(w * 0.64f, eyeY))

      // Nasal triangle cavity
      val nose =
        Path().apply {
          moveTo(w * 0.50f, h * 0.50f)
          lineTo(w * 0.45f, h * 0.59f)
          lineTo(w * 0.55f, h * 0.59f)
          close()
        }
      drawPath(nose, color = socketColor)

      // Mouth / screaming jaw + teeth
      val mouthTop = h * 0.64f
      val mouthHeight = h * (0.12f + screamPulse * 0.11f)
      drawRoundRect(
        color = socketColor,
        topLeft = Offset(w * 0.32f, mouthTop),
        size = Size(w * 0.36f, mouthHeight),
        cornerRadius = CornerRadius(4f, 4f),
      )
      // Teeth bars
      for (i in 1..3) {
        val tx = w * (0.32f + 0.36f * (i / 4f))
        drawLine(
          color = skullColor,
          start = Offset(tx, mouthTop),
          end = Offset(tx, mouthTop + mouthHeight * 0.45f),
          strokeWidth = 2.dp.toPx(),
        )
      }

      if (hitFlash > 0.05f) {
        drawCircle(
          color = Color.White.copy(alpha = hitFlash * 0.65f),
          radius = w * 0.46f,
          center = Offset(w / 2f, h / 2f),
          style = Stroke(width = 4.dp.toPx()),
        )
      }
      return@Canvas
    }

    val effectiveAccent =
      when (phase) {
        2 -> DeepCrimsonSkull
        1 -> OrangeFire
        else -> accentColor
      }
    val baseFill = lerp(effectiveAccent.copy(alpha = 0.88f), Color.White, hitFlash)
    val darkCore = lerp(NightBgTop, CoralFlame, hitFlash * 0.7f)

    // Aura outer ring
    drawCircle(
      color = (if (phase >= 2) NeonGreenFire else effectiveAccent).copy(alpha = 0.24f + hitFlash * 0.4f),
      radius = w * 0.48f,
      center = Offset(w / 2f, h / 2f),
    )

    // Horns / Crown silhouette
    val crown =
      Path().apply {
        when (style) {
          BossStyle.GOLEM -> {
            moveTo(w * 0.22f, h * 0.3f)
            lineTo(w * 0.14f, h * 0.1f)
            lineTo(w * 0.36f, h * 0.22f)
            lineTo(w * 0.64f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.1f)
            lineTo(w * 0.78f, h * 0.3f)
            close()
          }
          BossStyle.SPECTER -> {
            moveTo(w * 0.2f, h * 0.35f)
            lineTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.8f, h * 0.35f)
            close()
          }
          BossStyle.TITAN, BossStyle.EMPEROR, BossStyle.SKULL -> {
            moveTo(w * 0.18f, h * 0.3f)
            lineTo(w * 0.25f, h * 0.08f)
            lineTo(w * 0.42f, h * 0.2f)
            lineTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.58f, h * 0.2f)
            lineTo(w * 0.75f, h * 0.08f)
            lineTo(w * 0.82f, h * 0.3f)
            close()
          }
        }
      }
    drawPath(crown, color = GoldenAmber.copy(alpha = 0.92f))

    // Main blocky boss body
    drawRoundRect(
      color = baseFill,
      topLeft = Offset(w * 0.16f, h * 0.22f),
      size = Size(w * 0.68f, h * 0.64f),
      cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
    )
    drawRoundRect(
      color = darkCore,
      topLeft = Offset(w * 0.24f, h * 0.32f),
      size = Size(w * 0.52f, h * 0.44f),
      cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
    )

    // Angry glowing eyes
    val eyeY = h * 0.48f
    val eyeCol = if (phase >= 2) NeonGreenFire else effectiveAccent
    drawCircle(color = Color.White, radius = w * 0.075f, center = Offset(w * 0.38f, eyeY))
    drawCircle(color = Color.White, radius = w * 0.075f, center = Offset(w * 0.62f, eyeY))
    drawCircle(color = eyeCol, radius = w * 0.04f, center = Offset(w * 0.39f, eyeY))
    drawCircle(color = eyeCol, radius = w * 0.04f, center = Offset(w * 0.61f, eyeY))

    // Grimace mouth
    drawRoundRect(
      color = baseFill.copy(alpha = 0.9f),
      topLeft = Offset(w * 0.34f, h * 0.62f),
      size = Size(w * 0.32f, h * (0.08f + screamPulse * 0.07f)),
      cornerRadius = CornerRadius(4f, 4f),
    )

    if (hitFlash > 0.05f) {
      drawCircle(
        color = Color.White.copy(alpha = hitFlash * 0.6f),
        radius = w * 0.48f,
        center = Offset(w / 2f, h / 2f),
        style = Stroke(width = 4.dp.toPx()),
      )
    }
  }
}

@Composable
fun BossProjectileOverlay(
  blastAnimKey: Int,
  clearedRows: Set<Int>,
  clearedCols: Set<Int>,
  gridSize: Int,
  bossRound: Int,
  bossAccentColor: Color = CoralFlame,
  activeSkin: ActiveBlockSkin,
  arenaCoords: LayoutCoordinates?,
  boardCoords: LayoutCoordinates?,
  bossCoords: LayoutCoordinates?,
) {
  if (blastAnimKey <= 0 || (clearedRows.isEmpty() && clearedCols.isEmpty())) return
  if (arenaCoords == null || boardCoords == null || bossCoords == null) return
  if (!arenaCoords.isAttached || !boardCoords.isAttached || !bossCoords.isAttached) return

  val progress = remember(blastAnimKey) { Animatable(0f) }
  LaunchedEffect(blastAnimKey) {
    progress.snapTo(0f)
    progress.animateTo(1f, animationSpec = tween(durationMillis = 390, easing = FastOutSlowInEasing))
  }

  val t = progress.value
  if (t >= 0.99f) return

  val density = LocalDensity.current
  val arenaOrigin = arenaCoords.boundsInRoot().topLeft
  val boardBounds = boardCoords.boundsInRoot()
  val bossCenter = bossCoords.boundsInRoot().center - arenaOrigin
  val paddingPx = with(density) { 8.dp.toPx() }
  val innerWidth = (boardBounds.width - paddingPx * 2f).coerceAtLeast(1f)
  val cellPx = innerWidth / gridSize.coerceAtLeast(1)

  val origins =
    remember(blastAnimKey, clearedRows, clearedCols, boardBounds) {
      buildList {
        clearedRows.forEach { r ->
          add(
            Offset(
              x = (boardBounds.left - arenaOrigin.x) + boardBounds.width / 2f,
              y = (boardBounds.top - arenaOrigin.y) + paddingPx + (r + 0.5f) * cellPx,
            )
          )
        }
        clearedCols.forEach { c ->
          add(
            Offset(
              x = (boardBounds.left - arenaOrigin.x) + paddingPx + (c + 0.5f) * cellPx,
              y = (boardBounds.top - arenaOrigin.y) + boardBounds.height / 2f,
            )
          )
        }
      }.take(6)
    }

  Canvas(modifier = Modifier.fillMaxSize()) {
    val blockSize = (cellPx * 0.78f).coerceIn(18.dp.toPx(), 34.dp.toPx())
    val total = origins.size.coerceAtLeast(1)

    origins.forEachIndexed { idx, start ->
      val fanOffset = (idx - (total - 1) / 2f) * 38.dp.toPx()
      val control =
        Offset(
          x = (start.x + bossCenter.x) / 2f + fanOffset,
          y = (start.y + bossCenter.y) / 2f - 24.dp.toPx(),
        )
      val inv = 1f - t
      val pos =
        Offset(
          x = inv * inv * start.x + 2f * inv * t * control.x + t * t * bossCenter.x,
          y = inv * inv * start.y + 2f * inv * t * control.y + t * t * bossCenter.y,
        )
      val tailT = (t - 0.14f).coerceAtLeast(0f)
      val tailInv = 1f - tailT
      val tailPos =
        Offset(
          x = tailInv * tailInv * start.x + 2f * tailInv * tailT * control.x + tailT * tailT * bossCenter.x,
          y = tailInv * tailInv * start.y + 2f * tailInv * tailT * control.y + tailT * tailT * bossCenter.y,
        )

      val paletteColor = BlockPalettes[(idx + bossRound) % BlockPalettes.size].highlight
      drawLine(
        color = paletteColor.copy(alpha = (1f - t * 0.5f) * 0.85f),
        start = tailPos,
        end = pos,
        strokeWidth = blockSize * 0.45f,
        cap = StrokeCap.Round,
      )

      val scale = 1f + 0.25f * sin(t * PI.toFloat())
      val curSize = blockSize * scale
      drawGlossyCell(
        topLeft = Offset(pos.x - curSize / 2f, pos.y - curSize / 2f),
        cellSize = curSize,
        colorIndex = idx + bossRound,
        hasGem = false,
        alpha = (1f - (t - 0.82f).coerceAtLeast(0f) / 0.18f).coerceIn(0f, 1f),
        activeSkin = activeSkin,
      )
    }

    // Impact ring on Boss when projectiles strike
    if (t >= 0.72f) {
      val impact = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
      drawCircle(
        color = bossAccentColor.copy(alpha = (1f - impact) * 0.9f),
        radius = 22.dp.toPx() + 42.dp.toPx() * impact,
        center = bossCenter,
        style = Stroke(width = (6.dp.toPx() * (1f - impact)).coerceAtLeast(2f)),
      )
      drawCircle(
        color = Color.White.copy(alpha = (1f - impact) * 0.75f),
        radius = 18.dp.toPx() * (1f - impact * 0.4f),
        center = bossCenter,
      )
    }
  }
}
