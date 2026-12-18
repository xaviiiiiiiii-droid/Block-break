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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminEmail
import com.example.data.CustomAchievement
import com.example.data.CustomBackground
import com.example.data.CustomChest
import com.example.data.CustomLevel
import com.example.data.CustomPiece
import com.example.data.CustomSkin
import com.example.data.GameConfig
import com.example.data.ROOT_ADMIN_EMAIL
import com.example.data.UiState
import com.example.game.AchievementConditionType
import com.example.game.AchievementsCatalog.toAchievementDef
import com.example.game.ActiveBlockSkin
import com.example.game.BackgroundImageEncoder
import com.example.game.BlockShapesCatalog
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailsCatalog
import com.example.game.CustomChestCodec
import com.example.game.SkinBitmapCache
import com.example.game.SkinImageEncoder
import com.example.ui.game.GradientChestArtwork
import com.example.ui.game.PieceShapeCanvas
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
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
  adminEmailsState: UiState<List<AdminEmail>>,
  gameConfig: GameConfig,
  customSkins: List<CustomSkin>,
  customBackgrounds: List<CustomBackground>,
  currentBestScore: Int,
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onAddAdminEmail: (String) -> Unit,
  onRemoveAdminEmail: (String) -> Unit,
  onUpdateGameConfig: (defaultMultiplier: Int, unlockAllLevels: Boolean) -> Unit,
  onUpdateSeasonalEvent: (
    eventName: String,
    coinMultiplier: Int,
    chestDenominator: Int,
    eventScoreMultiplier: Int,
  ) -> Unit,
  onSetBestScore: (Int) -> Unit,
  onResetStats: () -> Unit,
  onGrantCoins: (Int) -> Unit,
  onUploadCustomSkin: (
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    packMode: Boolean,
    imageBase64s: List<String>,
  ) -> Unit,
  onDeleteCustomSkin: (skinId: String) -> Unit,
  onToggleBuiltInSkinHidden: (skinId: String, hidden: Boolean) -> Unit,
  onUploadCustomBackground: (
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    imageBase64: String,
  ) -> Unit,
  onDeleteCustomBackground: (backgroundId: String) -> Unit,
  onToggleBuiltInBackgroundHidden: (backgroundId: String, hidden: Boolean) -> Unit,
  adminCurrentEmail: String = ROOT_ADMIN_EMAIL,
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
  onUpdateAnnouncement: (String) -> Unit = {},
  onUpdateModeBalance: (bossHpPercent: Int, blitzDurationSec: Int) -> Unit = { _, _ -> },
  onUnlockAllItems: () -> Unit = {},
  onAddBossVictory: () -> Unit = {},
  onAddFiveBossVictories: () -> Unit = {},
  onBoostLines: () -> Unit = {},
  onCompleteAllAdventureLevels: () -> Unit = {},
  customLevels: List<CustomLevel> = emptyList(),
  onOpenLevelEditor: () -> Unit = {},
  onPlayCustomLevel: ((CustomLevel) -> Unit)? = null,
  onDeleteCustomLevel: (String) -> Unit = {},
  customPieces: List<CustomPiece> = emptyList(),
  onOpenPieceEditor: () -> Unit = {},
  onDeleteCustomPiece: (String) -> Unit = {},
  customChests: List<CustomChest> = emptyList(),
  onOpenChestEditor: () -> Unit = {},
  onPreviewCustomChest: (CustomChest) -> Unit = {},
  onDeleteCustomChest: (String) -> Unit = {},
  customAchievements: List<CustomAchievement> = emptyList(),
  onOpenAchievementEditor: () -> Unit = {},
  onDeleteCustomAchievement: (String) -> Unit = {},
  onUpdateExtraGameConfig: (startingCombo: Int, customPiecesEnabled: Boolean) -> Unit = { _, _ -> },
  onApplyEventPreset: (String) -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var emailInput by remember { mutableStateOf("") }
  var localError by remember { mutableStateOf<String?>(null) }
  var scoreInput by remember(currentBestScore) { mutableStateOf(currentBestScore.toString()) }
  var customCoinsInput by remember { mutableStateOf("2500") }
  var activeFilter by remember { mutableStateOf("ALL") } // ALL, CREATORS, SHOP, EVENTS, ACCOUNT

  // Seasonal Event & Global Controls state
  var eventNameInput by remember(gameConfig.eventName) { mutableStateOf(gameConfig.eventName) }
  var eventCoinMult by remember(gameConfig.coinMultiplier) {
    mutableIntStateOf(gameConfig.coinMultiplier.toInt().coerceIn(1, 3))
  }
  var eventChestDenom by remember(gameConfig.chestDenominator) {
    mutableIntStateOf(gameConfig.chestDenominator.toInt().coerceIn(3, 15))
  }
  var eventScoreMult by remember(gameConfig.eventScoreMultiplier) {
    mutableIntStateOf(gameConfig.eventScoreMultiplier.toInt().coerceIn(1, 3))
  }
  var announcementInput by remember(gameConfig.announcementText) {
    mutableStateOf(gameConfig.announcementText)
  }
  var bossHpPercentInput by remember(gameConfig.bossHpPercent) {
    mutableIntStateOf(gameConfig.bossHpPercent.toInt().coerceIn(50, 300))
  }
  var blitzDurationInput by remember(gameConfig.blitzDurationSec) {
    mutableIntStateOf(gameConfig.blitzDurationSec.toInt().coerceIn(20, 180))
  }

  // Custom skin creator state
  var skinName by remember { mutableStateOf("") }
  var skinPrice by remember { mutableStateOf("100") }
  var isPackMode by remember { mutableStateOf(false) }
  var isLimitedTime by remember { mutableStateOf(false) }
  var selectedDurationHours by remember { mutableIntStateOf(24) }
  var singlePhotoBase64 by remember { mutableStateOf<String?>(null) }
  val packPhotos = remember { mutableStateListOf<String?>(null, null, null, null, null, null, null) }
  var pendingPackSlot by remember { mutableIntStateOf(0) }
  var pickingSinglePhoto by remember { mutableStateOf(true) }
  var showDeleteSkinsDialog by remember { mutableStateOf(false) }

  // Custom background creator state
  var bgName by remember { mutableStateOf("") }
  var bgPrice by remember { mutableStateOf("120") }
  var bgLimitedTime by remember { mutableStateOf(false) }
  var bgDurationHours by remember { mutableIntStateOf(24) }
  var bgPhotoBase64 by remember { mutableStateOf<String?>(null) }
  var showDeleteBackgroundsDialog by remember { mutableStateOf(false) }
  var showGiftChestDialog by remember { mutableStateOf(false) }
  var showManageLevelsDialog by remember { mutableStateOf(false) }
  var showManagePiecesDialog by remember { mutableStateOf(false) }
  var startingComboInput by remember(gameConfig.startingCombo) {
    mutableIntStateOf(gameConfig.startingCombo.toInt().coerceIn(0, 10))
  }
  var customPiecesEnabledInput by remember(gameConfig.customPiecesEnabled) {
    mutableStateOf(gameConfig.customPiecesEnabled)
  }

  val bgPhotoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val encoded =
            withContext(Dispatchers.IO) {
              BackgroundImageEncoder.encodeUriToBackgroundBase64(context, uri)
            }
          if (encoded == null) {
            localError = "No se pudo procesar la imagen del fondo."
          } else {
            localError = null
            bgPhotoBase64 = encoded
          }
        }
      }
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val encoded = withContext(Dispatchers.IO) { SkinImageEncoder.encodeUriToBlockBase64(context, uri) }
          if (encoded == null) {
            localError = "No se pudo procesar la foto seleccionada."
          } else {
            localError = null
            if (pickingSinglePhoto) {
              singlePhotoBase64 = encoded
            } else if (pendingPackSlot in packPhotos.indices) {
              packPhotos[pendingPackSlot] = encoded
            }
          }
        }
      }
    }

  val adminEmails = (adminEmailsState as? UiState.Success)?.data ?: emptyList()
  val invalidEmailMsg = stringResource(R.string.admin_email_invalid)

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      kotlinx.coroutines.delay(3000L)
      onClearFeedback()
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("admin_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.game_back),
            tint = TextPrimary,
          )
        }
        Icon(
          imageVector = Icons.Rounded.AdminPanelSettings,
          contentDescription = null,
          tint = RoyalViolet,
          modifier = Modifier.size(26.dp),
        )
        Text(
          text = stringResource(R.string.admin_panel_title),
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
        )
      }

      if (feedbackMessage != null || localError != null) {
        val msg = localError ?: feedbackMessage.orEmpty()
        val isErr = localError != null
        Surface(
          color = if (isErr) CoralFlame.copy(alpha = 0.18f) else EmeraldMint.copy(alpha = 0.18f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = msg,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isErr) CoralFlame else EmeraldMint,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      // Live Server Status Dashboard Card
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, RoyalViolet.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Estado del Servidor en Vivo",
              style = MaterialTheme.typography.titleSmall,
              color = ElectricCyan,
            )
            Surface(
              color = if (gameConfig.eventName.isNotBlank()) GoldenAmber.copy(alpha = 0.22f) else CardGlass,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = gameConfig.eventName.ifBlank { "Sin evento activo" },
                style = MaterialTheme.typography.labelSmall,
                color = if (gameConfig.eventName.isNotBlank()) GoldenAmber else TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              Triple("Admins", "${adminEmails.size + 1}", RoyalViolet),
              Triple("Niveles", "${customLevels.size}", EmeraldMint),
              Triple("Piezas", "${customPieces.size}", ElectricCyan),
              Triple("Skins/Bg", "${customSkins.size}/${customBackgrounds.size}", GoldenAmber),
            ).forEach { (lbl, value, col) ->
              Surface(
                color = CardGlass,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(value, style = MaterialTheme.typography.titleMedium, color = col)
                  Text(lbl, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                }
              }
            }
          }
        }
      }

      // Quick Category Filter Tabs
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          "ALL" to "Todo",
          "CREATORS" to "Creadores",
          "SHOP" to "Tienda y Cofres",
          "EVENTS" to "Eventos y Juego",
          "ACCOUNT" to "Admins y Cuenta",
        ).forEach { (id, label) ->
          FilterChip(
            selected = activeFilter == id,
            onClick = { activeFilter = id },
            label = { Text(label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalViolet,
                selectedLabelColor = TextPrimary,
                containerColor = CardGlass,
                labelColor = TextSecondary,
              ),
            modifier = Modifier.testTag("admin_filter_$id"),
          )
        }
      }

      // 1. Add / Manage Admin Gmails
      if (activeFilter == "ALL" || activeFilter == "ACCOUNT") {
      Text(
        text = stringResource(R.string.admin_admins_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, RoyalViolet.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = emailInput,
            onValueChange = {
              emailInput = it
              localError = null
            },
            placeholder = { Text(stringResource(R.string.admin_email_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalViolet,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_email_input"),
          )

          Button(
            onClick = {
              val trimmed = emailInput.trim().lowercase()
              if (!trimmed.contains("@") || !trimmed.contains(".")) {
                localError = invalidEmailMsg
              } else {
                localError = null
                onAddAdminEmail(trimmed)
                emailInput = ""
              }
            },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = RoyalViolet,
                contentColor = TextPrimary,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_email_button"),
          ) {
            Icon(imageVector = Icons.Rounded.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_add_email_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = ROOT_ADMIN_EMAIL,
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Surface(
              color = GoldenAmber.copy(alpha = 0.2f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = stringResource(R.string.admin_root_badge),
                style = MaterialTheme.typography.labelSmall,
                color = GoldenAmber,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }

          adminEmails
            .filter { it.email.lowercase() != ROOT_ADMIN_EMAIL }
            .forEach { admin ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = admin.email,
                  style = MaterialTheme.typography.bodyLarge,
                  color = TextSecondary,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onRemoveAdminEmail(admin.email) },
                  modifier = Modifier.testTag("remove_admin_${admin.email}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Quitar administrador",
                    tint = CoralFlame,
                  )
                }
              }
            }
        }
      }
      }

      // 1b. Gift Chest ("Dar cofre") + Custom Chest Studio ("Crear cofre")
      if (activeFilter == "ALL" || activeFilter == "SHOP" || activeFilter == "CREATORS") {
      Text(
        text = "Regalos y cofres",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, GoldenAmber.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Creá cofres propios con gradientes, rarezas, objetos e imágenes para la tienda, o enviá un cofre de regalo a cualquier Gmail.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onOpenChestEditor,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = EmeraldMint,
                  contentColor = NightBgTop,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.weight(1f)
                  .height(52.dp)
                  .testTag("admin_open_chest_editor_button"),
            ) {
              Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Crear cofre",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Button(
              onClick = { showGiftChestDialog = true },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = GoldenAmber,
                  contentColor = NightBgTop,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.weight(1f)
                  .height(52.dp)
                  .testTag("admin_open_gift_chest_button"),
            ) {
              Icon(imageVector = Icons.Rounded.CardGiftcard, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.admin_gift_chest_button),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                onSendGiftedChest(
                  adminCurrentEmail,
                  "MEDIUM",
                  1000,
                  "",
                  "",
                  "",
                  "",
                  "+1000 monedas (Auto-Regalo Pro)",
                  "Cofre rápido de Admin",
                )
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_quick_chest_pro"),
            ) {
              Text("Auto-Cofre +1k", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
            }
            OutlinedButton(
              onClick = {
                onSendGiftedChest(
                  adminCurrentEmail,
                  "JACKPOT",
                  2500,
                  "",
                  "",
                  "",
                  "",
                  "+2500 monedas (Cofre Jackpot)",
                  "Jackpot rápido de Admin",
                )
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_quick_chest_jackpot"),
            ) {
              Text("Jackpot +2.5k", style = MaterialTheme.typography.labelMedium, color = GoldenAmber)
            }
          }

          if (customChests.isNotEmpty()) {
            Text(
              text = "Cofres personalizados creados (${customChests.size})",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldMint,
            )
            customChests.forEach { chest ->
              val timeLbl = CustomChestCodec.remainingTimeLabel(chest)?.let { " · ⏱ $it" } ?: ""
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(
                      1.dp,
                      CustomChestCodec.gradientBrush(
                        chest.gradientStartHex,
                        chest.gradientEndHex,
                        chest.gradientDirection,
                      ),
                      RoundedCornerShape(14.dp),
                    ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  GradientChestArtwork(
                    gradientStartHex = chest.gradientStartHex,
                    gradientEndHex = chest.gradientEndHex,
                    gradientDirection = chest.gradientDirection,
                    imageBase64 = chest.imageBase64,
                    size = 44.dp,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = chest.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${if (chest.priceCoins == 0L) "Gratis" else "${chest.priceCoins} monedas"}$timeLbl",
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  OutlinedButton(
                    onClick = { onPreviewCustomChest(chest) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp),
                  ) {
                    Text("Probar", style = MaterialTheme.typography.labelMedium, color = GoldenAmber)
                  }
                  IconButton(onClick = { onDeleteCustomChest(chest.chestId) }) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = "Eliminar cofre",
                      tint = CoralFlame,
                    )
                  }
                }
              }
            }
          }
        }
      }
      }

      // 1b-2. Custom Achievements & Emblems Creator ("Crear logro / emblema")
      if (activeFilter == "ALL" || activeFilter == "CREATORS") {
      Text(
        text = "LOGROS E INSIGNIAS PERSONALIZADOS",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, GoldenAmber.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Creá logros con emblemas personalizados, presets de insignia y condiciones (llegar a filas, puntuación, completar nivel, conseguir rango y más).",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Button(
            onClick = onOpenAchievementEditor,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = GoldenAmber,
                contentColor = NightBgTop,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .testTag("admin_open_achievement_editor_button"),
          ) {
            Icon(imageVector = Icons.Rounded.MilitaryTech, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Crear logro / emblema",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          if (customAchievements.isNotEmpty()) {
            HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.5f))
            Text(
              text = "Logros creados (${customAchievements.size}):",
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            customAchievements.forEach { ach ->
              val def = remember(ach) { ach.toAchievementDef() }
              val condLabel = AchievementConditionType.fromName(ach.conditionType).labelEs
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(1.dp, def.accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  EmblemBadgeArtwork(def = def, unlocked = true, size = 40.dp)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = ach.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "$condLabel · Meta ${ach.targetValue} · +${ach.rewardCoins} 🪙",
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = { onDeleteCustomAchievement(ach.achievementId) },
                    modifier = Modifier.testTag("admin_delete_achievement_${ach.achievementId}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = "Eliminar logro",
                      tint = CoralFlame,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 1c. Tilemap Level Creator ("Crear nivel" + "Ver y eliminar niveles")
      Text(
        text = stringResource(R.string.admin_level_creator_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, EmeraldMint.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Diseña niveles con el editor Tilemap, plantillas de objetivo, bombas, hielo, muros, tiempo límite y recompensas.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Button(
            onClick = onOpenLevelEditor,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = EmeraldMint,
                contentColor = NightBgTop,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .testTag("admin_open_level_editor_button"),
          ) {
            Icon(imageVector = Icons.Rounded.GridOn, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_create_level_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          OutlinedButton(
            onClick = { showManageLevelsDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .testTag("admin_open_manage_levels_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              tint = CoralFlame,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${stringResource(R.string.admin_manage_levels_button)} (${customLevels.size})",
              style = MaterialTheme.typography.labelLarge,
              color = CoralFlame,
            )
          }
        }
      }

      // 1d. Custom Piece Creator ("Crear pieza" + "Ver y eliminar piezas")
      Text(
        text = stringResource(R.string.admin_piece_creator_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Crea tus propias piezas con formas libres (2×2 a 7×7), escalas (×1, ×2, ×3) y colores. Úsalas en partidas normales o en el selector Manual / Auto / Random %.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Button(
            onClick = onOpenPieceEditor,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ElectricCyan,
                contentColor = NightBgTop,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .testTag("admin_open_piece_editor_button"),
          ) {
            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_create_piece_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          OutlinedButton(
            onClick = { showManagePiecesDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .testTag("admin_open_manage_pieces_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              tint = CoralFlame,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${stringResource(R.string.admin_manage_pieces_button)} (${customPieces.size})",
              style = MaterialTheme.typography.labelLarge,
              color = CoralFlame,
            )
          }
        }
      }
      }

      // 2. Custom Skin Uploader (Photo Picker: single photo or 7-block pack)
      if (activeFilter == "ALL" || activeFilter == "SHOP") {
      Text(
        text = stringResource(R.string.admin_skins_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = skinName,
            onValueChange = {
              skinName = it.take(40)
              localError = null
            },
            placeholder = { Text(stringResource(R.string.admin_skin_name_hint)) },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_skin_name_input"),
          )

          OutlinedTextField(
            value = skinPrice,
            onValueChange = { skinPrice = it.filter { ch -> ch.isDigit() }.take(6) },
            label = { Text(stringResource(R.string.admin_skin_price_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldenAmber,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_skin_price_input"),
          )

          // Photo mode chips: 1 photo vs 7-block pack
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(false to "1 foto (todos)", true to "Pack (7 bloques)").forEach { (pack, label) ->
              val selected = isPackMode == pack
              Surface(
                color = if (selected) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isPackMode = pack },
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) NightBgTop else TextPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                )
              }
            }
          }

          if (!isPackMode) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              val previewBmp =
                remember(singlePhotoBase64) {
                  singlePhotoBase64?.let { SkinBitmapCache.decodeBase64(it) }
                }
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.size(64.dp)
                    .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(14.dp)),
              ) {
                if (previewBmp != null) {
                  Image(
                    bitmap = previewBmp,
                    contentDescription = "Foto seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                  )
                } else {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(imageVector = Icons.Rounded.Palette, contentDescription = null, tint = TextSecondary)
                  }
                }
              }

              OutlinedButton(
                onClick = {
                  pickingSinglePhoto = true
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(52.dp).testTag("admin_pick_single_photo_button"),
              ) {
                Icon(imageVector = Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (singlePhotoBase64 == null) "Elegir foto de galería" else "Cambiar foto",
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCyan,
                )
              }
            }
          } else {
            Text(
              text = "Toca cada bloque (1 al 7) para elegir su foto de la galería:",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              (0 until 7).forEach { slot ->
                val slotBase64 = packPhotos[slot]
                val slotBmp = remember(slotBase64) { slotBase64?.let { SkinBitmapCache.decodeBase64(it) } }
                val palette = BlockPalettes[slot]
                Surface(
                  color = palette.base.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier.size(68.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .border(2.dp, palette.highlight, RoundedCornerShape(14.dp))
                      .clickable {
                        pickingSinglePhoto = false
                        pendingPackSlot = slot
                        photoPickerLauncher.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                      }
                      .testTag("admin_pack_slot_$slot"),
                ) {
                  if (slotBmp != null) {
                    Image(
                      bitmap = slotBmp,
                      contentDescription = "Bloque ${slot + 1}",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  } else {
                    Column(
                      modifier = Modifier.fillMaxSize(),
                      verticalArrangement = Arrangement.Center,
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Elegir bloque ${slot + 1}",
                        tint = palette.highlight,
                        modifier = Modifier.size(22.dp),
                      )
                      Text(
                        text = "#${slot + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                      )
                    }
                  }
                }
              }
            }
          }

          // Duration toggle: Unlimited vs Limited time
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { isLimitedTime = !isLimitedTime },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Tiempo limitado",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              Text(
                text = if (isLimitedTime) "Caduca automáticamente" else "Disponible de forma ilimitada",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
            Switch(
              checked = isLimitedTime,
              onCheckedChange = { isLimitedTime = it },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = NightBgTop,
                  checkedTrackColor = GoldenAmber,
                ),
            )
          }

          if (isLimitedTime) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(1 to "1 hora", 24 to "24 horas", 72 to "3 días", 168 to "7 días").forEach { (hrs, label) ->
                val sel = selectedDurationHours == hrs
                Surface(
                  color = if (sel) GoldenAmber else CardGlassElevated,
                  shape = RoundedCornerShape(10.dp),
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .clickable { selectedDurationHours = hrs },
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  )
                }
              }
            }

            OutlinedButton(
              onClick = { showDeleteSkinsDialog = true },
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .height(48.dp)
                  .testTag("admin_limited_delete_skins_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                tint = CoralFlame,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.admin_delete_skins_button),
                style = MaterialTheme.typography.labelLarge,
                color = CoralFlame,
              )
            }
          }

          Button(
            onClick = {
              val cleanName = skinName.trim()
              if (cleanName.isEmpty()) {
                localError = "Escribe un nombre para la skin."
                return@Button
              }
              val images =
                if (isPackMode) {
                  packPhotos.filterNotNull()
                } else {
                  listOfNotNull(singlePhotoBase64)
                }
              if (images.isEmpty()) {
                localError = "Selecciona al menos una foto de tu galería."
                return@Button
              }
              if (isPackMode && images.size < 7) {
                localError = "Completa las 7 fotos del pack para todos los bloques."
                return@Button
              }
              val price = skinPrice.toIntOrNull() ?: 100
              val expiresAt =
                if (isLimitedTime) System.currentTimeMillis() + selectedDurationHours * 3_600_000L
                else 0L
              localError = null
              onUploadCustomSkin(cleanName, price, isLimitedTime, expiresAt, isPackMode, images)
              skinName = ""
              singlePhotoBase64 = null
              for (i in packPhotos.indices) packPhotos[i] = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_upload_skin_button"),
          ) {
            Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_skin_upload_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
          OutlinedButton(
            onClick = { showDeleteSkinsDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .testTag("admin_manage_all_skins_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              tint = CoralFlame,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_manage_all_skins_button),
              style = MaterialTheme.typography.labelLarge,
              color = CoralFlame,
            )
          }

          if (customSkins.isNotEmpty()) {
            val limitedSkins = remember(customSkins) { customSkins.filter { it.limitedTime } }
            if (limitedSkins.isNotEmpty()) {
              Text(
                text = "Skins de tiempo limitado (${limitedSkins.size})",
                style = MaterialTheme.typography.labelLarge,
                color = GoldenAmber,
              )
              limitedSkins.forEach { skin ->
                AdminCustomSkinQuickRow(
                  skin = skin,
                  onDelete = { onDeleteCustomSkin(skin.skinId) },
                )
              }
            }
            val unlimitedSkins = remember(customSkins) { customSkins.filter { !it.limitedTime } }
            if (unlimitedSkins.isNotEmpty()) {
              Text(
                text = "Skins ilimitadas (${unlimitedSkins.size})",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
              )
              unlimitedSkins.forEach { skin ->
                AdminCustomSkinQuickRow(
                  skin = skin,
                  onDelete = { onDeleteCustomSkin(skin.skinId) },
                )
              }
            }
          }
        }
      }
      }

      // 3. Admin-Only Game Options
      if (activeFilter == "ALL" || activeFilter == "EVENTS") {
      Text(
        text = stringResource(R.string.admin_options_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = stringResource(R.string.admin_global_multiplier),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          val multipliers = listOf(1, 2, 3, 5, 10, 25, 50)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            multipliers.forEach { mult ->
              val selected = gameConfig.defaultMultiplier.toInt() == mult
              Surface(
                color = if (selected) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.clip(RoundedCornerShape(12.dp))
                    .clickable {
                      onUpdateGameConfig(mult, gameConfig.unlockAllLevels)
                    }
                    .testTag("admin_global_mult_$mult"),
              ) {
                Text(
                  text = "x$mult",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) NightBgTop else TextPrimary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
              }
            }
          }

          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  onUpdateGameConfig(
                    gameConfig.defaultMultiplier.toInt(),
                    !gameConfig.unlockAllLevels,
                  )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.admin_unlock_all_levels),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = gameConfig.unlockAllLevels,
              onCheckedChange = { checked ->
                onUpdateGameConfig(gameConfig.defaultMultiplier.toInt(), checked)
              },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = NightBgTop,
                  checkedTrackColor = EmeraldMint,
                ),
              modifier = Modifier.testTag("admin_unlock_all_switch"),
            )
          }
        }
      }
      }

      // 4. Score, Coins & Progress Admin Tools
      if (activeFilter == "ALL" || activeFilter == "ACCOUNT") {
      Text(
        text = stringResource(R.string.admin_tools_section),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.admin_set_best_score),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = scoreInput,
              onValueChange = { value -> scoreInput = value.filter { it.isDigit() }.take(7) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ElectricCyan,
                  unfocusedBorderColor = SurfaceBoardBorder,
                  focusedTextColor = TextPrimary,
                  unfocusedTextColor = TextPrimary,
                ),
              modifier = Modifier.weight(1f),
            )
            Button(
              onClick = {
                val parsed = scoreInput.toIntOrNull() ?: 0
                onSetBestScore(parsed)
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ElectricCyan,
                  contentColor = NightBgTop,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(52.dp),
            ) {
              Text(
                text = stringResource(R.string.admin_apply_score),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          Text(
            text = "Agregar monedas rápidas",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(250, 1000, 5000, 50000).forEach { amount ->
              Button(
                onClick = { onGrantCoins(amount) },
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = GoldenAmber,
                    contentColor = NightBgTop,
                  ),
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.weight(1f)
                    .height(48.dp)
                    .testTag("admin_grant_coins_$amount"),
              ) {
                Text(
                  text = if (amount >= 1000) "+${amount / 1000}k" else "+$amount",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = customCoinsInput,
              onValueChange = { customCoinsInput = it.filter { ch -> ch.isDigit() }.take(6) },
              label = { Text("Cantidad exacta de monedas") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = GoldenAmber,
                  unfocusedBorderColor = SurfaceBoardBorder,
                  focusedTextColor = TextPrimary,
                  unfocusedTextColor = TextPrimary,
                ),
              modifier = Modifier.weight(1f).testTag("admin_exact_coins_input"),
            )
            Button(
              onClick = {
                val amt = (customCoinsInput.toIntOrNull() ?: 0).coerceIn(1, 500_000)
                onGrantCoins(amt)
              },
              colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(52.dp).testTag("admin_exact_coins_button"),
            ) {
              Text("Dar", style = MaterialTheme.typography.labelLarge)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onAddBossVictory,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_boss_victory_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = CoralFlame,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "+1 Jefe",
                style = MaterialTheme.typography.labelLarge,
                color = CoralFlame,
              )
            }
            OutlinedButton(
              onClick = onAddFiveBossVictories,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_five_bosses_button"),
            ) {
              Text(
                text = "+5 Jefes",
                style = MaterialTheme.typography.labelLarge,
                color = GoldenAmber,
              )
            }
            OutlinedButton(
              onClick = onBoostLines,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_boost_lines_button"),
            ) {
              Text(
                text = "+100 Lín",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
              )
            }
          }

          OutlinedButton(
            onClick = onCompleteAllAdventureLevels,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_complete_all_levels_button"),
          ) {
            Icon(imageVector = Icons.Rounded.Star, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Completar los 6 Niveles de Aventura (3★)",
              style = MaterialTheme.typography.labelLarge,
              color = GoldenAmber,
            )
          }

          Button(
            onClick = onUnlockAllItems,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = RoyalViolet,
                contentColor = TextPrimary,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_unlock_all_items_button"),
          ) {
            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Desbloquear TODO (Modo Creador)",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          OutlinedButton(
            onClick = onResetStats,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              tint = CoralFlame,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_reset_stats),
              style = MaterialTheme.typography.labelLarge,
              color = CoralFlame,
            )
          }
        }
      }
      }

      // 4b. Global Announcement Banner
      if (activeFilter == "ALL" || activeFilter == "EVENTS") {
      Text(
        text = "Anuncio global en el menú",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Campaign, contentDescription = null, tint = ElectricCyan)
            Text(
              text = "Mensaje visible para todos los jugadores",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
          OutlinedTextField(
            value = announcementInput,
            onValueChange = { announcementInput = it.take(140) },
            placeholder = { Text("Ej: ¡Torneo de Liga este fin de semana!") },
            maxLines = 2,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_announcement_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { onUpdateAnnouncement(announcementInput.trim()) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ElectricCyan,
                  contentColor = NightBgTop,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_publish_announcement_button"),
            ) {
              Text("Publicar anuncio", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = {
                announcementInput = ""
                onUpdateAnnouncement("")
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(48.dp).testTag("admin_clear_announcement_button"),
            ) {
              Text("Borrar", style = MaterialTheme.typography.labelLarge, color = CoralFlame)
            }
          }
        }
      }

      // 4c. Boss Rush & Minigames Global Balance Tuning
      Text(
        text = "Ajustes de Boss Rush y Minijuegos",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, CoralFlame.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Tune, contentDescription = null, tint = CoralFlame)
            Text(
              text = "Dificultad y tiempos globales",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Text(
            text = "Vida de Jefes en Boss Rush",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(50 to "50% (Fácil)", 100 to "100% (Normal)", 150 to "150% (Difícil)", 200 to "200% (Extremo)").forEach { (hp, label) ->
              val sel = bossHpPercentInput == hp
              Surface(
                color = if (sel) CoralFlame else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { bossHpPercentInput = hp }
                    .testTag("admin_boss_hp_$hp"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }

          Text(
            text = "Duración de Contrarreloj (segundos)",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(30, 60, 90, 120).forEach { sec ->
              val sel = blitzDurationInput == sec
              Surface(
                color = if (sel) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { blitzDurationInput = sec }
                    .testTag("admin_blitz_sec_$sec"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                  Text("${sec}s", style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }

          Button(
            onClick = { onUpdateModeBalance(bossHpPercentInput, blitzDurationInput) },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = EmeraldMint,
                contentColor = NightBgTop,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_balance_button"),
          ) {
            Text("Guardar ajustes de modos", style = MaterialTheme.typography.labelLarge)
          }

          Text(
            text = "Combo inicial al empezar partida",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(0, 1, 2, 3, 5, 10).forEach { combo ->
              val sel = startingComboInput == combo
              Surface(
                color = if (sel) RoyalViolet else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { startingComboInput = combo }
                    .testTag("admin_start_combo_$combo"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text("x$combo", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Piezas personalizadas en partidas",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Text(
                text = "Permite que las piezas custom activas aparezcan normalmente.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = customPiecesEnabledInput,
              onCheckedChange = { customPiecesEnabledInput = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = ElectricCyan),
            )
          }

          OutlinedButton(
            onClick = { onUpdateExtraGameConfig(startingComboInput, customPiecesEnabledInput) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_extra_config_button"),
          ) {
            Text("Guardar combo inicial y piezas", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
          }
        }
      }

      // 5. Seasonal Events Manager (#17)
      Text(
        text = "Eventos de temporada y Presets (1 toque)",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, GoldenAmber.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              "GOLD_RUSH" to "Fiebre Dorada x5",
              "CHEST_RAIN" to "Lluvia de Cofres",
              "EXTREME" to "Modo Extremo x5",
              "OFF" to "Apagar Evento",
            ).forEach { (presetId, label) ->
              Surface(
                color = if (presetId == "OFF") CoralFlame.copy(alpha = 0.25f) else GoldenAmber.copy(alpha = 0.22f),
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                      1.dp,
                      if (presetId == "OFF") CoralFlame else GoldenAmber,
                      RoundedCornerShape(12.dp),
                    )
                    .clickable { onApplyEventPreset(presetId) }
                    .testTag("admin_preset_$presetId"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (presetId == "OFF") CoralFlame else GoldenAmber,
                  )
                }
              }
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Celebration, contentDescription = null, tint = GoldenAmber)
            Text(
              text = "Configurar evento para todos",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              Triple("Fin de semana x2", 2, 15) to 1,
              Triple("Lluvia de Cofres", 1, 5) to 1,
              Triple("Mega Evento", 2, 5) to 2,
            ).forEach { (triple, scoreM) ->
              val (presetName, coinM, chestD) = triple
              OutlinedButton(
                onClick = {
                  eventNameInput = presetName
                  eventCoinMult = coinM
                  eventChestDenom = chestD
                  eventScoreMult = scoreM
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
              ) {
                Text(text = presetName, style = MaterialTheme.typography.labelLarge, color = GoldenAmber)
              }
            }
          }

          OutlinedTextField(
            value = eventNameInput,
            onValueChange = { eventNameInput = it.take(40) },
            placeholder = { Text("Nombre del evento (ej. Fiesta Dorada)") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldenAmber,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_event_name_input"),
          )

          Text(text = "Multiplicador de monedas", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3).forEach { mult ->
              val sel = eventCoinMult == mult
              Surface(
                color = if (sel) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { eventCoinMult = mult },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                  Text("x$mult", style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }

          Text(text = "Probabilidad de cofre al jugar", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(15 to "1/15 (Normal)", 8 to "1/8", 5 to "1/5", 3 to "1/3").forEach { (denom, lbl) ->
              val sel = eventChestDenom == denom
              Surface(
                color = if (sel) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { eventChestDenom = denom },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }

          Text(text = "Multiplicador de puntos del evento", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3).forEach { mult ->
              val sel = eventScoreMult == mult
              Surface(
                color = if (sel) RoyalViolet else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { eventScoreMult = mult },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                  Text("x$mult", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                onUpdateSeasonalEvent(
                  eventNameInput.trim(),
                  eventCoinMult,
                  eventChestDenom,
                  eventScoreMult,
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(50.dp).testTag("admin_save_event_button"),
            ) {
              Text("Activar evento", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = {
                eventNameInput = ""
                eventCoinMult = 1
                eventChestDenom = 15
                eventScoreMult = 1
                onUpdateSeasonalEvent("", 1, 15, 1)
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(50.dp).testTag("admin_disable_event_button"),
            ) {
              Text("Desactivar", style = MaterialTheme.typography.labelLarge, color = CoralFlame)
            }
          }
        }
      }
      }

      // 6. Custom Board Background Uploader & Manager (#19 + Admin Backgrounds)
      if (activeFilter == "ALL" || activeFilter == "SHOP") {
      Text(
        text = "Crear fondo de tablero",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, EmeraldMint.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = bgName,
            onValueChange = {
              bgName = it.take(40)
              localError = null
            },
            placeholder = { Text("Nombre del fondo") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldMint,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_bg_name_input"),
          )

          OutlinedTextField(
            value = bgPrice,
            onValueChange = { bgPrice = it.filter { ch -> ch.isDigit() }.take(6) },
            label = { Text("Precio (monedas)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldenAmber,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_bg_price_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val previewBg = remember(bgPhotoBase64) { bgPhotoBase64?.let { SkinBitmapCache.decodeBase64(it) } }
            Surface(
              color = CardGlassElevated,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.size(64.dp).border(1.dp, SurfaceBoardBorder, RoundedCornerShape(14.dp)),
            ) {
              if (previewBg != null) {
                Image(
                  bitmap = previewBg,
                  contentDescription = "Fondo seleccionado",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                )
              } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  Icon(imageVector = Icons.Rounded.Wallpaper, contentDescription = null, tint = TextSecondary)
                }
              }
            }
            OutlinedButton(
              onClick = {
                bgPhotoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(52.dp).testTag("admin_pick_bg_photo_button"),
            ) {
              Icon(imageVector = Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = EmeraldMint)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (bgPhotoBase64 == null) "Elegir foto de galería" else "Cambiar foto",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldMint,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().clickable { bgLimitedTime = !bgLimitedTime },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Fondo de tiempo limitado", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
              Text(
                if (bgLimitedTime) "Caduca automáticamente" else "Disponible de forma ilimitada",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
            Switch(
              checked = bgLimitedTime,
              onCheckedChange = { bgLimitedTime = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = GoldenAmber),
            )
          }

          if (bgLimitedTime) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(1 to "1 hora", 24 to "24 horas", 72 to "3 días", 168 to "7 días").forEach { (hrs, label) ->
                val sel = bgDurationHours == hrs
                Surface(
                  color = if (sel) GoldenAmber else CardGlassElevated,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { bgDurationHours = hrs },
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  )
                }
              }
            }
          }

          Button(
            onClick = {
              val cleanName = bgName.trim()
              if (cleanName.isEmpty()) {
                localError = "Escribe un nombre para el fondo."
                return@Button
              }
              val img = bgPhotoBase64
              if (img.isNullOrBlank()) {
                localError = "Selecciona una foto de tu galería para el fondo."
                return@Button
              }
              val price = bgPrice.toIntOrNull() ?: 120
              val expiresAt =
                if (bgLimitedTime) System.currentTimeMillis() + bgDurationHours * 3_600_000L else 0L
              localError = null
              onUploadCustomBackground(cleanName, price, bgLimitedTime, expiresAt, img)
              bgName = ""
              bgPhotoBase64 = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_upload_bg_button"),
          ) {
            Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Subir fondo a la tienda", style = MaterialTheme.typography.labelLarge)
          }

          OutlinedButton(
            onClick = { showDeleteBackgroundsDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_manage_all_bgs_button"),
          ) {
            Icon(imageVector = Icons.Rounded.DeleteSweep, contentDescription = null, tint = CoralFlame)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver y eliminar fondos", style = MaterialTheme.typography.labelLarge, color = CoralFlame)
          }
        }
      }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }

    if (showDeleteSkinsDialog) {
      DeleteSkinsManagerDialog(
        customSkins = customSkins,
        hiddenSkinIds = gameConfig.hiddenSkinIds,
        onDeleteCustomSkin = onDeleteCustomSkin,
        onToggleBuiltInSkinHidden = onToggleBuiltInSkinHidden,
        onDismiss = { showDeleteSkinsDialog = false },
      )
    }

    if (showDeleteBackgroundsDialog) {
      DeleteBackgroundsManagerDialog(
        customBackgrounds = customBackgrounds,
        hiddenBackgroundIds = gameConfig.hiddenBackgroundIds,
        onDeleteCustomBackground = onDeleteCustomBackground,
        onToggleBuiltInBackgroundHidden = onToggleBuiltInBackgroundHidden,
        onDismiss = { showDeleteBackgroundsDialog = false },
      )
    }

    if (showGiftChestDialog) {
      GiftChestDialog(
        adminCurrentEmail = adminCurrentEmail,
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
        onPlayLevel = onPlayCustomLevel,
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
}

@Composable
private fun AdminCustomSkinQuickRow(
  skin: CustomSkin,
  onDelete: () -> Unit,
) {
  val nowMillis = remember(skin) { System.currentTimeMillis() }
  val expired = skin.limitedTime && skin.expiresAtMillis <= nowMillis
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = skin.name,
        style = MaterialTheme.typography.bodyLarge,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          "${skin.priceCoins} monedas · " +
            (if (skin.packMode) "Pack ${skin.imageBase64s.size}" else "1 foto") +
            when {
              expired -> " · Expirada"
              skin.limitedTime -> " · Limitada"
              else -> " · Ilimitada"
            },
        style = MaterialTheme.typography.labelSmall,
        color = if (expired) CoralFlame else TextSecondary,
      )
    }
    IconButton(
      onClick = onDelete,
      modifier = Modifier.testTag("admin_delete_custom_skin_${skin.skinId}"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Delete,
        contentDescription = "Eliminar skin ${skin.name}",
        tint = CoralFlame,
      )
    }
  }
}

@Composable
private fun DeleteSkinsManagerDialog(
  customSkins: List<CustomSkin>,
  hiddenSkinIds: List<String>,
  onDeleteCustomSkin: (skinId: String) -> Unit,
  onToggleBuiltInSkinHidden: (skinId: String, hidden: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val nowMillis = remember(customSkins) { System.currentTimeMillis() }
  val limitedTimeSkins = remember(customSkins) { customSkins.filter { it.limitedTime } }
  val unlimitedCustomSkins = remember(customSkins) { customSkins.filter { !it.limitedTime } }
  val sampleShape =
    remember {
      BlockShapesCatalog.allShapes.firstOrNull { it.id == "corner_tl" }
        ?: BlockShapesCatalog.allShapes.first()
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 24.dp)
          .widthIn(max = 560.dp)
          .border(1.5.dp, CoralFlame.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              tint = CoralFlame,
            )
            Text(
              text = stringResource(R.string.admin_delete_skins_dialog_title),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
          }
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.admin_close_dialog), color = ElectricCyan)
          }
        }

        Text(
          text = "Skins de tiempo limitado (${limitedTimeSkins.size})",
          style = MaterialTheme.typography.labelLarge,
          color = GoldenAmber,
        )
        if (limitedTimeSkins.isEmpty()) {
          Text(
            text = "No hay skins de tiempo limitado activas.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        } else {
          limitedTimeSkins.forEach { skin ->
            val previewBmp =
              remember(skin.imageBase64s) {
                skin.imageBase64s.firstOrNull()?.let { SkinBitmapCache.decodeBase64(it) }
              }
            val expired = skin.expiresAtMillis <= nowMillis
            Surface(
              color = CardGlassElevated,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  color = NightBgBottom,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.size(48.dp),
                ) {
                  if (previewBmp != null) {
                    Image(
                      bitmap = previewBmp,
                      contentDescription = skin.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                    )
                  } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                      Icon(imageVector = Icons.Rounded.Schedule, contentDescription = null, tint = GoldenAmber)
                    }
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = skin.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${skin.priceCoins} monedas · " + if (expired) "Expirada" else "Tiempo limitado",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (expired) CoralFlame else GoldenAmber,
                  )
                }
                Button(
                  onClick = { onDeleteCustomSkin(skin.skinId) },
                  colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(48.dp).testTag("dialog_delete_skin_${skin.skinId}"),
                ) {
                  Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(text = "Eliminar", style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
        }

        if (unlimitedCustomSkins.isNotEmpty()) {
          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
          Text(
            text = "Skins personalizadas ilimitadas (${unlimitedCustomSkins.size})",
            style = MaterialTheme.typography.labelLarge,
            color = RoyalViolet,
          )
          unlimitedCustomSkins.forEach { skin ->
            val previewBmp =
              remember(skin.imageBase64s) {
                skin.imageBase64s.firstOrNull()?.let { SkinBitmapCache.decodeBase64(it) }
              }
            Surface(
              color = CardGlass,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  color = NightBgBottom,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.size(48.dp),
                ) {
                  if (previewBmp != null) {
                    Image(
                      bitmap = previewBmp,
                      contentDescription = skin.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                    )
                  } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                      Icon(imageVector = Icons.Rounded.Palette, contentDescription = null, tint = RoyalViolet)
                    }
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = skin.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${skin.priceCoins} monedas · Ilimitada",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                  )
                }
                Button(
                  onClick = { onDeleteCustomSkin(skin.skinId) },
                  colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(48.dp).testTag("dialog_delete_skin_${skin.skinId}"),
                ) {
                  Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(text = "Eliminar", style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
        }

        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
        Text(
          text = "Todas las skins del juego (${BuiltInSkinsCatalog.all.size})",
          style = MaterialTheme.typography.labelLarge,
          color = ElectricCyan,
        )
        BuiltInSkinsCatalog.all.forEach { def ->
          val isHidden = def.id in hiddenSkinIds
          val previewSkin =
            remember(def) { ActiveBlockSkin(id = def.id, style = def.style, palettes = def.palettes) }
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = NightBgBottom,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  PieceShapeCanvas(
                    shape = sampleShape,
                    cellSize = 14.dp,
                    activeSkin = previewSkin,
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = def.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    when {
                      def.id == "classic" -> "Gratis · Skin base"
                      isHidden -> "${def.priceCoins} monedas · Eliminada de la tienda"
                      else -> "${def.priceCoins} monedas · Activa en la tienda"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isHidden) CoralFlame else TextSecondary,
                )
              }
              when {
                def.id == "classic" -> {
                  Surface(
                    color = EmeraldMint.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Text(
                      text = "Base",
                      style = MaterialTheme.typography.labelLarge,
                      color = EmeraldMint,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                  }
                }
                isHidden -> {
                  OutlinedButton(
                    onClick = { onToggleBuiltInSkinHidden(def.id, false) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("dialog_restore_builtin_${def.id}"),
                  ) {
                    Icon(imageVector = Icons.Rounded.Restore, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Restaurar", style = MaterialTheme.typography.labelLarge, color = EmeraldMint)
                  }
                }
                else -> {
                  Button(
                    onClick = { onToggleBuiltInSkinHidden(def.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("dialog_delete_builtin_${def.id}"),
                  ) {
                    Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Eliminar", style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DeleteBackgroundsManagerDialog(
  customBackgrounds: List<CustomBackground>,
  hiddenBackgroundIds: List<String>,
  onDeleteCustomBackground: (backgroundId: String) -> Unit,
  onToggleBuiltInBackgroundHidden: (backgroundId: String, hidden: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val nowMillis = remember(customBackgrounds) { System.currentTimeMillis() }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 24.dp)
          .widthIn(max = 560.dp)
          .border(1.5.dp, CoralFlame.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.DeleteSweep, contentDescription = null, tint = CoralFlame)
            Text(text = "Eliminar fondos", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
          }
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.admin_close_dialog), color = ElectricCyan)
          }
        }

        Text(
          text = "Fondos personalizados (${customBackgrounds.size})",
          style = MaterialTheme.typography.labelLarge,
          color = GoldenAmber,
        )
        if (customBackgrounds.isEmpty()) {
          Text(
            text = "No hay fondos personalizados subidos.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        } else {
          customBackgrounds.forEach { bg ->
            val previewBmp = remember(bg.imageBase64) { SkinBitmapCache.decodeBase64(bg.imageBase64) }
            val expired = bg.limitedTime && bg.expiresAtMillis <= nowMillis
            Surface(
              color = CardGlassElevated,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  color = NightBgBottom,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.size(48.dp),
                ) {
                  if (previewBmp != null) {
                    Image(
                      bitmap = previewBmp,
                      contentDescription = bg.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                    )
                  } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                      Icon(imageVector = Icons.Rounded.Wallpaper, contentDescription = null, tint = EmeraldMint)
                    }
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = bg.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${bg.priceCoins} monedas · " +
                      when {
                        expired -> "Expirado"
                        bg.limitedTime -> "Tiempo limitado"
                        else -> "Ilimitado"
                      },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (expired) CoralFlame else TextSecondary,
                  )
                }
                Button(
                  onClick = { onDeleteCustomBackground(bg.backgroundId) },
                  colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(48.dp).testTag("dialog_delete_bg_${bg.backgroundId}"),
                ) {
                  Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Eliminar", style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
        }

        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
        Text(
          text = "Temas de tablero del juego (${BuiltInBackgroundsCatalog.all.size})",
          style = MaterialTheme.typography.labelLarge,
          color = ElectricCyan,
        )
        BuiltInBackgroundsCatalog.all.forEach { def ->
          val isHidden = def.id in hiddenBackgroundIds
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(def.topColor, def.bottomColor)))
                    .border(1.dp, def.accentColor, RoundedCornerShape(10.dp))
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = def.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    when {
                      def.id == "bg_classic" -> "Gratis · Fondo base"
                      isHidden -> "${def.priceCoins} monedas · Eliminado de la tienda"
                      else -> "${def.priceCoins} monedas · Activo en la tienda"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isHidden) CoralFlame else TextSecondary,
                )
              }
              when {
                def.id == "bg_classic" -> {
                  Surface(color = EmeraldMint.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                      text = "Base",
                      style = MaterialTheme.typography.labelLarge,
                      color = EmeraldMint,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                  }
                }
                isHidden -> {
                  OutlinedButton(
                    onClick = { onToggleBuiltInBackgroundHidden(def.id, false) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("dialog_restore_builtin_bg_${def.id}"),
                  ) {
                    Icon(imageVector = Icons.Rounded.Restore, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restaurar", style = MaterialTheme.typography.labelLarge, color = EmeraldMint)
                  }
                }
                else -> {
                  Button(
                    onClick = { onToggleBuiltInBackgroundHidden(def.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("dialog_delete_builtin_bg_${def.id}"),
                  ) {
                    Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar", style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun GiftChestDialog(
  adminCurrentEmail: String,
  customSkins: List<CustomSkin>,
  customBackgrounds: List<CustomBackground>,
  onSend: (
    recipientEmail: String,
    tier: String,
    coins: Int,
    skinId: String,
    effectId: String,
    trailId: String,
    backgroundId: String,
    unlockedSummary: String,
    note: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var recipientEmail by remember { mutableStateOf(adminCurrentEmail) }
  var selectedTier by remember { mutableStateOf("JACKPOT") }
  var coinsInput by remember { mutableStateOf("500") }
  var selectedSkinId by remember { mutableStateOf("") }
  var selectedTrailId by remember { mutableStateOf("") }
  var selectedEffectId by remember { mutableStateOf("") }
  var selectedBackgroundId by remember { mutableStateOf("") }
  var noteInput by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val nowMillis = remember { System.currentTimeMillis() }
  val activeCustomSkins = remember(customSkins) {
    customSkins.filter { !it.limitedTime || it.expiresAtMillis > nowMillis }
  }
  val activeCustomBackgrounds = remember(customBackgrounds) {
    customBackgrounds.filter { !it.limitedTime || it.expiresAtMillis > nowMillis }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 560.dp)
          .border(1.5.dp, GoldenAmber.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.CardGiftcard, contentDescription = null, tint = GoldenAmber)
            Text(
              text = stringResource(R.string.admin_gift_chest_button),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
          }
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.admin_close_dialog), color = ElectricCyan)
          }
        }

        if (errorMsg != null) {
          Surface(
            color = CoralFlame.copy(alpha = 0.18f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = errorMsg.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = CoralFlame,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        Text(text = "Destinatario (Gmail)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        OutlinedTextField(
          value = recipientEmail,
          onValueChange = {
            recipientEmail = it
            errorMsg = null
          },
          placeholder = { Text("jugador@gmail.com") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldenAmber,
              unfocusedBorderColor = SurfaceBoardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("gift_chest_email_input"),
        )
        if (adminCurrentEmail.isNotBlank()) {
          OutlinedButton(
            onClick = {
              recipientEmail = adminCurrentEmail
              errorMsg = null
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gift_chest_self_button"),
          ) {
            Text(
              text = "Para mí ($adminCurrentEmail)",
              style = MaterialTheme.typography.labelLarge,
              color = GoldenAmber,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Text(text = "Tipo de cofre", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("SMALL" to "Madera", "MEDIUM" to "Plata", "JACKPOT" to "Legendario").forEach { (tier, label) ->
            val selected = selectedTier == tier
            Surface(
              color = if (selected) GoldenAmber else CardGlassElevated,
              shape = RoundedCornerShape(12.dp),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { selectedTier = tier },
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) NightBgTop else TextPrimary,
                )
              }
            }
          }
        }

        Text(text = "Monedas incluidas", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        OutlinedTextField(
          value = coinsInput,
          onValueChange = { coinsInput = it.filter { ch -> ch.isDigit() }.take(6) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldenAmber,
              unfocusedBorderColor = SurfaceBoardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("gift_chest_coins_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(0, 250, 1000, 2500).forEach { preset ->
            val active = coinsInput == preset.toString()
            Surface(
              color = if (active) GoldenAmber else CardGlassElevated,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { coinsInput = preset.toString() },
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                Text(
                  text = "$preset",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (active) NightBgTop else TextPrimary,
                )
              }
            }
          }
        }

        // Skin picker
        Text(text = "Skin dentro del cofre", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GiftItemChip(
            label = "Ninguna",
            selected = selectedSkinId.isEmpty(),
            accent = ElectricCyan,
            onClick = { selectedSkinId = "" },
          )
          BuiltInSkinsCatalog.all.filter { it.id != "classic" }.forEach { skin ->
            GiftItemChip(
              label = if (skin.exclusive) "★ ${skin.name}" else skin.name,
              selected = selectedSkinId == skin.id,
              accent = if (skin.exclusive) GoldenAmber else ElectricCyan,
              onClick = { selectedSkinId = skin.id },
            )
          }
          activeCustomSkins.forEach { skin ->
            GiftItemChip(
              label = "${skin.name} (Custom)",
              selected = selectedSkinId == skin.skinId,
              accent = RoyalViolet,
              onClick = { selectedSkinId = skin.skinId },
            )
          }
        }

        // Trail picker
        Text(text = "Estela (Trail) dentro del cofre", style = MaterialTheme.typography.labelLarge, color = EmeraldMint)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GiftItemChip(
            label = "Ninguna",
            selected = selectedTrailId.isEmpty(),
            accent = EmeraldMint,
            onClick = { selectedTrailId = "" },
          )
          BuiltInTrailsCatalog.all.filter { it.id != "trail_none" }.forEach { trail ->
            GiftItemChip(
              label = if (trail.exclusive) "★ ${trail.name}" else trail.name,
              selected = selectedTrailId == trail.id,
              accent = if (trail.exclusive) GoldenAmber else EmeraldMint,
              onClick = { selectedTrailId = trail.id },
            )
          }
        }

        // Explosion picker
        Text(text = "Explosión dentro del cofre", style = MaterialTheme.typography.labelLarge, color = CoralFlame)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GiftItemChip(
            label = "Ninguna",
            selected = selectedEffectId.isEmpty(),
            accent = CoralFlame,
            onClick = { selectedEffectId = "" },
          )
          BuiltInEffectsCatalog.all.filter { it.id != "fx_classic" }.forEach { fx ->
            GiftItemChip(
              label = if (fx.exclusive) "★ ${fx.name}" else fx.name,
              selected = selectedEffectId == fx.id,
              accent = if (fx.exclusive) GoldenAmber else CoralFlame,
              onClick = { selectedEffectId = fx.id },
            )
          }
        }

        // Background picker
        Text(text = "Fondo dentro del cofre", style = MaterialTheme.typography.labelLarge, color = RoyalViolet)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GiftItemChip(
            label = "Ninguno",
            selected = selectedBackgroundId.isEmpty(),
            accent = RoyalViolet,
            onClick = { selectedBackgroundId = "" },
          )
          BuiltInBackgroundsCatalog.all.filter { it.id != "bg_classic" }.forEach { bg ->
            GiftItemChip(
              label = bg.name,
              selected = selectedBackgroundId == bg.id,
              accent = RoyalViolet,
              onClick = { selectedBackgroundId = bg.id },
            )
          }
          activeCustomBackgrounds.forEach { bg ->
            GiftItemChip(
              label = "${bg.name} (Custom)",
              selected = selectedBackgroundId == bg.backgroundId,
              accent = EmeraldMint,
              onClick = { selectedBackgroundId = bg.backgroundId },
            )
          }
        }

        OutlinedTextField(
          value = noteInput,
          onValueChange = { noteInput = it.take(120) },
          label = { Text("Mensaje opcional") },
          placeholder = { Text("¡Disfruta tu cofre especial!") },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ElectricCyan,
              unfocusedBorderColor = SurfaceBoardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("gift_chest_note_input"),
        )

        Button(
          onClick = {
            val cleanEmail = recipientEmail.trim().lowercase()
            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
              errorMsg = "Escribe un Gmail válido."
              return@Button
            }
            val coins = (coinsInput.toIntOrNull() ?: 0).coerceIn(0, 100000)
            if (
              coins == 0 &&
              selectedSkinId.isEmpty() &&
              selectedTrailId.isEmpty() &&
              selectedEffectId.isEmpty() &&
              selectedBackgroundId.isEmpty()
            ) {
              errorMsg = "Agrega monedas o selecciona al menos un objeto para el cofre."
              return@Button
            }
            val summaryParts = buildList {
              if (selectedSkinId.isNotEmpty()) {
                val skinName =
                  activeCustomSkins.firstOrNull { it.skinId == selectedSkinId }?.name
                    ?: BuiltInSkinsCatalog.findById(selectedSkinId).name
                add("Skin: $skinName")
              }
              if (selectedTrailId.isNotEmpty()) {
                add("Estela: ${BuiltInTrailsCatalog.findById(selectedTrailId).name}")
              }
              if (selectedEffectId.isNotEmpty()) {
                add("Explosión: ${BuiltInEffectsCatalog.findById(selectedEffectId).name}")
              }
              if (selectedBackgroundId.isNotEmpty()) {
                val bgName =
                  activeCustomBackgrounds.firstOrNull { it.backgroundId == selectedBackgroundId }?.name
                    ?: BuiltInBackgroundsCatalog.findById(selectedBackgroundId).name
                add("Fondo: $bgName")
              }
            }
            onSend(
              cleanEmail,
              selectedTier,
              coins,
              selectedSkinId,
              selectedEffectId,
              selectedTrailId,
              selectedBackgroundId,
              summaryParts.joinToString(" · "),
              noteInput.trim(),
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("gift_chest_send_button"),
        ) {
          Icon(imageVector = Icons.Rounded.CardGiftcard, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Enviar cofre", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun GiftItemChip(
  label: String,
  selected: Boolean,
  accent: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) accent else CardGlassElevated,
    shape = RoundedCornerShape(12.dp),
    modifier =
      Modifier.height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) NightBgTop else TextPrimary,
        maxLines = 1,
      )
    }
  }
}
