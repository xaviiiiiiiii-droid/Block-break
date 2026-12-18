package com.example.ui.menu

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomEffect
import com.example.data.CustomRank
import com.example.data.CustomTrail
import com.example.game.BackgroundImageEncoder
import com.example.game.SkinBitmapCache
import com.example.game.SkinImageEncoder
import com.example.game.parseHexColor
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val STUDIO_HEX_PALETTE =
  listOf(
    "#00E5FF",
    "#FF3B5C",
    "#FFD166",
    "#4ADE80",
    "#9D6BFF",
    "#FF8A3D",
    "#00F5D4",
    "#F472B6",
    "#FFFFFF",
    "#0F172A",
    "#1A0B2E",
    "#062822",
  )

// ==================== 1. CREATE CUSTOM TRAIL DIALOG ====================

@Composable
internal fun CreateCustomTrailDialog(
  onCreate: (CustomTrail) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("Estela Plasma") }
  var description by remember { mutableStateOf("Trazo luminoso personalizado al arrastrar bloques.") }
  var baseStyle by remember { mutableStateOf("NEON") }
  var primaryHex by remember { mutableStateOf("#00E5FF") }
  var secondaryHex by remember { mutableStateOf("#9D6BFF") }
  var priceInput by remember { mutableStateOf("150") }
  var exclusive by remember { mutableStateOf(false) }

  val primaryColor = parseHexColor(primaryHex, ElectricCyan)
  val secondaryColor = parseHexColor(secondaryHex, RoyalViolet)

  val buildTrail: (String) -> CustomTrail = { scope ->
    CustomTrail(
      name = name.trim().ifBlank { "Estela Custom" },
      description = description.trim(),
      baseStyle = baseStyle,
      primaryHex = primaryHex,
      secondaryHex = secondaryHex,
      priceCoins = (priceInput.filter { it.isDigit() }.toLongOrNull() ?: 150L).coerceIn(0L, 1_000_000L),
      exclusive = exclusive,
      visibilityScope = scope,
    )
  }

  StudioDialogShell(
    title = "Crear Trail / Estela",
    subtitle = "Aparece en Tienda, Inventario y al arrastrar piezas.",
    borderAccent = primaryColor,
    onDismiss = onDismiss,
    footer = {
      StickyDualScopeFooter(
        personalLabel = "Solo para mí",
        globalLabel = "Global (Tienda)",
        personalTag = "trail_dialog_create_personal",
        globalTag = "trail_dialog_create_global",
        onSavePersonal = { onCreate(buildTrail("PERSONAL")) },
        onSaveGlobal = { onCreate(buildTrail("GLOBAL")) },
      )
    },
  ) {
    // Live Gradient Preview
    Surface(
      color = SurfaceBoard,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().border(1.5.dp, primaryColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(primaryColor, secondaryColor))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Rounded.Flare, contentDescription = null, tint = NightBgTop)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(name.ifBlank { "Estela Custom" }, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Brush.horizontalGradient(listOf(Color.Transparent, secondaryColor, primaryColor))),
          )
        }
      }
    }

    // 1-tap Presets
    Text("Plantillas rápidas:", style = MaterialTheme.typography.labelLarge, color = GoldenAmber)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val presets =
        listOf(
          Triple("Plasma Neón", "NEON", "#00E5FF" to "#9D6BFF"),
          Triple("Cometa Solar", "SPARKLE", "#FFD166" to "#FF8A3D"),
          Triple("Fuego Azul", "FIRE", "#00E5FF" to "#FFFFFF"),
          Triple("Galaxia Rosa", "GALAXY", "#F472B6" to "#9D6BFF"),
          Triple("Prisma Neón", "RAINBOW", "#4ADE80" to "#FF3B5C"),
        )
      presets.forEach { (pName, pStyle, colors) ->
        FilterChip(
          selected = false,
          onClick = {
            name = pName
            baseStyle = pStyle
            primaryHex = colors.first
            secondaryHex = colors.second
          },
          label = { Text(pName) },
        )
      }
    }

    OutlinedTextField(
      value = name,
      onValueChange = { name = it.take(40) },
      label = { Text("Nombre de la estela") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("create_trail_name_input"),
    )
    OutlinedTextField(
      value = description,
      onValueChange = { description = it.take(120) },
      label = { Text("Descripción") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )

    Text("Animación base:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(
        "NEON" to "Neón",
        "SPARKLE" to "Chispas",
        "FIRE" to "Fuego",
        "GALAXY" to "Galaxia",
        "RAINBOW" to "Dúo Rayo",
      ).forEach { (id, label) ->
        FilterChip(
          selected = baseStyle == id,
          onClick = { baseStyle = id },
          label = { Text(label) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = primaryColor, selectedLabelColor = NightBgTop),
        )
      }
    }

    ColorHexPickerRow("Color principal", primaryHex) { primaryHex = it }
    ColorHexPickerRow("Color secundario", secondaryHex) { secondaryHex = it }

    PriceQuickInputRow(priceInput = priceInput, onPriceChange = { priceInput = it })

    RulesSwitchRow(
      title = "Marcar como Exclusiva (Cofres)",
      subtitle = "Si está activo con precio 0, solo se desbloquea por cofres o regalos.",
      checked = exclusive,
      onCheckedChange = { exclusive = it },
      accent = GoldenAmber,
    )
  }
}

