package com.example.ui.game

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ActiveBlockSkin
import com.example.game.BlockShape
import com.example.game.BlockShapesCatalog
import com.example.game.CustomPieceCodec
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class AdminSheetTab {
  PIECES,
  POWERS,
}

private enum class PieceSpawnMode {
  MANUAL,
  AUTO_TRIO,
  RANDOM_WEIGHTED,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InGameAdminSheetContent(
  uiState: GameUiState,
  selectedSlot: Int,
  onSelectSlot: (Int) -> Unit,
  onSetMultiplier: (Int) -> Unit,
  onSelectShapeManual: (BlockShape) -> Unit,
  onApplyAutoTrio: (BlockShape, BlockShape, BlockShape, Boolean) -> Unit,
  onApplyWeightedRandom: (Map<String, Int>) -> Unit,
  onClearPieceOverrides: () -> Unit,
  onToggleGodMode: (Boolean) -> Unit,
  onToggleLiveGravity: (Boolean) -> Unit,
  onSetCombo: (Int) -> Unit,
  onAddPoints: (Int) -> Unit,
  onSpawnGoldBlocks: () -> Unit,
  onMeltAllIce: () -> Unit,
  onRollInstantChest: () -> Unit,
  onRescueDotTray: () -> Unit,
  onRefreshTray: () -> Unit,
  onClearBoard: () -> Unit,
  onCompleteLevel: () -> Unit,
  onDamageBoss: () -> Unit,
  onDefuseBombs: () -> Unit,
  onAddBlitzTime: () -> Unit,
) {
  var activeTab by remember { mutableStateOf(AdminSheetTab.PIECES) }
  var spawnMode by remember { mutableStateOf(PieceSpawnMode.MANUAL) }

  // Auto (3-slot) local state initialized from current tray
  val fallbackShape = remember { BlockShapesCatalog.allShapes.first() }
  var autoSlot0 by remember { mutableStateOf(uiState.trayPieces.getOrNull(0)?.shape ?: fallbackShape) }
  var autoSlot1 by remember { mutableStateOf(uiState.trayPieces.getOrNull(1)?.shape ?: fallbackShape) }
  var autoSlot2 by remember { mutableStateOf(uiState.trayPieces.getOrNull(2)?.shape ?: fallbackShape) }
  var autoFocusedSlot by remember { mutableIntStateOf(0) }
  var autoRepeatEveryTray by remember { mutableStateOf(uiState.autoRepeatTrayShapes != null) }

  // Random % local state initialized from active weighted config
  val weightedSelection =
    remember(uiState.weightedSpawnConfig) {
      mutableStateMapOf<String, Int>().apply {
        putAll(uiState.weightedSpawnConfig)
      }
    }

  val allShapes =
    remember(uiState.availableCustomShapes) {
      (uiState.availableCustomShapes + BlockShapesCatalog.allShapes).distinctBy { it.id }
    }
  val shapesById = remember(allShapes) { allShapes.associateBy { it.id } }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header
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
          imageVector = Icons.Rounded.AdminPanelSettings,
          contentDescription = null,
          tint = RoyalViolet,
        )
        Text(
          text = stringResource(R.string.game_admin_sheet_title),
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
        )
      }
      if (uiState.godModeEnabled) {
        Surface(color = GoldenAmber, shape = RoundedCornerShape(8.dp)) {
          Text(
            text = "MODO DIOS",
            style = MaterialTheme.typography.labelSmall,
            color = NightBgTop,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Top 2-Tab Selector (Piezas | Poderes y Modo)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        color = if (activeTab == AdminSheetTab.PIECES) ElectricCyan else CardGlassElevated,
        shape = RoundedCornerShape(12.dp),
        modifier =
          Modifier.weight(1f)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { activeTab = AdminSheetTab.PIECES }
            .testTag("admin_tab_pieces"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "Piezas (3 Modos)",
            style = MaterialTheme.typography.labelLarge,
            color = if (activeTab == AdminSheetTab.PIECES) NightBgTop else TextPrimary,
          )
        }
      }
      Surface(
        color = if (activeTab == AdminSheetTab.POWERS) RoyalViolet else CardGlassElevated,
        shape = RoundedCornerShape(12.dp),
        modifier =
          Modifier.weight(1f)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { activeTab = AdminSheetTab.POWERS }
            .testTag("admin_tab_powers"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "Poderes y Modo",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }

    if (activeTab == AdminSheetTab.PIECES) {
      // Active override indicator banner
      if (uiState.autoRepeatTrayShapes != null || uiState.weightedSpawnConfig.isNotEmpty()) {
        Surface(
          color = RoyalViolet.copy(alpha = 0.22f),
          shape = RoundedCornerShape(12.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, RoyalViolet, RoundedCornerShape(12.dp)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                if (uiState.autoRepeatTrayShapes != null) "Auto fijo repitiendo 3 piezas"
                else "Random % activo (${uiState.weightedSpawnConfig.size} piezas)",
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = {
                weightedSelection.clear()
                autoRepeatEveryTray = false
                onClearPieceOverrides()
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(48.dp).testTag("admin_clear_spawn_override_button"),
            ) {
              Text(
                text = stringResource(R.string.admin_spawner_clear_override),
                style = MaterialTheme.typography.labelSmall,
                color = CoralFlame,
              )
            }
          }
        }
      }

      // 3-Mode Spawner Selector: Manual | Auto (3) | Random %
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          PieceSpawnMode.MANUAL to stringResource(R.string.admin_spawner_manual),
          PieceSpawnMode.AUTO_TRIO to stringResource(R.string.admin_spawner_auto),
          PieceSpawnMode.RANDOM_WEIGHTED to stringResource(R.string.admin_spawner_random),
        ).forEach { (mode, label) ->
          val sel = spawnMode == mode
          Surface(
            color = if (sel) GoldenAmber else CardGlassElevated,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { spawnMode = mode }
                .testTag("admin_spawner_mode_${mode.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (sel) NightBgTop else TextPrimary,
              )
            }
          }
        }
      }

      // Mode-specific controls
      when (spawnMode) {
        PieceSpawnMode.MANUAL -> {
          Text(
            text = "Elige una ranura y toca una pieza para colocarla de inmediato:",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            (0..2).forEach { slot ->
              val isSlotSelected = selectedSlot == slot
              val currentShape = uiState.trayPieces.getOrNull(slot)?.shape
              Surface(
                color = if (isSlotSelected) ElectricCyan else CardGlassElevated,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectSlot(slot) }
                    .testTag("admin_slot_$slot"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = "Ranura ${slot + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSlotSelected) NightBgTop else TextPrimary,
                  )
                  if (currentShape != null) {
                    Text(
                      text = CustomPieceCodec.friendlyName(currentShape),
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSlotSelected) NightBgTop.copy(alpha = 0.8f) else TextMuted,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }

        PieceSpawnMode.AUTO_TRIO -> {
          Text(
            text = "Toca Fila 1, 2 o 3 y elige sus piezas. Luego pulsa OK para ponerlas juntas:",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          val slots = listOf(autoSlot0, autoSlot1, autoSlot2)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            slots.forEachIndexed { idx, slotShape ->
              val isFocused = autoFocusedSlot == idx
              Surface(
                color = if (isFocused) ElectricCyan.copy(alpha = 0.2f) else CardGlassElevated,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.weight(1f)
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                      width = if (isFocused) 2.dp else 1.dp,
                      color = if (isFocused) ElectricCyan else SurfaceBoardBorder,
                      shape = RoundedCornerShape(14.dp),
                    )
                    .clickable { autoFocusedSlot = idx }
                    .testTag("admin_auto_slot_$idx"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Fila ${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFocused) ElectricCyan else TextSecondary,
                  )
                  val maxDim = maxOf(slotShape.rows, slotShape.cols)
                  val cellDp = adminPreviewCellDp(maxDim)
                  Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    PieceShapeCanvas(
                      shape = slotShape,
                      cellSize = cellDp,
                      activeSkin = ActiveBlockSkin.Classic,
                    )
                  }
                  Text(
                    text = CustomPieceCodec.friendlyName(slotShape),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Repetir este trío en cada nueva bandeja",
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = autoRepeatEveryTray,
              onCheckedChange = { autoRepeatEveryTray = it },
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = EmeraldMint),
            )
          }

          Button(
            onClick = { onApplyAutoTrio(autoSlot0, autoSlot1, autoSlot2, autoRepeatEveryTray) },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_auto_apply_button"),
          ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.admin_spawner_apply_auto),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        PieceSpawnMode.RANDOM_WEIGHTED -> {
          Text(
            text = "Toca piezas abajo para activarlas y ajusta su % de aparición (ej: 3×3 30%, 2×2 30%, 1×1 30%):",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          val totalPct = weightedSelection.values.sum()
          Surface(
            color = CardGlassElevated,
            shape = RoundedCornerShape(12.dp),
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
                  text = "Total asignado: $totalPct%",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (totalPct > 100) GoldenAmber else ElectricCyan,
                )
                Text(
                  text =
                    when {
                      weightedSelection.isEmpty() -> "Elige piezas abajo"
                      totalPct < 100 -> "${100 - totalPct}% normal"
                      totalPct == 100 -> "100% exacto"
                      else -> "Proporcional"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
              }

              if (weightedSelection.isNotEmpty()) {
                weightedSelection.entries.toList().forEach { (shapeId, pct) ->
                  val shape = shapesById[shapeId] ?: return@forEach
                  Surface(
                    color = CardGlass,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(12.dp)),
                  ) {
                    Column(
                      modifier = Modifier.padding(8.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                          PieceShapeCanvas(
                            shape = shape,
                            cellSize = adminPreviewCellDp(maxOf(shape.rows, shape.cols)),
                            activeSkin = ActiveBlockSkin.Classic,
                          )
                        }
                        Text(
                          text = CustomPieceCodec.friendlyName(shape),
                          style = MaterialTheme.typography.labelLarge,
                          color = TextPrimary,
                          modifier = Modifier.weight(1f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                          onClick = {
                            val next = (pct - 5).coerceAtLeast(5)
                            weightedSelection[shapeId] = next
                          },
                        ) {
                          Icon(Icons.Rounded.Remove, contentDescription = "-5%", tint = TextPrimary)
                        }
                        Text(
                          text = "$pct%",
                          style = MaterialTheme.typography.titleSmall,
                          color = GoldenAmber,
                          textAlign = TextAlign.Center,
                        )
                        IconButton(
                          onClick = {
                            val next = (pct + 5).coerceAtMost(100)
                            weightedSelection[shapeId] = next
                          },
                        ) {
                          Icon(Icons.Rounded.Add, contentDescription = "+5%", tint = ElectricCyan)
                        }
                        IconButton(onClick = { weightedSelection.remove(shapeId) }) {
                          Icon(Icons.Rounded.Close, contentDescription = "Quitar", tint = CoralFlame)
                        }
                      }
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        listOf(10, 20, 30, 50).forEach { quickPct ->
                          val isSel = pct == quickPct
                          Surface(
                            color = if (isSel) GoldenAmber else CardGlassElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier =
                              Modifier.weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { weightedSelection[shapeId] = quickPct },
                          ) {
                            Box(contentAlignment = Alignment.Center) {
                              Text(
                                text = "$quickPct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) NightBgTop else TextPrimary,
                              )
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = { onApplyWeightedRandom(weightedSelection.toMap()) },
                  enabled = weightedSelection.isNotEmpty(),
                  colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).height(50.dp).testTag("admin_random_apply_button"),
                ) {
                  Text(
                    text = stringResource(R.string.admin_spawner_apply_random),
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
                OutlinedButton(
                  onClick = {
                    weightedSelection.clear()
                    onClearPieceOverrides()
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(50.dp),
                ) {
                  Text("Limpiar", style = MaterialTheme.typography.labelMedium, color = CoralFlame)
                }
              }
            }
          }
        }
      }

      // Unified Shape Picker Grid (Custom Pieces first, then Classic Shapes)
      if (uiState.availableCustomShapes.isNotEmpty()) {
        Text(
          text = "Tus piezas personalizadas (${uiState.availableCustomShapes.size})",
          style = MaterialTheme.typography.labelLarge,
          color = GoldenAmber,
        )
        AdminShapeGrid(
          shapes = uiState.availableCustomShapes,
          spawnMode = spawnMode,
          weightedSelection = weightedSelection,
          onTapShape = { shape ->
            when (spawnMode) {
              PieceSpawnMode.MANUAL -> onSelectShapeManual(shape)
              PieceSpawnMode.AUTO_TRIO -> {
                when (autoFocusedSlot) {
                  0 -> {
                    autoSlot0 = shape
                    autoFocusedSlot = 1
                  }
                  1 -> {
                    autoSlot1 = shape
                    autoFocusedSlot = 2
                  }
                  else -> {
                    autoSlot2 = shape
                    autoFocusedSlot = 0
                  }
                }
              }
              PieceSpawnMode.RANDOM_WEIGHTED -> {
                if (shape.id in weightedSelection) weightedSelection.remove(shape.id)
                else weightedSelection[shape.id] = 30
              }
            }
          },
        )
      }

      Text(
        text = "Piezas del juego",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      AdminShapeGrid(
        shapes = BlockShapesCatalog.allShapes,
        spawnMode = spawnMode,
        weightedSelection = weightedSelection,
        onTapShape = { shape ->
          when (spawnMode) {
            PieceSpawnMode.MANUAL -> onSelectShapeManual(shape)
            PieceSpawnMode.AUTO_TRIO -> {
              when (autoFocusedSlot) {
                0 -> {
                  autoSlot0 = shape
                  autoFocusedSlot = 1
                }
                1 -> {
                  autoSlot1 = shape
                  autoFocusedSlot = 2
                }
                else -> {
                  autoSlot2 = shape
                  autoFocusedSlot = 0
                }
              }
            }
            PieceSpawnMode.RANDOM_WEIGHTED -> {
              if (shape.id in weightedSelection) weightedSelection.remove(shape.id)
              else weightedSelection[shape.id] = 30
            }
          }
        },
      )
    } else {
      // POWERS & MODE TAB
      // God Mode & Live Gravity Switches
      Surface(
        color = CardGlassElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, GoldenAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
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
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.Shield, contentDescription = null, tint = GoldenAmber)
              Column {
                Text("Modo Dios (Inmortal)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                  "Nunca pierdes: te rescata automáticamente con 1×1.",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
            }
            Switch(
              checked = uiState.godModeEnabled,
              onCheckedChange = onToggleGodMode,
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = GoldenAmber),
              modifier = Modifier.testTag("admin_god_mode_switch"),
            )
          }

          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.5f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Gravedad en vivo", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(
                "Activa caídas en cascada en cualquier modo.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = uiState.liveGravityEnabled,
              onCheckedChange = onToggleLiveGravity,
              colors = SwitchDefaults.colors(checkedThumbColor = NightBgTop, checkedTrackColor = ElectricCyan),
              modifier = Modifier.testTag("admin_live_gravity_switch"),
            )
          }
        }
      }

      // Multiplier selector
      Text(
        text = stringResource(R.string.game_admin_multiplier_label),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(1, 2, 3, 5, 10, 25, 50).forEach { mult ->
          val selected = uiState.adminMultiplier == mult
          Surface(
            color = if (selected) GoldenAmber else CardGlassElevated,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSetMultiplier(mult) }
                .testTag("in_game_mult_$mult"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
              Text(
                text = "x$mult",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) NightBgTop else TextPrimary,
              )
            }
          }
        }
      }

      // Combo Setter
      Text(
        text = "Fijar racha de Combo (actual: x${uiState.comboCount})",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(0, 1, 3, 5, 10).forEach { combo ->
          val sel = uiState.comboCount == combo
          Surface(
            color = if (sel) CoralFlame else CardGlassElevated,
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSetCombo(combo) }
                .testTag("admin_set_combo_$combo"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (combo == 0) "x0" else "x$combo",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
              )
            }
          }
        }
      }

      // Quick Points
      Text(
        text = "Sumar puntos al instante",
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(500, 2500, 10000).forEach { pts ->
          Button(
            onClick = { onAddPoints(pts) },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightBgTop),
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .testTag(if (pts == 500) "admin_add_500_button" else "admin_add_${pts}_button"),
          ) {
            Text("+$pts", style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      // Board & Match Powers
      Text(
        text = stringResource(R.string.game_admin_quick_actions),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onRescueDotTray,
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Text("Rescate 1×1 (×3)", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onRefreshTray,
          colors = ButtonDefaults.buttonColors(containerColor = CardGlassElevated, contentColor = TextPrimary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Nueva bandeja", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onSpawnGoldBlocks,
          colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("+3 Bloques Oro", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onMeltAllIce,
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightBgTop),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Text("Derretir hielo", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onRollInstantChest,
          colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Cofre sorpresa", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onClearBoard,
          colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet, contentColor = TextPrimary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_clear_board_button"),
        ) {
          Text(stringResource(R.string.game_admin_clear_board), style = MaterialTheme.typography.labelLarge)
        }
        if (uiState.mode is GameMode.NormalLevel || uiState.mode is GameMode.CustomLevelPlay) {
          Button(
            onClick = onCompleteLevel,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("admin_win_level_button"),
          ) {
            Text(stringResource(R.string.game_admin_win_level), style = MaterialTheme.typography.labelLarge)
          }
        }
        if (uiState.mode == GameMode.BossRush) {
          Button(
            onClick = onDamageBoss,
            colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("admin_damage_boss_button"),
          ) {
            Text(stringResource(R.string.game_admin_damage_boss), style = MaterialTheme.typography.labelLarge)
          }
        }
        if (uiState.mode == GameMode.Minigame(MinigameType.BOMB_DEFUSAL) || uiState.activeBombsCount > 0) {
          Button(
            onClick = onDefuseBombs,
            colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("admin_defuse_bombs_button"),
          ) {
            Text(stringResource(R.string.game_admin_defuse_bombs), style = MaterialTheme.typography.labelLarge)
          }
        }
        if (uiState.timeRemainingSec != null) {
          Button(
            onClick = onAddBlitzTime,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("admin_add_time_button"),
          ) {
            Text(stringResource(R.string.game_admin_add_time), style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(22.dp))
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminShapeGrid(
  shapes: List<BlockShape>,
  spawnMode: PieceSpawnMode,
  weightedSelection: Map<String, Int>,
  onTapShape: (BlockShape) -> Unit,
) {
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    shapes.forEach { shape ->
      val pct = weightedSelection[shape.id]
      val isHighlighted = spawnMode == PieceSpawnMode.RANDOM_WEIGHTED && pct != null
      val isCustom = shape.displayName.isNotBlank()
      Surface(
        color = if (isHighlighted) GoldenAmber.copy(alpha = 0.2f) else CardGlass,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.size(width = 76.dp, height = 82.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = if (isHighlighted) 2.dp else 1.dp,
              color =
                when {
                  isHighlighted -> GoldenAmber
                  isCustom -> ElectricCyan.copy(alpha = 0.7f)
                  else -> SurfaceBoardBorder
                },
              shape = RoundedCornerShape(14.dp),
            )
            .clickable { onTapShape(shape) }
            .testTag("admin_shape_${shape.id}"),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
              PieceShapeCanvas(
                shape = shape,
                cellSize = adminPreviewCellDp(maxOf(shape.rows, shape.cols)),
                activeSkin = ActiveBlockSkin.Classic,
              )
            }
            Text(
              text = CustomPieceCodec.friendlyName(shape),
              style = MaterialTheme.typography.labelSmall,
              color = if (isCustom) ElectricCyan else TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (pct != null && spawnMode == PieceSpawnMode.RANDOM_WEIGHTED) {
            Box(
              modifier =
                Modifier.align(Alignment.TopEnd)
                  .padding(3.dp)
                  .background(GoldenAmber, RoundedCornerShape(6.dp))
                  .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
              Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall,
                color = NightBgTop,
              )
            }
          }
        }
      }
    }
  }
}

private fun adminPreviewCellDp(maxDim: Int) =
  when {
    maxDim >= 7 -> 6.dp
    maxDim == 6 -> 7.dp
    maxDim == 5 -> 9.dp
    maxDim == 4 -> 11.dp
    maxDim == 3 -> 13.dp
    else -> 15.dp
  }
