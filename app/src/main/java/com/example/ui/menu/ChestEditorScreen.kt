package com.example.ui.menu

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomChest
import com.example.data.PlayerWallet
import com.example.game.BossFaceImageCodec
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailsCatalog
import com.example.game.ChestFlashRarity
import com.example.game.ChestReward
import com.example.game.CosmeticKind
import com.example.game.CustomChestCodec
import com.example.game.CustomChestLootItem
import com.example.ui.game.GradientChestArtwork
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
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ChestEditorTab(val label: String) {
  DESIGN("Diseño"),
  LOOT("Premios y Rarezas"),
  SCHEDULE("Precio y Tiempo"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChestEditorScreen(
  isOwner: Boolean,
  isSaving: Boolean,
  onPublishCustomChest: (CustomChest) -> Unit,
  onPreviewChestReward: (ChestReward) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var activeTab by remember { mutableStateOf(ChestEditorTab.DESIGN) }
  var name by remember { mutableStateOf("Cofre Arcoíris") }
  var subtitle by remember { mutableStateOf("Gradiente especial con premios sorpresa") }
  var gradientStartHex by remember { mutableStateOf("#FF2E4C") }
  var gradientEndHex by remember { mutableStateOf("#22C55E") }
  var gradientDirection by remember { mutableStateOf("DIAGONAL") }
  var chestImageBase64 by remember { mutableStateOf("") }
  var priceText by remember { mutableStateOf("100") }
  var limitedTime by remember { mutableStateOf(false) }
  var durationHoursText by remember { mutableStateOf("24") }
  var lootItems by remember { mutableStateOf(CustomChestCodec.defaultLootTemplate()) }
  var pendingLootImageIndex by remember { mutableIntStateOf(-1) }
  var localHint by remember { mutableStateOf<String?>(null) }

  val chestPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      scope.launch {
        val encoded = withContext(Dispatchers.IO) {
          BossFaceImageCodec.encodeUriToFaceBase64(context, uri)
        }
        if (encoded != null) {
          chestImageBase64 = encoded
          localHint = "Imagen propia del cofre cargada"
        } else {
          localHint = "No se pudo leer la imagen elegida"
        }
      }
    }
  }

  val lootPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    val targetIdx = pendingLootImageIndex
    pendingLootImageIndex = -1
    if (uri != null && targetIdx in lootItems.indices) {
      scope.launch {
        val encoded = withContext(Dispatchers.IO) {
          BossFaceImageCodec.encodeUriToAnimFrameBase64(context, uri)
        }
        if (encoded != null) {
          lootItems = lootItems.toMutableList().also { list ->
            list[targetIdx] = list[targetIdx].copy(imageBase64 = encoded)
          }
          localHint = "Imagen del objeto agregada"
        } else {
          localHint = "No se pudo cargar la imagen del premio"
        }
      }
    }
  }

  fun buildDraftChest(visibilityScope: String): CustomChest {
    val parsedPrice = priceText.filter { it.isDigit() }.toLongOrNull()?.coerceIn(0L, 1_000_000L) ?: 0L
    val parsedHours = durationHoursText.filter { it.isDigit() }.toLongOrNull()?.coerceIn(1L, 8760L) ?: 24L
    val expiresAt = if (limitedTime) System.currentTimeMillis() + parsedHours * 3_600_000L else 0L
    return CustomChest(
      name = name.trim().ifBlank { "Cofre Personalizado" }.take(40),
      subtitle = subtitle.trim().take(140),
      priceCoins = parsedPrice,
      gradientStartHex = gradientStartHex,
      gradientEndHex = gradientEndHex,
      gradientDirection = gradientDirection,
      imageBase64 = chestImageBase64,
      limitedTime = limitedTime,
      expiresAtMillis = expiresAt,
      lootItemsJson = CustomChestCodec.encodeLootItems(lootItems),
      visibilityScope = visibilityScope,
    )
  }

  val parsedPricePreview = priceText.filter { it.isDigit() }.toLongOrNull() ?: 0L

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      Surface(
        color = Color(0xEE101528),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("chest_editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Volver",
              tint = TextPrimary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Estudio de Cofres",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Black,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Gradientes, rarezas, imágenes y tiempo",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Button(
            onClick = {
              val draft = buildDraftChest("GLOBAL")
              val outcome = CustomChestCodec.rollCustomChest(draft, PlayerWallet())
              onPreviewChestReward(outcome.reward)
            },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldenAmber,
              contentColor = Color(0xFF0E1324),
            ),
            modifier = Modifier
              .height(48.dp)
              .testTag("chest_editor_preview_button"),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Probar", fontWeight = FontWeight.Black)
          }
        }
      }
    },
    bottomBar = {
      Surface(
        color = Color(0xF50E1324),
        border = BorderStroke(1.dp, SurfaceBoardBorder),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (isOwner) {
            OutlinedButton(
              onClick = { onPublishCustomChest(buildDraftChest("PERSONAL")) },
              enabled = !isSaving && name.isNotBlank() && lootItems.isNotEmpty(),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.5.dp, RoyalViolet),
              modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("chest_save_personal_button"),
            ) {
              Text(
                text = if (isSaving) "Guardando..." else "Solo para mí",
                color = Color(0xFFE9D5FF),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Button(
            onClick = { onPublishCustomChest(buildDraftChest("GLOBAL")) },
            enabled = !isSaving && name.isNotBlank() && lootItems.isNotEmpty(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = EmeraldMint,
              contentColor = Color(0xFF08141E),
            ),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("chest_save_global_button"),
          ) {
            Text(
              text = if (isSaving) "Publicando..." else if (isOwner) "Publicar Global" else "Crear y Publicar Cofre",
              fontWeight = FontWeight.Black,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .padding(innerPadding),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Live Gradient Chest Preview Card
        item {
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
              2.dp,
              CustomChestCodec.gradientBrush(gradientStartHex, gradientEndHex, gradientDirection),
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  CustomChestCodec.gradientBrush(
                    gradientStartHex,
                    gradientEndHex,
                    gradientDirection,
                  ),
                  alpha = 0.22f,
                )
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              GradientChestArtwork(
                gradientStartHex = gradientStartHex,
                gradientEndHex = gradientEndHex,
                gradientDirection = gradientDirection,
                imageBase64 = chestImageBase64,
                size = 86.dp,
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = name.ifBlank { "Sin nombre" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (limitedTime) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = CoralFlame.copy(alpha = 0.25f),
                      border = BorderStroke(1.dp, CoralFlame),
                    ) {
                      Text(
                        text = "${durationHoursText.ifBlank { "24" }}h",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD6DD),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                Text(
                  text = subtitle.ifBlank { "Cofre personalizado" },
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${if (parsedPricePreview == 0L) "GRATIS" else "$parsedPricePreview 🪙"} · ${lootItems.size} premios configurados",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = GoldenAmber,
                )
              }
            }
          }
        }

        if (localHint != null) {
          item {
            Surface(
              color = ElectricCyan.copy(alpha = 0.16f),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = localHint ?: "",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }

        // Studio Tabs
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ChestEditorTab.entries.forEach { tab ->
              val selected = activeTab == tab
              Surface(
                color = if (selected) GoldenAmber else CardGlass,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (selected) GoldenAmber else SurfaceBoardBorder),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { activeTab = tab }
                  .testTag("chest_tab_${tab.name.lowercase()}"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                  Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = if (selected) Color(0xFF0E1324) else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        when (activeTab) {
          ChestEditorTab.DESIGN -> {
            item {
              ChestSectionCard(title = "Nombre y Descripción") {
                OutlinedTextField(
                  value = name,
                  onValueChange = { if (it.length <= 40) name = it },
                  label = { Text("Nombre del cofre") },
                  singleLine = true,
                  colors = chestFieldColors(),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chest_name_input"),
                )
                OutlinedTextField(
                  value = subtitle,
                  onValueChange = { if (it.length <= 140) subtitle = it },
                  label = { Text("Descripción corta") },
                  maxLines = 2,
                  colors = chestFieldColors(),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chest_subtitle_input"),
                )
              }
            }

            item {
              ChestSectionCard(title = "Gradiente del Cofre (Ej: Rojo → Verde)") {
                Text(
                  text = "Presets rápidos de gradiente",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
                val presets = listOf(
                  Triple("Rojo → Verde", "#FF2E4C", "#22C55E"),
                  Triple("Dorado → Púrpura", "#FFD166", "#B517FF"),
                  Triple("Cian → Azul", "#00E5FF", "#3B82F6"),
                  Triple("Rosa → Naranja", "#FF3EC9", "#FF7A00"),
                  Triple("Oscuro → Dorado", "#181B2C", "#FFD166"),
                )
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  presets.forEach { (label, c1, c2) ->
                    val isMatch = gradientStartHex.equals(c1, true) && gradientEndHex.equals(c2, true)
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = CardGlass,
                      border = BorderStroke(
                        if (isMatch) 2.dp else 1.dp,
                        if (isMatch) Color.White else SurfaceBoardBorder,
                      ),
                      modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                          gradientStartHex = c1
                          gradientEndHex = c2
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Box(
                          modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(CustomChestCodec.gradientBrush(c1, c2, "DIAGONAL")),
                        )
                        Text(
                          text = label,
                          style = MaterialTheme.typography.labelMedium,
                          color = TextPrimary,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                    }
                  }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("Color inicial del gradiente", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                ColorSwatchPickerRow(
                  selectedHex = gradientStartHex,
                  onSelect = { gradientStartHex = it },
                )

                Text("Color final del gradiente", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                ColorSwatchPickerRow(
                  selectedHex = gradientEndHex,
                  onSelect = { gradientEndHex = it },
                )

                Text("Dirección del gradiente", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf("DIAGONAL" to "Diagonal", "HORIZONTAL" to "Horizontal", "VERTICAL" to "Vertical").forEach { (dir, lbl) ->
                    FilterChip(
                      selected = gradientDirection == dir,
                      onClick = { gradientDirection = dir },
                      label = { Text(lbl) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldenAmber,
                        selectedLabelColor = Color(0xFF0E1324),
                      ),
                    )
                  }
                }
              }
            }

            item {
              ChestSectionCard(title = "Imagen Propia del Cofre") {
                Text(
                  text = "Usá el cofre 3D con tu gradiente o subí una imagen propia desde tu galería.",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = {
                      chestPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1220)),
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("chest_pick_photo_button"),
                  ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Elegir imagen", fontWeight = FontWeight.Bold)
                  }
                  if (chestImageBase64.isNotBlank()) {
                    OutlinedButton(
                      onClick = { chestImageBase64 = "" },
                      shape = RoundedCornerShape(14.dp),
                      border = BorderStroke(1.dp, CoralFlame),
                      modifier = Modifier.height(48.dp),
                    ) {
                      Text("Usar 3D", color = CoralFlame, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }
          }

          ChestEditorTab.LOOT -> {
            item {
              Surface(
                color = CardGlass,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "Destellos según la rareza",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "• Normal: destello blanco muy pequeño\n• Raro: destello más grande y repite el giro\n• Skin: destello dorado\n• Gran Sorpresa: destello púrpura épico",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                }
              }
            }

            item {
              ChestProbabilitySimulatorCard(lootItems = lootItems)
            }

            item {
              Button(
                onClick = {
                  val nextIdx = lootItems.size + 1
                  lootItems = lootItems + CustomChestLootItem(
                    id = "loot_custom_$nextIdx",
                    name = "Premio #$nextIdx",
                    rarityId = ChestFlashRarity.RARE.id,
                    colorHex = "#38BDF8",
                    coins = 75L,
                    weight = 20,
                  )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet, contentColor = Color.White),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("chest_add_loot_button"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Agregar objeto / rareza al cofre", fontWeight = FontWeight.Black)
              }
            }

            itemsIndexed(lootItems, key = { idx, item -> "${item.id}_$idx" }) { index, item ->
              LootItemEditorCard(
                index = index,
                item = item,
                canDelete = lootItems.size > 1,
                onChange = { updated ->
                  lootItems = lootItems.toMutableList().also { it[index] = updated }
                },
                onPickImage = {
                  pendingLootImageIndex = index
                  lootPhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                onDelete = {
                  if (lootItems.size > 1) {
                    lootItems = lootItems.toMutableList().also { it.removeAt(index) }
                  }
                },
              )
            }
          }

          ChestEditorTab.SCHEDULE -> {
            item {
              ChestSectionCard(title = "Precio en la Tienda") {
                OutlinedTextField(
                  value = priceText,
                  onValueChange = { input -> priceText = input.filter { it.isDigit() }.take(7) },
                  label = { Text("Precio en monedas (0 = Gratis)") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = chestFieldColors(),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chest_price_input"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf("0" to "Gratis", "50" to "50 🪙", "100" to "100 🪙", "250" to "250 🪙", "500" to "500 🪙").forEach { (v, lbl) ->
                    FilterChip(
                      selected = priceText == v,
                      onClick = { priceText = v },
                      label = { Text(lbl) },
                    )
                  }
                }
              }
            }

            item {
              ChestSectionCard(title = "Disponibilidad de Tiempo Limitado") {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(18.dp))
                      Text(
                        text = "¿Cofre de tiempo limitado?",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Text(
                      text = "Desaparece de la tienda automáticamente al cumplirse el tiempo.",
                      style = MaterialTheme.typography.bodySmall,
                      color = TextSecondary,
                    )
                  }
                  Switch(
                    checked = limitedTime,
                    onCheckedChange = { limitedTime = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CoralFlame),
                    modifier = Modifier.testTag("chest_limited_time_switch"),
                  )
                }

                if (limitedTime) {
                  OutlinedTextField(
                    value = durationHoursText,
                    onValueChange = { input -> durationHoursText = input.filter { it.isDigit() }.take(4) },
                    label = { Text("Duración en horas") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = chestFieldColors(),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("chest_duration_hours_input"),
                  )
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1" to "1 hora", "6" to "6 horas", "24" to "24 horas", "72" to "3 días", "168" to "7 días").forEach { (h, lbl) ->
                      FilterChip(
                        selected = durationHoursText == h,
                        onClick = { durationHoursText = h },
                        label = { Text(lbl) },
                      )
                    }
                  }
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LootItemEditorCard(
  index: Int,
  item: CustomChestLootItem,
  canDelete: Boolean,
  onChange: (CustomChestLootItem) -> Unit,
  onPickImage: () -> Unit,
  onDelete: () -> Unit,
) {
  val rarityColor = remember(item.colorHex, item.rarityId) {
    CustomChestCodec.parseColor(item.colorHex, CustomChestCodec.parseColor(item.rarity.defaultColorHex, Color.White))
  }
  val thumbBitmap = remember(item.imageBase64) {
    if (item.imageBase64.isBlank()) null
    else runCatching {
      val bytes = Base64.decode(item.imageBase64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
  }

  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.5.dp, rarityColor.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .size(14.dp)
              .clip(CircleShape)
              .background(rarityColor),
          )
          Text(
            text = "Premio #${index + 1} · ${item.rarity.labelEs}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
          )
        }
        if (canDelete) {
          IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar premio", tint = CoralFlame)
          }
        }
      }

      OutlinedTextField(
        value = item.name,
        onValueChange = { if (it.length <= 40) onChange(item.copy(name = it)) },
        label = { Text("Nombre del premio / objeto") },
        singleLine = true,
        colors = chestFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = item.coins.toString(),
          onValueChange = { v ->
            val parsed = v.filter { it.isDigit() }.toLongOrNull()?.coerceIn(0L, 1_000_000L) ?: 0L
            onChange(item.copy(coins = parsed))
          },
          label = { Text("Monedas") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = chestFieldColors(),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = item.weight.toString(),
          onValueChange = { v ->
            val parsed = v.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 1000) ?: 1
            onChange(item.copy(weight = parsed))
          },
          label = { Text("Peso / Prob.") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = chestFieldColors(),
          modifier = Modifier.weight(1f),
        )
      }

      Text("Rareza y tipo de destello", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ChestFlashRarity.entries.forEach { rarity ->
          val sel = item.rarity == rarity
          FilterChip(
            selected = sel,
            onClick = {
              onChange(item.copy(rarityId = rarity.id, colorHex = rarity.defaultColorHex))
            },
            label = { Text(rarity.labelEs) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CustomChestCodec.parseColor(rarity.defaultColorHex, GoldenAmber),
              selectedLabelColor = Color(0xFF0E1324),
            ),
          )
        }
      }

      Text("Color personalizado de esta rareza", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      ColorSwatchPickerRow(
        selectedHex = item.colorHex,
        onSelect = { onChange(item.copy(colorHex = it)) },
      )

      // Cosmetic unlock kind selector
      Text("¿Desbloquea un cosmético?", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val kinds = listOf(
          "" to "Solo monedas/objeto",
          CosmeticKind.SKIN.name to "Skin",
          CosmeticKind.EFFECT.name to "Explosión",
          CosmeticKind.TRAIL.name to "Estela",
          CosmeticKind.BACKGROUND.name to "Fondo",
        )
        kinds.forEach { (kindKey, label) ->
          FilterChip(
            selected = item.cosmeticKind.equals(kindKey, ignoreCase = true),
            onClick = {
              val defaultId = when (kindKey) {
                CosmeticKind.SKIN.name -> BuiltInSkinsCatalog.all.firstOrNull { it.priceCoins > 0 }?.id ?: "skin_gold"
                CosmeticKind.EFFECT.name -> BuiltInEffectsCatalog.all.firstOrNull { it.priceCoins > 0 }?.id ?: "fx_supernova"
                CosmeticKind.TRAIL.name -> BuiltInTrailsCatalog.all.firstOrNull { it.priceCoins > 0 }?.id ?: "trail_rainbow"
                CosmeticKind.BACKGROUND.name -> BuiltInBackgroundsCatalog.all.firstOrNull { it.priceCoins > 0 }?.id ?: "bg_aurora"
                else -> ""
              }
              onChange(item.copy(cosmeticKind = kindKey, cosmeticId = defaultId))
            },
            label = { Text(label) },
          )
        }
      }

      if (item.cosmeticKind.isNotBlank()) {
        val options: List<Pair<String, String>> = remember(item.cosmeticKind) {
          when (item.cosmeticKind.uppercase()) {
            CosmeticKind.SKIN.name -> BuiltInSkinsCatalog.all.map { it.id to it.name }
            CosmeticKind.EFFECT.name -> BuiltInEffectsCatalog.all.map { it.id to it.name }
            CosmeticKind.TRAIL.name -> BuiltInTrailsCatalog.all.map { it.id to it.name }
            CosmeticKind.BACKGROUND.name -> BuiltInBackgroundsCatalog.all.map { it.id to it.name }
            else -> emptyList()
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          options.forEach { (id, label) ->
            FilterChip(
              selected = item.cosmeticId == id,
              onClick = { onChange(item.copy(cosmeticId = id)) },
              label = { Text(label, maxLines = 1) },
            )
          }
        }
      }

      // Limited time toggle for this rarity/item + custom item image
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Rareza de tiempo limitado",
          style = MaterialTheme.typography.bodySmall,
          color = TextPrimary,
          fontWeight = FontWeight.SemiBold,
        )
        Switch(
          checked = item.limitedTime,
          onCheckedChange = { onChange(item.copy(limitedTime = it)) },
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (thumbBitmap != null) {
          Image(
            bitmap = thumbBitmap.asImageBitmap(),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .border(1.5.dp, rarityColor, RoundedCornerShape(10.dp)),
          )
        }
        OutlinedButton(
          onClick = onPickImage,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp),
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (thumbBitmap != null) "Cambiar imagen" else "Imagen propia del premio", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (thumbBitmap != null) {
          OutlinedButton(
            onClick = { onChange(item.copy(imageBase64 = "")) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Text("Quitar", color = CoralFlame)
          }
        }
      }
    }
  }
}

@Composable
private fun ColorSwatchPickerRow(
  selectedHex: String,
  onSelect: (String) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    CustomChestCodec.defaultGradientSwatches.forEach { (hex, _) ->
      val swatchColor = CustomChestCodec.parseColor(hex, Color.White)
      val isSelected = selectedHex.equals(hex, ignoreCase = true)
      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(swatchColor)
          .border(
            width = if (isSelected) 3.dp else 1.dp,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
            shape = CircleShape,
          )
          .clickable { onSelect(hex) },
      )
    }
  }
}

@Composable
private fun ChestSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, SurfaceBoardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(18.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Black,
          color = TextPrimary,
        )
      }
      content()
    }
  }
}

@Composable
private fun chestFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedTextColor = TextPrimary,
  unfocusedTextColor = TextPrimary,
  focusedBorderColor = GoldenAmber,
  unfocusedBorderColor = SurfaceBoardBorder,
  focusedLabelColor = GoldenAmber,
  unfocusedLabelColor = TextSecondary,
)

private data class ChestSimResult(
  val totalRolls: Int,
  val rarityCounts: Map<ChestFlashRarity, Int>,
  val itemCounts: List<Pair<CustomChestLootItem, Int>>,
  val avgCoinsPerRoll: Double,
)

private fun runChestProbabilitySimulation(
  items: List<CustomChestLootItem>,
  rolls: Int,
): ChestSimResult {
  if (items.isEmpty()) {
    return ChestSimResult(0, emptyMap(), emptyList(), 0.0)
  }
  val safeItems = items
  val safeRolls = rolls.coerceIn(1, 100_000)
  val weights = IntArray(safeItems.size) { i -> safeItems[i].weight.coerceAtLeast(1) }
  val cumulative = IntArray(safeItems.size)
  var totalWeight = 0
  for (i in weights.indices) {
    totalWeight += weights[i]
    cumulative[i] = totalWeight
  }
  val itemHits = IntArray(safeItems.size)
  val rarityHits = mutableMapOf<ChestFlashRarity, Int>()
  var totalCoins = 0L

  val rng = Random.Default
  for (roll in 0 until safeRolls) {
    val ticket = rng.nextInt(totalWeight)
    var chosenIdx = safeItems.lastIndex
    for (i in cumulative.indices) {
      if (ticket < cumulative[i]) {
        chosenIdx = i
        break
      }
    }
    itemHits[chosenIdx]++
    val chosen = safeItems[chosenIdx]
    rarityHits[chosen.rarity] = (rarityHits[chosen.rarity] ?: 0) + 1
    totalCoins += chosen.coins.coerceAtLeast(0L)
  }

  return ChestSimResult(
    totalRolls = safeRolls,
    rarityCounts = rarityHits,
    itemCounts = safeItems.mapIndexed { idx, item -> item to itemHits[idx] },
    avgCoinsPerRoll = totalCoins.toDouble() / safeRolls.toDouble(),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChestProbabilitySimulatorCard(
  lootItems: List<CustomChestLootItem>,
) {
  val scope = rememberCoroutineScope()
  var rollCountText by remember { mutableStateOf("100") }
  var isSimulating by remember { mutableStateOf(false) }
  var simResult by remember { mutableStateOf<ChestSimResult?>(null) }

  val totalWeight = remember(lootItems) {
    lootItems.sumOf { it.weight.coerceAtLeast(1) }.coerceAtLeast(1)
  }

  ChestSectionCard(title = "Simulador de Probabilidades") {
    Text(
      text = "Elegí cuántas veces abrir este cofre (1 a 100.000) para probar tus pesos y rarezas reales.",
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = rollCountText,
        onValueChange = { input -> rollCountText = input.filter { it.isDigit() }.take(6) },
        label = { Text("Cantidad de tiradas") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = chestFieldColors(),
        modifier = Modifier
          .weight(1f)
          .testTag("chest_sim_count_input"),
      )
      Button(
        onClick = {
          val count = rollCountText.toIntOrNull()?.coerceIn(1, 100_000) ?: 100
          rollCountText = count.toString()
          isSimulating = true
          scope.launch {
            val result = withContext(Dispatchers.Default) {
              runChestProbabilitySimulation(lootItems, count)
            }
            simResult = result
            isSimulating = false
          }
        },
        enabled = !isSimulating && lootItems.isNotEmpty(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1220)),
        modifier = Modifier
          .height(54.dp)
          .testTag("chest_run_simulator_button"),
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (isSimulating) "..." else "Simular", fontWeight = FontWeight.Black)
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("10" to "×10", "100" to "×100", "1000" to "×1.000", "10000" to "×10.000").forEach { (v, lbl) ->
        FilterChip(
          selected = rollCountText == v,
          onClick = { rollCountText = v },
          label = { Text(lbl) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ElectricCyan,
            selectedLabelColor = Color(0xFF0A1220),
          ),
        )
      }
    }

    val result = simResult
    if (result != null) {
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Resultados (${result.totalRolls} tiradas)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Black,
              color = ElectricCyan,
            )
            Text(
              text = "Prom: ${String.format(Locale.US, "%.1f", result.avgCoinsPerRoll)} 🪙",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = GoldenAmber,
            )
          }

          // By Rarity bars
          ChestFlashRarity.entries.forEach { rarity ->
            val hits = result.rarityCounts[rarity] ?: 0
            val pct = (hits.toFloat() / result.totalRolls.toFloat()) * 100f
            val rarityWeight = lootItems.filter { it.rarity == rarity }.sumOf { it.weight.coerceAtLeast(1) }
            val theoryPct = (rarityWeight.toFloat() / totalWeight.toFloat()) * 100f
            if (hits > 0 || rarityWeight > 0) {
              val barColor = CustomChestCodec.parseColor(rarity.defaultColorHex, Color.White)
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = rarity.labelEs,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = barColor,
                  )
                  Text(
                    text = "$hits (${String.format(Locale.US, "%.1f", pct)}% · teór. ${String.format(Locale.US, "%.1f", theoryPct)}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                  )
                }
                LinearProgressIndicator(
                  progress = { (pct / 100f).coerceIn(0f, 1f) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                  color = barColor,
                  trackColor = NightBgTop,
                  strokeCap = StrokeCap.Round,
                )
              }
            }
          }

          // Per-item summary
          Text(
            text = "Detalle por premio",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
          )
          result.itemCounts.forEach { (item, hits) ->
            val pct = (hits.toFloat() / result.totalRolls.toFloat()) * 100f
            val dotColor = CustomChestCodec.parseColor(item.colorHex, Color.White)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
                )
                Text(
                  text = item.name.ifBlank { "Premio" },
                  style = MaterialTheme.typography.bodySmall,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Text(
                text = "×$hits (${String.format(Locale.US, "%.1f", pct)}%)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldMint,
              )
            }
          }
        }
      }
    }
  }
}
