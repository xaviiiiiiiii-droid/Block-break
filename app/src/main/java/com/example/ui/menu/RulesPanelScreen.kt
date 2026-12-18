package com.example.ui.menu

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomAchievement
import com.example.data.CustomBackground
import com.example.data.CustomBoss
import com.example.data.CustomChest
import com.example.data.CustomDifficulty
import com.example.data.CustomEffect
import com.example.data.CustomGameMode
import com.example.data.CustomLevel
import com.example.data.CustomMap
import com.example.data.CustomPiece
import com.example.data.CustomRank
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.data.GameRulesConfig
import com.example.game.BuiltInDifficultiesCatalog
import com.example.game.BuiltInMapPresets
import com.example.game.CustomMatchSpec
import com.example.game.MusicTracksCatalog
import com.example.game.parseHexColor
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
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
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private enum class RulesTab(val label: String) {
  RULES("Reglas"),
  CREATE("Crear cosas"),
  MUSIC("Música"),
  MODES("Modos"),
  MAPS_DIFF("Mapas y Dif."),
  MATCH("Crear Partida"),
}

@Composable
fun RulesPanelScreen(
  ownerEmail: String,
  globalRules: GameRulesConfig,
  personalRules: GameRulesConfig,
  customGameModes: List<CustomGameMode>,
  customDifficulties: List<CustomDifficulty>,
  customMaps: List<CustomMap>,
  customSkins: List<CustomSkin> = emptyList(),
  customBackgrounds: List<CustomBackground> = emptyList(),
  customLevels: List<CustomLevel> = emptyList(),
  customPieces: List<CustomPiece> = emptyList(),
  customTrails: List<CustomTrail> = emptyList(),
  customEffects: List<CustomEffect> = emptyList(),
  customRanks: List<CustomRank> = emptyList(),
  customBosses: List<CustomBoss> = emptyList(),
  customChests: List<CustomChest> = emptyList(),
  customAchievements: List<CustomAchievement> = emptyList(),
  hasPersonalAudioFile: Boolean,
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onSaveGlobalRules: (GameRulesConfig) -> Unit,
  onSavePersonalRules: (GameRulesConfig) -> Unit,
  onPreviewMusic: (trackId: String, tempoPercent: Int, volumePercent: Int, sfxPitchPercent: Int) -> Unit,
  onSelectPersonalAudioUri: (Uri?) -> Unit,
  onPublishCustomGameMode: (CustomGameMode) -> Unit,
  onDeleteCustomGameMode: (String) -> Unit,
  onPublishCustomDifficulty: (CustomDifficulty) -> Unit,
  onDeleteCustomDifficulty: (String) -> Unit,
  onPublishCustomMap: (name: String, subtitle: String, boardSize: Int, tilemapData: String, visibilityScope: String) -> Unit,
  onDeleteCustomMap: (String) -> Unit,
  onPublishCustomTrail: (CustomTrail) -> Unit = {},
  onDeleteCustomTrail: (String) -> Unit = {},
  onPublishCustomEffect: (CustomEffect) -> Unit = {},
  onDeleteCustomEffect: (String) -> Unit = {},
  onPublishCustomRank: (CustomRank) -> Unit = {},
  onDeleteCustomRank: (String) -> Unit = {},
  onUploadCustomSkin: (name: String, priceCoins: Int, limitedTime: Boolean, expiresAtMillis: Long, packMode: Boolean, imageBase64s: List<String>) -> Unit = { _, _, _, _, _, _ -> },
  onDeleteCustomSkin: (String) -> Unit = {},
  onUploadCustomBackground: (name: String, priceCoins: Int, limitedTime: Boolean, expiresAtMillis: Long, imageBase64: String) -> Unit = { _, _, _, _, _ -> },
  onDeleteCustomBackground: (String) -> Unit = {},
  onOpenLevelEditor: () -> Unit = {},
  onPlayCustomLevel: (CustomLevel) -> Unit = {},
  onDeleteCustomLevel: (String) -> Unit = {},
  onOpenPieceEditor: () -> Unit = {},
  onDeleteCustomPiece: (String) -> Unit = {},
  onOpenBossEditor: () -> Unit = {},
  onPlayCustomBoss: (CustomBoss) -> Unit = {},
  onDeleteCustomBoss: (String) -> Unit = {},
  onOpenChestEditor: () -> Unit = {},
  onPreviewCustomChest: (CustomChest) -> Unit = {},
  onDeleteCustomChest: (String) -> Unit = {},
  onOpenAchievementEditor: () -> Unit = {},
  onDeleteCustomAchievement: (String) -> Unit = {},
  onSendGiftedChest: (
    recipientEmail: String,
    tier: String,
    coins: Int,
    skinId: String,
    effectId: String,
    trailId: String,
    backgroundId: String,
    unlockedSummary: String,
    note: String,
  ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
  onPlayCustomMode: (CustomGameMode) -> Unit,
  onLaunchCustomMatch: (CustomMatchSpec) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  // Editing scope: false = Global (Todos), true = Solo para mí
  var editingPersonal by remember { mutableStateOf(personalRules.personalOverrideEnabled) }
  var selectedTab by remember { mutableStateOf(RulesTab.RULES) }
  var hasUnsavedEdits by remember { mutableStateOf(false) }
  var draft by remember {
    mutableStateOf(if (personalRules.personalOverrideEnabled) personalRules else globalRules)
  }

  LaunchedEffect(globalRules, personalRules) {
    if (!hasUnsavedEdits) {
      draft = if (editingPersonal) personalRules else globalRules
    }
  }

  var showMapDialog by remember { mutableStateOf(false) }
  var showModeDialog by remember { mutableStateOf(false) }
  var showDiffDialog by remember { mutableStateOf(false) }
  var showSkinDialog by remember { mutableStateOf(false) }
  var showTrailDialog by remember { mutableStateOf(false) }
  var showEffectDialog by remember { mutableStateOf(false) }
  var showBackgroundDialog by remember { mutableStateOf(false) }
  var showRankDialog by remember { mutableStateOf(false) }
  var showGiftChestDialog by remember { mutableStateOf(false) }
  var showManageLevelsDialog by remember { mutableStateOf(false) }
  var showManagePiecesDialog by remember { mutableStateOf(false) }

  val audioPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        onSelectPersonalAudioUri(uri)
      }
    }

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(3400L)
      onClearFeedback()
    }
  }

  val scopeColor = if (editingPersonal) RoyalViolet else RulesCrimson
  val allDifficulties = remember(customDifficulties) { BuiltInDifficultiesCatalog.combine(customDifficulties) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(Color(0xFF1A0A12), NightBgTop, NightBgBottom))
        )
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 600.dp)
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // 1. Header — Red Rules Panel identity
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("rules_panel_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Box(
            modifier =
              Modifier.size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RulesCrimson)
                .border(1.5.dp, RulesCrimsonBright, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
              contentDescription = null,
              tint = TextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.rules_panel_title),
              style = MaterialTheme.typography.headlineSmall,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = ownerEmail,
              style = MaterialTheme.typography.labelSmall,
              color = RulesCrimsonBright,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          color = RulesCrimson.copy(alpha = 0.24f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.border(1.dp, RulesCrimsonBright, RoundedCornerShape(10.dp)),
        ) {
          Text(
            text = stringResource(R.string.rules_panel_owner_badge),
            style = MaterialTheme.typography.labelSmall,
            color = RulesCrimsonBright,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // 2. Scope Switcher: Global (Todos) vs Solo para mí
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, scopeColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ScopePillButton(
              label = stringResource(R.string.rules_scope_global),
              icon = Icons.Rounded.Public,
              selected = !editingPersonal,
              accent = RulesCrimson,
              testTag = "rules_scope_global_button",
              onClick = {
                editingPersonal = false
                if (!hasUnsavedEdits) {
                  draft = globalRules
                }
              },
              modifier = Modifier.weight(1f),
            )
            ScopePillButton(
              label = stringResource(R.string.rules_scope_personal),
              icon = Icons.Rounded.Person,
              selected = editingPersonal,
              accent = RoyalViolet,
              testTag = "rules_scope_personal_button",
              onClick = {
                editingPersonal = true
                if (hasUnsavedEdits) {
                  draft = draft.copy(personalOverrideEnabled = true)
                } else {
                  val basePersonal =
                    if (personalRules.updatedAt != null || personalRules.personalOverrideEnabled) {
                      personalRules
                    } else {
                      globalRules
                    }
                  draft = basePersonal.copy(personalOverrideEnabled = true)
                }
              },
              modifier = Modifier.weight(1f),
            )
          }

          if (editingPersonal) {
            RulesSwitchRow(
              title = "Activar reglas solo para mí",
              subtitle = "Al guardar en \"Solo para mí\" se activa automáticamente. Apagalo aquí si querés volver a Global.",
              checked = draft.personalOverrideEnabled,
              onCheckedChange = { checked ->
                val updated = draft.copy(personalOverrideEnabled = checked)
                draft = updated
                hasUnsavedEdits = false
                onSavePersonalRules(updated)
              },
              accent = RoyalViolet,
              testTag = "rules_personal_override_switch",
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (personalRules.personalOverrideEnabled) "Estado: Usando tus reglas personales" else "Estado: Usando reglas Globales (tocá Guardar para activar)",
                style = MaterialTheme.typography.labelSmall,
                color = if (personalRules.personalOverrideEnabled) EmeraldMint else TextSecondary,
                modifier = Modifier.weight(1f),
              )
              OutlinedButton(
                onClick = {
                  draft = globalRules.copy(personalOverrideEnabled = true)
                  hasUnsavedEdits = true
                },
              ) {
                Text("Copiar Global", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
              }
            }
          } else {
            Text(
              text = "Editando configuración GLOBAL: los cambios que guardes aquí aplicarán a todos los jugadores.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }

          // Live active rules snapshot chips
          val activeSummaryChips = buildList {
            add("${draft.defaultBoardSize}×${draft.defaultBoardSize}")
            add("${draft.traySize} piezas")
            add("${draft.pointsPerBlock}pts/blq · ${draft.pointsPerLine}pts/lín")
            if (draft.allowPieceRotation) add("Rotación 90°")
            if (draft.globalGravityEnabled) add("Gravedad")
            if (draft.bombSpawnEnabled) add("Bombas")
            if (draft.keepComboOnNoClear) add("Combo fijo")
            if (draft.autoRescueEnabled) add("Rescate")
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            activeSummaryChips.forEach { chip ->
              Surface(
                color = SurfaceBoard,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.dp, scopeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
              ) {
                Text(
                  text = chip,
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }

      // Feedback banner
      if (feedbackMessage != null) {
        Surface(
          color = EmeraldMint.copy(alpha = 0.2f),
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, EmeraldMint.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        ) {
          Text(
            text = feedbackMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }

      // 3. Navigation Tabs
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RulesTab.entries.forEach { tab ->
          FilterChip(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            label = { Text(tab.label, fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = scopeColor,
                selectedLabelColor = TextPrimary,
                containerColor = CardGlass,
                labelColor = TextSecondary,
              ),
            modifier = Modifier.testTag("rules_tab_${tab.name.lowercase()}"),
          )
        }
      }

      // 4. Scrollable Tab Body
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (selectedTab) {
          RulesTab.RULES -> {
            RulesConfigTab(
              draft = draft,
              editingPersonal = editingPersonal,
              scopeColor = scopeColor,
              onUpdateDraft = {
                draft = it
                hasUnsavedEdits = true
              },
              onSave = {
                hasUnsavedEdits = false
                if (editingPersonal) {
                  val toSave = draft.copy(personalOverrideEnabled = true)
                  draft = toSave
                  onSavePersonalRules(toSave)
                } else {
                  onSaveGlobalRules(draft)
                }
              },
            )
          }
          RulesTab.CREATE -> {
            RulesCreateThingsTab(
              scopeColor = scopeColor,
              customSkins = customSkins,
              customTrails = customTrails,
              customEffects = customEffects,
              customBackgrounds = customBackgrounds,
              customLevels = customLevels,
              customPieces = customPieces,
              customGameModes = customGameModes,
              customMaps = customMaps,
              customDifficulties = customDifficulties,
              customRanks = customRanks,
              customBosses = customBosses,
              customChests = customChests,
              customAchievements = customAchievements,
              onOpenCreateSkin = { showSkinDialog = true },
              onOpenCreateTrail = { showTrailDialog = true },
              onOpenCreateEffect = { showEffectDialog = true },
              onOpenCreateBackground = { showBackgroundDialog = true },
              onOpenLevelEditor = onOpenLevelEditor,
              onOpenManageLevels = { showManageLevelsDialog = true },
              onOpenPieceEditor = onOpenPieceEditor,
              onOpenManagePieces = { showManagePiecesDialog = true },
              onOpenCreateMode = { showModeDialog = true },
              onOpenCreateMap = { showMapDialog = true },
              onOpenCreateDifficulty = { showDiffDialog = true },
              onOpenCreateRank = { showRankDialog = true },
              onOpenBossEditor = onOpenBossEditor,
              onOpenChestEditor = onOpenChestEditor,
              onOpenAchievementEditor = onOpenAchievementEditor,
              onOpenGiftChest = { showGiftChestDialog = true },
              onPlayCustomMode = onPlayCustomMode,
              onPlayCustomLevel = onPlayCustomLevel,
              onPlayCustomBoss = onPlayCustomBoss,
              onPreviewCustomChest = onPreviewCustomChest,
              onDeleteSkin = onDeleteCustomSkin,
              onDeleteTrail = onDeleteCustomTrail,
              onDeleteEffect = onDeleteCustomEffect,
              onDeleteBackground = onDeleteCustomBackground,
              onDeleteLevel = onDeleteCustomLevel,
              onDeletePiece = onDeleteCustomPiece,
              onDeleteMode = onDeleteCustomGameMode,
              onDeleteMap = onDeleteCustomMap,
              onDeleteDifficulty = onDeleteCustomDifficulty,
              onDeleteRank = onDeleteCustomRank,
              onDeleteBoss = onDeleteCustomBoss,
              onDeleteChest = onDeleteCustomChest,
              onDeleteAchievement = onDeleteCustomAchievement,
            )
          }
          RulesTab.MUSIC -> {
            MusicConfigTab(
              draft = draft,
              editingPersonal = editingPersonal,
              scopeColor = scopeColor,
              hasPersonalAudioFile = hasPersonalAudioFile,
              onUpdateDraft = { updated ->
                draft = updated
                hasUnsavedEdits = true
                onPreviewMusic(
                  updated.musicTrackId,
                  updated.musicTempoPercent.toInt(),
                  updated.musicVolumePercent.toInt(),
                  updated.sfxPitchPercent.toInt(),
                )
              },
              onPickPersonalAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
              onClearPersonalAudio = { onSelectPersonalAudioUri(null) },
              onSave = {
                hasUnsavedEdits = false
                if (editingPersonal) {
                  val toSave = draft.copy(personalOverrideEnabled = true)
                  draft = toSave
                  onSavePersonalRules(toSave)
                } else {
                  onSaveGlobalRules(draft)
                }
              },
            )
          }
          RulesTab.MODES -> {
            ModesConfigTab(
              customGameModes = customGameModes,
              scopeColor = scopeColor,
              onOpenCreateMode = { showModeDialog = true },
              onPlayMode = onPlayCustomMode,
              onDuplicateMode = { mode ->
                onPublishCustomGameMode(
                  mode.copy(
                    id = "",
                    modeId = "",
                    name = "${mode.name} (Copia)".take(38),
                    visibilityScope = if (editingPersonal) "PERSONAL" else "GLOBAL",
                  )
                )
              },
              onDeleteMode = onDeleteCustomGameMode,
            )
          }
          RulesTab.MAPS_DIFF -> {
            MapsAndDifficultiesTab(
              draft = draft,
              editingPersonal = editingPersonal,
              scopeColor = scopeColor,
              customMaps = customMaps,
              allDifficulties = allDifficulties,
              onSelectMap = { mapId, boardSize ->
                val updated =
                  draft.copy(
                    activeMapId = mapId,
                    defaultBoardSize = boardSize.toLong(),
                    personalOverrideEnabled = if (editingPersonal) true else draft.personalOverrideEnabled,
                  )
                draft = updated
                hasUnsavedEdits = false
                if (editingPersonal) onSavePersonalRules(updated) else onSaveGlobalRules(updated)
              },
              onSelectDifficulty = { diffId ->
                val updated =
                  draft.copy(
                    activeDifficultyId = diffId,
                    personalOverrideEnabled = if (editingPersonal) true else draft.personalOverrideEnabled,
                  )
                draft = updated
                hasUnsavedEdits = false
                if (editingPersonal) onSavePersonalRules(updated) else onSaveGlobalRules(updated)
              },
              onOpenCreateMap = { showMapDialog = true },
              onOpenCreateDifficulty = { showDiffDialog = true },
              onDeleteMap = onDeleteCustomMap,
              onDeleteDifficulty = onDeleteCustomDifficulty,
              onQuickPlayMap = { name, mapId, boardSize ->
                onLaunchCustomMatch(
                  CustomMatchSpec(
                    title = name,
                    boardSize = boardSize,
                    mapId = mapId,
                    difficultyId = draft.activeDifficultyId,
                    gravityEnabled = draft.globalGravityEnabled,
                    allowRotation = draft.allowPieceRotation,
                    bombsEnabled = draft.bombSpawnEnabled,
                    keepCombo = draft.keepComboOnNoClear,
                    autoRescue = draft.autoRescueEnabled,
                    traySize = draft.traySize.toInt(),
                    pointsPerBlock = draft.pointsPerBlock.toInt(),
                    pointsPerLine = draft.pointsPerLine.toInt(),
                  )
                )
              },
            )
          }
          RulesTab.MATCH -> {
            CreateMatchTab(
              draft = draft,
              customMaps = customMaps,
              allDifficulties = allDifficulties,
              onLaunchMatch = onLaunchCustomMatch,
              onSaveAsMode = onPublishCustomGameMode,
            )
          }
        }
        Spacer(modifier = Modifier.height(18.dp))
      }
    }
  }

  val defaultDialogScope = if (editingPersonal) "PERSONAL" else "GLOBAL"
  if (showMapDialog) {
    CustomMapEditorDialog(
      initialScope = defaultDialogScope,
      onDismiss = { showMapDialog = false },
      onSaveMap = { name, subtitle, size, data, scope ->
        onPublishCustomMap(name, subtitle, size, data, scope)
        showMapDialog = false
      },
    )
  }
  if (showModeDialog) {
    CustomGameModeDialog(
      initialScope = defaultDialogScope,
      customMaps = customMaps,
      customDifficulties = customDifficulties,
      onDismiss = { showModeDialog = false },
      onSaveMode = { mode ->
        onPublishCustomGameMode(mode)
        showModeDialog = false
      },
    )
  }
  if (showDiffDialog) {
    CustomDifficultyDialog(
      initialScope = defaultDialogScope,
      onDismiss = { showDiffDialog = false },
      onSaveDifficulty = { diff ->
        onPublishCustomDifficulty(diff)
        showDiffDialog = false
      },
    )
  }
  if (showSkinDialog) {
    CreateCustomSkinDialog(
      onPublish = { name, price, limited, expires, packMode, images ->
        onUploadCustomSkin(name, price, limited, expires, packMode, images)
        showSkinDialog = false
      },
      onDismiss = { showSkinDialog = false },
    )
  }
  if (showTrailDialog) {
    CreateCustomTrailDialog(
      onCreate = { trail ->
        onPublishCustomTrail(trail)
        showTrailDialog = false
      },
      onDismiss = { showTrailDialog = false },
    )
  }
  if (showEffectDialog) {
    CreateCustomEffectDialog(
      onCreate = { effect ->
        onPublishCustomEffect(effect)
        showEffectDialog = false
      },
      onDismiss = { showEffectDialog = false },
    )
  }
  if (showBackgroundDialog) {
    CreateCustomBackgroundDialog(
      onPublish = { name, price, limited, expires, b64 ->
        onUploadCustomBackground(name, price, limited, expires, b64)
        showBackgroundDialog = false
      },
      onDismiss = { showBackgroundDialog = false },
    )
  }
  if (showRankDialog) {
    CreateCustomRankDialog(
      onCreate = { rank ->
        onPublishCustomRank(rank)
        showRankDialog = false
      },
      onDismiss = { showRankDialog = false },
    )
  }
  if (showGiftChestDialog) {
    GiftChestDialog(
      adminCurrentEmail = ownerEmail,
      customSkins = customSkins,
      customBackgrounds = customBackgrounds,
      onSend = { email, tier, coins, skinId, effectId, trailId, bgId, summary, note ->
        onSendGiftedChest(email, tier, coins, skinId, effectId, trailId, bgId, summary, note)
        showGiftChestDialog = false
      },
      onDismiss = { showGiftChestDialog = false },
    )
  }
  if (showManageLevelsDialog) {
    ManageCustomLevelsDialog(
      customLevels = customLevels,
      onPlayLevel = { level ->
        showManageLevelsDialog = false
        onPlayCustomLevel(level)
      },
      onDeleteLevel = onDeleteCustomLevel,
      onDismiss = { showManageLevelsDialog = false },
    )
  }
  if (showManagePiecesDialog) {
    ManageCustomPiecesDialog(
      customPieces = customPieces,
      onDeletePiece = onDeleteCustomPiece,
      onDismiss = { showManagePiecesDialog = false },
    )
  }
}

@Composable
private fun ScopePillButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (selected) accent else SurfaceBoard,
    shape = RoundedCornerShape(14.dp),
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .border(1.dp, if (selected) accent else SurfaceBoardBorder, RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) TextPrimary else TextSecondary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.size(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) TextPrimary else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RulesSectionCard(
  title: String,
  accent: Color = RulesCrimsonBright,
  content: @Composable () -> Unit,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
      }
      content()
    }
  }
}

@Composable
private fun RulesConfigTab(
  draft: GameRulesConfig,
  editingPersonal: Boolean,
  scopeColor: Color,
  onUpdateDraft: (GameRulesConfig) -> Unit,
  onSave: () -> Unit,
) {
  // Quick presets
  RulesSectionCard(title = "Presets Rápidos de Reglas", accent = GoldenAmber) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            GameRulesConfig(personalOverrideEnabled = draft.personalOverrideEnabled)
          )
        },
        label = { Text("Clásico") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              allowPieceRotation = true,
              traySize = 4,
              pointsPerBlock = 10,
              pointsPerLine = 50,
              keepComboOnNoClear = true,
            )
          )
        },
        label = { Text("Arcade Rotación 4x") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              defaultBoardSize = 10,
              globalGravityEnabled = true,
              goldBlockChancePercent = 15,
              pointsPerLine = 60,
            )
          )
        },
        label = { Text("Caos 10×10 Gravedad") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              bombSpawnEnabled = true,
              bombSpawnIntervalMoves = 3,
              activeDifficultyId = "nightmare",
              comboScalePercent = 200,
            )
          )
        },
        label = { Text("Hardcore Bombas") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              goldBlockChancePercent = 40,
              coinsPerLine = 12,
              emptyBoardBonus = 1500,
            )
          )
        },
        label = { Text("Lluvia de Oro") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              autoRescueEnabled = true,
              allowPieceRotation = true,
              bombSpawnEnabled = false,
              traySize = 4,
              activeDifficultyId = "chill",
            )
          )
        },
        label = { Text("Modo Zen") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              comboScalePercent = 400,
              keepComboOnNoClear = true,
              pointsPerLine = 100,
              pointsPerBlock = 20,
            )
          )
        },
        label = { Text("Super Combo 400%") },
      )
      FilterChip(
        selected = false,
        onClick = {
          onUpdateDraft(
            draft.copy(
              defaultBoardSize = 6,
              maxPieceDimension = 3,
              allowPieceRotation = true,
              traySize = 3,
            )
          )
        },
        label = { Text("Mini 6×6 Veloz") },
      )
    }
  }

  RulesSectionCard(title = "Puntuación y Economía", accent = scopeColor) {
    RulesSliderRow(
      label = "Puntos por bloque colocado",
      valueText = "${draft.pointsPerBlock} pts",
      value = draft.pointsPerBlock.toFloat(),
      range = 1f..200f,
      accent = scopeColor,
    ) { onUpdateDraft(draft.copy(pointsPerBlock = it.roundToInt().toLong())) }

    RulesSliderRow(
      label = "Puntos por línea",
      valueText = "${draft.pointsPerLine} pts",
      value = draft.pointsPerLine.toFloat(),
      range = 5f..500f,
      accent = scopeColor,
    ) { onUpdateDraft(draft.copy(pointsPerLine = (it.roundToInt() / 5 * 5).coerceAtLeast(5).toLong())) }

    RulesSliderRow(
      label = "Bono tablero vacío",
      valueText = "+${draft.emptyBoardBonus} pts",
      value = draft.emptyBoardBonus.toFloat(),
      range = 0f..2500f,
      accent = scopeColor,
    ) { onUpdateDraft(draft.copy(emptyBoardBonus = (it.roundToInt() / 50 * 50).toLong())) }

    RulesSliderRow(
      label = "Escala de multiplicador Combo",
      valueText = "${draft.comboScalePercent}%",
      value = draft.comboScalePercent.toFloat(),
      range = 50f..400f,
      accent = scopeColor,
    ) { onUpdateDraft(draft.copy(comboScalePercent = (it.roundToInt() / 10 * 10).toLong())) }

    RulesSliderRow(
      label = "Monedas por línea",
      valueText = "${draft.coinsPerLine} 🪙",
      value = draft.coinsPerLine.toFloat(),
      range = 0f..30f,
      accent = GoldenAmber,
    ) { onUpdateDraft(draft.copy(coinsPerLine = it.roundToInt().toLong())) }
  }

  RulesSectionCard(title = "Tablero, Piezas y Mecánicas", accent = ElectricCyan) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Tablero:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
      listOf(6, 7, 8, 9, 10, 11, 12).forEach { sz ->
        FilterChip(
          selected = draft.defaultBoardSize.toInt() == sz,
          onClick = { onUpdateDraft(draft.copy(defaultBoardSize = sz.toLong())) },
          label = { Text("${sz}×$sz") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricCyan, selectedLabelColor = NightBgTop),
        )
      }
    }

    RulesSliderRow(
      label = "Piezas por bandeja",
      valueText = "${draft.traySize} piezas",
      value = draft.traySize.toFloat(),
      range = 2f..4f,
      steps = 1,
      accent = ElectricCyan,
    ) { onUpdateDraft(draft.copy(traySize = it.roundToInt().toLong())) }

    RulesSliderRow(
      label = "Tamaño máximo de pieza",
      valueText = "${draft.maxPieceDimension}×${draft.maxPieceDimension}",
      value = draft.maxPieceDimension.toFloat().coerceIn(2f, 10f),
      range = 2f..10f,
      steps = 7,
      accent = ElectricCyan,
    ) { onUpdateDraft(draft.copy(maxPieceDimension = it.roundToInt().toLong())) }

    RulesSwitchRow(
      title = "Permitir rotar piezas (90°)",
      subtitle = "Toca una pieza en la bandeja para girarla antes de arrastrar.",
      checked = draft.allowPieceRotation,
      onCheckedChange = { onUpdateDraft(draft.copy(allowPieceRotation = it)) },
      accent = ElectricCyan,
      testTag = "rules_toggle_rotation",
    )
    RulesSwitchRow(
      title = "Gravedad global",
      subtitle = "Todos los bloques caen al fondo tras cada jugada.",
      checked = draft.globalGravityEnabled,
      onCheckedChange = { onUpdateDraft(draft.copy(globalGravityEnabled = it)) },
      accent = ElectricCyan,
      testTag = "rules_toggle_gravity",
    )
    RulesSwitchRow(
      title = "No perder combo al no limpiar",
      subtitle = "Tu racha de combo se mantiene aunque una jugada no rompa línea.",
      checked = draft.keepComboOnNoClear,
      onCheckedChange = { onUpdateDraft(draft.copy(keepComboOnNoClear = it)) },
      accent = RulesCrimsonBright,
    )
    RulesSwitchRow(
      title = "Auto-Rescate (sin Game Over)",
      subtitle = "Si te quedás sin jugadas, el juego te rescata con piezas 1×1.",
      checked = draft.autoRescueEnabled,
      onCheckedChange = { onUpdateDraft(draft.copy(autoRescueEnabled = it)) },
      accent = EmeraldMint,
    )
    RulesSwitchRow(
      title = "Bombas aleatorias en partidas",
      subtitle = "Aparecen bombas con cuenta regresiva periódicamente.",
      checked = draft.bombSpawnEnabled,
      onCheckedChange = { onUpdateDraft(draft.copy(bombSpawnEnabled = it)) },
      accent = RulesCrimsonBright,
    )
    if (draft.bombSpawnEnabled) {
      RulesSliderRow(
        label = "Frecuencia de bombas",
        valueText = "Cada ${draft.bombSpawnIntervalMoves} jugadas",
        value = draft.bombSpawnIntervalMoves.toFloat(),
        range = 2f..15f,
        accent = RulesCrimsonBright,
      ) { onUpdateDraft(draft.copy(bombSpawnIntervalMoves = it.roundToInt().toLong())) }
    }
    RulesSliderRow(
      label = "Probabilidad de bloque de oro",
      valueText = "${draft.goldBlockChancePercent}%",
      value = draft.goldBlockChancePercent.toFloat(),
      range = 0f..50f,
      accent = GoldenAmber,
    ) { onUpdateDraft(draft.copy(goldBlockChancePercent = it.roundToInt().toLong())) }
  }

  RulesSectionCard(title = "Identidad del Juego", accent = scopeColor) {
    OutlinedTextField(
      value = draft.customGameTitle,
      onValueChange = { if (it.length <= 30) onUpdateDraft(draft.copy(customGameTitle = it)) },
      label = { Text("Título personalizado del menú (vacío = Block Blast)") },
      singleLine = true,
      colors = rulesTextFieldColors(),
      modifier = Modifier.fillMaxWidth().testTag("rules_custom_title_input"),
    )
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = {
        onUpdateDraft(GameRulesConfig(personalOverrideEnabled = draft.personalOverrideEnabled))
      },
      modifier = Modifier.weight(0.9f),
    ) {
      Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.size(4.dp))
      Text("Default", color = TextSecondary)
    }
    Button(
      onClick = onSave,
      colors = ButtonDefaults.buttonColors(containerColor = scopeColor),
      modifier = Modifier.weight(1.8f).testTag("rules_save_button"),
    ) {
      Icon(Icons.Rounded.Save, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.size(6.dp))
      Text(
        text =
          if (editingPersonal) stringResource(R.string.rules_save_personal)
          else stringResource(R.string.rules_save_global),
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun MusicConfigTab(
  draft: GameRulesConfig,
  editingPersonal: Boolean,
  scopeColor: Color,
  hasPersonalAudioFile: Boolean,
  onUpdateDraft: (GameRulesConfig) -> Unit,
  onPickPersonalAudio: () -> Unit,
  onClearPersonalAudio: () -> Unit,
  onSave: () -> Unit,
) {
  RulesSectionCard(title = "Pista Musical del Juego", accent = scopeColor) {
    MusicTracksCatalog.all.forEach { track ->
      val selected = draft.musicTrackId == track.id
      Surface(
        color = if (selected) track.accentColor.copy(alpha = 0.22f) else SurfaceBoard,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
              1.5.dp,
              if (selected) track.accentColor else SurfaceBoardBorder,
              RoundedCornerShape(14.dp),
            )
            .clickable { onUpdateDraft(draft.copy(musicTrackId = track.id)) }
            .testTag("music_track_${track.id.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = track.accentColor,
              modifier = Modifier.size(22.dp),
            )
            Column {
              Text(text = track.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(text = track.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
          if (selected) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Seleccionada",
              tint = track.accentColor,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }

  RulesSectionCard(title = "Tempo, Volumen y Efectos", accent = ElectricCyan) {
    RulesSliderRow(
      label = "Velocidad / Tempo musical",
      valueText = "${draft.musicTempoPercent}%",
      value = draft.musicTempoPercent.toFloat(),
      range = 70f..150f,
      accent = ElectricCyan,
    ) { onUpdateDraft(draft.copy(musicTempoPercent = it.roundToInt().toLong())) }

    RulesSliderRow(
      label = "Volumen de música",
      valueText = "${draft.musicVolumePercent}%",
      value = draft.musicVolumePercent.toFloat(),
      range = 0f..100f,
      accent = ElectricCyan,
    ) { onUpdateDraft(draft.copy(musicVolumePercent = it.roundToInt().toLong())) }

    RulesSliderRow(
      label = "Tono de efectos (SFX Pitch)",
      valueText = "${draft.sfxPitchPercent}%",
      value = draft.sfxPitchPercent.toFloat(),
      range = 70f..150f,
      accent = GoldenAmber,
    ) { onUpdateDraft(draft.copy(sfxPitchPercent = it.roundToInt().toLong())) }
  }

  RulesSectionCard(title = "Archivo de Audio Local (Solo en tu dispositivo)", accent = RoyalViolet) {
    Text(
      text = "Elegí cualquier MP3/WAV de tu celular para escucharlo al instante mientras jugás.",
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = onPickPersonalAudio,
        colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
        modifier = Modifier.weight(1.4f).testTag("pick_local_music_button"),
      ) {
        Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(
          text = if (hasPersonalAudioFile) "Cambiar canción local" else "Elegir de mi celular",
          color = TextPrimary,
        )
      }
      if (hasPersonalAudioFile) {
        OutlinedButton(onClick = onClearPersonalAudio, modifier = Modifier.weight(0.8f)) {
          Text("Quitar", color = RulesCrimsonBright)
        }
      }
    }
  }

  Button(
    onClick = onSave,
    colors = ButtonDefaults.buttonColors(containerColor = scopeColor),
    modifier = Modifier.fillMaxWidth().testTag("music_save_button"),
  ) {
    Icon(Icons.Rounded.Save, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.size(6.dp))
    Text(
      text =
        if (editingPersonal) "Guardar Música Solo para mí"
        else "Guardar Música Global (Todos)",
      color = TextPrimary,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun ModesConfigTab(
  customGameModes: List<CustomGameMode>,
  scopeColor: Color,
  onOpenCreateMode: () -> Unit,
  onPlayMode: (CustomGameMode) -> Unit,
  onDuplicateMode: (CustomGameMode) -> Unit,
  onDeleteMode: (String) -> Unit,
) {
  Button(
    onClick = onOpenCreateMode,
    colors = ButtonDefaults.buttonColors(containerColor = scopeColor),
    modifier = Modifier.fillMaxWidth().testTag("create_custom_mode_button"),
  ) {
    Icon(Icons.Rounded.Add, contentDescription = null, tint = TextPrimary)
    Spacer(modifier = Modifier.size(6.dp))
    Text("Crear nuevo modo de juego", color = TextPrimary, fontWeight = FontWeight.Bold)
  }

  if (customGameModes.isEmpty()) {
    Surface(
      color = CardGlass,
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(18.dp)),
    ) {
      Text(
        text = "Todavía no creaste modos de juego. Creá uno y aparecerá en Minijuegos (Global o Solo para vos).",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(16.dp),
      )
    }
  } else {
    customGameModes.forEach { mode ->
      val modeAccent = parseHexColor(mode.accentHex, RulesCrimsonBright)
      val modeDocId = mode.modeId.ifBlank { mode.id }
      val ruleTags = buildList {
        add("${mode.boardSize}×${mode.boardSize}")
        if (mode.gravityEnabled) add("Gravedad")
        if (mode.allowRotation) add("Rotación")
        if (mode.bombsEnabled) add("Bombas")
        if (mode.keepCombo) add("Combo fijo")
        if (mode.autoRescue) add("Rescate")
        if (mode.scoreMultiplier > 1) add("×${mode.scoreMultiplier} pts")
      }.joinToString(" · ")

      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, modeAccent.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = mode.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Surface(
                color = if (mode.visibilityScope == "PERSONAL") RoyalViolet else RulesCrimson,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = if (mode.visibilityScope == "PERSONAL") "SOLO VOS" else "GLOBAL",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            if (mode.subtitle.isNotBlank()) {
              Text(text = mode.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Text(text = ruleTags, style = MaterialTheme.typography.labelSmall, color = modeAccent)
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { onPlayMode(mode) },
              modifier = Modifier.testTag("play_custom_mode_$modeDocId"),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = "Jugar modo", tint = EmeraldMint)
            }
            IconButton(
              onClick = { onDuplicateMode(mode) },
              modifier = Modifier.testTag("duplicate_custom_mode_$modeDocId"),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicar modo", tint = ElectricCyan)
            }
            IconButton(
              onClick = { onDeleteMode(modeDocId) },
              modifier = Modifier.testTag("delete_custom_mode_$modeDocId"),
            ) {
              Icon(Icons.Rounded.Delete, contentDescription = "Eliminar modo", tint = RulesCrimsonBright)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MapsAndDifficultiesTab(
  draft: GameRulesConfig,
  editingPersonal: Boolean,
  scopeColor: Color,
  customMaps: List<CustomMap>,
  allDifficulties: List<com.example.game.ResolvedDifficulty>,
  onSelectMap: (mapId: String, boardSize: Int) -> Unit,
  onSelectDifficulty: (String) -> Unit,
  onOpenCreateMap: () -> Unit,
  onOpenCreateDifficulty: () -> Unit,
  onDeleteMap: (String) -> Unit,
  onDeleteDifficulty: (String) -> Unit,
  onQuickPlayMap: (name: String, mapId: String, boardSize: Int) -> Unit,
) {
  val scopeText = if (editingPersonal) "Solo para mí" else "Global"

  // Section 1: Maps / Boards
  RulesSectionCard(title = "Tableros y Mapas (Activo en $scopeText)", accent = ElectricCyan) {
    Button(
      onClick = onOpenCreateMap,
      colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
      modifier = Modifier.fillMaxWidth().testTag("create_custom_map_button"),
    ) {
      Icon(Icons.Rounded.Add, contentDescription = null, tint = NightBgTop)
      Spacer(modifier = Modifier.size(6.dp))
      Text("Crear nuevo mapa / tablero", color = NightBgTop, fontWeight = FontWeight.Bold)
    }

    BuiltInMapPresets.all.forEach { preset ->
      val selected = draft.activeMapId == preset.id
      Surface(
        color = if (selected) preset.accentColor.copy(alpha = 0.2f) else SurfaceBoard,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, if (selected) preset.accentColor else SurfaceBoardBorder, RoundedCornerShape(14.dp))
            .clickable { onSelectMap(preset.id, draft.defaultBoardSize.toInt()) },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(preset.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(preset.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          }
          if (selected) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Activo", tint = preset.accentColor)
          }
        }
      }
    }

    customMaps.forEach { map ->
      val mid = map.mapId.ifBlank { map.id }
      val selected = draft.activeMapId == mid
      Surface(
        color = if (selected) EmeraldMint.copy(alpha = 0.2f) else SurfaceBoard,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, if (selected) EmeraldMint else SurfaceBoardBorder, RoundedCornerShape(14.dp))
            .clickable { onSelectMap(mid, map.boardSize.toInt().coerceIn(6, 12)) },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text("${map.name} (${map.boardSize}×${map.boardSize})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Surface(
                color = if (map.visibilityScope == "PERSONAL") RoyalViolet else RulesCrimson,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = if (map.visibilityScope == "PERSONAL") "SOLO VOS" else "GLOBAL",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
              }
            }
            if (map.subtitle.isNotBlank()) {
              Text(map.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onQuickPlayMap(map.name, mid, map.boardSize.toInt()) }) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = "Jugar mapa", tint = EmeraldMint)
            }
            IconButton(onClick = { onDeleteMap(mid) }) {
              Icon(Icons.Rounded.Delete, contentDescription = "Eliminar mapa", tint = RulesCrimsonBright)
            }
          }
        }
      }
    }
  }

  // Section 2: Difficulties
  RulesSectionCard(title = "Dificultades (Activa en $scopeText)", accent = scopeColor) {
    Button(
      onClick = onOpenCreateDifficulty,
      colors = ButtonDefaults.buttonColors(containerColor = scopeColor),
      modifier = Modifier.fillMaxWidth().testTag("create_custom_difficulty_button"),
    ) {
      Icon(Icons.Rounded.Add, contentDescription = null, tint = TextPrimary)
      Spacer(modifier = Modifier.size(6.dp))
      Text("Agregar nueva dificultad", color = TextPrimary, fontWeight = FontWeight.Bold)
    }

    allDifficulties.forEach { diff ->
      val selected = draft.activeDifficultyId == diff.id
      Surface(
        color = if (selected) diff.accentColor.copy(alpha = 0.22f) else SurfaceBoard,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, if (selected) diff.accentColor else SurfaceBoardBorder, RoundedCornerShape(14.dp))
            .clickable { onSelectDifficulty(diff.id) },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(diff.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              if (!diff.isBuiltIn) {
                Surface(
                  color = if (diff.visibilityScope == "PERSONAL") RoyalViolet else RulesCrimson,
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Text(
                    text = if (diff.visibilityScope == "PERSONAL") "SOLO VOS" else "GLOBAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                  )
                }
              }
            }
            Text(diff.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
              text = "Encaje ${diff.smartFitPercent}% · Pts ×${diff.scoreMultiplier} · Mon ×${diff.coinMultiplier}" +
                (if (diff.startingTrashBlocks > 0) " · +${diff.startingTrashBlocks} bloques" else "") +
                (if (diff.bombTurns > 0) " · Bombas ${diff.bombTurns}t" else ""),
              style = MaterialTheme.typography.labelSmall,
              color = diff.accentColor,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = "Activa", tint = diff.accentColor)
            }
            if (!diff.isBuiltIn) {
              IconButton(onClick = { onDeleteDifficulty(diff.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar dificultad", tint = RulesCrimsonBright)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CreateMatchTab(
  draft: GameRulesConfig,
  customMaps: List<CustomMap>,
  allDifficulties: List<com.example.game.ResolvedDifficulty>,
  onLaunchMatch: (CustomMatchSpec) -> Unit,
  onSaveAsMode: (CustomGameMode) -> Unit,
) {
  var title by remember { mutableStateOf("Partida Especial") }
  var boardSize by remember { mutableIntStateOf(draft.defaultBoardSize.toInt().coerceIn(6, 12)) }
  var mapId by remember { mutableStateOf(draft.activeMapId) }
  var difficultyId by remember { mutableStateOf(draft.activeDifficultyId) }
  var gravity by remember { mutableStateOf(draft.globalGravityEnabled) }
  var rotation by remember { mutableStateOf(draft.allowPieceRotation) }
  var bombs by remember { mutableStateOf(draft.bombSpawnEnabled) }
  var keepCombo by remember { mutableStateOf(draft.keepComboOnNoClear) }
  var autoRescue by remember { mutableStateOf(draft.autoRescueEnabled) }
  var traySize by remember { mutableIntStateOf(draft.traySize.toInt().coerceIn(2, 4)) }
  var timeLimit by remember { mutableIntStateOf(0) }
  var moveLimit by remember { mutableIntStateOf(0) }
  var targetScore by remember { mutableIntStateOf(0) }
  var targetLines by remember { mutableIntStateOf(0) }
  var scoreMult by remember { mutableIntStateOf(1) }
  var startingScore by remember { mutableIntStateOf(0) }
  var startingCombo by remember { mutableIntStateOf(0) }

  RulesSectionCard(title = "Configurar y Lanzar Partida al Instante", accent = RulesCrimsonBright) {
    OutlinedButton(
      onClick = {
        val rng = kotlin.random.Random
        val sizes = listOf(6, 7, 8, 9, 10, 11, 12)
        boardSize = sizes.random(rng)
        val mapChoices = BuiltInMapPresets.all.map { it.id } + customMaps.map { it.mapId.ifBlank { it.id } }
        mapId = mapChoices.random(rng)
        difficultyId = allDifficulties.random(rng).id
        gravity = rng.nextBoolean()
        rotation = rng.nextBoolean()
        bombs = rng.nextInt(100) < 35
        keepCombo = rng.nextBoolean()
        autoRescue = rng.nextInt(100) < 25
        traySize = rng.nextInt(2, 5)
        timeLimit = listOf(0, 0, 45, 60, 90, 120).random(rng)
        moveLimit = listOf(0, 0, 15, 25, 35).random(rng)
        scoreMult = rng.nextInt(1, 6)
        startingCombo = listOf(0, 0, 2, 3, 5).random(rng)
        title = listOf("Caos Sorpresa", "Reto Relámpago", "Partida Loca", "Desafío Total").random(rng)
      },
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("match_randomize_button"),
    ) {
      Icon(Icons.Rounded.Casino, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.size(6.dp))
      Text("Generar Partida Sorpresa (Aleatorio)", color = GoldenAmber, fontWeight = FontWeight.Bold)
    }
    OutlinedTextField(
      value = title,
      onValueChange = { if (it.length <= 36) title = it },
      label = { Text("Nombre de la partida") },
      singleLine = true,
      colors = rulesTextFieldColors(),
      modifier = Modifier.fillMaxWidth().testTag("match_builder_title_input"),
    )

    // Board size
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Tablero:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
      listOf(6, 7, 8, 9, 10, 11, 12).forEach { sz ->
        FilterChip(
          selected = boardSize == sz,
          onClick = { boardSize = sz },
          label = { Text("${sz}×$sz") },
        )
      }
    }

    // Map picker
    Text("Mapa:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      BuiltInMapPresets.all.forEach { preset ->
        FilterChip(
          selected = mapId == preset.id,
          onClick = { mapId = preset.id },
          label = { Text(preset.name) },
        )
      }
      customMaps.forEach { cm ->
        val mid = cm.mapId.ifBlank { cm.id }
        FilterChip(
          selected = mapId == mid,
          onClick = {
            mapId = mid
            boardSize = cm.boardSize.toInt().coerceIn(6, 12)
          },
          label = { Text("${cm.name} (${cm.boardSize}×${cm.boardSize})") },
        )
      }
    }

    // Difficulty picker
    Text("Dificultad:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      allDifficulties.forEach { d ->
        FilterChip(
          selected = difficultyId == d.id,
          onClick = { difficultyId = d.id },
          label = { Text(d.name) },
        )
      }
    }

    RulesSwitchRow("Gravedad activa", checked = gravity, onCheckedChange = { gravity = it })
    RulesSwitchRow("Permitir rotar piezas (90°)", checked = rotation, onCheckedChange = { rotation = it })
    RulesSwitchRow("Bombas activas", checked = bombs, onCheckedChange = { bombs = it })
    RulesSwitchRow("No perder combo", checked = keepCombo, onCheckedChange = { keepCombo = it })
    RulesSwitchRow("Auto-Rescate", checked = autoRescue, onCheckedChange = { autoRescue = it })

    RulesSliderRow("Piezas en bandeja", "$traySize", traySize.toFloat(), 2f..4f, steps = 1) {
      traySize = it.roundToInt()
    }
    RulesSliderRow("Tiempo límite", if (timeLimit == 0) "Sin límite" else "${timeLimit}s", timeLimit.toFloat(), 0f..300f, steps = 19) {
      timeLimit = (it.roundToInt() / 15) * 15
    }
    RulesSliderRow("Límite de jugadas", if (moveLimit == 0) "Infinitas" else "$moveLimit", moveLimit.toFloat(), 0f..60f, steps = 11) {
      moveLimit = (it.roundToInt() / 5) * 5
    }
    RulesSliderRow("Meta de puntos", if (targetScore == 0) "Libre" else "$targetScore pts", targetScore.toFloat(), 0f..5000f, steps = 19) {
      targetScore = (it.roundToInt() / 250) * 250
    }
    RulesSliderRow("Meta de líneas", if (targetLines == 0) "Libre" else "$targetLines", targetLines.toFloat(), 0f..40f, steps = 7) {
      targetLines = (it.roundToInt() / 5) * 5
    }
    RulesSliderRow("Multiplicador de puntos", "×$scoreMult", scoreMult.toFloat(), 1f..10f, steps = 8) {
      scoreMult = it.roundToInt()
    }
    RulesSliderRow("Puntaje inicial", "$startingScore pts", startingScore.toFloat(), 0f..2000f, steps = 19) {
      startingScore = (it.roundToInt() / 100) * 100
    }
    RulesSliderRow("Combo inicial", "x$startingCombo", startingCombo.toFloat(), 0f..10f, steps = 9) {
      startingCombo = it.roundToInt()
    }

    Button(
      onClick = {
        onLaunchMatch(
          CustomMatchSpec(
            title = title.trim().ifBlank { "Partida Especial" },
            boardSize = boardSize,
            mapId = mapId,
            difficultyId = difficultyId,
            gravityEnabled = gravity,
            allowRotation = rotation,
            bombsEnabled = bombs,
            keepCombo = keepCombo,
            autoRescue = autoRescue,
            traySize = traySize,
            timeLimitSec = timeLimit,
            moveLimit = moveLimit,
            targetScore = targetScore,
            targetLines = targetLines,
            scoreMultiplier = scoreMult,
            coinMultiplier = 1,
            startingScore = startingScore,
            startingCombo = startingCombo,
            pointsPerBlock = draft.pointsPerBlock.toInt(),
            pointsPerLine = draft.pointsPerLine.toInt(),
          )
        )
      },
      colors = ButtonDefaults.buttonColors(containerColor = RulesCrimson),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("launch_custom_match_button"),
    ) {
      Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = TextPrimary)
      Spacer(modifier = Modifier.size(6.dp))
      Text(
        text = stringResource(R.string.rules_launch_match),
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
      )
    }

    // Save current match settings permanently as a Custom Game Mode!
    Text("O guardar esta partida como Modo permanente:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          onSaveAsMode(
            CustomGameMode(
              name = title.trim().ifBlank { "Modo Especial" },
              subtitle = "Guardado desde Crear Partida",
              accentHex = "#9D6BFF",
              boardSize = boardSize.toLong(),
              mapId = mapId,
              difficultyId = difficultyId,
              gravityEnabled = gravity,
              allowRotation = rotation,
              bombsEnabled = bombs,
              keepCombo = keepCombo,
              autoRescue = autoRescue,
              traySize = traySize.toLong(),
              timeLimitSec = timeLimit.toLong(),
              moveLimit = moveLimit.toLong(),
              targetScore = targetScore.toLong(),
              targetLines = targetLines.toLong(),
              scoreMultiplier = scoreMult.toLong(),
              coinMultiplier = 1L,
              pointsPerBlock = draft.pointsPerBlock,
              pointsPerLine = draft.pointsPerLine,
              visibilityScope = "PERSONAL",
            )
          )
        },
        modifier = Modifier.weight(1f).height(48.dp).testTag("match_save_mode_personal_button"),
      ) {
        Icon(Icons.Rounded.Person, contentDescription = null, tint = RoyalViolet, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.size(4.dp))
        Text("Modo Solo Mí", color = RoyalViolet, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = {
          onSaveAsMode(
            CustomGameMode(
              name = title.trim().ifBlank { "Modo Especial" },
              subtitle = "Guardado desde Crear Partida",
              accentHex = "#FF4D5A",
              boardSize = boardSize.toLong(),
              mapId = mapId,
              difficultyId = difficultyId,
              gravityEnabled = gravity,
              allowRotation = rotation,
              bombsEnabled = bombs,
              keepCombo = keepCombo,
              autoRescue = autoRescue,
              traySize = traySize.toLong(),
              timeLimitSec = timeLimit.toLong(),
              moveLimit = moveLimit.toLong(),
              targetScore = targetScore.toLong(),
              targetLines = targetLines.toLong(),
              scoreMultiplier = scoreMult.toLong(),
              coinMultiplier = 1L,
              pointsPerBlock = draft.pointsPerBlock,
              pointsPerLine = draft.pointsPerLine,
              visibilityScope = "GLOBAL",
            )
          )
        },
        modifier = Modifier.weight(1f).height(48.dp).testTag("match_save_mode_global_button"),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, tint = RulesCrimsonBright, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.size(4.dp))
        Text("Modo Global", color = RulesCrimsonBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}
