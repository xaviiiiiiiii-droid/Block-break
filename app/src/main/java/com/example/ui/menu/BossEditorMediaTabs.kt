package com.example.ui.menu

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.BossAnimationDef
import com.example.game.BossFaceImageCodec
import com.example.game.BossScreamSoundPreset
import com.example.game.BossScreamTrigger
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

internal data class BossDrawStroke(
  val pointsNormalized: List<Offset>,
  val colorArgb: Int,
  val strokeWidthFraction: Float,
)

private data class AnimFrameDraft(
  val id: Long,
  val strokes: List<BossDrawStroke> = emptyList(),
  val importedPhotoBase64: String = "",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BossFaceDrawPad(
  strokes: List<BossDrawStroke>,
  onAddStroke: (BossDrawStroke) -> Unit,
  onUndo: () -> Unit,
  onClear: () -> Unit,
  onApplySkullTemplate: () -> Unit,
  accentColor: Color,
  canvasSize: Dp = 224.dp,
  canvasTestTag: String = "boss_face_draw_canvas",
) {
  var activeStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
  var brushColor by remember { mutableStateOf(Color.White) }
  var brushSizeFraction by remember { mutableFloatStateOf(0.048f) }
  var isEraser by remember { mutableStateOf(false) }

  val padBg = Color(0xFF131826)
  Box(
    modifier =
      Modifier.size(canvasSize)
        .clip(RoundedCornerShape(20.dp))
        .background(padBg)
        .border(2.dp, accentColor, RoundedCornerShape(20.dp))
        .testTag(canvasTestTag)
        .pointerInput(brushColor, brushSizeFraction, isEraser) {
          detectTapGestures { offset ->
            val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
            val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
            val col = if (isEraser) padBg else brushColor
            onAddStroke(
              BossDrawStroke(
                pointsNormalized = listOf(Offset(nx, ny), Offset(nx + 0.002f, ny + 0.002f)),
                colorArgb = col.toArgb(),
                strokeWidthFraction = if (isEraser) brushSizeFraction * 1.6f else brushSizeFraction,
              )
            )
          }
        }
        .pointerInput(brushColor, brushSizeFraction, isEraser) {
          detectDragGestures(
            onDragStart = { start ->
              val nx = (start.x / size.width.toFloat()).coerceIn(0f, 1f)
              val ny = (start.y / size.height.toFloat()).coerceIn(0f, 1f)
              activeStrokePoints = listOf(Offset(nx, ny))
            },
            onDrag = { change, _ ->
              change.consume()
              val nx = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
              val ny = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
              activeStrokePoints = activeStrokePoints + Offset(nx, ny)
            },
            onDragEnd = {
              if (activeStrokePoints.isNotEmpty()) {
                val col = if (isEraser) padBg else brushColor
                onAddStroke(
                  BossDrawStroke(
                    pointsNormalized = activeStrokePoints,
                    colorArgb = col.toArgb(),
                    strokeWidthFraction = if (isEraser) brushSizeFraction * 1.6f else brushSizeFraction,
                  )
                )
              }
              activeStrokePoints = emptyList()
            },
            onDragCancel = { activeStrokePoints = emptyList() },
          )
        },
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      drawLine(Color.White.copy(alpha = 0.06f), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 1f)
      drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1f)

      fun drawStrokeList(pts: List<Offset>, col: Color, widthFrac: Float) {
        if (pts.isEmpty()) return
        val sw = (widthFrac * w).coerceAtLeast(3f)
        if (pts.size == 1) {
          drawCircle(col, radius = sw / 2f, center = Offset(pts[0].x * w, pts[0].y * h))
        } else {
          val path =
            Path().apply {
              moveTo(pts.first().x * w, pts.first().y * h)
              for (i in 1 until pts.size) {
                lineTo(pts[i].x * w, pts[i].y * h)
              }
            }
          drawPath(path, color = col, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
      }

      strokes.forEach { st -> drawStrokeList(st.pointsNormalized, Color(st.colorArgb), st.strokeWidthFraction) }
      if (activeStrokePoints.isNotEmpty()) {
        val liveCol = if (isEraser) padBg else brushColor
        val liveW = if (isEraser) brushSizeFraction * 1.6f else brushSizeFraction
        drawStrokeList(activeStrokePoints, liveCol, liveW)
      }
    }
  }

  val drawColors =
    listOf(
      Color.White,
      Color(0xFFFF3B5C),
      Color(0xFF39FF14),
      Color(0xFFFF6D00),
      GoldenAmber,
      ElectricCyan,
      RoyalViolet,
      Color(0xFFFF66CC),
      Color(0xFF94A3B8),
      Color(0xFF0B0E17),
    )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    drawColors.forEach { col ->
      val sel = !isEraser && brushColor == col
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(CircleShape)
            .background(col)
            .border(
              width = if (sel) 3.dp else 1.dp,
              color = if (sel) GoldenAmber else Color.White.copy(alpha = 0.35f),
              shape = CircleShape,
            )
            .clickable {
              isEraser = false
              brushColor = col
            },
      )
    }
  }

  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    listOf("Fino" to 0.025f, "Medio" to 0.048f, "Grueso" to 0.085f).forEach { (lbl, frac) ->
      FilterChip(
        selected = !isEraser && brushSizeFraction == frac,
        onClick = {
          isEraser = false
          brushSizeFraction = frac
        },
        label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
      )
    }
    FilterChip(
      selected = isEraser,
      onClick = { isEraser = !isEraser },
      label = { Text("Goma", style = MaterialTheme.typography.labelSmall) },
    )
    FilterChip(
      selected = false,
      onClick = onUndo,
      label = { Text("Deshacer", style = MaterialTheme.typography.labelSmall) },
      leadingIcon = {
        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(14.dp))
      },
    )
    FilterChip(
      selected = false,
      onClick = onClear,
      label = { Text("Limpiar", style = MaterialTheme.typography.labelSmall) },
      leadingIcon = {
        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
      },
    )
    FilterChip(
      selected = false,
      onClick = onApplySkullTemplate,
      label = { Text("Plantilla Calavera", style = MaterialTheme.typography.labelSmall) },
      leadingIcon = {
        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(14.dp))
      },
    )
  }
}

