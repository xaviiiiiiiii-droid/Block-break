package com.example.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomDifficulty
import com.example.data.CustomGameMode
import com.example.data.CustomMap
import com.example.game.BoardCell
import com.example.game.BuiltInDifficultiesCatalog
import com.example.game.BuiltInMapPresets
import com.example.game.CustomLevelCodec
import com.example.game.TilemapBrush
import com.example.game.parseHexColor
import com.example.ui.theme.BlockPalettes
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
import kotlin.random.Random

internal val RulesCrimson = Color(0xFFE53935)
internal val RulesCrimsonBright = Color(0xFFFF4D5A)

private val ACCENT_HEX_CHOICES =
  listOf("#FF4D5A", "#00E5FF", "#FFD54F", "#4ADE80", "#9D6BFF", "#FF8A3D")

private enum class MapSymmetryMode(val label: String) {
  NONE("Normal"),
  HORIZONTAL("Espejo ↔"),
  VERTICAL("Espejo ↕"),
  QUAD("4 Lados ✦"),
}

@Composable
internal fun RulesSwitchRow(
  title: String,
  subtitle: String? = null,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  accent: Color = RulesCrimsonBright,
  testTag: String? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .padding(vertical = 2.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
      if (!subtitle.isNullOrBlank()) {
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = TextPrimary,
          checkedTrackColor = accent,
          uncheckedThumbColor = TextSecondary,
          uncheckedTrackColor = SurfaceBoard,
        ),
    )
  }
}

@Composable
internal fun RulesSliderRow(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  steps: Int = 0,
  accent: Color = RulesCrimsonBright,
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
      Surface(color = accent.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelLarge,
          color = accent,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
    }
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      steps = steps,
      colors =
        SliderDefaults.colors(
          thumbColor = accent,
          activeTrackColor = accent,
          inactiveTrackColor = SurfaceBoard,
        ),
    )
  }
}

