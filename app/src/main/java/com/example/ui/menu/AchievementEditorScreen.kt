package com.example.ui.menu

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomAchievement
import com.example.data.CustomRank
import com.example.game.AchievementConditionType
import com.example.game.AchievementDef
import com.example.game.AchievementTier
import com.example.game.AchievementsCatalog
import com.example.game.BadgeIconKind
import com.example.game.EmblemPresetTemplate
import com.example.game.EmblemShape
import com.example.game.LeagueTier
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

private val EmblemColorSwatches: List<Pair<String, Color>> =
  listOf(
    "#FFD166" to Color(0xFFFFD166),
    "#FF6B4A" to Color(0xFFFF6B4A),
    "#FF2E4C" to Color(0xFFFF2E4C),
    "#00E5FF" to Color(0xFF00E5FF),
    "#00F5D4" to Color(0xFF00F5D4),
    "#22C55E" to Color(0xFF22C55E),
    "#9B5DE5" to Color(0xFF9B5DE5),
    "#FF3EC9" to Color(0xFFFF3EC9),
    "#3B82F6" to Color(0xFF3B82F6),
    "#D6E2FF" to Color(0xFFD6E2FF),
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementEditorScreen(
  isOwner: Boolean,
  customRanks: List<CustomRank> = emptyList(),
  onPublishAchievement: (CustomAchievement) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var title by remember { mutableStateOf("Demoledor de Filas") }
  var badgeName by remember { mutableStateOf("Demoledor") }
  var description by remember { mutableStateOf("") }
  var selectedTier by remember { mutableStateOf(AchievementTier.GOLD) }
  var selectedIcon by remember { mutableStateOf(BadgeIconKind.FLAME) }
  var selectedShape by remember { mutableStateOf(EmblemShape.SHIELD) }
  var accentHex by remember { mutableStateOf("#FF6B4A") }
  var secondaryHex by remember { mutableStateOf("#FFD166") }
  var conditionType by remember { mutableStateOf(AchievementConditionType.LINES_CLEARED) }
  var targetInput by remember { mutableStateOf("150") }
  var targetMeta by remember { mutableStateOf("") }
  var rewardCoinsInput by remember { mutableStateOf("200") }
  var personalOnly by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val parsedTarget = targetInput.toIntOrNull()?.coerceIn(1, 100_000_000) ?: conditionType.defaultTarget
  val parsedReward = rewardCoinsInput.toIntOrNull()?.coerceIn(0, 100_000) ?: 100
  val primaryColor = AchievementsCatalog.parseHexOrNull(accentHex) ?: selectedTier.color
  val secondaryColor = AchievementsCatalog.parseHexOrNull(secondaryHex) ?: primaryColor
  val autoDesc =
    remember(conditionType, parsedTarget, targetMeta) {
      AchievementsCatalog.describeCondition(conditionType, parsedTarget, targetMeta)
    }

  val previewDef =
    remember(
      title,
      badgeName,
      description,
      autoDesc,
      selectedTier,
      selectedIcon,
      selectedShape,
      primaryColor,
      secondaryColor,
      conditionType,
      parsedTarget,
      targetMeta,
      parsedReward,
    ) {
      AchievementDef(
        id = "preview",
        title = title.trim().ifBlank { "Nuevo Logro" },
        description = description.trim().ifBlank { autoDesc },
        badgeName = badgeName.trim().ifBlank { "Emblema" },
        tier = selectedTier,
        iconKind = selectedIcon,
        rewardCoins = parsedReward,
        targetProgress = if (conditionType == AchievementConditionType.COMPLETE_LEVEL) 1 else parsedTarget,
        conditionType = conditionType,
        targetMeta = targetMeta,
        accentColorOverride = primaryColor,
        secondaryColorOverride = secondaryColor,
        emblemShape = selectedShape,
        isCustom = true,
      )
    }

  fun applyPreset(preset: EmblemPresetTemplate) {
    title = preset.title
    badgeName = preset.badgeName
    description = ""
    selectedTier = preset.tier
    selectedIcon = preset.iconKind
    selectedShape = preset.shape
    accentHex = preset.accentHex
    secondaryHex = preset.secondaryHex
    conditionType = preset.conditionType
    targetInput = preset.targetValue.toString()
    targetMeta = preset.targetMeta
    rewardCoinsInput = preset.rewardCoins.toString()
    validationError = null
  }

  val textFieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = primaryColor,
      unfocusedBorderColor = SurfaceBoardBorder,
      focusedTextColor = TextPrimary,
      unfocusedTextColor = TextPrimary,
      focusedLabelColor = primaryColor,
      unfocusedLabelColor = TextSecondary,
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("achievement_editor_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Volver",
            tint = TextPrimary,
          )
        }
        Icon(
          imageVector = Icons.Rounded.MilitaryTech,
          contentDescription = null,
          tint = GoldenAmber,
          modifier = Modifier.size(26.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Estudio de Logros e Insignias",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Creá emblemas, elegí presets y cómo desbloquearlos",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
      }

      // Scrollable body
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 1. LIVE EMBLEM PREVIEW CARD
        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(22.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(
                1.5.dp,
                Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                RoundedCornerShape(22.dp),
              ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            EmblemBadgeArtwork(
              def = previewDef,
              unlocked = true,
              size = 66.dp,
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = previewDef.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                Surface(
                  color = primaryColor.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = "${selectedTier.label} · ${previewDef.badgeName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = previewDef.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  color = GoldenAmber.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.MonetizationOn,
                      contentDescription = null,
                      tint = GoldenAmber,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = "+$parsedReward monedas",
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldenAmber,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                Text(
                  text = if (isOwner && personalOnly) "Solo para mí" else "Global (Todos)",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isOwner && personalOnly) RoyalViolet else ElectricCyan,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        // 2. PRESETS DE INSIGNIA
        EditorSectionTitle("Presets rápidos de insignia", GoldenAmber)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AchievementsCatalog.emblemPresets.forEach { preset ->
            val pPrimary = AchievementsCatalog.parseHexOrNull(preset.accentHex) ?: preset.tier.color
            val pSecondary = AchievementsCatalog.parseHexOrNull(preset.secondaryHex) ?: pPrimary
            val miniDef =
              remember(preset) {
                AchievementDef(
                  id = preset.id,
                  title = preset.title,
                  description = "",
                  badgeName = preset.badgeName,
                  tier = preset.tier,
                  iconKind = preset.iconKind,
                  rewardCoins = preset.rewardCoins,
                  targetProgress = preset.targetValue,
                  accentColorOverride = pPrimary,
                  secondaryColorOverride = pSecondary,
                  emblemShape = preset.shape,
                  isCustom = true,
                )
              }
            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(16.dp),
              modifier =
                Modifier.width(126.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .border(1.2.dp, pPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                  .clickable { applyPreset(preset) }
                  .testTag("achievement_preset_${preset.id}"),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                EmblemBadgeArtwork(def = miniDef, unlocked = true, size = 44.dp)
                Text(
                  text = preset.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = preset.conditionType.labelEs,
                  style = MaterialTheme.typography.labelSmall,
                  color = pPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        // 3. CÓMO CONSEGUIR LA INSIGNIA (UNLOCK CONDITION PRESETS)
        EditorSectionTitle("Cómo conseguir la insignia", ElectricCyan)
        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(20.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AchievementConditionType.entries.forEach { cond ->
                val selected = conditionType == cond
                FilterChip(
                  selected = selected,
                  onClick = {
                    conditionType = cond
                    targetInput = cond.defaultTarget.toString()
                    targetMeta =
                      when (cond) {
                        AchievementConditionType.COMPLETE_LEVEL -> "Nivel ${cond.defaultTarget}"
                        AchievementConditionType.REACH_RANK -> "Oro"
                        else -> ""
                      }
                  },
                  label = { Text(cond.labelEs) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ElectricCyan,
                      selectedLabelColor = NightBgTop,
                      containerColor = CardGlassElevated,
                      labelColor = TextPrimary,
                    ),
                  modifier = Modifier.testTag("achievement_condition_${cond.name}"),
                )
              }
            }

            Text(
              text = conditionType.hintEs,
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )

            // Condition-specific selector
            when (conditionType) {
              AchievementConditionType.COMPLETE_LEVEL -> {
                Text(
                  text = "Elegí el nivel de Aventura:",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                  fontWeight = FontWeight.Bold,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  (1..6).forEach { lvl ->
                    val active = parsedTarget == lvl
                    FilterChip(
                      selected = active,
                      onClick = {
                        targetInput = lvl.toString()
                        targetMeta = "Nivel $lvl"
                      },
                      label = { Text("Nivel $lvl") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = EmeraldMint,
                          selectedLabelColor = NightBgTop,
                          containerColor = SurfaceBoard,
                          labelColor = TextPrimary,
                        ),
                    )
                  }
                }
              }

              AchievementConditionType.REACH_RANK -> {
                Text(
                  text = "Elegí el rango de Liga requerido:",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                  fontWeight = FontWeight.Bold,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  LeagueTier.entries.forEach { tier ->
                    val reqLp = tier.minLp.coerceAtLeast(1)
                    val active = targetMeta.equals(tier.displayName, ignoreCase = true)
                    FilterChip(
                      selected = active,
                      onClick = {
                        targetInput = reqLp.toString()
                        targetMeta = tier.displayName
                      },
                      label = { Text("${tier.displayName} (${tier.minLp} LP)") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = tier.primaryColor,
                          selectedLabelColor = NightBgTop,
                          containerColor = SurfaceBoard,
                          labelColor = TextPrimary,
                        ),
                    )
                  }
                  customRanks.filter { it.active }.forEach { rank ->
                    val reqLp = rank.minLp.toInt().coerceAtLeast(1)
                    val active = targetMeta.equals(rank.name, ignoreCase = true)
                    val rankColor = AchievementsCatalog.parseHexOrNull(rank.primaryHex) ?: RoyalViolet
                    FilterChip(
                      selected = active,
                      onClick = {
                        targetInput = reqLp.toString()
                        targetMeta = rank.name
                      },
                      label = { Text("${rank.name} (${rank.minLp} LP)") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = rankColor,
                          selectedLabelColor = NightBgTop,
                          containerColor = SurfaceBoard,
                          labelColor = TextPrimary,
                        ),
                    )
                  }
                }
              }

              else -> {
                val quickTargets =
                  when (conditionType) {
                    AchievementConditionType.LINES_CLEARED -> listOf(25, 50, 100, 250, 500, 1000)
                    AchievementConditionType.HIGH_SCORE -> listOf(1000, 2500, 5000, 10000, 25000)
                    AchievementConditionType.LEVELS_COMPLETED -> listOf(1, 2, 3, 4, 5, 6)
                    AchievementConditionType.COMBO_STREAK -> listOf(3, 5, 7, 10, 15)
                    AchievementConditionType.DEFEAT_BOSSES -> listOf(1, 2, 3, 4, 10)
                    AchievementConditionType.OPEN_CHESTS -> listOf(3, 5, 10, 25, 50)
                    AchievementConditionType.PLAY_GAMES -> listOf(5, 10, 25, 50, 100)
                    AchievementConditionType.COLLECT_COSMETICS -> listOf(3, 5, 10, 15, 25)
                    AchievementConditionType.MINIGAME_BLITZ_SCORE -> listOf(800, 1500, 3000, 5000)
                    AchievementConditionType.MINIGAME_GRAVITY_SCORE -> listOf(800, 1500, 3000, 5000)
                    AchievementConditionType.OWN_COINS -> listOf(500, 1000, 5000, 10000, 50000)
                    else -> listOf(10, 50, 100)
                  }
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  quickTargets.forEach { presetVal ->
                    FilterChip(
                      selected = parsedTarget == presetVal,
                      onClick = { targetInput = presetVal.toString() },
                      label = { Text("$presetVal ${conditionType.unitLabel}") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = GoldenAmber,
                          selectedLabelColor = NightBgTop,
                          containerColor = SurfaceBoard,
                          labelColor = TextPrimary,
                        ),
                    )
                  }
                }
              }
            }

            OutlinedTextField(
              value = targetInput,
              onValueChange = { raw ->
                targetInput = raw.filter { it.isDigit() }.take(9)
                if (conditionType == AchievementConditionType.COMPLETE_LEVEL) {
                  val num = targetInput.toIntOrNull()
                  targetMeta = if (num != null) "Nivel $num" else ""
                }
              },
              label = {
                Text(
                  when (conditionType) {
                    AchievementConditionType.COMPLETE_LEVEL -> "Número de nivel (1 a 6)"
                    AchievementConditionType.REACH_RANK -> "Puntos de Liga (LP) requeridos"
                    else -> "Meta (${conditionType.unitLabel})"
                  }
                )
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              colors = textFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("achievement_target_input"),
            )
          }
        }

        // 4. IDENTIDAD Y RECOMPENSA
        EditorSectionTitle("Nombre y recompensa", EmeraldMint)
        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(20.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = title,
              onValueChange = {
                title = it.take(40)
                validationError = null
              },
              label = { Text("Nombre del logro") },
              singleLine = true,
              colors = textFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("achievement_title_input"),
            )
            OutlinedTextField(
              value = badgeName,
              onValueChange = {
                badgeName = it.take(24)
                validationError = null
              },
              label = { Text("Texto corto de la insignia (perfil)") },
              singleLine = true,
              colors = textFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("achievement_badge_name_input"),
            )
            OutlinedTextField(
              value = description,
              onValueChange = { description = it.take(120) },
              label = { Text("Descripción (opcional, se genera sola)") },
              placeholder = { Text(autoDesc, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              maxLines = 2,
              colors = textFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("achievement_desc_input"),
            )
            OutlinedTextField(
              value = rewardCoinsInput,
              onValueChange = { rewardCoinsInput = it.filter { ch -> ch.isDigit() }.take(6) },
              label = { Text("Monedas de recompensa") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              colors = textFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("achievement_reward_input"),
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(50, 150, 300, 500, 1000, 2500).forEach { coinsPreset ->
                FilterChip(
                  selected = parsedReward == coinsPreset,
                  onClick = { rewardCoinsInput = coinsPreset.toString() },
                  label = { Text("+$coinsPreset 🪙") },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = GoldenAmber,
                      selectedLabelColor = NightBgTop,
                      containerColor = SurfaceBoard,
                      labelColor = TextPrimary,
                    ),
                )
              }
            }
          }
        }

        // 5. DISEÑO VISUAL DEL EMBLEMA
        EditorSectionTitle("Diseño del emblema", RoyalViolet)
        Surface(
          color = CardGlass,
          shape = RoundedCornerShape(20.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Rareza de la insignia",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AchievementTier.entries.forEach { tier ->
                FilterChip(
                  selected = selectedTier == tier,
                  onClick = { selectedTier = tier },
                  label = { Text(tier.label) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = tier.color,
                      selectedLabelColor = NightBgTop,
                      containerColor = SurfaceBoard,
                      labelColor = TextPrimary,
                    ),
                )
              }
            }

            Text(
              text = "Forma del emblema",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              EmblemShape.entries.forEach { shape ->
                FilterChip(
                  selected = selectedShape == shape,
                  onClick = { selectedShape = shape },
                  label = { Text(shape.labelEs) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = primaryColor,
                      selectedLabelColor = NightBgTop,
                      containerColor = SurfaceBoard,
                      labelColor = TextPrimary,
                    ),
                )
              }
            }

            Text(
              text = "Ícono central",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BadgeIconKind.entries.forEach { kind ->
                val selected = selectedIcon == kind
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(if (selected) primaryColor.copy(alpha = 0.25f) else SurfaceBoard)
                      .border(
                        1.5.dp,
                        if (selected) primaryColor else SurfaceBoardBorder,
                        RoundedCornerShape(14.dp),
                      )
                      .clickable { selectedIcon = kind }
                      .testTag("achievement_icon_${kind.name}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = badgeIconVector(kind),
                    contentDescription = kind.labelEs,
                    tint = if (selected) primaryColor else TextSecondary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
            }

            Text(
              text = "Color principal",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            ColorSwatchSelector(
              selectedHex = accentHex,
              onSelectHex = { accentHex = it },
              tagPrefix = "achievement_primary",
            )

            Text(
              text = "Color secundario (degradado)",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            ColorSwatchSelector(
              selectedHex = secondaryHex,
              onSelectHex = { secondaryHex = it },
              tagPrefix = "achievement_secondary",
            )
          }
        }

        // 6. ALCANCE (solo dueño)
        if (isOwner) {
          EditorSectionTitle("Visibilidad del logro", CoralFlame)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            listOf(
              false to ("Global (Todos)" to Icons.Rounded.Public),
              true to ("Solo para mí" to Icons.Rounded.Person),
            ).forEach { (isPers, pair) ->
              val (label, icon) = pair
              val active = personalOnly == isPers
              val tone = if (isPers) RoyalViolet else ElectricCyan
              Surface(
                color = if (active) tone.copy(alpha = 0.25f) else CardGlass,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                      1.5.dp,
                      if (active) tone else SurfaceBoardBorder,
                      RoundedCornerShape(14.dp),
                    )
                    .clickable { personalOnly = isPers }
                    .testTag("achievement_scope_${if (isPers) "personal" else "global"}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (active) tone else TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) TextPrimary else TextSecondary,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        if (validationError != null) {
          Text(
            text = validationError!!,
            style = MaterialTheme.typography.bodyMedium,
            color = CoralFlame,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))
      }

      // Sticky Publish CTA
      Surface(
        color = CardGlassElevated,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Button(
          onClick = {
            val cleanTitle = title.trim()
            val cleanBadge = badgeName.trim()
            if (cleanTitle.isBlank()) {
              validationError = "Escribí un nombre para el logro."
              return@Button
            }
            if (cleanBadge.isBlank()) {
              validationError = "Escribí un nombre corto para la insignia."
              return@Button
            }
            val finalMeta =
              when (conditionType) {
                AchievementConditionType.COMPLETE_LEVEL ->
                  targetMeta.ifBlank { "Nivel $parsedTarget" }
                AchievementConditionType.REACH_RANK -> targetMeta
                else -> ""
              }
            onPublishAchievement(
              CustomAchievement(
                title = cleanTitle,
                description = description.trim().ifBlank { autoDesc },
                badgeName = cleanBadge,
                tier = selectedTier.name,
                iconKind = selectedIcon.name,
                accentHex = accentHex,
                secondaryHex = secondaryHex,
                emblemShape = selectedShape.name,
                conditionType = conditionType.name,
                targetValue = parsedTarget.toLong(),
                targetMeta = finalMeta,
                rewardCoins = parsedReward.toLong(),
                visibilityScope = if (isOwner && personalOnly) "PERSONAL" else "GLOBAL",
                active = true,
              )
            )
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = GoldenAmber,
              contentColor = NightBgTop,
            ),
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .height(54.dp)
              .testTag("achievement_editor_publish_button"),
        ) {
          Icon(imageVector = Icons.Rounded.MilitaryTech, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Publicar Logro e Insignia",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun EditorSectionTitle(title: String, accent: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.size(width = 4.dp, height = 16.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(accent)
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = TextPrimary,
      fontWeight = FontWeight.Bold,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchSelector(
  selectedHex: String,
  onSelectHex: (String) -> Unit,
  tagPrefix: String,
) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    EmblemColorSwatches.forEach { (hex, color) ->
      val selected = selectedHex.equals(hex, ignoreCase = true)
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(color)
            .border(
              width = if (selected) 3.dp else 1.dp,
              color = if (selected) TextPrimary else SurfaceBoardBorder,
              shape = CircleShape,
            )
            .clickable { onSelectHex(hex) }
            .testTag("${tagPrefix}_${hex.removePrefix("#")}"),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Color seleccionado",
            tint = NightBgTop,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