// ==================== 2. CREATE CUSTOM EFFECT (EXPLOSION) DIALOG ====================

@Composable
internal fun CreateCustomEffectDialog(
  onCreate: (CustomEffect) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("Supernova Carmesí") }
  var description by remember { mutableStateOf("Explosión energética personalizada al despejar líneas.") }
  var baseStyle by remember { mutableStateOf("SUPERNOVA") }
  var primaryHex by remember { mutableStateOf("#FF3B5C") }
  var secondaryHex by remember { mutableStateOf("#FFD166") }
  var priceInput by remember { mutableStateOf("180") }
  var exclusive by remember { mutableStateOf(false) }

  val primaryColor = parseHexColor(primaryHex, CoralFlame)
  val secondaryColor = parseHexColor(secondaryHex, GoldenAmber)

  val buildEffect: (String) -> CustomEffect = { scope ->
    CustomEffect(
      name = name.trim().ifBlank { "Explosión Custom" },
      description = description.trim(),
      baseStyle = baseStyle,
      primaryHex = primaryHex,
      secondaryHex = secondaryHex,
      priceCoins = (priceInput.filter { it.isDigit() }.toLongOrNull() ?: 180L).coerceIn(0L, 1_000_000L),
      exclusive = exclusive,
      visibilityScope = scope,
    )
  }

  StudioDialogShell(
    title = "Crear Explosión / Efecto",
    subtitle = "Se vende en la Tienda y explota en tus partidas al limpiar líneas.",
    borderAccent = primaryColor,
    onDismiss = onDismiss,
    footer = {
      StickyDualScopeFooter(
        personalLabel = "Solo para mí",
        globalLabel = "Global (Tienda)",
        personalTag = "effect_dialog_create_personal",
        globalTag = "effect_dialog_create_global",
        onSavePersonal = { onCreate(buildEffect("PERSONAL")) },
        onSaveGlobal = { onCreate(buildEffect("GLOBAL")) },
      )
    },
  ) {
    // Visual Burst Preview
    Surface(
      color = SurfaceBoard,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().border(1.5.dp, primaryColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(secondaryColor, primaryColor, Color.Transparent)))
              .border(2.dp, primaryColor, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = NightBgTop)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(name.ifBlank { "Explosión Custom" }, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
          Text("Estilo: $baseStyle · ${priceInput.ifBlank { "0" }} monedas", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
      }
    }

    Text("Plantillas rápidas:", style = MaterialTheme.typography.labelLarge, color = GoldenAmber)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(
        Triple("Supernova Carmesí", "SUPERNOVA", "#FF3B5C" to "#FFD166"),
        Triple("Láser Ciber", "LASER", "#00E5FF" to "#FFFFFF"),
        Triple("Vórtice Esmeralda", "BLACK_HOLE", "#4ADE80" to "#00E5FF"),
        Triple("Fuegos Dorados", "FIREWORKS", "#FFD166" to "#FF8A3D"),
        Triple("Píxel Violeta", "PIXEL", "#9D6BFF" to "#F472B6"),
      ).forEach { (pName, pStyle, colors) ->
        FilterChip(
          selected = false,
          onClick = {
            name = pName
            baseStyle = pStyle
            primaryHex = colors.first
            secondaryHex = colors.second
          },
          label = { Text(pName) },
        )
      }
    }

    OutlinedTextField(
      value = name,
      onValueChange = { name = it.take(40) },
      label = { Text("Nombre de la explosión") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("create_effect_name_input"),
    )
    OutlinedTextField(
      value = description,
      onValueChange = { description = it.take(120) },
      label = { Text("Descripción") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )

    Text("Tipo de animación:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(
        "SUPERNOVA" to "Supernova",
        "LASER" to "Láser",
        "FIREWORKS" to "Fuegos",
        "BLACK_HOLE" to "Agujero Negro",
        "RAINBOW_LIGHTNING" to "Relámpago",
        "PIXEL" to "Píxel",
        "CONFETTI" to "Confeti",
        "CLASSIC" to "Clásico",
      ).forEach { (id, label) ->
        FilterChip(
          selected = baseStyle == id,
          onClick = { baseStyle = id },
          label = { Text(label) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = primaryColor, selectedLabelColor = NightBgTop),
        )
      }
    }

    ColorHexPickerRow("Color principal", primaryHex) { primaryHex = it }
    ColorHexPickerRow("Color núcleo / secundario", secondaryHex) { secondaryHex = it }

    PriceQuickInputRow(priceInput = priceInput, onPriceChange = { priceInput = it })

    RulesSwitchRow(
      title = "Marcar como Exclusiva (Cofres)",
      subtitle = "Ideal para premios especiales o cofres legendarios.",
      checked = exclusive,
      onCheckedChange = { exclusive = it },
      accent = GoldenAmber,
    )
  }
}