@Composable
internal fun StickyDualScopeFooter(
  personalLabel: String,
  globalLabel: String,
  personalTag: String,
  globalTag: String,
  onSavePersonal: () -> Unit,
  onSaveGlobal: () -> Unit,
) {
  Surface(color = NightBgBottom, modifier = Modifier.fillMaxWidth()) {
    Column {
      HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.7f))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onSavePersonal,
          colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet, contentColor = TextPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag(personalTag),
        ) {
          Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = personalLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Button(
          onClick = onSaveGlobal,
          colors = ButtonDefaults.buttonColors(containerColor = RulesCrimson, contentColor = TextPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag(globalTag),
        ) {
          Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = globalLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun CustomMapEditorDialog(
  initialScope: String,
  onDismiss: () -> Unit,
  onSaveMap: (name: String, subtitle: String, boardSize: Int, tilemapData: String, visibilityScope: String) -> Unit,
) {
  var mapName by remember { mutableStateOf("Mi Tablero") }
  var mapSubtitle by remember { mutableStateOf("Diseño propio") }
  var boardSize by remember { mutableIntStateOf(8) }
  var selectedBrush by remember { mutableStateOf(TilemapBrush.BLOCK) }
  var selectedColorIndex by remember { mutableIntStateOf(0) }
  var symmetry by remember { mutableStateOf(MapSymmetryMode.NONE) }
  var grid by remember { mutableStateOf(List(8) { List(8) { BoardCell() } }) }
  val history = remember { mutableStateListOf<List<List<BoardCell>>>() }

  fun pushUndo(current: List<List<BoardCell>>) {
    if (history.size >= 25) history.removeAt(0)
    history.add(current)
  }

  fun paintWithSymmetry(r: Int, c: Int) {
    pushUndo(grid)
    val nextCell =
      when (selectedBrush) {
        TilemapBrush.BLOCK -> BoardCell(colorIndex = selectedColorIndex)
        TilemapBrush.GEM -> BoardCell(colorIndex = selectedColorIndex, hasGem = true)
        TilemapBrush.BOMB -> BoardCell(colorIndex = 0, bombTurns = 7)
        TilemapBrush.ICE -> BoardCell(colorIndex = 1, iceHits = 1)
        TilemapBrush.STONE -> BoardCell(colorIndex = 0, isStone = true)
        TilemapBrush.GOLD -> BoardCell(colorIndex = 5, isGold = true)
        TilemapBrush.ERASER -> BoardCell()
      }
    val targets =
      buildSet {
        add(r to c)
        val mr = boardSize - 1 - r
        val mc = boardSize - 1 - c
        when (symmetry) {
          MapSymmetryMode.NONE -> Unit
          MapSymmetryMode.HORIZONTAL -> add(r to mc)
          MapSymmetryMode.VERTICAL -> add(mr to c)
          MapSymmetryMode.QUAD -> {
            add(r to mc)
            add(mr to c)
            add(mr to mc)
          }
        }
      }
    val updated = grid.map { it.toMutableList() }
    for ((tr, tc) in targets) {
      if (tr in 0 until boardSize && tc in 0 until boardSize) {
        updated[tr][tc] = nextCell
      }
    }
    grid = updated.map { it.toList() }
  }

  fun saveForScope(scope: String) {
    val cleanName = mapName.trim().ifBlank { "Mapa Personalizado" }
    val encoded = CustomLevelCodec.encodeBoard(grid)
    onSaveMap(cleanName, mapSubtitle.trim(), boardSize, encoded, scope)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(26.dp),
      modifier =
        Modifier.fillMaxWidth(0.95f)
          .fillMaxHeight(0.91f)
          .widthIn(max = 540.dp)
          .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(26.dp)),
    ) {
      Column {
        // Pinned Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Crear Mapa / Tablero", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Text("Pintá bloques y elegí abajo si es Solo para vos o Global", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = TextSecondary)
          }
        }
        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

        // Scrollable Body
        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = mapName,
            onValueChange = { if (it.length <= 36) mapName = it },
            label = { Text("Nombre del mapa") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("map_editor_name_input"),
          )

          OutlinedTextField(
            value = mapSubtitle,
            onValueChange = { if (it.length <= 70) mapSubtitle = it },
            label = { Text("Descripción breve") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
          )

          // Board size selector
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Tamaño:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            listOf(6, 7, 8, 9, 10, 11, 12).forEach { sz ->
              FilterChip(
                selected = boardSize == sz,
                onClick = {
                  pushUndo(grid)
                  boardSize = sz
                  grid = CustomLevelCodec.resizeBoard(grid, sz)
                },
                label = { Text("${sz}×$sz") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricCyan,
                    selectedLabelColor = NightBgTop,
                  ),
              )
            }
          }

          // Quick map pattern generators
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              "FRAME" to "Marco",
              "CROSS" to "Cruz",
              "CHECKER" to "Ajedrez",
              "DIAMOND" to "Diamante",
              "RANDOM" to "Aleatorio",
            ).forEach { (patternId, label) ->
              OutlinedButton(
                onClick = {
                  pushUndo(grid)
                  val s = boardSize
                  val mid = s / 2
                  grid =
                    List(s) { r ->
                      List(s) { c ->
                        when (patternId) {
                          "FRAME" ->
                            if (r == 0 || r == s - 1 || c == 0 || c == s - 1) BoardCell(colorIndex = 0, isStone = true)
                            else BoardCell()
                          "CROSS" ->
                            if (r == mid || c == mid) BoardCell(colorIndex = selectedColorIndex, iceHits = 1)
                            else BoardCell()
                          "CHECKER" ->
                            if ((r + c) % 2 == 0 && r in 1 until s - 1 && c in 1 until s - 1)
                              BoardCell(colorIndex = (r + c) % BlockPalettes.size)
                            else BoardCell()
                          "DIAMOND" -> {
                            val dist = kotlin.math.abs(r - mid) + kotlin.math.abs(c - mid)
                            if (dist == mid - 1) BoardCell(colorIndex = 5, isGold = true)
                            else if (dist == 0) BoardCell(colorIndex = 2, hasGem = true)
                            else BoardCell()
                          }
                          else -> {
                            val roll = Random.nextInt(100)
                            when {
                              roll < 16 -> BoardCell(colorIndex = Random.nextInt(BlockPalettes.size))
                              roll < 20 -> BoardCell(colorIndex = 2, hasGem = true)
                              roll < 23 -> BoardCell(colorIndex = 1, iceHits = 1)
                              else -> BoardCell()
                            }
                          }
                        }
                      }
                    }
                },
                modifier = Modifier.height(48.dp),
              ) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
              }
            }
          }

          // Symmetry + Undo + Clear toolbar
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            MapSymmetryMode.entries.forEach { sym ->
              FilterChip(
                selected = symmetry == sym,
                onClick = { symmetry = sym },
                label = { Text(sym.label) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalViolet,
                    selectedLabelColor = TextPrimary,
                  ),
              )
            }
            IconButton(
              onClick = {
                if (history.isNotEmpty()) {
                  val prev = history.removeAt(history.lastIndex)
                  boardSize = prev.size
                  grid = prev
                }
              },
              enabled = history.isNotEmpty(),
            ) {
              Icon(
                Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Deshacer",
                tint = if (history.isNotEmpty()) GoldenAmber else TextSecondary.copy(alpha = 0.4f),
              )
            }
            IconButton(
              onClick = {
                pushUndo(grid)
                grid = List(boardSize) { List(boardSize) { BoardCell() } }
              },
            ) {
              Icon(Icons.Rounded.DeleteSweep, contentDescription = "Limpiar mapa", tint = RulesCrimsonBright)
            }
          }

          // Brush selector
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TilemapBrush.entries.forEach { brush ->
              FilterChip(
                selected = selectedBrush == brush,
                onClick = { selectedBrush = brush },
                label = { Text(brush.shortLabel) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricCyan,
                    selectedLabelColor = NightBgTop,
                  ),
              )
            }
          }

          // Color palette
          if (selectedBrush == TilemapBrush.BLOCK || selectedBrush == TilemapBrush.GEM) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              BlockPalettes.forEachIndexed { idx, pal ->
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(30.dp)
                      .clip(CircleShape)
                      .background(pal.base)
                      .border(
                        width = if (selectedColorIndex == idx) 3.dp else 1.dp,
                        color = if (selectedColorIndex == idx) TextPrimary else SurfaceBoardBorder,
                        shape = CircleShape,
                      )
                      .clickable { selectedColorIndex = idx },
                )
              }
            }
          }

          // Interactive tilemap canvas
          Surface(
            color = SurfaceBoard,
            shape = RoundedCornerShape(16.dp),
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(1f)
                .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(16.dp))
                .padding(6.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              for (r in 0 until boardSize) {
                Row(
                  modifier = Modifier.weight(1f).fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  for (c in 0 until boardSize) {
                    val cell = grid[r][c]
                    val cellBg =
                      when {
                        !cell.isOccupied -> CardGlass
                        cell.isStone -> Color(0xFF5A6577)
                        cell.isGold -> GoldenAmber
                        cell.bombTurns != null -> RulesCrimson
                        cell.iceHits > 0 -> Color(0xFF66E0FF)
                        else -> BlockPalettes[(cell.colorIndex ?: 0).mod(BlockPalettes.size)].base
                      }
                    val symbol =
                      when {
                        cell.isStone -> "🧱"
                        cell.isGold -> "★"
                        cell.bombTurns != null -> "💣"
                        cell.iceHits > 0 -> "❄"
                        cell.hasGem -> "♦"
                        else -> ""
                      }
                    Box(
                      modifier =
                        Modifier.weight(1f)
                          .aspectRatio(1f)
                          .clip(RoundedCornerShape(5.dp))
                          .background(cellBg)
                          .clickable { paintWithSymmetry(r, c) },
                      contentAlignment = Alignment.Center,
                    ) {
                      if (symbol.isNotEmpty()) {
                        Text(
                          text = symbol,
                          style = MaterialTheme.typography.labelSmall,
                          color = NightBgTop,
                          textAlign = TextAlign.Center,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Sticky always-visible save bar
        StickyDualScopeFooter(
          personalLabel = "Solo para mí",
          globalLabel = "Guardar Global",
          personalTag = "map_editor_save_personal_button",
          globalTag = "map_editor_save_button",
          onSavePersonal = { saveForScope("PERSONAL") },
          onSaveGlobal = { saveForScope("GLOBAL") },
        )
      }
    }
  }
}

@Composable
fun CustomGameModeDialog(
  initialScope: String,
  customMaps: List<CustomMap>,
  customDifficulties: List<CustomDifficulty>,
  onDismiss: () -> Unit,
  onSaveMode: (CustomGameMode) -> Unit,
) {
  val allDiffs = remember(customDifficulties) { BuiltInDifficultiesCatalog.combine(customDifficulties) }
  var name by remember { mutableStateOf("Modo Turbo") }
  var subtitle by remember { mutableStateOf("Reglas creadas en el Panel de reglas") }
  var accentHex by remember { mutableStateOf("#FF4D5A") }
  var boardSize by remember { mutableIntStateOf(8) }
  var mapId by remember { mutableStateOf("") }
  var difficultyId by remember { mutableStateOf("normal") }
  var gravityEnabled by remember { mutableStateOf(false) }
  var allowRotation by remember { mutableStateOf(true) }
  var bombsEnabled by remember { mutableStateOf(false) }
  var keepCombo by remember { mutableStateOf(false) }
  var autoRescue by remember { mutableStateOf(false) }
  var traySize by remember { mutableIntStateOf(3) }
  var timeLimitSec by remember { mutableIntStateOf(0) }
  var moveLimit by remember { mutableIntStateOf(0) }
  var targetScore by remember { mutableIntStateOf(0) }
  var targetGems by remember { mutableIntStateOf(0) }
  var targetLines by remember { mutableIntStateOf(0) }
  var scoreMult by remember { mutableIntStateOf(1) }
  var coinMult by remember { mutableIntStateOf(1) }
  var pointsPerBlock by remember { mutableIntStateOf(5) }
  var pointsPerLine by remember { mutableIntStateOf(25) }

  fun buildMode(scope: String) =
    CustomGameMode(
      name = name.trim().ifBlank { "Modo Personalizado" },
      subtitle = subtitle.trim().ifBlank { "Creado en Panel de reglas" },
      accentHex = accentHex,
      boardSize = boardSize.toLong(),
      mapId = mapId,
      difficultyId = difficultyId,
      gravityEnabled = gravityEnabled,
      allowRotation = allowRotation,
      bombsEnabled = bombsEnabled,
      keepCombo = keepCombo,
      autoRescue = autoRescue,
      traySize = traySize.toLong(),
      timeLimitSec = timeLimitSec.toLong(),
      moveLimit = moveLimit.toLong(),
      targetScore = targetScore.toLong(),
      targetGems = targetGems.toLong(),
      targetLines = targetLines.toLong(),
      scoreMultiplier = scoreMult.toLong(),
      coinMultiplier = coinMult.toLong(),
      pointsPerBlock = pointsPerBlock.toLong(),
      pointsPerLine = pointsPerLine.toLong(),
      visibilityScope = scope,
    )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(26.dp),
      modifier =
        Modifier.fillMaxWidth(0.95f)
          .fillMaxHeight(0.92f)
          .widthIn(max = 540.dp)
          .border(1.5.dp, RulesCrimson.copy(alpha = 0.75f), RoundedCornerShape(26.dp)),
    ) {
      Column {
        // Pinned Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Crear Modo de Juego",
              style = MaterialTheme.typography.headlineSmall,
              color = TextPrimary,
            )
            Text(
              text = "Configurá todo y guardalo abajo para vos o para todos",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("mode_editor_close_button")) {
            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = TextSecondary)
          }
        }
        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

        // Scrollable Body
        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // 1-Tap Mode Templates
          Text("Plantillas rápidas:", style = MaterialTheme.typography.labelMedium, color = GoldenAmber)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              "BLITZ" to "Blitz Rotación",
              "GRAV" to "Gravedad Caos",
              "BOMB" to "Supervivencia",
              "COMBO" to "Mega Combo x5",
              "ZEN" to "Zen 10×10",
            ).forEach { (tplId, lbl) ->
              FilterChip(
                selected = false,
                onClick = {
                  when (tplId) {
                    "BLITZ" -> {
                      name = "Blitz Rotación"
                      subtitle = "60s a toda velocidad con rotación 90°"
                      accentHex = "#00E5FF"
                      boardSize = 8
                      allowRotation = true
                      gravityEnabled = false
                      bombsEnabled = false
                      keepCombo = true
                      autoRescue = false
                      traySize = 4
                      timeLimitSec = 60
                      moveLimit = 0
                      scoreMult = 2
                    }
                    "GRAV" -> {
                      name = "Gravedad Caos"
                      subtitle = "Tablero 10×10 con cascadas constantes"
                      accentHex = "#9D6BFF"
                      boardSize = 10
                      allowRotation = true
                      gravityEnabled = true
                      bombsEnabled = false
                      keepCombo = false
                      autoRescue = false
                      traySize = 3
                      timeLimitSec = 0
                      scoreMult = 3
                    }
                    "BOMB" -> {
                      name = "Supervivencia Bombas"
                      subtitle = "Desactiva bombas sin parar o explotás"
                      accentHex = "#FF4D5A"
                      boardSize = 8
                      allowRotation = false
                      gravityEnabled = false
                      bombsEnabled = true
                      keepCombo = false
                      autoRescue = false
                      traySize = 3
                      timeLimitSec = 0
                      scoreMult = 4
                      coinMult = 3
                    }
                    "COMBO" -> {
                      name = "Mega Combo x5"
                      subtitle = "Combo infinito y puntos disparados"
                      accentHex = "#FFD54F"
                      boardSize = 8
                      allowRotation = true
                      gravityEnabled = false
                      bombsEnabled = false
                      keepCombo = true
                      autoRescue = true
                      traySize = 4
                      scoreMult = 5
                      pointsPerBlock = 10
                      pointsPerLine = 50
                    }
                    "ZEN" -> {
                      name = "Zen Infinito"
                      subtitle = "Relajado 10×10 con Auto-Rescate y 4 piezas"
                      accentHex = "#4ADE80"
                      boardSize = 10
                      allowRotation = true
                      gravityEnabled = false
                      bombsEnabled = false
                      keepCombo = true
                      autoRescue = true
                      traySize = 4
                      timeLimitSec = 0
                      moveLimit = 0
                      scoreMult = 1
                    }
                  }
                },
                leadingIcon = {
                  Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldenAmber)
                },
                label = { Text(lbl) },
              )
            }
          }

          OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 36) name = it },
            label = { Text("Nombre del modo") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("mode_editor_name_input"),
          )
          OutlinedTextField(
            value = subtitle,
            onValueChange = { if (it.length <= 80) subtitle = it },
            label = { Text("Descripción") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
          )

          // Color picker
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Color:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            ACCENT_HEX_CHOICES.forEach { hex ->
              val col = parseHexColor(hex, RulesCrimson)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                      if (accentHex == hex) 3.dp else 1.dp,
                      if (accentHex == hex) TextPrimary else SurfaceBoardBorder,
                      CircleShape,
                    )
                    .clickable { accentHex = hex },
              )
            }
          }

          // Board Size
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Tablero:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            listOf(6, 7, 8, 9, 10, 11, 12).forEach { sz ->
              FilterChip(
                selected = boardSize == sz,
                onClick = { boardSize = sz },
                label = { Text("${sz}×$sz") },
              )
            }
          }

          // Map selector
          Text("Mapa inicial:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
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
              val cid = cm.mapId.ifBlank { cm.id }
              FilterChip(
                selected = mapId == cid,
                onClick = {
                  mapId = cid
                  boardSize = cm.boardSize.toInt().coerceIn(6, 12)
                },
                label = { Text("${cm.name} (${cm.boardSize}×${cm.boardSize})") },
              )
            }
          }

          // Difficulty selector
          Text("Dificultad:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            allDiffs.forEach { d ->
              FilterChip(
                selected = difficultyId == d.id,
                onClick = { difficultyId = d.id },
                label = { Text(d.name) },
              )
            }
          }

          // Rule toggles
          RulesSwitchRow("Gravedad activa", checked = gravityEnabled, onCheckedChange = { gravityEnabled = it })
          RulesSwitchRow("Permitir rotar piezas (90°)", checked = allowRotation, onCheckedChange = { allowRotation = it })
          RulesSwitchRow("Bombas con temporizador", checked = bombsEnabled, onCheckedChange = { bombsEnabled = it })
          RulesSwitchRow("No perder combo al no limpiar", checked = keepCombo, onCheckedChange = { keepCombo = it })
          RulesSwitchRow("Auto-Rescate (sin Game Over)", checked = autoRescue, onCheckedChange = { autoRescue = it })

          RulesSliderRow("Piezas en bandeja", "$traySize piezas", traySize.toFloat(), 2f..4f, steps = 1) {
            traySize = it.roundToInt()
          }
          RulesSliderRow("Límite de tiempo", if (timeLimitSec == 0) "Sin límite" else "${timeLimitSec}s", timeLimitSec.toFloat(), 0f..300f, steps = 19) {
            timeLimitSec = (it.roundToInt() / 15) * 15
          }
          RulesSliderRow("Límite de jugadas", if (moveLimit == 0) "Infinitas" else "$moveLimit", moveLimit.toFloat(), 0f..60f, steps = 11) {
            moveLimit = (it.roundToInt() / 5) * 5
          }
          RulesSliderRow("Meta de puntos (opcional)", if (targetScore == 0) "Sin fin" else "$targetScore pts", targetScore.toFloat(), 0f..5000f, steps = 19) {
            targetScore = (it.roundToInt() / 250) * 250
          }
          RulesSliderRow("Meta de gemas (opcional)", if (targetGems == 0) "Sin gemas" else "$targetGems gemas", targetGems.toFloat(), 0f..20f, steps = 19) {
            targetGems = it.roundToInt()
          }
          RulesSliderRow("Meta de líneas (opcional)", if (targetLines == 0) "Sin fin" else "$targetLines", targetLines.toFloat(), 0f..40f, steps = 7) {
            targetLines = (it.roundToInt() / 5) * 5
          }
          RulesSliderRow("Multiplicador de puntos", "×$scoreMult", scoreMult.toFloat(), 1f..10f, steps = 8) {
            scoreMult = it.roundToInt()
          }
          RulesSliderRow("Multiplicador de monedas", "×$coinMult", coinMult.toFloat(), 1f..10f, steps = 8) {
            coinMult = it.roundToInt()
          }
          RulesSliderRow("Puntos por bloque", "$pointsPerBlock", pointsPerBlock.toFloat(), 1f..50f) {
            pointsPerBlock = it.roundToInt()
          }
          RulesSliderRow("Puntos por línea", "$pointsPerLine", pointsPerLine.toFloat(), 5f..250f) {
            pointsPerLine = it.roundToInt()
          }
        }

        // Sticky always-visible footer — impossible to miss or clip!
        StickyDualScopeFooter(
          personalLabel = "Crear Solo para mí",
          globalLabel = "Crear Global",
          personalTag = "mode_editor_save_personal_button",
          globalTag = "mode_editor_save_button",
          onSavePersonal = { onSaveMode(buildMode("PERSONAL")) },
          onSaveGlobal = { onSaveMode(buildMode("GLOBAL")) },
        )
      }
    }
  }
}