@Composable
internal fun BossAnimationsStudioTab(
  animations: List<BossAnimationDef>,
  accentColor: Color,
  onSaveAnimation: (BossAnimationDef, replaceIndex: Int?) -> Unit,
  onDeleteAnimation: (Int) -> Unit,
) {
  val context = LocalContext.current
  var isEditing by remember { mutableStateOf(false) }
  var editingIndex by remember { mutableStateOf<Int?>(null) }
  var animName by remember { mutableStateOf("") }
  var frameDurationText by remember { mutableStateOf("220") }
  val draftFrames = remember { mutableStateListOf<AnimFrameDraft>() }
  var selectedFrameIndex by remember { mutableIntStateOf(0) }
  var isPreviewPlaying by remember { mutableStateOf(false) }
  var previewFrameIdx by remember { mutableIntStateOf(0) }
  var editorError by remember { mutableStateOf<String?>(null) }
  var nextFrameId by remember { mutableIntStateOf(1) }

  val framePhotoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null && selectedFrameIndex in draftFrames.indices) {
        val encoded = BossFaceImageCodec.encodeUriToAnimFrameBase64(context, uri)
        if (encoded != null) {
          val cur = draftFrames[selectedFrameIndex]
          draftFrames[selectedFrameIndex] = cur.copy(importedPhotoBase64 = encoded, strokes = emptyList())
          editorError = null
        } else {
          editorError = "No se pudo cargar esa foto para el fotograma."
        }
      }
    }

  fun startNewAnimation() {
    editingIndex = null
    animName = "Animacion_${animations.size + 1}"
    frameDurationText = "220"
    draftFrames.clear()
    draftFrames.add(AnimFrameDraft(id = (nextFrameId++).toLong(), strokes = generateSkullStarterStrokes()))
    draftFrames.add(AnimFrameDraft(id = (nextFrameId++).toLong(), strokes = generateSkullStarterStrokes()))
    selectedFrameIndex = 0
    isPreviewPlaying = false
    editorError = null
    isEditing = true
  }

  fun startEditExisting(index: Int) {
    val existing = animations.getOrNull(index) ?: return
    editingIndex = index
    animName = existing.name
    frameDurationText = existing.frameDurationMs.toString()
    draftFrames.clear()
    existing.framesBase64.forEach { b64 ->
      draftFrames.add(AnimFrameDraft(id = (nextFrameId++).toLong(), importedPhotoBase64 = b64))
    }
    if (draftFrames.isEmpty()) {
      draftFrames.add(AnimFrameDraft(id = (nextFrameId++).toLong()))
    }
    selectedFrameIndex = 0
    isPreviewPlaying = false
    editorError = null
    isEditing = true
  }

  val frameDurationMs = (frameDurationText.toIntOrNull() ?: 220).coerceIn(60, 2000)

  LaunchedEffect(isPreviewPlaying, draftFrames.size, frameDurationMs) {
    if (!isPreviewPlaying || draftFrames.isEmpty()) return@LaunchedEffect
    while (true) {
      previewFrameIdx = (previewFrameIdx + 1) % draftFrames.size
      delay(frameDurationMs.toLong())
    }
  }

  if (isEditing) {
    Surface(
      color = CardGlassElevated,
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.fillMaxWidth().border(1.5.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (editingIndex == null) "Nueva Animación" else "Editar Animación",
            style = MaterialTheme.typography.titleMedium,
            color = GoldenAmber,
            fontWeight = FontWeight.Bold,
          )
          OutlinedButton(
            onClick = { isPreviewPlaying = !isPreviewPlaying },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp).testTag("boss_anim_preview_toggle"),
          ) {
            Icon(
              imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = if (isPreviewPlaying) CoralFlame else EmeraldMint,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isPreviewPlaying) "Parar" else "Probar",
              color = if (isPreviewPlaying) CoralFlame else EmeraldMint,
            )
          }
        }

        if (editorError != null) {
          Text(editorError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CoralFlame)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = animName,
            onValueChange = {
              animName = it.take(40)
              editorError = null
            },
            label = { Text("Nombre exacto") },
            singleLine = true,
            modifier = Modifier.weight(1.5f).testTag("boss_anim_name_input"),
          )
          OutlinedTextField(
            value = frameDurationText,
            onValueChange = { frameDurationText = it.filter(Char::isDigit).take(4) },
            label = { Text("ms/fotograma") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).testTag("boss_anim_speed_input"),
          )
        }

        // Frame Timeline Strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Fotogramas (${draftFrames.size}/16)",
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan,
          )
          Text(
            text = "Activo: #${selectedFrameIndex + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          draftFrames.forEachIndexed { idx, frame ->
            val selected = idx == selectedFrameIndex
            val frameBase64 =
              remember(frame.id, frame.strokes, frame.importedPhotoBase64) {
                frame.importedPhotoBase64.ifBlank {
                  if (frame.strokes.isNotEmpty()) renderStrokesToAnimFrameBase64(frame.strokes) else ""
                }
              }
            val thumbBmp = remember(frameBase64) { BossFaceImageCodec.decodeFaceBitmap(frameBase64) }
            Box(
              modifier =
                Modifier.size(58.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color(0xFF131826))
                  .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) GoldenAmber else SurfaceBoardBorder,
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable {
                    isPreviewPlaying = false
                    selectedFrameIndex = idx
                  }
                  .testTag("boss_anim_frame_$idx"),
              contentAlignment = Alignment.Center,
            ) {
              if (thumbBmp != null) {
                Image(
                  bitmap = thumbBmp,
                  contentDescription = "Fotograma ${idx + 1}",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Surface(
                color = if (selected) GoldenAmber else NightBgTop.copy(alpha = 0.8f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
              ) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) NightBgTop else TextPrimary,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
              }
            }
          }

          if (draftFrames.size < 16) {
            Surface(
              color = ElectricCyan.copy(alpha = 0.2f),
              shape = RoundedCornerShape(12.dp),
              modifier =
                Modifier.size(58.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .border(1.5.dp, ElectricCyan, RoundedCornerShape(12.dp))
                  .clickable {
                    isPreviewPlaying = false
                    draftFrames.add(AnimFrameDraft(id = (nextFrameId++).toLong()))
                    selectedFrameIndex = draftFrames.lastIndex
                  }
                  .testTag("boss_anim_add_frame_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "Agregar fotograma", tint = ElectricCyan)
              }
            }
          }
        }

        // Frame actions row (Duplicate / Photo / Delete)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OutlinedButton(
            onClick = {
              if (draftFrames.size < 16 && selectedFrameIndex in draftFrames.indices) {
                isPreviewPlaying = false
                val src = draftFrames[selectedFrameIndex]
                draftFrames.add(
                  selectedFrameIndex + 1,
                  src.copy(id = (nextFrameId++).toLong()),
                )
                selectedFrameIndex += 1
              }
            },
            enabled = draftFrames.size < 16,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Duplicar", style = MaterialTheme.typography.labelSmall)
          }
          OutlinedButton(
            onClick = {
              isPreviewPlaying = false
              framePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Foto", style = MaterialTheme.typography.labelSmall)
          }
          OutlinedButton(
            onClick = {
              if (draftFrames.size > 1 && selectedFrameIndex in draftFrames.indices) {
                isPreviewPlaying = false
                draftFrames.removeAt(selectedFrameIndex)
                selectedFrameIndex = selectedFrameIndex.coerceAtMost(draftFrames.lastIndex)
              }
            },
            enabled = draftFrames.size > 1,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(Icons.Rounded.Delete, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Borrar", style = MaterialTheme.typography.labelSmall, color = CoralFlame)
          }
        }

        // Preview playback OR Frame Canvas Editor
        if (isPreviewPlaying) {
          val liveFrame = draftFrames.getOrNull(previewFrameIdx)
          val liveB64 =
            remember(liveFrame?.id, liveFrame?.strokes, liveFrame?.importedPhotoBase64) {
              liveFrame?.let { f ->
                f.importedPhotoBase64.ifBlank { renderStrokesToAnimFrameBase64(f.strokes) }
              }.orEmpty()
            }
          val liveBmp = remember(liveB64) { BossFaceImageCodec.decodeFaceBitmap(liveB64) }
          Box(
            modifier =
              Modifier.size(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF131826))
                .border(2.5.dp, EmeraldMint, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
          ) {
            if (liveBmp != null) {
              Image(
                bitmap = liveBmp,
                contentDescription = "Vista previa animación",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
            Surface(
              color = EmeraldMint,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            ) {
              Text(
                text = "Frame ${previewFrameIdx + 1}/${draftFrames.size}",
                style = MaterialTheme.typography.labelSmall,
                color = NightBgTop,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        } else {
          val currentFrame = draftFrames.getOrNull(selectedFrameIndex)
          if (currentFrame != null && currentFrame.importedPhotoBase64.isNotBlank()) {
            val bmp = remember(currentFrame.importedPhotoBase64) {
              BossFaceImageCodec.decodeFaceBitmap(currentFrame.importedPhotoBase64)
            }
            if (bmp != null) {
              Image(
                bitmap = bmp,
                contentDescription = "Fotograma con foto",
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, accentColor, RoundedCornerShape(20.dp)),
              )
            }
            OutlinedButton(
              onClick = {
                draftFrames[selectedFrameIndex] = currentFrame.copy(importedPhotoBase64 = "", strokes = emptyList())
              },
              modifier = Modifier.height(48.dp),
            ) {
              Text("Cambiar fotograma a dibujo libre", color = ElectricCyan)
            }
          } else if (currentFrame != null) {
            BossFaceDrawPad(
              strokes = currentFrame.strokes,
              onAddStroke = { st ->
                val latest = draftFrames.getOrNull(selectedFrameIndex) ?: return@BossFaceDrawPad
                draftFrames[selectedFrameIndex] = latest.copy(strokes = latest.strokes + st)
              },
              onUndo = {
                val latest = draftFrames.getOrNull(selectedFrameIndex) ?: return@BossFaceDrawPad
                if (latest.strokes.isNotEmpty()) {
                  draftFrames[selectedFrameIndex] = latest.copy(strokes = latest.strokes.dropLast(1))
                }
              },
              onClear = {
                val latest = draftFrames.getOrNull(selectedFrameIndex) ?: return@BossFaceDrawPad
                draftFrames[selectedFrameIndex] = latest.copy(strokes = emptyList())
              },
              onApplySkullTemplate = {
                val latest = draftFrames.getOrNull(selectedFrameIndex) ?: return@BossFaceDrawPad
                draftFrames[selectedFrameIndex] = latest.copy(strokes = generateSkullStarterStrokes())
              },
              accentColor = accentColor,
              canvasSize = 210.dp,
              canvasTestTag = "boss_anim_draw_canvas",
            )
          }
        }

        // Save / Cancel animation
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              isPreviewPlaying = false
              isEditing = false
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("Cancelar", color = TextSecondary)
          }
          Button(
            onClick = {
              val clean = animName.trim()
              if (clean.isEmpty()) {
                editorError = "Poné un nombre para la animación."
                return@Button
              }
              val encodedFrames =
                draftFrames.mapNotNull { fr ->
                  val b64 =
                    fr.importedPhotoBase64.ifBlank { renderStrokesToAnimFrameBase64(fr.strokes) }
                  b64.takeIf { it.isNotBlank() }
                }
              if (encodedFrames.isEmpty()) {
                editorError = "Agregá al menos 1 fotograma."
                return@Button
              }
              isPreviewPlaying = false
              onSaveAnimation(
                BossAnimationDef(
                  name = clean,
                  frameDurationMs = frameDurationMs,
                  framesBase64 = encodedFrames,
                ),
                editingIndex,
              )
              isEditing = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = NightBgTop),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1.4f).height(48.dp).testTag("boss_anim_save_button"),
          ) {
            Text("Guardar animación", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
  }

  // Saved Animations List Card
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.Movie, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(20.dp))
          Text(
            text = "Animaciones del Jefe (${animations.size})",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Text(
        text = "Creá animaciones fotograma a fotograma con su nombre exacto y vinculalas en la pestaña Sonidos.",
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )

      if (!isEditing) {
        Button(
          onClick = { startNewAnimation() },
          colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("boss_create_animation_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Crear nueva animación", fontWeight = FontWeight.Bold)
        }
      }

      if (animations.isEmpty()) {
        Text(
          text = "Todavía no creaste animaciones para este jefe.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      } else {
        animations.forEachIndexed { idx, anim ->
          SavedBossAnimationRow(
            anim = anim,
            onEdit = { startEditExisting(idx) },
            onDelete = { onDeleteAnimation(idx) },
          )
        }
      }
    }
  }
}

@Composable
private fun SavedBossAnimationRow(
  anim: BossAnimationDef,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  var frameIndex by remember(anim.name, anim.framesBase64.size) { mutableIntStateOf(0) }
  LaunchedEffect(anim.framesBase64, anim.frameDurationMs) {
    if (anim.framesBase64.size <= 1) return@LaunchedEffect
    while (true) {
      delay(anim.frameDurationMs.coerceIn(80, 2000).toLong())
      frameIndex = (frameIndex + 1) % anim.framesBase64.size
    }
  }
  val frameB64 = anim.framesBase64.getOrNull(frameIndex).orEmpty()
  val bmp = remember(frameB64) { BossFaceImageCodec.decodeFaceBitmap(frameB64) }

  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(14.dp)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131826))
            .border(1.dp, GoldenAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        if (bmp != null) {
          Image(
            bitmap = bmp,
            contentDescription = anim.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = anim.name,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${anim.framesBase64.size} fotogramas · ${anim.frameDurationMs} ms/fr",
          style = MaterialTheme.typography.bodySmall,
          color = ElectricCyan,
        )
      }
      IconButton(onClick = onEdit) {
        Icon(Icons.Rounded.Edit, contentDescription = "Editar animación", tint = GoldenAmber)
      }
      IconButton(onClick = onDelete) {
        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar animación", tint = CoralFlame)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BossSoundsStudioTab(
  screamsEnabled: Boolean,
  onToggleScreamsEnabled: (Boolean) -> Unit,
  screamTriggers: List<BossScreamTrigger>,
  animations: List<BossAnimationDef>,
  bossMaxHp: Int,
  onAddScream: () -> Unit,
  onUpdateScream: (Int, BossScreamTrigger) -> Unit,
  onDeleteScream: (Int) -> Unit,
  onPreviewScreamSound: (soundPresetId: String, customAudioUri: String) -> Unit,
  onGoToAnimationsTab: () -> Unit,
) {
  val context = LocalContext.current
  var pendingImportIndex by remember { mutableStateOf<Int?>(null) }

  val audioPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      val targetIdx = pendingImportIndex
      pendingImportIndex = null
      if (uri != null && targetIdx != null && targetIdx in screamTriggers.indices) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        val label = resolveAudioFileDisplayName(context, uri)
        val cur = screamTriggers[targetIdx]
        onUpdateScream(
          targetIdx,
          cur.copy(
            soundPresetId = BossScreamSoundPreset.CUSTOM_AUDIO.id,
            customAudioUri = uri.toString(),
            customAudioLabel = label,
          ),
        )
        onPreviewScreamSound(BossScreamSoundPreset.CUSTOM_AUDIO.id, uri.toString())
      }
    }

  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth().border(1.dp, CoralFlame.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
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
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(20.dp))
            Text(
              text = "¿Querés que la calavera / jefe grite?",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "Activá gritos personalizados por cantidad de vida con sonido propio y animación.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
        Switch(
          checked = screamsEnabled,
          onCheckedChange = onToggleScreamsEnabled,
          modifier = Modifier.testTag("boss_screams_enabled_switch"),
        )
      }

      if (screamsEnabled) {
        Button(
          onClick = onAddScream,
          colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("boss_add_scream_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Agregar grito", fontWeight = FontWeight.Bold)
        }
      }
    }
  }

  if (screamsEnabled) {
    if (screamTriggers.isEmpty()) {
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(16.dp)),
      ) {
        Text(
          text = "Sin gritos personalizados todavía (los gritos de Fase 2 y Fase 3 seguirán sonando si están activados). Tocá 'Agregar grito' para elegir a qué vida grita, qué efecto o audio importado suena y qué animación reproduce.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    screamTriggers.forEachIndexed { idx, trigger ->
      val matchedAnim =
        animations.firstOrNull { it.name.trim().equals(trigger.animationName.trim(), ignoreCase = true) }
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(20.dp)),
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
              text = "Grito #${idx + 1}",
              style = MaterialTheme.typography.titleMedium,
              color = GoldenAmber,
              fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              OutlinedButton(
                onClick = { onPreviewScreamSound(trigger.soundPresetId, trigger.customAudioUri) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp).testTag("boss_scream_preview_$idx"),
              ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Probar", color = EmeraldMint, style = MaterialTheme.typography.labelSmall)
              }
              IconButton(onClick = { onDeleteScream(idx) }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar grito", tint = CoralFlame)
              }
            }
          }

          OutlinedTextField(
            value = trigger.triggerHp.toString(),
            onValueChange = { raw ->
              val digits = raw.filter(Char::isDigit).take(9)
              val nextHp = digits.toIntOrNull()?.coerceIn(1, 100_000_000) ?: 1
              onUpdateScream(idx, trigger.copy(triggerHp = nextHp))
            },
            label = { Text("¿A qué vida (HP) grita? (Jefe tiene $bossMaxHp HP)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("boss_scream_hp_input_$idx"),
          )

          Text(
            text = "Efecto de sonido del grito (elegí uno o importá tu propio audio)",
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan,
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            BossScreamSoundPreset.builtInPresets.forEach { preset ->
              val sel = trigger.soundPresetId == preset.id
              FilterChip(
                selected = sel,
                onClick = {
                  onUpdateScream(idx, trigger.copy(soundPresetId = preset.id))
                  onPreviewScreamSound(preset.id, "")
                },
                label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CoralFlame.copy(alpha = 0.25f),
                    selectedLabelColor = TextPrimary,
                  ),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                pendingImportIndex = idx
                audioPickerLauncher.launch(arrayOf("audio/*"))
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp).testTag("boss_scream_import_audio_$idx"),
            ) {
              Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Importar sonido", color = GoldenAmber)
            }
            if (trigger.soundPresetId == BossScreamSoundPreset.CUSTOM_AUDIO.id && trigger.customAudioUri.isNotBlank()) {
              Surface(
                color = EmeraldMint.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Text(
                  text = "🎵 ${trigger.customAudioLabel.ifBlank { "Audio importado" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = EmeraldMint,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
              }
            }
          }

          // Animation selector + exact name input
          OutlinedTextField(
            value = trigger.animationName,
            onValueChange = { onUpdateScream(idx, trigger.copy(animationName = it.take(40))) },
            label = { Text("Nombre exacto de la animación") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("boss_scream_anim_name_input_$idx"),
          )

          if (trigger.animationName.isNotBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (matchedAnim != null) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                Text(
                  text = "Animación '${matchedAnim.name}' lista (${matchedAnim.framesBase64.size} fotogramas)",
                  style = MaterialTheme.typography.labelSmall,
                  color = EmeraldMint,
                )
              } else {
                Text(
                  text = "No existe aún una animación con ese nombre exacto.",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldenAmber,
                )
              }
            }
          }

          Text(
            text = "Animaciones creadas para este jefe (tocá una para elegirla):",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
          if (animations.isEmpty()) {
            OutlinedButton(
              onClick = onGoToAnimationsTab,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Icon(Icons.Rounded.Movie, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Crear animación en pestaña Animaciones", color = GoldenAmber)
            }
          } else {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              animations.forEach { anim ->
                val sel = trigger.animationName.trim().equals(anim.name.trim(), ignoreCase = true)
                FilterChip(
                  selected = sel,
                  onClick = { onUpdateScream(idx, trigger.copy(animationName = anim.name)) },
                  label = { Text("${anim.name} (${anim.framesBase64.size} fr)", style = MaterialTheme.typography.labelSmall) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = EmeraldMint.copy(alpha = 0.25f),
                      selectedLabelColor = EmeraldMint,
                    ),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun resolveAudioFileDisplayName(context: Context, uri: Uri): String {
  return try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      if (idx >= 0 && cursor.moveToFirst()) {
        cursor.getString(idx)?.take(60)
      } else {
        null
      }
    } ?: uri.lastPathSegment?.substringAfterLast('/')?.take(60) ?: "Audio importado"
  } catch (_: Throwable) {
    "Audio importado"
  }
}

internal fun renderStrokesToFaceBase64(strokes: List<BossDrawStroke>): String =
  renderStrokesInternal(strokes, sizePx = 160, isAnimFrame = false)

internal fun renderStrokesToAnimFrameBase64(strokes: List<BossDrawStroke>): String =
  renderStrokesInternal(strokes, sizePx = 112, isAnimFrame = true)

private fun renderStrokesInternal(
  strokes: List<BossDrawStroke>,
  sizePx: Int,
  isAnimFrame: Boolean,
): String {
  val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
  val canvas = AndroidCanvas(bmp)
  canvas.drawColor(0xFF131826.toInt())
  val paint =
    AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
      style = AndroidPaint.Style.STROKE
      strokeCap = AndroidPaint.Cap.ROUND
      strokeJoin = AndroidPaint.Join.ROUND
    }
  for (stroke in strokes) {
    if (stroke.pointsNormalized.isEmpty()) continue
    paint.color = stroke.colorArgb
    paint.strokeWidth = (stroke.strokeWidthFraction * sizePx).coerceAtLeast(2.2f)
    if (stroke.pointsNormalized.size == 1) {
      val pt = stroke.pointsNormalized.first()
      paint.style = AndroidPaint.Style.FILL
      canvas.drawCircle(pt.x * sizePx, pt.y * sizePx, paint.strokeWidth / 2f, paint)
      paint.style = AndroidPaint.Style.STROKE
    } else {
      val path = AndroidPath()
      val first = stroke.pointsNormalized.first()
      path.moveTo(first.x * sizePx, first.y * sizePx)
      for (i in 1 until stroke.pointsNormalized.size) {
        val pt = stroke.pointsNormalized[i]
        path.lineTo(pt.x * sizePx, pt.y * sizePx)
      }
      canvas.drawPath(path, paint)
    }
  }
  val encoded =
    if (isAnimFrame) BossFaceImageCodec.encodeBitmapToAnimFrameBase64(bmp).orEmpty()
    else BossFaceImageCodec.encodeBitmapToFaceBase64(bmp).orEmpty()
  bmp.recycle()
  return encoded
}

internal fun generateSkullStarterStrokes(): List<BossDrawStroke> {
  val white = Color.White.toArgb()
  val red = Color(0xFFFF3B5C).toArgb()
  val outline =
    (0..24).map { i ->
      val a = (i / 24.0) * 2.0 * PI
      Offset(
        x = (0.50 + 0.30 * cos(a)).toFloat(),
        y = (0.42 + 0.27 * sin(a)).toFloat(),
      )
    }
  val jaw = listOf(Offset(0.32f, 0.65f), Offset(0.34f, 0.84f), Offset(0.66f, 0.84f), Offset(0.68f, 0.65f))
  val leftEye =
    (0..12).map { i ->
      val a = (i / 12.0) * 2.0 * PI
      Offset((0.38 + 0.07 * cos(a)).toFloat(), (0.43 + 0.07 * sin(a)).toFloat())
    }
  val rightEye =
    (0..12).map { i ->
      val a = (i / 12.0) * 2.0 * PI
      Offset((0.62 + 0.07 * cos(a)).toFloat(), (0.43 + 0.07 * sin(a)).toFloat())
    }
  val nose = listOf(Offset(0.50f, 0.50f), Offset(0.46f, 0.60f), Offset(0.54f, 0.60f), Offset(0.50f, 0.50f))
  val mouth = listOf(Offset(0.37f, 0.74f), Offset(0.63f, 0.74f))
  return listOf(
    BossDrawStroke(outline, white, 0.045f),
    BossDrawStroke(jaw, white, 0.045f),
    BossDrawStroke(leftEye, red, 0.045f),
    BossDrawStroke(rightEye, red, 0.045f),
    BossDrawStroke(nose, white, 0.032f),
    BossDrawStroke(mouth, white, 0.035f),
  )
}