// ==================== 3. CREATE CUSTOM RANK (LEAGUE DIVISION) DIALOG ====================

@Composable
internal fun CreateCustomRankDialog(
  onCreate: (CustomRank) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("Gran Maestro") }
  var tagline by remember { mutableStateOf("Élite invencible de la temporada") }
  var minLpInput by remember { mutableStateOf("10000") }
  var rewardCoinsInput by remember { mutableStateOf("1000") }
  var primaryHex by remember { mutableStateOf("#00F5D4") }
  var secondaryHex by remember { mutableStateOf("#9D6BFF") }

  val primaryColor = parseHexColor(primaryHex, ElectricCyan)
  val secondaryColor = parseHexColor(secondaryHex, RoyalViolet)
  val parsedLp = (minLpInput.filter { it.isDigit() }.toLongOrNull() ?: 10000L).coerceIn(0L, 999_999L)
  val parsedReward = (rewardCoinsInput.filter { it.isDigit() }.toLongOrNull() ?: 1000L).coerceIn(0L, 50_000L)

  val buildRank: (String) -> CustomRank = { scope ->
    CustomRank(
      name = name.trim().ifBlank { "Rango Custom" },
      tagline = tagline.trim().ifBlank { "División personalizada" },
      minLp = parsedLp,
      primaryHex = primaryHex,
      secondaryHex = secondaryHex,
      rewardCoins = parsedReward,
      visibilityScope = scope,
    )
  }

  StudioDialogShell(
    title = "Crear Rango de Liga",
    subtitle = "Se integra en Ligas, tu perfil y premios de ascenso.",
    borderAccent = primaryColor,
    onDismiss = onDismiss,
    footer = {
      StickyDualScopeFooter(
        personalLabel = "Solo para mí",
        globalLabel = "Global (Ligas)",
        personalTag = "rank_dialog_create_personal",
        globalTag = "rank_dialog_create_global",
        onSavePersonal = { onCreate(buildRank("PERSONAL")) },
        onSaveGlobal = { onCreate(buildRank("GLOBAL")) },
      )
    },
  ) {
    // Live LeagueAvatarFrame Preview
    Surface(
      color = SurfaceBoard,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().border(1.5.dp, primaryColor.copy(alpha = 0.75f), RoundedCornerShape(16.dp)),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        LeagueAvatarFrame(
          displayName = name.ifBlank { "R" },
          primaryColor = primaryColor,
          secondaryColor = secondaryColor,
          size = 56.dp,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(name.ifBlank { "Rango Custom" }, style = MaterialTheme.typography.titleLarge, color = primaryColor, fontWeight = FontWeight.Bold)
          Text("$parsedLp LP · Premio +$parsedReward monedas", style = MaterialTheme.typography.labelMedium, color = GoldenAmber)
          Text(tagline.ifBlank { "División personalizada" }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
      }
    }

    Text("Plantillas de rangos:", style = MaterialTheme.typography.labelLarge, color = GoldenAmber)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(
        Triple("Gran Maestro", 10000L, 900L),
        Triple("Inmortal", 15000L, 1500L),
        Triple("Leyenda Cósmica", 25000L, 2500L),
        Triple("Dios del Bloque", 50000L, 5000L),
        Triple("Hierro (Inicial)", 100L, 30L),
      ).forEach { (pName, pLp, pReward) ->
        FilterChip(
          selected = false,
          onClick = {
            name = pName
            minLpInput = pLp.toString()
            rewardCoinsInput = pReward.toString()
          },
          label = { Text("$pName (${pLp} LP)") },
        )
      }
    }

    OutlinedTextField(
      value = name,
      onValueChange = { name = it.take(36) },
      label = { Text("Nombre del rango") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("create_rank_name_input"),
    )
    OutlinedTextField(
      value = tagline,
      onValueChange = { tagline = it.take(80) },
      label = { Text("Frase / lema del rango") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = minLpInput,
        onValueChange = { minLpInput = it.filter { ch -> ch.isDigit() }.take(6) },
        label = { Text("LP mínimo") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = rewardCoinsInput,
        onValueChange = { rewardCoinsInput = it.filter { ch -> ch.isDigit() }.take(5) },
        label = { Text("Premio monedas") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(150, 600, 1500, 5000, 10000, 20000, 50000).forEach { lp ->
        FilterChip(
          selected = parsedLp == lp.toLong(),
          onClick = { minLpInput = lp.toString() },
          label = { Text("$lp LP") },
        )
      }
    }

    ColorHexPickerRow("Color principal del marco", primaryHex) { primaryHex = it }
    ColorHexPickerRow("Color secundario del marco", secondaryHex) { secondaryHex = it }
  }
}

// ==================== 4. CREATE CUSTOM SKIN DIALOG ====================

@Composable
internal fun CreateCustomSkinDialog(
  onPublish: (name: String, priceCoins: Int, limitedTime: Boolean, expiresAtMillis: Long, packMode: Boolean, imageBase64s: List<String>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var name by remember { mutableStateOf("") }
  var priceInput by remember { mutableStateOf("120") }
  var packMode by remember { mutableStateOf(false) }
  var limitedTime by remember { mutableStateOf(false) }
  var durationHours by remember { mutableIntStateOf(24) }
  var singleBase64 by remember { mutableStateOf<String?>(null) }
  val packBase64s = remember { mutableStateListOf<String?>(null, null, null, null, null, null, null) }
  var pickingSlot by remember { mutableIntStateOf(-1) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val encoded = withContext(Dispatchers.IO) { SkinImageEncoder.encodeUriToBlockBase64(context, uri) }
          if (encoded != null) {
            errorText = null
            if (pickingSlot < 0) singleBase64 = encoded
            else if (pickingSlot in 0..6) packBase64s[pickingSlot] = encoded
          } else {
            errorText = "No se pudo procesar la foto seleccionada."
          }
        }
      }
    }

  val readyImages: List<String> =
    if (!packMode) listOfNotNull(singleBase64)
    else packBase64s.filterNotNull()

  StudioDialogShell(
    title = "Crear Skin para la Tienda",
    subtitle = "Elegí 1 foto para todos los bloques o un Pack de 7 fotos distintas.",
    borderAccent = CoralFlame,
    onDismiss = onDismiss,
    footer = {
      Button(
        onClick = {
          val cleanName = name.trim()
          if (cleanName.isEmpty()) {
            errorText = "Poné un nombre para la skin."
            return@Button
          }
          if (!packMode && singleBase64 == null) {
            errorText = "Elegí una foto de tu galería."
            return@Button
          }
          if (packMode && packBase64s.any { it == null }) {
            errorText = "Completá las 7 fotos del pack."
            return@Button
          }
          val price = (priceInput.filter { it.isDigit() }.toIntOrNull() ?: 120).coerceIn(0, 1_000_000)
          val expires = if (limitedTime) System.currentTimeMillis() + durationHours * 3_600_000L else 0L
          onPublish(cleanName, price, limitedTime, expires, packMode, readyImages)
        },
        colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("skin_dialog_publish_button"),
      ) {
        Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Publicar Skin en la Tienda", fontWeight = FontWeight.Bold)
      }
    },
  ) {
    if (errorText != null) {
      Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CoralFlame)
    }

    OutlinedTextField(
      value = name,
      onValueChange = { name = it.take(50) },
      label = { Text("Nombre de la skin") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("create_skin_name_input"),
    )

    PriceQuickInputRow(priceInput = priceInput, onPriceChange = { priceInput = it })

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !packMode,
        onClick = { packMode = false },
        label = { Text("1 Foto única") },
        modifier = Modifier.weight(1f),
      )
      FilterChip(
        selected = packMode,
        onClick = { packMode = true },
        label = { Text("Pack 7 bloques") },
        modifier = Modifier.weight(1f),
      )
    }

    if (!packMode) {
      OutlinedButton(
        onClick = {
          pickingSlot = -1
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, tint = ElectricCyan)
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (singleBase64 == null) "Elegir foto de la galería" else "Cambiar foto seleccionada", color = ElectricCyan)
      }
      val bmp = remember(singleBase64) { singleBase64?.let { SkinBitmapCache.decodeBase64(it) } }
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = "Vista previa skin",
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(92.dp).clip(RoundedCornerShape(14.dp)).border(2.dp, CoralFlame, RoundedCornerShape(14.dp)),
        )
      }
    } else {
      Text("Tocá cada bloque (1 a 7) para elegir su foto:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (i in 0..6) {
          val b64 = packBase64s[i]
          val bmp = remember(b64) { b64?.let { SkinBitmapCache.decodeBase64(it) } }
          Box(
            modifier =
              Modifier.size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceBoard)
                .border(1.5.dp, if (bmp != null) EmeraldMint else SurfaceBoardBorder, RoundedCornerShape(12.dp))
                .clickable {
                  pickingSlot = i
                  photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center,
          ) {
            if (bmp != null) {
              Image(bitmap = bmp, contentDescription = "Bloque ${i + 1}", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxHeight().fillMaxWidth())
            } else {
              Text("#${i + 1}", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            }
          }
        }
      }
    }

    RulesSwitchRow(
      title = "Skin por tiempo limitado",
      subtitle = if (limitedTime) "Disponible durante $durationHours horas" else "Permanente en la tienda",
      checked = limitedTime,
      onCheckedChange = { limitedTime = it },
      accent = GoldenAmber,
    )
    if (limitedTime) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(6, 24, 72, 168).forEach { hrs ->
          FilterChip(
            selected = durationHours == hrs,
            onClick = { durationHours = hrs },
            label = { Text("${hrs}h") },
          )
        }
      }
    }
  }
}

