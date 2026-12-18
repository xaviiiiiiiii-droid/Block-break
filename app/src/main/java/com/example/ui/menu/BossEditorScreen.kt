package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomBoss
import com.example.game.BossAnimationDef
import com.example.game.BossAttackPresetsCatalog
import com.example.game.BossAttackType
import com.example.game.BossCatalog
import com.example.game.BossDef
import com.example.game.BossFaceImageCodec
import com.example.game.BossScreamSoundPreset
import com.example.game.BossScreamTrigger
import com.example.game.BossStudioJsonCodec
import com.example.game.BossStyle
import com.example.game.parseHexColor
import com.example.ui.game.BossAvatarView
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.SurfaceBoard
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class BossFaceSource(val label: String) {
  DRAW("Dibujar"),
  PHOTO("Foto"),
  AVATAR("Avatar"),
}

private enum class BossStudioTab(val label: String, val icon: ImageVector) {
  BASIC("Básico", Icons.Rounded.Face),
  STATS("Stats", Icons.Rounded.Tune),
  ANIMATIONS("Animación", Icons.Rounded.Movie),
  SOUNDS("Sonidos", Icons.Rounded.GraphicEq),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BossEditorScreen(
  onPublishBoss: (CustomBoss) -> Unit,
  onTestPlayBoss: (BossDef) -> Unit,
  onPreviewScreamSound: (soundPresetId: String, customAudioUri: String) -> Unit = { _, _ -> },
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val defaultPreset = BossAttackPresetsCatalog.findById("CALAVERA_INFERNAL")

  var activeTab by remember { mutableStateOf(BossStudioTab.BASIC) }

  // Identity & Face
  var name by remember { mutableStateOf("") }
  var subtitle by remember { mutableStateOf("") }
  var accentHex by remember { mutableStateOf(defaultPreset.suggestedAccentHex) }
  var baseStyle by remember { mutableStateOf(defaultPreset.suggestedStyle) }
  var faceSource by remember { mutableStateOf(BossFaceSource.DRAW) }
  var pickedPhotoBase64 by remember { mutableStateOf("") }
  var photoError by remember { mutableStateOf<String?>(null) }
  val faceStrokes = remember { mutableStateListOf<BossDrawStroke>() }

  // Combat & Numeric Text Fields (clean, flexible, no chip clutter!)
  var selectedPresetId by remember { mutableStateOf(defaultPreset.id) }
  var hpText by remember { mutableStateOf(defaultPreset.suggestedHp.toString()) }
  var damagePerLineText by remember { mutableStateOf(defaultPreset.suggestedDamagePerLine.toString()) }
  var rewardCoinsText by remember { mutableStateOf("400") }
  var attackType by remember { mutableStateOf(defaultPreset.attackType) }
  var attackIntervalMovesText by remember { mutableStateOf(defaultPreset.attackIntervalMoves.toString()) }
  var attackBlockCountText by remember { mutableStateOf(defaultPreset.attackBlockCount.toString()) }
  var timedAttackSecText by remember { mutableStateOf(defaultPreset.timedAttackIntervalSec.toString()) }
  var timedDeleteMinText by remember { mutableStateOf(defaultPreset.timedDeleteMin.toString()) }
  var timedDeleteMaxText by remember { mutableStateOf(defaultPreset.timedDeleteMax.toString()) }
  var halfHpEnrage by remember { mutableStateOf(defaultPreset.halfHpEnrageEnabled) }
  var nearDeathEnrage by remember { mutableStateOf(defaultPreset.nearDeathEnrageEnabled) }
  var nearDeathPenaltyText by remember { mutableStateOf(defaultPreset.nearDeathPointPenalty.toString()) }
  var nearDeathArmorText by remember { mutableStateOf(defaultPreset.nearDeathArmorPercent.toString()) }

  // Animations & Sounds Studio State
  var screamsEnabled by remember { mutableStateOf(true) }
  val animations = remember { mutableStateListOf<BossAnimationDef>() }
  val screamTriggers = remember { mutableStateListOf<BossScreamTrigger>() }

  val parsedHp = (hpText.toIntOrNull() ?: 2000).coerceIn(1, 100_000_000)
  val parsedDamagePerLine = (damagePerLineText.toIntOrNull() ?: 0).coerceIn(0, 10_000_000)
  val parsedRewardCoins = (rewardCoinsText.toIntOrNull() ?: 400).coerceIn(0, 1_000_000)
  val parsedIntervalMoves = (attackIntervalMovesText.toIntOrNull() ?: 3).coerceIn(1, 999)
  val parsedBlockCount = (attackBlockCountText.toIntOrNull() ?: 4).coerceIn(1, 144)
  val parsedTimedSec = (timedAttackSecText.toIntOrNull() ?: 0).coerceIn(0, 3600)
  val parsedTimedMin = (timedDeleteMinText.toIntOrNull() ?: 1).coerceIn(0, 144)
  val parsedTimedMax = (timedDeleteMaxText.toIntOrNull() ?: parsedTimedMin).coerceIn(parsedTimedMin, 144)
  val parsedPenalty = (nearDeathPenaltyText.toIntOrNull() ?: 25).coerceIn(0, 1_000_000)
  val parsedArmor = (nearDeathArmorText.toIntOrNull() ?: 45).coerceIn(0, 95)

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        val encoded = BossFaceImageCodec.encodeUriToFaceBase64(context, uri)
        if (encoded != null) {
          pickedPhotoBase64 = encoded
          photoError = null
        } else {
          photoError = "No se pudo procesar la foto elegida."
        }
      }
    }

  fun buildFaceBase64(): String =
    when (faceSource) {
      BossFaceSource.PHOTO -> pickedPhotoBase64
      BossFaceSource.DRAW ->
        if (faceStrokes.isNotEmpty()) renderStrokesToFaceBase64(faceStrokes) else ""
      BossFaceSource.AVATAR -> ""
    }

  fun buildCustomBossModel(scope: String): CustomBoss {
    val cleanName = name.trim().ifBlank { "Jefe Personalizado" }
    return CustomBoss(
      name = cleanName,
      subtitle = subtitle.trim(),
      accentHex = accentHex,
      baseStyle = baseStyle.name,
      faceImageBase64 = buildFaceBase64(),
      maxHp = parsedHp.toLong(),
      damagePerLineBase = parsedDamagePerLine.toLong(),
      attackPreset = selectedPresetId,
      attackType = attackType.id,
      attackIntervalMoves = parsedIntervalMoves.toLong(),
      attackBlockCount = parsedBlockCount.toLong(),
      timedAttackIntervalSec = parsedTimedSec.toLong(),
      timedDeleteMin = parsedTimedMin.toLong(),
      timedDeleteMax = parsedTimedMax.toLong(),
      halfHpEnrageEnabled = halfHpEnrage,
      nearDeathEnrageEnabled = nearDeathEnrage,
      nearDeathPointPenalty = parsedPenalty.toLong(),
      nearDeathArmorPercent = parsedArmor.toLong(),
      rewardCoins = parsedRewardCoins.toLong(),
      screamsEnabled = screamsEnabled,
      animationsJson = BossStudioJsonCodec.encodeAnimations(animations),
      screamEventsJson = BossStudioJsonCodec.encodeScreamTriggers(screamTriggers),
      visibilityScope = scope,
    )
  }

  val accentColor = parseHexColor(accentHex, CoralFlame)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF1A0B15), NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
    ) {
      // Sticky Top Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("boss_editor_back_button"),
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
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = "Estudio de Jefes",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )
        }

        OutlinedButton(
          onClick = {
            val draftModel = buildCustomBossModel("PERSONAL")
            onTestPlayBoss(BossCatalog.fromCustomBoss(draftModel, stageNumber = 5))
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("boss_editor_test_button"),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Probar", color = EmeraldMint)
        }
      }

      // Clean 4-Tab Bar (Básico / Stats / Animación / Sonidos)
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BossStudioTab.entries.forEach { tab ->
          val sel = activeTab == tab
          val badge =
            when (tab) {
              BossStudioTab.ANIMATIONS -> if (animations.isNotEmpty()) " (${animations.size})" else ""
              BossStudioTab.SOUNDS -> if (screamTriggers.isNotEmpty()) " (${screamTriggers.size})" else ""
              else -> ""
            }
          FilterChip(
            selected = sel,
            onClick = { activeTab = tab },
            label = { Text("${tab.label}$badge", style = MaterialTheme.typography.labelMedium) },
            leadingIcon = {
              Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = accentColor.copy(alpha = 0.28f),
                selectedLabelColor = TextPrimary,
                selectedLeadingIconColor = accentColor,
              ),
            modifier = Modifier.height(48.dp).testTag("boss_tab_${tab.name.lowercase()}"),
          )
        }
      }

      // Scrollable Active Tab Body
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (activeTab) {
          BossStudioTab.BASIC -> {
            // Identity & Color
            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedTextField(
                  value = name,
                  onValueChange = { name = it.take(40) },
                  label = { Text("Nombre del Jefe (ej: Calavera Boss)") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("boss_editor_name_input"),
                )
                OutlinedTextField(
                  value = subtitle,
                  onValueChange = { subtitle = it.take(140) },
                  label = { Text("Descripción corta (opcional)") },
                  maxLines = 2,
                  modifier = Modifier.fillMaxWidth(),
                )
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Color:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                  Spacer(modifier = Modifier.width(4.dp))
                  listOf("#FF3B5C", "#FF6D00", "#FFD166", "#39FF14", "#00E5FF", "#9B5DE5", "#10B981").forEach { hex ->
                    val c = parseHexColor(hex, CoralFlame)
                    val sel = accentHex.equals(hex, ignoreCase = true)
                    Box(
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .size(32.dp)
                          .clip(CircleShape)
                          .background(c)
                          .border(if (sel) 3.dp else 1.dp, if (sel) Color.White else SurfaceBoardBorder, CircleShape)
                          .clickable { accentHex = hex },
                    )
                  }
                }
              }
            }

            // Face Studio (Draw / Photo / Avatar)
            Surface(
              color = CardGlassElevated,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.5.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  BossFaceSource.entries.forEach { src ->
                    FilterChip(
                      selected = faceSource == src,
                      onClick = { faceSource = src },
                      label = { Text(src.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                      leadingIcon = {
                        Icon(
                          imageVector =
                            when (src) {
                              BossFaceSource.DRAW -> Icons.Rounded.Brush
                              BossFaceSource.PHOTO -> Icons.Rounded.PhotoLibrary
                              BossFaceSource.AVATAR -> Icons.Rounded.Face
                            },
                          contentDescription = null,
                          modifier = Modifier.size(15.dp),
                        )
                      },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = accentColor.copy(alpha = 0.25f),
                          selectedLabelColor = TextPrimary,
                          selectedLeadingIconColor = accentColor,
                        ),
                      modifier = Modifier.weight(1f).height(48.dp),
                    )
                  }
                }

                when (faceSource) {
                  BossFaceSource.DRAW -> {
                    BossFaceDrawPad(
                      strokes = faceStrokes,
                      onAddStroke = { faceStrokes.add(it) },
                      onUndo = { if (faceStrokes.isNotEmpty()) faceStrokes.removeAt(faceStrokes.lastIndex) },
                      onClear = { faceStrokes.clear() },
                      onApplySkullTemplate = {
                        faceStrokes.clear()
                        faceStrokes.addAll(generateSkullStarterStrokes())
                      },
                      accentColor = accentColor,
                    )
                  }
                  BossFaceSource.PHOTO -> {
                    val bmp = remember(pickedPhotoBase64) { BossFaceImageCodec.decodeFaceBitmap(pickedPhotoBase64) }
                    if (bmp != null) {
                      Image(
                        bitmap = bmp,
                        contentDescription = "Foto del jefe",
                        contentScale = ContentScale.Crop,
                        modifier =
                          Modifier.size(140.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.dp, accentColor, RoundedCornerShape(22.dp)),
                      )
                    } else {
                      Box(
                        modifier =
                          Modifier.size(116.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(NightBgTop)
                            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(38.dp))
                      }
                    }
                    if (photoError != null) {
                      Text(photoError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CoralFlame)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Button(
                        onClick = {
                          photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                          )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NightBgTop),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("boss_editor_pick_photo_button"),
                      ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (pickedPhotoBase64.isBlank()) "Elegir foto" else "Cambiar foto")
                      }
                      if (pickedPhotoBase64.isNotBlank()) {
                        OutlinedButton(onClick = { pickedPhotoBase64 = "" }, modifier = Modifier.height(48.dp)) {
                          Text("Quitar", color = CoralFlame)
                        }
                      }
                    }
                  }
                  BossFaceSource.AVATAR -> {
                    BossAvatarView(
                      style = baseStyle,
                      accentColor = accentColor,
                      phase = if (nearDeathEnrage) 2 else if (halfHpEnrage) 1 else 0,
                      modifier = Modifier.size(92.dp),
                    )
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      listOf(
                        BossStyle.SKULL to "Calavera",
                        BossStyle.GOLEM to "Gólem",
                        BossStyle.SPECTER to "Espectro",
                        BossStyle.TITAN to "Titán",
                        BossStyle.EMPEROR to "Emperador",
                      ).forEach { (st, lbl) ->
                        FilterChip(
                          selected = baseStyle == st,
                          onClick = { baseStyle = st },
                          label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                        )
                      }
                    }
                  }
                }
              }
            }

            // 1-Tap Attack Presets
            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Presets rápidos de ataques",
                  style = MaterialTheme.typography.titleSmall,
                  color = GoldenAmber,
                  fontWeight = FontWeight.Bold,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  BossAttackPresetsCatalog.all.forEach { preset ->
                    FilterChip(
                      selected = selectedPresetId == preset.id,
                      onClick = {
                        selectedPresetId = preset.id
                        hpText = preset.suggestedHp.toString()
                        damagePerLineText = preset.suggestedDamagePerLine.toString()
                        attackType = preset.attackType
                        attackIntervalMovesText = preset.attackIntervalMoves.toString()
                        attackBlockCountText = preset.attackBlockCount.toString()
                        timedAttackSecText = preset.timedAttackIntervalSec.toString()
                        timedDeleteMinText = preset.timedDeleteMin.toString()
                        timedDeleteMaxText = preset.timedDeleteMax.toString()
                        halfHpEnrage = preset.halfHpEnrageEnabled
                        nearDeathEnrage = preset.nearDeathEnrageEnabled
                        nearDeathPenaltyText = preset.nearDeathPointPenalty.toString()
                        nearDeathArmorText = preset.nearDeathArmorPercent.toString()
                        baseStyle = preset.suggestedStyle
                        accentHex = preset.suggestedAccentHex
                        if (subtitle.isBlank()) subtitle = preset.description
                      },
                      label = { Text(preset.name, style = MaterialTheme.typography.labelSmall) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = GoldenAmber.copy(alpha = 0.25f),
                          selectedLabelColor = GoldenAmber,
                        ),
                    )
                  }
                }
              }
            }
          }

          BossStudioTab.STATS -> {
            // Simple, direct numeric text fields (no cluttered chip lists!)
            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Vida, Daño y Recompensa",
                  style = MaterialTheme.typography.titleMedium,
                  color = ElectricCyan,
                  fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                  value = hpText,
                  onValueChange = { hpText = it.filter(Char::isDigit).take(9) },
                  label = { Text("Vida del Jefe (HP) — desde 1 hasta 100.000.000") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.fillMaxWidth().testTag("boss_stat_hp_input"),
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = damagePerLineText,
                    onValueChange = { damagePerLineText = it.filter(Char::isDigit).take(7) },
                    label = { Text("Daño/bloque (0=clásico)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("boss_stat_damage_input"),
                  )
                  OutlinedTextField(
                    value = rewardCoinsText,
                    onValueChange = { rewardCoinsText = it.filter(Char::isDigit).take(7) },
                    label = { Text("Monedas al ganar") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("boss_stat_coins_input"),
                  )
                }

                if (parsedDamagePerLine > 0) {
                  val approxBlocks = (parsedHp / parsedDamagePerLine).coerceAtLeast(1)
                  Text(
                    text = "≈ $approxBlocks bloques/líneas para derrotarlo ($parsedHp HP ÷ $parsedDamagePerLine).",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldMint,
                  )
                }
              }
            }

            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Ataques por Turnos y Tiempo Real",
                  style = MaterialTheme.typography.titleMedium,
                  color = CoralFlame,
                  fontWeight = FontWeight.Bold,
                )

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  BossAttackType.entries.forEach { t ->
                    FilterChip(
                      selected = attackType == t,
                      onClick = { attackType = t },
                      label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = attackIntervalMovesText,
                    onValueChange = { attackIntervalMovesText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Cada cuántos mov.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("boss_stat_moves_input"),
                  )
                  OutlinedTextField(
                    value = attackBlockCountText,
                    onValueChange = { attackBlockCountText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Cuántos bloques saca") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("boss_stat_blocks_input"),
                  )
                }

                OutlinedTextField(
                  value = timedAttackSecText,
                  onValueChange = { timedAttackSecText = it.filter(Char::isDigit).take(4) },
                  label = { Text("Ataque en tiempo real: cada cuántos segundos (0 = no)") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.fillMaxWidth().testTag("boss_stat_seconds_input"),
                )

                if (parsedTimedSec > 0) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedTextField(
                      value = timedDeleteMinText,
                      onValueChange = { timedDeleteMinText = it.filter(Char::isDigit).take(3) },
                      label = { Text("Mín. bloques / seg") },
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      modifier = Modifier.weight(1f).testTag("boss_stat_timed_min_input"),
                    )
                    OutlinedTextField(
                      value = timedDeleteMaxText,
                      onValueChange = { timedDeleteMaxText = it.filter(Char::isDigit).take(3) },
                      label = { Text("Máx. bloques / seg") },
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      modifier = Modifier.weight(1f).testTag("boss_stat_timed_max_input"),
                    )
                  }
                }
              }
            }

            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Fases Especiales",
                  style = MaterialTheme.typography.titleMedium,
                  color = GoldenAmber,
                  fontWeight = FontWeight.Bold,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Fase 2 (50% HP): Fuego + Piedras chicas", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text("Se incendia, limpia tus bloques y pone piedras pequeñas.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                  }
                  Switch(checked = halfHpEnrage, onCheckedChange = { halfHpEnrage = it })
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Fase 3 (20% HP): Fuego Verde + Rojo", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text("Piedras grandes, resta puntos y activa armadura.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                  }
                  Switch(checked = nearDeathEnrage, onCheckedChange = { nearDeathEnrage = it })
                }
                if (nearDeathEnrage) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedTextField(
                      value = nearDeathPenaltyText,
                      onValueChange = { nearDeathPenaltyText = it.filter(Char::isDigit).take(7) },
                      label = { Text("Puntos que resta") },
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      modifier = Modifier.weight(1f).testTag("boss_stat_penalty_input"),
                    )
                    OutlinedTextField(
                      value = nearDeathArmorText,
                      onValueChange = { nearDeathArmorText = it.filter(Char::isDigit).take(2) },
                      label = { Text("Armadura % (0-95)") },
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      modifier = Modifier.weight(1f).testTag("boss_stat_armor_input"),
                    )
                  }
                }
              }
            }
          }

          BossStudioTab.ANIMATIONS -> {
            BossAnimationsStudioTab(
              animations = animations,
              accentColor = accentColor,
              onSaveAnimation = { animDef, replaceIdx ->
                if (replaceIdx != null && replaceIdx in animations.indices) {
                  animations[replaceIdx] = animDef
                } else {
                  animations.add(animDef)
                }
              },
              onDeleteAnimation = { idx ->
                if (idx in animations.indices) animations.removeAt(idx)
              },
            )
          }

          BossStudioTab.SOUNDS -> {
            BossSoundsStudioTab(
              screamsEnabled = screamsEnabled,
              onToggleScreamsEnabled = { screamsEnabled = it },
              screamTriggers = screamTriggers,
              animations = animations,
              bossMaxHp = parsedHp,
              onAddScream = {
                val suggestedHp =
                  when (screamTriggers.size) {
                    0 -> (parsedHp / 2).coerceAtLeast(1)
                    1 -> (parsedHp / 5).coerceAtLeast(1)
                    else -> (parsedHp / (screamTriggers.size + 2)).coerceAtLeast(1)
                  }
                screamTriggers.add(
                  BossScreamTrigger(
                    id = "scream_${System.nanoTime()}",
                    triggerHp = suggestedHp,
                    soundPresetId = BossScreamSoundPreset.SKULL_SHRIEK.id,
                    animationName = animations.firstOrNull()?.name.orEmpty(),
                  )
                )
              },
              onUpdateScream = { idx, updated ->
                if (idx in screamTriggers.indices) screamTriggers[idx] = updated
              },
              onDeleteScream = { idx ->
                if (idx in screamTriggers.indices) screamTriggers.removeAt(idx)
              },
              onPreviewScreamSound = onPreviewScreamSound,
              onGoToAnimationsTab = { activeTab = BossStudioTab.ANIMATIONS },
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
      }

      // Sticky Dual-Scope Save Footer
      Surface(
        color = SurfaceBoard,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder),
      ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
          StickyDualScopeFooter(
            personalLabel = "Solo para mí",
            globalLabel = "Publicar Global",
            personalTag = "boss_editor_save_personal_button",
            globalTag = "boss_editor_save_global_button",
            onSavePersonal = { onPublishBoss(buildCustomBossModel("PERSONAL")) },
            onSaveGlobal = { onPublishBoss(buildCustomBossModel("GLOBAL")) },
          )
        }
      }
    }
  }
}
