package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CustomPiece
import com.example.game.ActiveBlockSkin
import com.example.game.BlockShape
import com.example.game.CustomPieceCodec
import com.example.ui.game.drawGlossyCell
import com.example.ui.theme.BlockPalettes
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CellEmpty
import com.example.ui.theme.CellEmptyBorder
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

@Composable
fun PieceEditorScreen(
  onPublishPiece: (
    name: String,
    colorIndex: Int,
    scale: Int,
    rows: Int,
    cols: Int,
    cellsData: String,
    includeInNormalPool: Boolean,
  ) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var pieceName by remember { mutableStateOf("") }
  var gridSize by remember { mutableIntStateOf(5) }
  var scale by remember { mutableIntStateOf(1) }
  var selectedColorIndex by remember { mutableIntStateOf(2) }
  var includeInNormalPool by remember { mutableStateOf(true) }
  var paintModeAdd by remember { mutableStateOf(true) }
  var symmetryMode by remember { mutableIntStateOf(0) } // 0=Off, 1=H, 2=V, 3=4-Way
  var paintedCells by remember {
    mutableStateOf(setOf(1 to 2, 2 to 1, 2 to 2, 2 to 3, 3 to 2))
  }
  val undoStack = remember { mutableStateListOf<Set<Pair<Int, Int>>>() }
  val redoStack = remember { mutableStateListOf<Set<Pair<Int, Int>>>() }
  var localError by remember { mutableStateOf<String?>(null) }

  fun updateCells(next: Set<Pair<Int, Int>>) {
    if (next == paintedCells) return
    if (undoStack.size >= 25) undoStack.removeAt(0)
    undoStack.add(paintedCells)
    redoStack.clear()
    paintedCells = next
  }

  fun symmetricTargets(r: Int, c: Int): Set<Pair<Int, Int>> =
    buildSet {
      add(r to c)
      val mr = gridSize - 1 - r
      val mc = gridSize - 1 - c
      when (symmetryMode) {
        1 -> add(r to mc)
        2 -> add(mr to c)
        3 -> {
          add(r to mc)
          add(mr to c)
          add(mr to mc)
        }
      }
    }

  val encodedPreview =
    remember(paintedCells, scale) {
      CustomPieceCodec.buildScaledOffsets(paintedCells, scale)
    }

  val previewShape =
    remember(encodedPreview, selectedColorIndex, pieceName) {
      BlockShape(
        id = "preview_custom",
        offsets = encodedPreview.offsets,
        colorIndex = selectedColorIndex,
        displayName = pieceName.ifBlank { "Vista previa" },
      )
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
          .widthIn(max = 640.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("piece_editor_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.game_back),
            tint = TextPrimary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.piece_editor_title),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          Text(
            text = "Dibuja tu forma, elige tamaño y escala",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      if (localError != null) {
        Surface(
          color = CoralFlame.copy(alpha = 0.2f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().border(1.dp, CoralFlame, RoundedCornerShape(12.dp)),
        ) {
          Text(
            text = localError!!,
            style = MaterialTheme.typography.bodySmall,
            color = CoralFlame,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      // Name & Color card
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
            value = pieceName,
            onValueChange = {
              pieceName = it.take(40)
              localError = null
            },
            label = { Text("Nombre de la pieza (ej: Cruz Gigante)") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("piece_editor_name_input"),
          )

          Text(
            text = "Color del bloque",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BlockPalettes.indices.forEach { idx ->
              val palette = BlockPalettes[idx]
              val selected = idx == selectedColorIndex
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.base)
                    .border(
                      width = if (selected) 3.dp else 1.dp,
                      color = if (selected) TextPrimary else SurfaceBoardBorder,
                      shape = CircleShape,
                    )
                    .clickable { selectedColorIndex = idx }
                    .testTag("piece_color_$idx"),
              )
            }
          }
        }
      }

      // Size & Scale selector card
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
            text = "Tamaño de la cuadrícula (${gridSize}×${gridSize})",
            style = MaterialTheme.typography.titleSmall,
            color = ElectricCyan,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(2, 3, 4, 5, 6, 7, 8, 9, 10).forEach { dim ->
              val selected = gridSize == dim
              Surface(
                color = if (selected) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      gridSize = dim
                      paintedCells =
                        paintedCells.filter { (r, c) -> r < dim && c < dim }.toSet()
                    }
                    .testTag("piece_grid_size_$dim"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(
                    text = "${dim}×${dim}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }

          Text(
            text = "Escala multiplicadora",
            style = MaterialTheme.typography.titleSmall,
            color = GoldenAmber,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              1 to "×1 Normal",
              2 to "×2 Doble",
              3 to "×3 Triple",
            ).forEach { (sc, label) ->
              val selected = scale == sc
              Surface(
                color = if (selected) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { scale = sc }
                    .testTag("piece_scale_$sc"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }

          if (encodedPreview.wasClamped) {
            Text(
              text = "Nota: al escalar se ajustó automáticamente al máximo de 10×10 para que encaje en el tablero.",
              style = MaterialTheme.typography.bodySmall,
              color = GoldenAmber,
            )
          }
        }
      }

      // Interactive Paint Canvas + Tools
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = if (paintModeAdd) EmeraldMint else CardGlassElevated,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { paintModeAdd = true },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "Pintar",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (paintModeAdd) NightBgTop else TextPrimary,
                )
              }
            }
            Surface(
              color = if (!paintModeAdd) CoralFlame else CardGlassElevated,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { paintModeAdd = false },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "Borrar",
                  style = MaterialTheme.typography.labelLarge,
                  color = TextPrimary,
                )
              }
            }
          }

          // Symmetry + Undo/Redo toolbar
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(0 to "Normal", 1 to "Espejo ↔", 2 to "Espejo ↕", 3 to "4 Lados ✦").forEach { (id, lbl) ->
              val sel = symmetryMode == id
              Surface(
                color = if (sel) RoyalViolet else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp).clip(RoundedCornerShape(10.dp)).clickable { symmetryMode = id },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                  Text(lbl, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
              }
            }
            IconButton(
              onClick = {
                if (undoStack.isNotEmpty()) {
                  redoStack.add(paintedCells)
                  paintedCells = undoStack.removeAt(undoStack.lastIndex)
                }
              },
              enabled = undoStack.isNotEmpty(),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Deshacer", tint = if (undoStack.isNotEmpty()) GoldenAmber else TextMuted)
            }
            IconButton(
              onClick = {
                if (redoStack.isNotEmpty()) {
                  undoStack.add(paintedCells)
                  paintedCells = redoStack.removeAt(redoStack.lastIndex)
                }
              },
              enabled = redoStack.isNotEmpty(),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Rehacer", tint = if (redoStack.isNotEmpty()) ElectricCyan else TextMuted)
            }
          }

          EditablePieceCanvas(
            gridSize = gridSize,
            paintedCells = paintedCells,
            colorIndex = selectedColorIndex,
            onTapCell = { r, c ->
              val targets = symmetricTargets(r, c)
              val next =
                if ((r to c) in paintedCells) paintedCells - targets else paintedCells + targets
              updateCells(next)
            },
            onDragCell = { r, c ->
              val targets = symmetricTargets(r, c)
              val next = if (paintModeAdd) paintedCells + targets else paintedCells - targets
              if (next != paintedCells) paintedCells = next
            },
            modifier = Modifier.fillMaxWidth().widthIn(max = 310.dp),
          )

          // Rotate / Flip / Invert / Random / Clear controls
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                if (paintedCells.isNotEmpty()) {
                  updateCells(
                    paintedCells
                      .map { (r, c) -> c to (gridSize - 1 - r) }
                      .filter { (r, c) -> r in 0 until gridSize && c in 0 until gridSize }
                      .toSet()
                  )
                }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Rotar", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                if (paintedCells.isNotEmpty()) {
                  updateCells(
                    paintedCells
                      .map { (r, c) -> r to (gridSize - 1 - c) }
                      .filter { (r, c) -> r in 0 until gridSize && c in 0 until gridSize }
                      .toSet()
                  )
                }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Espejo", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                val inverted = buildSet {
                  for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                      if ((r to c) !in paintedCells) add(r to c)
                    }
                  }
                }
                updateCells(inverted)
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Icon(Icons.Rounded.InvertColors, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Invertir", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
            }
            OutlinedButton(
              onClick = {
                // Generate a fun random connected polyomino
                val rng = kotlin.random.Random
                val count = rng.nextInt(4, (gridSize * 2).coerceAtLeast(6))
                val cells = mutableSetOf(gridSize / 2 to gridSize / 2)
                var guard = 0
                while (cells.size < count && guard < 80) {
                  guard++
                  val (br, bc) = cells.random(rng)
                  val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                  val (dr, dc) = dirs.random(rng)
                  val nr = br + dr
                  val nc = bc + dc
                  if (nr in 0 until gridSize && nc in 0 until gridSize) cells.add(nr to nc)
                }
                updateCells(cells)
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp).testTag("piece_random_button"),
            ) {
              Icon(Icons.Rounded.Casino, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Aleatorio", style = MaterialTheme.typography.labelMedium, color = GoldenAmber)
            }
            OutlinedButton(
              onClick = { updateCells(emptySet()) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Limpiar", style = MaterialTheme.typography.labelMedium, color = CoralFlame)
            }
          }

          // Quick Presets (built-in + extra pro shapes)
          val extraPresets = remember {
            listOf(
              "Corona" to setOf(0 to 0, 0 to 2, 0 to 4, 1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4, 2 to 0, 2 to 1, 2 to 2, 2 to 3, 2 to 4),
              "Anillo" to setOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 2, 2 to 0, 2 to 1, 2 to 2),
              "Flecha" to setOf(0 to 2, 1 to 1, 1 to 2, 1 to 3, 2 to 0, 2 to 2, 2 to 4, 3 to 2),
              "Escalera" to setOf(0 to 0, 1 to 0, 1 to 1, 2 to 1, 2 to 2, 3 to 2, 3 to 3),
              "Rayo" to setOf(0 to 1, 0 to 2, 1 to 1, 2 to 0, 2 to 1, 3 to 0),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            (CustomPieceCodec.presets + extraPresets).forEach { (presetLabel, presetCells) ->
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, RoyalViolet.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable {
                      val neededDim =
                        (maxOf(
                          presetCells.maxOfOrNull { it.first } ?: 0,
                          presetCells.maxOfOrNull { it.second } ?: 0,
                        ) + 1).coerceIn(2, 10)
                      if (gridSize < neededDim) gridSize = neededDim
                      updateCells(presetCells)
                    },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoyalViolet, modifier = Modifier.size(14.dp))
                  Text(presetLabel, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
              }
            }
          }
        }
      }

      // Live Final Preview + Pool Toggle
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            MiniCustomPiecePreview(
              shape = previewShape,
              modifier = Modifier.size(78.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Resultado final en el tablero",
                style = MaterialTheme.typography.titleSmall,
                color = ElectricCyan,
              )
              Text(
                text = "Tamaño: ${encodedPreview.rows}×${encodedPreview.cols} · Escala ×$scale · ${encodedPreview.offsets.size} bloques",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
              )
              val maxDimFinal = maxOf(encodedPreview.rows, encodedPreview.cols)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(6, 8, 10, 12).forEach { bSize ->
                  val fits = maxDimFinal <= bSize
                  Surface(
                    color = if (fits) EmeraldMint.copy(alpha = 0.2f) else CoralFlame.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                  ) {
                    Text(
                      text = "${bSize}×$bSize ${if (fits) "✓" else "✗"}",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (fits) EmeraldMint else CoralFlame,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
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
                text = "Incluir en partidas normales",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Text(
                text = "Si está activo, puede salir automáticamente en partidas.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = includeInNormalPool,
              onCheckedChange = { includeInNormalPool = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = EmeraldMint),
            )
          }
        }
      }

      // Publish button
      Button(
        onClick = {
          val cleanName = pieceName.trim()
          if (cleanName.isEmpty()) {
            localError = "Escribe un nombre para tu pieza."
            return@Button
          }
          if (paintedCells.isEmpty()) {
            localError = "Pinta al menos 1 cuadro en la cuadrícula."
            return@Button
          }
          val encoded = CustomPieceCodec.buildScaledOffsets(paintedCells, scale)
          localError = null
          onPublishPiece(
            cleanName,
            selectedColorIndex,
            scale,
            encoded.rows,
            encoded.cols,
            encoded.cellsData,
            includeInNormalPool,
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("piece_editor_publish_button"),
      ) {
        Icon(Icons.Rounded.CloudUpload, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.piece_editor_publish),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun EditablePieceCanvas(
  gridSize: Int,
  paintedCells: Set<Pair<Int, Int>>,
  colorIndex: Int,
  onTapCell: (Int, Int) -> Unit,
  onDragCell: (Int, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .background(SurfaceBoard, RoundedCornerShape(18.dp))
        .border(2.dp, SurfaceBoardBorder, RoundedCornerShape(18.dp))
        .padding(8.dp)
        .pointerInput(gridSize, onTapCell) {
          detectTapGestures { pos ->
            val col = ((pos.x / size.width.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            val row = ((pos.y / size.height.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            onTapCell(row, col)
          }
        }
        .pointerInput(gridSize, onDragCell) {
          detectDragGestures { change, _ ->
            change.consume()
            val pos = change.position
            val col = ((pos.x / size.width.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            val row = ((pos.y / size.height.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            onDragCell(row, col)
          }
        }
        .testTag("piece_editor_canvas"),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val gap = size.width * 0.025f
      val cellSize = (size.width - gap * (gridSize - 1)) / gridSize
      val corner = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
      for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
          val topLeft = Offset(c * (cellSize + gap), r * (cellSize + gap))
          drawRoundRect(
            color = CellEmpty,
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = corner,
          )
          drawRoundRect(
            color = CellEmptyBorder.copy(alpha = 0.65f),
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx()),
          )
          if ((r to c) in paintedCells) {
            drawGlossyCell(
              topLeft = topLeft,
              cellSize = cellSize,
              colorIndex = colorIndex,
              hasGem = false,
              activeSkin = ActiveBlockSkin.Classic,
            )
          }
        }
      }
    }
  }
}

@Composable
fun MiniCustomPiecePreview(
  shape: BlockShape,
  modifier: Modifier = Modifier,
) {
  val dim = maxOf(shape.rows, shape.cols).coerceAtLeast(1)
  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .background(SurfaceBoard, RoundedCornerShape(12.dp))
        .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(12.dp))
        .padding(6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val gap = size.width * 0.04f
      val cellSize = (size.width - gap * (dim - 1)) / dim
      val startX = (size.width - (shape.cols * cellSize + (shape.cols - 1) * gap)) / 2f
      val startY = (size.height - (shape.rows * cellSize + (shape.rows - 1) * gap)) / 2f
      for (off in shape.offsets) {
        val topLeft = Offset(startX + off.col * (cellSize + gap), startY + off.row * (cellSize + gap))
        drawGlossyCell(
          topLeft = topLeft,
          cellSize = cellSize,
          colorIndex = shape.colorIndex,
          hasGem = false,
          activeSkin = ActiveBlockSkin.Classic,
        )
      }
    }
  }
}

@Composable
fun ManageCustomPiecesDialog(
  customPieces: List<CustomPiece>,
  onDeletePiece: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgBottom,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth(0.94f)
          .widthIn(max = 520.dp)
          .border(1.5.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.manage_pieces_title),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.admin_close_dialog), color = ElectricCyan)
          }
        }

        if (customPieces.isEmpty()) {
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Todavía no has creado ninguna pieza personalizada. Toca 'Crear pieza' para diseñar tu primera forma y escala.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .height(400.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            customPieces.forEach { piece ->
              val shape = remember(piece) { CustomPieceCodec.toBlockShape(piece) }
              val pid = piece.pieceId.ifBlank { piece.id }
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(16.dp)),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  MiniCustomPiecePreview(
                    shape = shape,
                    modifier = Modifier.size(56.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = piece.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${piece.rows}×${piece.cols} · Escala ×${piece.scale} · ${shape.cellCount} bloques",
                      style = MaterialTheme.typography.bodySmall,
                      color = ElectricCyan,
                    )
                    Text(
                      text = if (piece.includeInNormalPool) "Activa en partidas normales" else "Solo selector de Admin",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (piece.includeInNormalPool) EmeraldMint else TextMuted,
                    )
                  }
                  IconButton(
                    onClick = { onDeletePiece(pid) },
                    modifier = Modifier.testTag("delete_custom_piece_$pid"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = "Eliminar pieza",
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
  }
}