// ==================== 5. CREATE CUSTOM BACKGROUND DIALOG ====================

@Composable
internal fun CreateCustomBackgroundDialog(
  onPublish: (name: String, priceCoins: Int, limitedTime: Boolean, expiresAtMillis: Long, imageBase64: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var name by remember { mutableStateOf("Nebulosa Neón") }
  var priceInput by remember { mutableStateOf("140") }
  var useGalleryPhoto by remember { mutableStateOf(false) }
  var topHex by remember { mutableStateOf("#1A0B2E") }
  var bottomHex by remember { mutableStateOf("#0F172A") }
  var accentHex by remember { mutableStateOf("#00E5FF") }
  var withStars by remember { mutableStateOf(true) }
  var photoBase64 by remember { mutableStateOf<String?>(null) }
  var limitedTime by remember { mutableStateOf(false) }
  var durationHours by remember { mutableIntStateOf(48) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val topColor = parseHexColor(topHex, NightBgTop)
  val bottomColor = parseHexColor(bottomHex, NightBgBottom)
  val glowColor = parseHexColor(accentHex, ElectricCyan)

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val encoded = withContext(Dispatchers.IO) { BackgroundImageEncoder.encodeUriToBackgroundBase64(context, uri) }
          if (encoded != null) {
            photoBase64 = encoded
            errorText = null
          } else {
            errorText = "No se pudo procesar la imagen del fondo."
          }
        }
      }
    }

  StudioDialogShell(
    title = "Crear Fondo de Tablero",
    subtitle = "Creá un fondo con degradado y estrellas o subí una foto de tu galería.",
    borderAccent = EmeraldMint,
    onDismiss = onDismiss,
    footer = {
      Button(
        onClick = {
          val cleanName = name.trim()
          if (cleanName.isEmpty()) {
            errorText = "Poné un nombre para el fondo."
            return@Button
          }
          val price = (priceInput.filter { it.isDigit() }.toIntOrNull() ?: 140).coerceIn(0, 1_000_000)
          val expires = if (limitedTime) System.currentTimeMillis() + durationHours * 3_600_000L else 0L
          if (useGalleryPhoto) {
            val b64 = photoBase64
            if (b64 == null) {
              errorText = "Elegí primero una foto de tu galería."
              return@Button
            }
            onPublish(cleanName, price, limitedTime, expires, b64)
          } else {
            scope.launch {
              val generated =
                withContext(Dispatchers.IO) {
                  BackgroundImageEncoder.encodeGradientToBackgroundBase64(
                    topColor = topColor,
                    bottomColor = bottomColor,
                    accentColor = glowColor,
                    withStars = withStars,
                  )
                }
              if (generated != null) {
                onPublish(cleanName, price, limitedTime, expires, generated)
              } else {
                errorText = "No se pudo generar el fondo."
              }
            }
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bg_dialog_publish_button"),
      ) {
        Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Publicar Fondo en la Tienda", fontWeight = FontWeight.Bold)
      }
    },
  ) {
    if (errorText != null) {
      Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CoralFlame)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !useGalleryPhoto,
        onClick = { useGalleryPhoto = false },
        label = { Text("Degradado + Estrellas") },
        modifier = Modifier.weight(1f),
      )
      FilterChip(
        selected = useGalleryPhoto,
        onClick = { useGalleryPhoto = true },
        label = { Text("Foto de Galería") },
        modifier = Modifier.weight(1f),
      )
    }

    OutlinedTextField(
      value = name,
      onValueChange = { name = it.take(50) },
      label = { Text("Nombre del fondo") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("create_bg_name_input"),
    )
    PriceQuickInputRow(priceInput = priceInput, onPriceChange = { priceInput = it })

    if (!useGalleryPhoto) {
      // Live gradient preview card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.5.dp, glowColor.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(64.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(glowColor.copy(alpha = 0.55f), Color.Transparent))),
        )
        Text(
          text = if (withStars) "✦  ${name.ifBlank { "Vista previa" }}  ✦" else name.ifBlank { "Vista previa" },
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
      }

      ColorHexPickerRow("Color superior", topHex) { topHex = it }
      ColorHexPickerRow("Color inferior", bottomHex) { bottomHex = it }
      ColorHexPickerRow("Brillo / Estrellas", accentHex) { accentHex = it }

      RulesSwitchRow(
        title = "Incluir estrellas brillantes",
        subtitle = "Agrega destellos espaciales sobre el degradado.",
        checked = withStars,
        onCheckedChange = { withStars = it },
        accent = glowColor,
      )
    } else {
      OutlinedButton(
        onClick = {
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EmeraldMint)
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (photoBase64 == null) "Elegir foto de galería" else "Cambiar foto seleccionada", color = EmeraldMint)
      }
      val bmp = remember(photoBase64) { photoBase64?.let { SkinBitmapCache.decodeBase64(it) } }
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = "Vista previa fondo",
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .height(120.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(1.5.dp, EmeraldMint, RoundedCornerShape(14.dp)),
        )
      }
    }

    RulesSwitchRow(
      title = "Fondo por tiempo limitado",
      subtitle = if (limitedTime) "Disponible durante $durationHours horas" else "Permanente en la tienda",
      checked = limitedTime,
      onCheckedChange = { limitedTime = it },
      accent = GoldenAmber,
    )
    if (limitedTime) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(12, 24, 48, 168).forEach { hrs ->
          FilterChip(
            selected = durationHours == hrs,
            onClick = { durationHours = hrs },
            label = { Text("${hrs}h") },
          )
        }
      }
    }
  }
}