@Composable
fun CustomDifficultyDialog(
  initialScope: String,
  onDismiss: () -> Unit,
  onSaveDifficulty: (CustomDifficulty) -> Unit,
) {
  var name by remember { mutableStateOf("Extremo Pro") }
  var subtitle by remember { mutableStateOf("Desafío personalizado") }
  var accentHex by remember { mutableStateOf("#FF4D5A") }
  var smartFit by remember { mutableIntStateOf(40) }
  var scoreMult by remember { mutableIntStateOf(2) }
  var coinMult by remember { mutableIntStateOf(2) }
  var maxPieceDim by remember { mutableIntStateOf(10) }
  var trashBlocks by remember { mutableIntStateOf(8) }
  var bombTurns by remember { mutableIntStateOf(0) }
  var gravityEnabled by remember { mutableStateOf(false) }
  var timeLimitSec by remember { mutableIntStateOf(0) }

  fun buildDiff(scope: String) =
    CustomDifficulty(
      name = name.trim().ifBlank { "Dificultad Propia" },
      subtitle = subtitle.trim().ifBlank { "Creada en Panel de reglas" },
      accentHex = accentHex,
      smartFitPercent = smartFit.toLong(),
      scoreMultiplier = scoreMult.toLong(),
      coinMultiplier = coinMult.toLong(),
      maxPieceDim = maxPieceDim.toLong(),
      startingTrashBlocks = trashBlocks.toLong(),
      bombTurns = bombTurns.toLong(),
      gravityEnabled = gravityEnabled,
      timeLimitSec = timeLimitSec.toLong(),
      visibilityScope = scope,
    )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgTop,
      shape = RoundedCornerShape(26.dp),
      modifier =
        Modifier.fillMaxWidth(0.95f)
          .fillMaxHeight(0.90f)
          .widthIn(max = 520.dp)
          .border(1.5.dp, RulesCrimson.copy(alpha = 0.7f), RoundedCornerShape(26.dp)),
    ) {
      Column {
        // Pinned Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Crear Dificultad", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Text("Ajustá dificultad y guardala abajo", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = TextSecondary)
          }
        }
        HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))

        // Scrollable Body
        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // 1-Tap Difficulty Templates
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              "CHILL" to "Relajado+",
              "TACTICAL" to "Táctico",
              "CHAOS" to "Caos Gravedad",
              "SUDDEN" to "Muerte Súbita",
            ).forEach { (id, lbl) ->
              FilterChip(
                selected = false,
                onClick = {
                  when (id) {
                    "CHILL" -> {
                      name = "Relajado+"
                      subtitle = "Piezas chicas, ayuda 100% y sin bombas"
                      accentHex = "#4ADE80"
                      smartFit = 100
                      maxPieceDim = 3
                      trashBlocks = 0
                      bombTurns = 0
                      gravityEnabled = false
                      timeLimitSec = 0
                      scoreMult = 1
                      coinMult = 2
                    }
                    "TACTICAL" -> {
                      name = "Táctico Pro"
                      subtitle = "Tablero semi-lleno y puntos ×3"
                      accentHex = "#00E5FF"
                      smartFit = 55
                      maxPieceDim = 5
                      trashBlocks = 12
                      bombTurns = 9
                      gravityEnabled = false
                      timeLimitSec = 0
                      scoreMult = 3
                      coinMult = 2
                    }
                    "CHAOS" -> {
                      name = "Caos Gravedad"
                      subtitle = "Gravedad + 16 bloques iniciales + ×4 pts"
                      accentHex = "#9D6BFF"
                      smartFit = 35
                      maxPieceDim = 7
                      trashBlocks = 16
                      bombTurns = 7
                      gravityEnabled = true
                      timeLimitSec = 0
                      scoreMult = 4
                      coinMult = 3
                    }
                    "SUDDEN" -> {
                      name = "Muerte Súbita"
                      subtitle = "45s, bombas rápidas y ×8 puntos"
                      accentHex = "#FF4D5A"
                      smartFit = 10
                      maxPieceDim = 7
                      trashBlocks = 18
                      bombTurns = 5
                      gravityEnabled = false
                      timeLimitSec = 45
                      scoreMult = 8
                      coinMult = 5
                    }
                  }
                },
                label = { Text(lbl) },
              )
            }
          }

          OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 32) name = it },
            label = { Text("Nombre de dificultad") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("difficulty_editor_name_input"),
          )
          OutlinedTextField(
            value = subtitle,
            onValueChange = { if (it.length <= 70) subtitle = it },
            label = { Text("Descripción") },
            singleLine = true,
            colors = rulesTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Color:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            ACCENT_HEX_CHOICES.forEach { hex ->
              val col = parseHexColor(hex, GoldenAmber)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                      if (accentHex == hex) 3.dp else 1.dp,
                      if (accentHex == hex) TextPrimary else SurfaceBoardBorder,
                      CircleShape,
                    )
                    .clickable { accentHex = hex },
              )
            }
          }

          RulesSliderRow("Ayuda de piezas encajables", "$smartFit%", smartFit.toFloat(), 0f..100f, steps = 19) {
            smartFit = (it.roundToInt() / 5) * 5
          }
          RulesSliderRow("Bloques iniciales al azar", "$trashBlocks bloques", trashBlocks.toFloat(), 0f..24f) {
            trashBlocks = it.roundToInt()
          }
          RulesSliderRow("Tamaño máx. de pieza", "$maxPieceDim×$maxPieceDim", maxPieceDim.toFloat(), 2f..10f, steps = 7) {
            maxPieceDim = it.roundToInt()
          }
          RulesSliderRow("Bombas (turnos para explotar)", if (bombTurns == 0) "Desactivadas" else "$bombTurns turnos", bombTurns.toFloat(), 0f..15f) {
            bombTurns = it.roundToInt()
          }
          RulesSliderRow("Tiempo límite (opcional)", if (timeLimitSec == 0) "Sin límite" else "${timeLimitSec}s", timeLimitSec.toFloat(), 0f..300f, steps = 19) {
            timeLimitSec = (it.roundToInt() / 15) * 15
          }
          RulesSliderRow("Multiplicador de puntos", "×$scoreMult", scoreMult.toFloat(), 1f..10f, steps = 8) {
            scoreMult = it.roundToInt()
          }
          RulesSliderRow("Multiplicador de monedas", "×$coinMult", coinMult.toFloat(), 1f..10f, steps = 8) {
            coinMult = it.roundToInt()
          }
          RulesSwitchRow("Activar Gravedad en esta dificultad", checked = gravityEnabled, onCheckedChange = { gravityEnabled = it })
        }

        // Sticky always-visible save bar
        StickyDualScopeFooter(
          personalLabel = "Solo para mí",
          globalLabel = "Crear Global",
          personalTag = "difficulty_editor_save_personal_button",
          globalTag = "difficulty_editor_save_button",
          onSavePersonal = { onSaveDifficulty(buildDiff("PERSONAL")) },
          onSaveGlobal = { onSaveDifficulty(buildDiff("GLOBAL")) },
        )
      }
    }
  }
}

@Composable
internal fun rulesTextFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RulesCrimsonBright,
    unfocusedBorderColor = SurfaceBoardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = RulesCrimsonBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = RulesCrimsonBright,
  )
