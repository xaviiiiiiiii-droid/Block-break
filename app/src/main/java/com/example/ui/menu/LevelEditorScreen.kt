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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CustomLevel
import com.example.game.ActiveBlockSkin
import com.example.game.BoardCell
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailsCatalog
import com.example.game.CustomLevelCodec
import com.example.game.CustomLevelGoalTemplate
import com.example.game.CustomLevelMode
import com.example.game.TilemapBrush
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

private enum class EditorSymmetry(val label: String) {
  NONE("Normal"),
  H("Espejo ↔"),
  V("Espejo ↕"),
  QUAD("4 Lados ✦"),
}

@Composable
fun LevelEditorScreen(
  onPublishLevel: (
    name: String,
    subtitle: String,
    mode: String,
    boardSize: Int,
    goalType: String,
    goalTarget: Int,
    timeLimitSec: Int,
    moveLimit: Int,
    rewardCoins: Int,
    rewardChest: Boolean,
    rewardSkinId: String,
    rewardCosmeticKind: String,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    tilemapData: String,
    placementCategory: String,
    unlockAfterLevel: Int,
  ) -> Unit,
  onTestPlayLevel: ((CustomLevel) -> Unit)? = null,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var levelName by remember { mutableStateOf("") }
  var levelSubtitle by remember { mutableStateOf("") }
  var selectedMode by remember { mutableStateOf(CustomLevelMode.CLASSIC) }
  var selectedGoal by remember { mutableStateOf(CustomLevelGoalTemplate.GEMS) }
  var goalTargetInput by remember { mutableStateOf("6") }
  var timeLimitInput by remember { mutableStateOf("0") }
  var moveLimitInput by remember { mutableStateOf("0") }
  var rewardCoinsInput by remember { mutableStateOf("200") }
  var rewardChest by remember { mutableStateOf(false) }
  var selectedRewardCosmetic by remember { mutableStateOf<Triple<String, String, String>?>(null) } // id, kind, label
  var isLimitedTime by remember { mutableStateOf(false) }
  var selectedDurationHours by remember { mutableIntStateOf(24) }
  var placementCategory by remember { mutableStateOf("CUSTOM") }
  var unlockAfterLevel by remember { mutableIntStateOf(0) }

  var selectedBrush by remember { mutableStateOf(TilemapBrush.GEM) }
  var selectedColorIndex by remember { mutableIntStateOf(2) }
  var selectedBombTurns by remember { mutableIntStateOf(7) }
  var floodFillMode by remember { mutableStateOf(false) }
  var editorSymmetry by remember { mutableStateOf(EditorSymmetry.NONE) }
  var localError by remember { mutableStateOf<String?>(null) }

  var board by remember {
    mutableStateOf(
      CustomLevelCodec.generateTemplateBoard(
        template = CustomLevelGoalTemplate.GEMS,
        boardSize = CustomLevelMode.CLASSIC.defaultBoardSize,
      )
    )
  }
  val undoStack = remember { mutableStateListOf<List<List<BoardCell>>>() }
  val redoStack = remember { mutableStateListOf<List<List<BoardCell>>>() }

  fun commitBoardChange(newBoard: List<List<BoardCell>>) {
    if (newBoard == board) return
    if (undoStack.size >= 25) undoStack.removeAt(0)
    undoStack.add(board)
    redoStack.clear()
    board = newBoard
    localError = null
    val nextCounts = CustomLevelCodec.countObjects(newBoard)
    when (selectedGoal) {
      CustomLevelGoalTemplate.GEMS -> if (nextCounts.gems > 0) goalTargetInput = nextCounts.gems.toString()
      CustomLevelGoalTemplate.BOMBS -> if (nextCounts.bombs > 0) goalTargetInput = nextCounts.bombs.toString()
      CustomLevelGoalTemplate.ICE -> if (nextCounts.ice > 0) goalTargetInput = nextCounts.ice.toString()
      else -> Unit
    }
  }

  val counts = remember(board) { CustomLevelCodec.countObjects(board) }

  val cosmeticOptions =
    remember {
      buildList {
        BuiltInSkinsCatalog.all.filter { it.id != "classic" }.forEach {
          add(Triple(it.id, "SKIN", "Skin: ${it.name}"))
        }
        BuiltInEffectsCatalog.all.filter { it.id != "fx_classic" }.forEach {
          add(Triple(it.id, "EFFECT", "Explosión: ${it.name}"))
        }
        BuiltInTrailsCatalog.all.filter { it.id != "trail_none" }.forEach {
          add(Triple(it.id, "TRAIL", "Estela: ${it.name}"))
        }
        BuiltInBackgroundsCatalog.all.filter { it.id != "bg_classic" }.forEach {
          add(Triple(it.id, "BACKGROUND", "Fondo: ${it.name}"))
        }
      }
    }

  fun currentBrushCell(): BoardCell =
    when (selectedBrush) {
      TilemapBrush.ERASER -> BoardCell()
      TilemapBrush.BLOCK -> BoardCell(colorIndex = selectedColorIndex)
      TilemapBrush.GEM -> BoardCell(colorIndex = selectedColorIndex, hasGem = true)
      TilemapBrush.BOMB -> BoardCell(colorIndex = 0, bombTurns = selectedBombTurns)
      TilemapBrush.ICE -> BoardCell(colorIndex = 1, iceHits = 1)
      TilemapBrush.STONE -> BoardCell(colorIndex = 0, isStone = true)
      TilemapBrush.GOLD -> BoardCell(colorIndex = 5, isGold = true)
    }

  fun paintCell(r: Int, c: Int) {
    if (r !in board.indices || c !in board[r].indices) return
    val newCell = currentBrushCell()
    val s = board.size
    if (floodFillMode) {
      val target = board[r][c]
      if (target == newCell) return
      val mutable = board.map { it.toMutableList() }
      val queue = ArrayDeque<Pair<Int, Int>>()
      queue.add(r to c)
      val visited = mutableSetOf(r to c)
      while (queue.isNotEmpty()) {
        val (cr, cc) = queue.removeFirst()
        mutable[cr][cc] = newCell
        val neighbors = listOf(cr - 1 to cc, cr + 1 to cc, cr to cc - 1, cr to cc + 1)
        for (n in neighbors) {
          if (n.first in 0 until s && n.second in 0 until s && n !in visited && mutable[n.first][n.second] == target) {
            visited.add(n)
            queue.add(n)
          }
        }
      }
      commitBoardChange(mutable.map { it.toList() })
      return
    }

    val targets =
      buildSet {
        add(r to c)
        val mr = s - 1 - r
        val mc = s - 1 - c
        when (editorSymmetry) {
          EditorSymmetry.NONE -> Unit
          EditorSymmetry.H -> add(r to mc)
          EditorSymmetry.V -> add(mr to c)
          EditorSymmetry.QUAD -> {
            add(r to mc)
            add(mr to c)
            add(mr to mc)
          }
        }
      }
    if (targets.all { (tr, tc) -> board[tr][tc] == newCell }) return
    val updated =
      board.mapIndexed { rowIdx, row ->
        row.mapIndexed { colIdx, cell -> if ((rowIdx to colIdx) in targets) newCell else cell }
      }
    commitBoardChange(updated)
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
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("level_editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.GridOn,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(24.dp),
          )
          Text(
            text = stringResource(R.string.level_editor_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = selectedMode.accentColor.copy(alpha = 0.2f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "${board.size}×${board.size}",
            style = MaterialTheme.typography.labelLarge,
            color = selectedMode.accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      if (localError != null) {
        Surface(
          color = CoralFlame.copy(alpha = 0.2f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().border(1.dp, CoralFlame, RoundedCornerShape(14.dp)),
        ) {
          Text(
            text = localError.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = CoralFlame,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      // 1. Name & Subtitle
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "1. Nombre del nivel",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          OutlinedTextField(
            value = levelName,
            onValueChange = {
              levelName = it.take(50)
              localError = null
            },
            placeholder = { Text("Ej: Fortaleza de Gemas Heladas") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("level_editor_name_input"),
          )
          OutlinedTextField(
            value = levelSubtitle,
            onValueChange = { levelSubtitle = it.take(120) },
            placeholder = { Text("Descripción opcional (ej: ¡Rompe el hielo antes del tiempo!)") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("level_editor_subtitle_input"),
          )
        }
      }

      // 2. Level Gameplay Mode
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, selectedMode.accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "2. Modo de juego del nivel",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CustomLevelMode.entries.forEach { mode ->
              val sel = selectedMode == mode
              Surface(
                color = if (sel) mode.accentColor else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      selectedMode = mode
                      board = CustomLevelCodec.resizeBoard(board, mode.defaultBoardSize)
                    }
                    .testTag("level_mode_${mode.id}"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(
                    text = mode.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }
          Text(
            text = selectedMode.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Text(
            text = "Tamaño del mapa (hasta 12×12)",
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(6, 8, 10, 12).forEach { sz ->
              val sel = board.size == sz
              Surface(
                color = if (sel) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      if (board.size != sz) {
                        commitBoardChange(CustomLevelCodec.resizeBoard(board, sz))
                      }
                    }
                    .testTag("level_board_size_$sz"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(
                    text = "${sz}×$sz",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }
        }
      }

      // 3. Objective Templates
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, selectedGoal.accentColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "3. Plantillas de objetivo",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CustomLevelGoalTemplate.entries.forEach { tpl ->
              val sel = selectedGoal == tpl
              Surface(
                color = if (sel) tpl.accentColor else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      selectedGoal = tpl
                      goalTargetInput = tpl.defaultTarget.toString()
                      when (tpl) {
                        CustomLevelGoalTemplate.GEMS -> selectedBrush = TilemapBrush.GEM
                        CustomLevelGoalTemplate.BOMBS -> {
                          selectedBrush = TilemapBrush.BOMB
                          if (selectedMode == CustomLevelMode.CLASSIC) {
                            selectedMode = CustomLevelMode.BOMBS_MODE
                          }
                        }
                        CustomLevelGoalTemplate.ICE -> selectedBrush = TilemapBrush.ICE
                        else -> Unit
                      }
                    }
                    .testTag("level_goal_${tpl.id}"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(
                    text = tpl.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }
          Text(
            text = selectedGoal.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (selectedGoal != CustomLevelGoalTemplate.CLEAR_ALL) {
              OutlinedTextField(
                value = goalTargetInput,
                onValueChange = { goalTargetInput = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("Meta (${selectedGoal.shortLabel})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedGoal.accentColor,
                    unfocusedBorderColor = SurfaceBoardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                  ),
                modifier = Modifier.weight(1f).testTag("level_goal_target_input"),
              )
            }
            OutlinedButton(
              onClick = {
                val generated =
                  CustomLevelCodec.generateTemplateBoard(
                    template = selectedGoal,
                    boardSize = board.size,
                    bombTurns = selectedBombTurns,
                  )
                board = generated
                val c = CustomLevelCodec.countObjects(generated)
                goalTargetInput =
                  when (selectedGoal) {
                    CustomLevelGoalTemplate.GEMS -> c.gems.coerceAtLeast(1).toString()
                    CustomLevelGoalTemplate.BOMBS -> c.bombs.coerceAtLeast(1).toString()
                    CustomLevelGoalTemplate.ICE -> c.ice.coerceAtLeast(1).toString()
                    CustomLevelGoalTemplate.CLEAR_ALL -> "0"
                    else -> selectedGoal.defaultTarget.toString()
                  }
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(52.dp).testTag("level_apply_template_map_button"),
            ) {
              Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = selectedGoal.accentColor)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Cargar plantilla", style = MaterialTheme.typography.labelLarge, color = selectedGoal.accentColor)
            }
          }
        }
      }

      // 4. Interactive Tilemap Canvas & Object Brushes
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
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
            Text(
              text = "4. Editor Tilemap",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              IconButton(
                onClick = {
                  if (undoStack.isNotEmpty()) {
                    redoStack.add(board)
                    board = undoStack.removeAt(undoStack.lastIndex)
                  }
                },
                enabled = undoStack.isNotEmpty(),
                modifier = Modifier.testTag("tilemap_undo_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Undo,
                  contentDescription = "Deshacer",
                  tint = if (undoStack.isNotEmpty()) GoldenAmber else TextMuted,
                )
              }
              IconButton(
                onClick = {
                  if (redoStack.isNotEmpty()) {
                    undoStack.add(board)
                    board = redoStack.removeAt(redoStack.lastIndex)
                  }
                },
                enabled = redoStack.isNotEmpty(),
                modifier = Modifier.testTag("tilemap_redo_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Redo,
                  contentDescription = "Rehacer",
                  tint = if (redoStack.isNotEmpty()) ElectricCyan else TextMuted,
                )
              }
              IconButton(
                onClick = { commitBoardChange(List(board.size) { List(board.size) { BoardCell() } }) },
                modifier = Modifier.testTag("tilemap_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteSweep,
                  contentDescription = "Limpiar mapa",
                  tint = CoralFlame,
                )
              }
            }
          }

          // Pro tools bar: Bucket Fill + Symmetry + Rotate/Flip + Quick Patterns
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = if (floodFillMode) GoldenAmber else CardGlassElevated,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { floodFillMode = !floodFillMode }
                  .testTag("tilemap_fill_mode_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  Icons.Rounded.FormatColorFill,
                  contentDescription = null,
                  tint = if (floodFillMode) NightBgTop else GoldenAmber,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = if (floodFillMode) "Balde ON" else "Balde",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (floodFillMode) NightBgTop else TextPrimary,
                )
              }
            }
            EditorSymmetry.entries.forEach { sym ->
              val sel = editorSymmetry == sym
              Surface(
                color = if (sel) RoyalViolet else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { editorSymmetry = sym },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Text(sym.label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
              }
            }
          }

          // Transform & Quick Pattern Generators row
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            OutlinedButton(
              onClick = {
                val s = board.size
                commitBoardChange(List(s) { r -> List(s) { c -> board[s - 1 - c][r] } })
              },
              modifier = Modifier.height(44.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Rotar", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                commitBoardChange(board.map { it.reversed() })
              },
              modifier = Modifier.height(44.dp),
            ) {
              Icon(Icons.Rounded.Flip, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Espejo", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                val s = board.size
                commitBoardChange(
                  List(s) { r ->
                    List(s) { c ->
                      if (r == 0 || r == s - 1 || c == 0 || c == s - 1) BoardCell(colorIndex = 0, isStone = true)
                      else board[r][c]
                    }
                  }
                )
              },
              modifier = Modifier.height(44.dp),
            ) {
              Icon(Icons.Rounded.BorderOuter, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Marco", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                val s = board.size
                val mid = s / 2
                commitBoardChange(
                  List(s) { r ->
                    List(s) { c ->
                      if (r == mid || c == mid) BoardCell(colorIndex = 1, iceHits = 1)
                      else if ((r == 0 || r == s - 1) && (c == 0 || c == s - 1)) BoardCell(colorIndex = 2, hasGem = true)
                      else BoardCell()
                    }
                  }
                )
              },
              modifier = Modifier.height(44.dp),
            ) {
              Text("Cruz Hielo", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = {
                val s = board.size
                val rng = kotlin.random.Random
                commitBoardChange(
                  List(s) { _ ->
                    List(s) { _ ->
                      val roll = rng.nextInt(100)
                      when {
                        roll < 15 -> BoardCell(colorIndex = rng.nextInt(BlockPalettes.size))
                        roll < 21 -> BoardCell(colorIndex = rng.nextInt(BlockPalettes.size), hasGem = true)
                        roll < 25 -> BoardCell(colorIndex = 1, iceHits = 1)
                        roll < 28 -> BoardCell(colorIndex = 5, isGold = true)
                        else -> BoardCell()
                      }
                    }
                  }
                )
              },
              modifier = Modifier.height(44.dp).testTag("tilemap_random_button"),
            ) {
              Icon(Icons.Rounded.Casino, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Aleatorio", color = GoldenAmber, style = MaterialTheme.typography.labelMedium)
            }
          }

          // Brush palette
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TilemapBrush.entries.forEach { brush ->
              val sel = selectedBrush == brush
              val brushColor =
                when (brush) {
                  TilemapBrush.BLOCK -> BlockPalettes[selectedColorIndex].base
                  TilemapBrush.GEM -> RoyalViolet
                  TilemapBrush.BOMB -> CoralFlame
                  TilemapBrush.ICE -> Color(0xFF8BF3FF)
                  TilemapBrush.STONE -> Color(0xFF9EA8C7)
                  TilemapBrush.GOLD -> GoldenAmber
                  TilemapBrush.ERASER -> TextSecondary
                }
              Surface(
                color = if (sel) brushColor else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                      width = if (sel) 2.dp else 1.dp,
                      color = if (sel) Color.White else brushColor.copy(alpha = 0.5f),
                      shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { selectedBrush = brush }
                    .testTag("tilemap_brush_${brush.name}"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Text(
                    text = brush.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }

          // Color picker for Block / Gem brushes
          if (selectedBrush == TilemapBrush.BLOCK || selectedBrush == TilemapBrush.GEM) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = "Color:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
              BlockPalettes.forEachIndexed { idx, pal ->
                val sel = selectedColorIndex == idx
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(CircleShape)
                      .clickable { selectedColorIndex = idx }
                      .testTag("tilemap_color_$idx"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.size(if (sel) 30.dp else 24.dp)
                        .clip(CircleShape)
                        .background(pal.base)
                        .border(if (sel) 2.5.dp else 1.dp, if (sel) Color.White else pal.highlight, CircleShape)
                  )
                }
              }
            }
          }

          // Bomb turns selector
          if (selectedBrush == TilemapBrush.BOMB) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = "Turnos bomba:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
              listOf(5, 7, 10, 12).forEach { turns ->
                val sel = selectedBombTurns == turns
                Surface(
                  color = if (sel) CoralFlame else CardGlassElevated,
                  shape = RoundedCornerShape(10.dp),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { selectedBombTurns = turns },
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text("$turns", style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                  }
                }
              }
            }
          }

          // Paintable Tilemap Grid
          EditableTilemapBoard(
            board = board,
            onPaintCell = { r, c -> paintCell(r, c) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          )

          // Live object counts summary
          Text(
            text = "Objetos: ${counts.normalBlocks} bloques · ${counts.gems} gemas · ${counts.bombs} bombas · ${counts.ice} hielo · ${counts.stones} piedra · ${counts.gold} oro",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      // 5. Time Limit & Move Limit
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, GoldenAmber.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Timer, contentDescription = null, tint = GoldenAmber)
            Text(
              text = "5. Tiempo límite y jugadas",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Text(text = "Tiempo límite (segundos)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(0 to "Sin límite", 30 to "30s", 60 to "60s", 90 to "90s", 120 to "120s", 180 to "3 min").forEach { (sec, lbl) ->
              val sel = (timeLimitInput.toIntOrNull() ?: 0) == sec
              Surface(
                color = if (sel) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { timeLimitInput = sec.toString() }
                    .testTag("level_time_$sec"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }
          OutlinedTextField(
            value = timeLimitInput,
            onValueChange = { timeLimitInput = it.filter { ch -> ch.isDigit() }.take(4) },
            label = { Text("Segundos personalizados (0 = sin límite)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldenAmber,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("level_time_custom_input"),
          )

          Text(text = "Límite de movimientos (opcional)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(0 to "Sin límite", 12 to "12", 18 to "18", 25 to "25", 35 to "35").forEach { (mv, lbl) ->
              val sel = (moveLimitInput.toIntOrNull() ?: 0) == mv
              Surface(
                color = if (sel) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { moveLimitInput = mv.toString() },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }
        }
      }

      // 6. Permanent vs Special Limited-Time Level
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, RoyalViolet.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().clickable { isLimitedTime = !isLimitedTime },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "6. Nivel Especial (Tiempo límite)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              Text(
                text =
                  if (isLimitedTime) "Solo estará disponible por tiempo limitado"
                  else "Disponible para siempre en Modo Aventura",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = isLimitedTime,
              onCheckedChange = { isLimitedTime = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = GoldenAmber),
              modifier = Modifier.testTag("level_limited_time_switch"),
            )
          }

          if (isLimitedTime) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(1 to "1 hora", 6 to "6 horas", 24 to "24 horas", 72 to "3 días", 168 to "7 días").forEach { (hrs, lbl) ->
                val sel = selectedDurationHours == hrs
                Surface(
                  color = if (sel) GoldenAmber else CardGlassElevated,
                  shape = RoundedCornerShape(10.dp),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { selectedDurationHours = hrs }
                      .testTag("level_duration_$hrs"),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                  }
                }
              }
            }
          }
        }
      }

      // 7. Win Rewards
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, EmeraldMint.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(imageVector = Icons.Rounded.CardGiftcard, contentDescription = null, tint = EmeraldMint)
            Text(
              text = "7. Recompensas por ganar",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(50, 150, 300, 500, 1000).forEach { coins ->
              val sel = (rewardCoinsInput.toIntOrNull() ?: 0) == coins
              Surface(
                color = if (sel) GoldenAmber else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { rewardCoinsInput = coins.toString() },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text("+$coins 🪙", style = MaterialTheme.typography.labelLarge, color = if (sel) NightBgTop else TextPrimary)
                }
              }
            }
          }
          OutlinedTextField(
            value = rewardCoinsInput,
            onValueChange = { rewardCoinsInput = it.filter { ch -> ch.isDigit() }.take(5) },
            label = { Text("Monedas de recompensa") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldenAmber,
                unfocusedBorderColor = SurfaceBoardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("level_reward_coins_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth().clickable { rewardChest = !rewardChest },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Incluir Cofre garantizado (1ª victoria)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text("Abre un cofre sorpresa al completar el nivel", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Switch(
              checked = rewardChest,
              onCheckedChange = { rewardChest = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = EmeraldMint),
              modifier = Modifier.testTag("level_reward_chest_switch"),
            )
          }

          Text("Premio cosmético opcional (1ª victoria):", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = if (selectedRewardCosmetic == null) ElectricCyan else CardGlassElevated,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { selectedRewardCosmetic = null },
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                Text("Ninguno", style = MaterialTheme.typography.labelLarge, color = if (selectedRewardCosmetic == null) NightBgTop else TextPrimary)
              }
            }
            cosmeticOptions.forEach { option ->
              val sel = selectedRewardCosmetic?.first == option.first
              Surface(
                color = if (sel) RoyalViolet else CardGlassElevated,
                shape = RoundedCornerShape(10.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { selectedRewardCosmetic = option },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Text(option.third, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
              }
            }
          }
        }
      }

      // Placement category selector (Custom / Normal / Adventure + unlock order)
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = stringResource(R.string.level_placement_title),
            style = MaterialTheme.typography.titleMedium,
            color = ElectricCyan,
          )
          Text(
            text = "Elige en qué sección del juego aparecerá este nivel:",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              "CUSTOM" to stringResource(R.string.level_placement_custom),
              "NORMAL" to stringResource(R.string.level_placement_normal),
              "ADVENTURE" to stringResource(R.string.level_placement_adventure),
            ).forEach { (catId, label) ->
              val selected = placementCategory == catId
              Surface(
                color = if (selected) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { placementCategory = catId }
                    .testTag("level_placement_$catId"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NightBgTop else TextPrimary,
                  )
                }
              }
            }
          }

          if (placementCategory == "ADVENTURE") {
            HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.5f))
            Text(
              text = "¿Después de qué nivel se desbloquea?",
              style = MaterialTheme.typography.titleSmall,
              color = GoldenAmber,
            )
            Text(
              text =
                if (unlockAfterLevel == 0) {
                  "0 = Será el PRIMER nivel desbloqueado automáticamente en Aventura."
                } else {
                  "Se desbloqueará justo después de completar el Nivel $unlockAfterLevel."
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              (0..6).forEach { afterNum ->
                val selected = unlockAfterLevel == afterNum
                Surface(
                  color = if (selected) GoldenAmber else CardGlassElevated,
                  shape = RoundedCornerShape(10.dp),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { unlockAfterLevel = afterNum }
                      .testTag("level_unlock_after_$afterNum"),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                    Text(
                      text = if (afterNum == 0) "0 (Primero)" else "Tras Nv. $afterNum",
                      style = MaterialTheme.typography.labelLarge,
                      color = if (selected) NightBgTop else TextPrimary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Test Play + Publish buttons
      if (onTestPlayLevel != null) {
        OutlinedButton(
          onClick = {
            val rawTarget = goalTargetInput.toIntOrNull() ?: selectedGoal.defaultTarget
            val finalTarget =
              when (selectedGoal) {
                CustomLevelGoalTemplate.GEMS -> rawTarget.coerceIn(1, counts.gems.coerceAtLeast(1))
                CustomLevelGoalTemplate.BOMBS -> rawTarget.coerceIn(1, counts.bombs.coerceAtLeast(1))
                CustomLevelGoalTemplate.ICE -> rawTarget.coerceIn(1, counts.ice.coerceAtLeast(1))
                CustomLevelGoalTemplate.CLEAR_ALL -> 0
                CustomLevelGoalTemplate.LINES -> rawTarget.coerceIn(1, 500)
                CustomLevelGoalTemplate.SCORE -> rawTarget.coerceIn(50, 1_000_000)
              }
            onTestPlayLevel(
              CustomLevel(
                id = "draft_test",
                levelId = "draft_test",
                name = levelName.trim().ifBlank { "Prueba de Nivel" },
                subtitle = levelSubtitle.trim().ifBlank { "Modo prueba del editor" },
                mode = selectedMode.id,
                boardSize = board.size.toLong(),
                goalType = selectedGoal.id,
                goalTarget = finalTarget.toLong(),
                timeLimitSec = (timeLimitInput.toIntOrNull() ?: 0).coerceIn(0, 3600).toLong(),
                moveLimit = (moveLimitInput.toIntOrNull() ?: 0).coerceIn(0, 500).toLong(),
                rewardCoins = (rewardCoinsInput.toIntOrNull() ?: 150).coerceIn(0, 50000).toLong(),
                rewardChest = rewardChest,
                tilemapData = CustomLevelCodec.encodeBoard(board),
                placementCategory = placementCategory,
                unlockAfterLevel = unlockAfterLevel.toLong(),
              )
            )
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("level_editor_test_play_button"),
        ) {
          Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, tint = ElectricCyan)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Probar nivel ahora (sin publicar)",
            style = MaterialTheme.typography.titleSmall,
            color = ElectricCyan,
          )
        }
      }

      Button(
        onClick = {
          val cleanName = levelName.trim()
          if (cleanName.isEmpty()) {
            localError = "Escribe un nombre para tu nivel."
            return@Button
          }
          if (selectedGoal == CustomLevelGoalTemplate.GEMS && counts.gems == 0) {
            localError = "Coloca al menos 1 gema en el tilemap (o usa 'Cargar plantilla')."
            return@Button
          }
          if (selectedGoal == CustomLevelGoalTemplate.BOMBS && counts.bombs == 0) {
            localError = "Coloca al menos 1 bomba en el tilemap (o usa 'Cargar plantilla')."
            return@Button
          }
          if (selectedGoal == CustomLevelGoalTemplate.ICE && counts.ice == 0) {
            localError = "Coloca al menos 1 bloque de hielo en el tilemap (o usa 'Cargar plantilla')."
            return@Button
          }
          if (selectedGoal == CustomLevelGoalTemplate.CLEAR_ALL && counts.destructibleCount == 0) {
            localError = "Coloca algunos bloques en el tilemap para poder despejarlo."
            return@Button
          }

          val rawTarget = goalTargetInput.toIntOrNull() ?: selectedGoal.defaultTarget
          val finalTarget =
            when (selectedGoal) {
              CustomLevelGoalTemplate.GEMS -> rawTarget.coerceIn(1, counts.gems)
              CustomLevelGoalTemplate.BOMBS -> rawTarget.coerceIn(1, counts.bombs)
              CustomLevelGoalTemplate.ICE -> rawTarget.coerceIn(1, counts.ice)
              CustomLevelGoalTemplate.CLEAR_ALL -> 0
              CustomLevelGoalTemplate.LINES -> rawTarget.coerceIn(1, 500)
              CustomLevelGoalTemplate.SCORE -> rawTarget.coerceIn(50, 1_000_000)
            }
          val finalTime = (timeLimitInput.toIntOrNull() ?: 0).coerceIn(0, 3600)
          val finalMoves = (moveLimitInput.toIntOrNull() ?: 0).coerceIn(0, 500)
          val finalCoins = (rewardCoinsInput.toIntOrNull() ?: 150).coerceIn(0, 50000)
          val expiresAt =
            if (isLimitedTime) System.currentTimeMillis() + selectedDurationHours * 3_600_000L
            else 0L
          val encoded = CustomLevelCodec.encodeBoard(board)

          localError = null
          onPublishLevel(
            cleanName,
            levelSubtitle.trim(),
            selectedMode.id,
            board.size,
            selectedGoal.id,
            finalTarget,
            finalTime,
            finalMoves,
            finalCoins,
            rewardChest,
            selectedRewardCosmetic?.first.orEmpty(),
            selectedRewardCosmetic?.second.orEmpty(),
            isLimitedTime,
            expiresAt,
            encoded,
            placementCategory,
            if (placementCategory == "ADVENTURE") unlockAfterLevel else 0,
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("level_editor_publish_button"),
      ) {
        Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.level_editor_publish),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun EditableTilemapBoard(
  board: List<List<BoardCell>>,
  onPaintCell: (row: Int, col: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val gridSize = board.size.coerceAtLeast(1)
  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .background(SurfaceBoard, RoundedCornerShape(18.dp))
        .border(2.dp, SurfaceBoardBorder, RoundedCornerShape(18.dp))
        .padding(6.dp)
        .pointerInput(gridSize, onPaintCell) {
          detectTapGestures { pos ->
            val col = ((pos.x / size.width.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            val row = ((pos.y / size.height.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            onPaintCell(row, col)
          }
        }
        .pointerInput(gridSize, onPaintCell) {
          detectDragGestures { change, _ ->
            change.consume()
            val pos = change.position
            val col = ((pos.x / size.width.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            val row = ((pos.y / size.height.coerceAtLeast(1)) * gridSize).toInt().coerceIn(0, gridSize - 1)
            onPaintCell(row, col)
          }
        }
        .testTag("tilemap_editor_canvas"),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val gap = size.width * 0.015f
      val cellSize = (size.width - gap * (gridSize - 1)) / gridSize
      val corner = CornerRadius(cellSize * 0.18f, cellSize * 0.18f)
      for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
          val x = c * (cellSize + gap)
          val y = r * (cellSize + gap)
          val topLeft = Offset(x, y)
          drawRoundRect(
            color = CellEmpty,
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = corner,
          )
          drawRoundRect(
            color = CellEmptyBorder.copy(alpha = 0.6f),
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx()),
          )
          val cell = board[r][c]
          if (cell.isOccupied) {
            drawGlossyCell(
              topLeft = topLeft,
              cellSize = cellSize,
              colorIndex = cell.colorIndex ?: 0,
              hasGem = cell.hasGem,
              bombTurns = cell.bombTurns,
              iceHits = cell.iceHits,
              isStone = cell.isStone,
              isGold = cell.isGold,
              activeSkin = ActiveBlockSkin.Classic,
            )
          }
        }
      }
    }
  }
}

@Composable
fun MiniTilemapPreview(
  tilemapData: String,
  boardSize: Int,
  modifier: Modifier = Modifier,
) {
  val decoded = remember(tilemapData, boardSize) { CustomLevelCodec.decodeBoard(tilemapData, boardSize) }
  val gridSize = decoded.size.coerceAtLeast(1)
  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .background(SurfaceBoard, RoundedCornerShape(10.dp))
        .border(1.dp, SurfaceBoardBorder, RoundedCornerShape(10.dp))
        .padding(3.dp),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val gap = size.width * 0.02f
      val cellSize = (size.width - gap * (gridSize - 1)) / gridSize
      val corner = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
      for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
          val topLeft = Offset(c * (cellSize + gap), r * (cellSize + gap))
          val cell = decoded[r][c]
          if (!cell.isOccupied) {
            drawRoundRect(
              color = CellEmpty,
              topLeft = topLeft,
              size = Size(cellSize, cellSize),
              cornerRadius = corner,
            )
          } else {
            val fill =
              when {
                cell.isStone -> Color(0xFF7B85A6)
                cell.isGold -> GoldenAmber
                cell.bombTurns != null -> CoralFlame
                cell.iceHits > 0 -> Color(0xFF8BF3FF)
                cell.hasGem -> RoyalViolet
                else -> BlockPalettes[(cell.colorIndex ?: 0).mod(BlockPalettes.size)].base
              }
            drawRoundRect(
              color = fill,
              topLeft = topLeft,
              size = Size(cellSize, cellSize),
              cornerRadius = corner,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ManageCustomLevelsDialog(
  customLevels: List<CustomLevel>,
  onPlayLevel: ((CustomLevel) -> Unit)? = null,
  onDeleteLevel: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val now = remember { System.currentTimeMillis() }
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = NightBgBottom,
      shape = RoundedCornerShape(24.dp),
      modifier =
        Modifier.fillMaxWidth(0.94f)
          .widthIn(max = 540.dp)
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
            text = stringResource(R.string.manage_levels_title),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.admin_close_dialog), color = ElectricCyan)
          }
        }

        if (customLevels.isEmpty()) {
          Surface(
            color = CardGlass,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Todavía no has creado ningún nivel personalizado. Toca 'Crear nivel' para diseñar el primero con el editor Tilemap.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .height(420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            customLevels.forEach { lvl ->
              val isExpired = lvl.limitedTime && lvl.expiresAtMillis > 0L && lvl.expiresAtMillis <= now
              val modeEnum = CustomLevelMode.fromId(lvl.mode)
              val goalText = CustomLevelCodec.formatGoalSummary(lvl.goalType, lvl.goalTarget.toInt())
              Surface(
                color = CardGlassElevated,
                shape = RoundedCornerShape(16.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(
                      1.dp,
                      if (lvl.limitedTime) GoldenAmber.copy(alpha = 0.6f) else SurfaceBoardBorder,
                      RoundedCornerShape(16.dp),
                    ),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  MiniTilemapPreview(
                    tilemapData = lvl.tilemapData,
                    boardSize = lvl.boardSize.toInt(),
                    modifier = Modifier.size(58.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                      text = lvl.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${modeEnum.displayName} · $goalText",
                      style = MaterialTheme.typography.bodySmall,
                      color = ElectricCyan,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(
                          imageVector = Icons.Rounded.MonetizationOn,
                          contentDescription = null,
                          tint = GoldenAmber,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = "+${lvl.rewardCoins}",
                          style = MaterialTheme.typography.labelSmall,
                          color = GoldenAmber,
                        )
                      }
                      if (lvl.timeLimitSec > 0L) {
                        Text(
                          text = "⏱ ${lvl.timeLimitSec}s",
                          style = MaterialTheme.typography.labelSmall,
                          color = TextSecondary,
                        )
                      }
                      Text(
                        text =
                          when {
                            isExpired -> "Expirado"
                            lvl.limitedTime -> "Especial"
                            lvl.placementCategory == "ADVENTURE" ->
                              if (lvl.unlockAfterLevel == 0L) "Aventura (Nv.0)"
                              else "Aventura (tras Nv.${lvl.unlockAfterLevel})"
                            lvl.placementCategory == "NORMAL" -> "Normal"
                            else -> "Personalizado"
                          },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isExpired) CoralFlame else if (lvl.limitedTime) GoldenAmber else EmeraldMint,
                      )
                    }
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onPlayLevel != null) {
                      IconButton(
                        onClick = {
                          onDismiss()
                          onPlayLevel(lvl)
                        },
                        modifier = Modifier.testTag("play_custom_level_${lvl.levelId.ifBlank { lvl.id }}"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.PlayArrow,
                          contentDescription = "Jugar nivel",
                          tint = EmeraldMint,
                        )
                      }
                    }
                    IconButton(
                      onClick = { onDeleteLevel(lvl.levelId.ifBlank { lvl.id }) },
                      modifier = Modifier.testTag("delete_custom_level_${lvl.levelId.ifBlank { lvl.id }}"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Eliminar nivel",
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
}