// ==================== SHARED STUDIO DIALOG COMPONENTS ====================

@Composable
private fun StudioDialogShell(
  title: String,
  subtitle: String,
  borderAccent: Color,
  onDismiss: () -> Unit,
  footer: @Composable () -> Unit,
  content: @Composable () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgBottom,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth(0.95f)
          .widthIn(max = 560.dp)
          .fillMaxHeight(0.90f)
          .border(1.5.dp, borderAccent.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Pinned Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = "Cerrar", tint = TextSecondary)
          }
        }
        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

        // Scrollable Body
        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          content()
        }

        // Pinned Sticky Footer (ALWAYS VISIBLE)
        Surface(
          color = CardGlassElevated,
          modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder.copy(alpha = 0.7f)),
        ) {
          Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            footer()
          }
        }
      }
    }
  }
}

@Composable
private fun ColorHexPickerRow(
  label: String,
  selectedHex: String,
  onSelect: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      STUDIO_HEX_PALETTE.forEach { hex ->
        val c = parseHexColor(hex, ElectricCyan)
        val selected = selectedHex.equals(hex, ignoreCase = true)
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(34.dp)
              .clip(CircleShape)
              .background(c)
              .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) TextPrimary else SurfaceBoardBorder,
                shape = CircleShape,
              )
              .clickable { onSelect(hex) },
        )
      }
    }
  }
}

@Composable
private fun PriceQuickInputRow(
  priceInput: String,
  onPriceChange: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    OutlinedTextField(
      value = priceInput,
      onValueChange = { onPriceChange(it.filter { ch -> ch.isDigit() }.take(7)) },
      label = { Text("Precio en monedas (0 = Gratis)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(0, 75, 150, 250, 500, 1000).forEach { p ->
        FilterChip(
          selected = priceInput == p.toString(),
          onClick = { onPriceChange(p.toString()) },
          label = { Text(if (p == 0) "Gratis" else "$p") },
        )
      }
    }
  }
}
