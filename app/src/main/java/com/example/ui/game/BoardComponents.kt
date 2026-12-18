package com.example.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.ActiveBlockSkin
import com.example.game.BOARD_SIZE
import com.example.game.BlockShape
import com.example.game.BoardCell
import com.example.game.BuiltInSkinStyle
import com.example.game.ExplosionEffectStyle
import com.example.game.GravityBlockMove
import com.example.ui.theme.BlockPalettes
import com.example.ui.theme.CellEmpty
import com.example.ui.theme.CellEmptyBorder
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoard
import com.example.ui.theme.SurfaceBoardBorder
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun DrawScope.drawGlossyCell(
  topLeft: Offset,
  cellSize: Float,
  colorIndex: Int,
  hasGem: Boolean = false,
  bombTurns: Int? = null,
  iceHits: Int = 0,
  isStone: Boolean = false,
  isGold: Boolean = false,
  alpha: Float = 1f,
  activeSkin: ActiveBlockSkin = ActiveBlockSkin.Classic,
) {
  val inset = cellSize * 0.04f
  val drawSize = Size(cellSize - inset * 2f, cellSize - inset * 2f)
  val origin = Offset(topLeft.x + inset, topLeft.y + inset)
  val cornerPx = cellSize * 0.2f
  val radius = CornerRadius(cornerPx, cornerPx)

  if (isStone) {
    // Indestructible metallic obsidian-stone wall block
    drawRoundRect(
      color = Color(0xFF25293A).copy(alpha = alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
    )
    drawRoundRect(
      color = Color(0xFF424963).copy(alpha = alpha),
      topLeft = Offset(origin.x + cellSize * 0.06f, origin.y + cellSize * 0.06f),
      size = Size(drawSize.width - cellSize * 0.12f, drawSize.height - cellSize * 0.12f),
      cornerRadius = CornerRadius(cornerPx * 0.7f, cornerPx * 0.7f),
    )
    drawRoundRect(
      color = Color(0xFF8C96B8).copy(alpha = 0.75f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
      style = Stroke(width = cellSize * 0.06f),
    )
    // Corner rivets
    val rivetOffset = drawSize.width * 0.22f
    val rivetRadius = cellSize * 0.055f
    val rivets =
      listOf(
        Offset(origin.x + rivetOffset, origin.y + rivetOffset),
        Offset(origin.x + drawSize.width - rivetOffset, origin.y + rivetOffset),
        Offset(origin.x + rivetOffset, origin.y + drawSize.height - rivetOffset),
        Offset(origin.x + drawSize.width - rivetOffset, origin.y + drawSize.height - rivetOffset),
      )
    rivets.forEach { pos ->
      drawCircle(color = Color(0xFFCFD7F0).copy(alpha = 0.85f * alpha), radius = rivetRadius, center = pos)
    }
    // Cross steel bars
    drawLine(
      color = Color(0xFF2B3145).copy(alpha = 0.75f * alpha),
      start = Offset(origin.x + drawSize.width * 0.26f, origin.y + drawSize.height * 0.26f),
      end = Offset(origin.x + drawSize.width * 0.74f, origin.y + drawSize.height * 0.74f),
      strokeWidth = cellSize * 0.07f,
    )
    drawLine(
      color = Color(0xFF2B3145).copy(alpha = 0.75f * alpha),
      start = Offset(origin.x + drawSize.width * 0.74f, origin.y + drawSize.height * 0.26f),
      end = Offset(origin.x + drawSize.width * 0.26f, origin.y + drawSize.height * 0.74f),
      strokeWidth = cellSize * 0.07f,
    )
    return
  }

  if (isGold) {
    // Shimmering golden bonus block (+150 pts)
    drawRoundRect(
      color = Color(0xFF9C6200).copy(alpha = alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
    )
    drawRoundRect(
      color = GoldenAmber.copy(alpha = alpha),
      topLeft = origin,
      size = Size(drawSize.width - cellSize * 0.04f, drawSize.height - cellSize * 0.06f),
      cornerRadius = radius,
    )
    drawRoundRect(
      color = Color(0xFFFFF2B2).copy(alpha = 0.85f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
      style = Stroke(width = cellSize * 0.065f),
    )
    val cx = origin.x + drawSize.width / 2f
    val cy = origin.y + drawSize.height / 2f
    val rOuter = drawSize.width * 0.30f
    val rInner = drawSize.width * 0.12f
    val star =
      Path().apply {
        moveTo(cx, cy - rOuter)
        lineTo(cx + rInner, cy - rInner)
        lineTo(cx + rOuter, cy)
        lineTo(cx + rInner, cy + rInner)
        lineTo(cx, cy + rOuter)
        lineTo(cx - rInner, cy + rInner)
        lineTo(cx - rOuter, cy)
        lineTo(cx - rInner, cy - rInner)
        close()
      }
    drawPath(star, color = Color.White.copy(alpha = 0.95f * alpha))
    return
  }

  if (activeSkin.bitmaps.isNotEmpty()) {
    val bmp = activeSkin.bitmaps[colorIndex.mod(activeSkin.bitmaps.size)]
    val clip =
      Path().apply {
        addRoundRect(RoundRect(origin.x, origin.y, origin.x + drawSize.width, origin.y + drawSize.height, radius))
      }
    clipPath(clip) {
      drawImage(
        image = bmp,
        dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt()),
        dstSize = IntSize(drawSize.width.roundToInt().coerceAtLeast(1), drawSize.height.roundToInt().coerceAtLeast(1)),
        alpha = alpha,
      )
    }
    drawRoundRect(
      color = Color.White.copy(alpha = 0.28f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
      style = Stroke(width = cellSize * 0.05f),
    )
  } else {
    val palettes = activeSkin.palettes.ifEmpty { BlockPalettes }
    val palette = palettes[colorIndex.mod(palettes.size)]

    // Deep bottom/right shadow bevel
    drawRoundRect(
      color = palette.shadow.copy(alpha = alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
    )

    // Main glossy face slightly offset up-left
    val bevel = cellSize * 0.1f
    drawRoundRect(
      color = palette.base.copy(alpha = alpha),
      topLeft = origin,
      size = Size(drawSize.width - bevel * 0.45f, drawSize.height - bevel * 0.65f),
      cornerRadius = radius,
    )

    when (activeSkin.style) {
      BuiltInSkinStyle.NEON -> {
        drawRoundRect(
          color = palette.highlight.copy(alpha = 0.95f * alpha),
          topLeft = origin,
          size = drawSize,
          cornerRadius = radius,
          style = Stroke(width = cellSize * 0.08f),
        )
        drawRoundRect(
          color = palette.highlight.copy(alpha = 0.45f * alpha),
          topLeft = Offset(origin.x + drawSize.width * 0.24f, origin.y + drawSize.height * 0.24f),
          size = Size(drawSize.width * 0.52f, drawSize.height * 0.52f),
          cornerRadius = CornerRadius(cellSize * 0.1f, cellSize * 0.1f),
          style = Stroke(width = cellSize * 0.04f),
        )
      }
      BuiltInSkinStyle.CRYSTAL -> {
        val cx = origin.x + drawSize.width / 2f
        val cy = origin.y + drawSize.height / 2f
        val facet =
          Path().apply {
            moveTo(cx, origin.y + drawSize.height * 0.12f)
            lineTo(origin.x + drawSize.width * 0.88f, cy)
            lineTo(cx, origin.y + drawSize.height * 0.88f)
            lineTo(origin.x + drawSize.width * 0.12f, cy)
            close()
          }
        drawPath(facet, color = palette.highlight.copy(alpha = 0.55f * alpha))
        drawRoundRect(
          color = Color.White.copy(alpha = 0.7f * alpha),
          topLeft = origin,
          size = drawSize,
          cornerRadius = radius,
          style = Stroke(width = cellSize * 0.05f),
        )
      }
      BuiltInSkinStyle.GALAXY -> {
        drawCircle(
          color = Color.White.copy(alpha = 0.85f * alpha),
          radius = cellSize * 0.055f,
          center = Offset(origin.x + drawSize.width * 0.28f, origin.y + drawSize.height * 0.3f),
        )
        drawCircle(
          color = palette.highlight.copy(alpha = 0.9f * alpha),
          radius = cellSize * 0.045f,
          center = Offset(origin.x + drawSize.width * 0.72f, origin.y + drawSize.height * 0.65f),
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.65f * alpha),
          radius = cellSize * 0.03f,
          center = Offset(origin.x + drawSize.width * 0.68f, origin.y + drawSize.height * 0.28f),
        )
      }
      else -> {
        val highlightHeight = drawSize.height * 0.26f
        drawRoundRect(
          color = palette.highlight.copy(alpha = 0.55f * alpha),
          topLeft = Offset(origin.x + cellSize * 0.1f, origin.y + cellSize * 0.08f),
          size = Size(drawSize.width * 0.65f, highlightHeight),
          cornerRadius = CornerRadius(cellSize * 0.12f, cellSize * 0.12f),
        )
      }
    }
  }

  if (hasGem) {
    val cx = origin.x + drawSize.width / 2f
    val cy = origin.y + drawSize.height / 2f
    val r = drawSize.width * 0.27f
    val diamond =
      Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r, cy)
        close()
      }
    drawPath(diamond, color = Color.White.copy(alpha = 0.92f * alpha))
    drawPath(diamond, color = GoldenAmber.copy(alpha = 0.9f * alpha), style = Stroke(width = cellSize * 0.06f))
  }

  if (bombTurns != null) {
    val cx = origin.x + drawSize.width / 2f
    val cy = origin.y + drawSize.height / 2f
    val danger = bombTurns <= 2
    val ringColor = if (danger) CoralFlame else GoldenAmber
    drawRoundRect(
      color = ringColor.copy(alpha = 0.95f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
      style = Stroke(width = cellSize * 0.09f),
    )
    drawCircle(
      color = Color(0xFF161326).copy(alpha = 0.92f * alpha),
      radius = drawSize.width * 0.34f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = ringColor.copy(alpha = 0.9f * alpha),
      radius = drawSize.width * 0.34f,
      center = Offset(cx, cy),
      style = Stroke(width = cellSize * 0.06f),
    )
    // Fuse spark
    drawCircle(
      color = Color.White.copy(alpha = 0.95f * alpha),
      radius = drawSize.width * 0.08f,
      center = Offset(cx + drawSize.width * 0.24f, cy - drawSize.height * 0.24f),
    )
    val paint =
      android.graphics.Paint().apply {
        color = if (danger) android.graphics.Color.rgb(255, 110, 110) else android.graphics.Color.WHITE
        textSize = drawSize.width * 0.44f
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
        isFakeBoldText = true
      }
    val baseline = cy - (paint.descent() + paint.ascent()) / 2f
    drawContext.canvas.nativeCanvas.drawText(bombTurns.coerceAtLeast(0).toString(), cx, baseline, paint)
  }

  if (iceHits > 0) {
    // Translucent frost armor layer (takes 1 extra line clear to melt)
    drawRoundRect(
      color = Color(0xFF9DF3FF).copy(alpha = 0.42f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
    )
    drawRoundRect(
      color = Color(0xFFE3FCFF).copy(alpha = 0.92f * alpha),
      topLeft = origin,
      size = drawSize,
      cornerRadius = radius,
      style = Stroke(width = cellSize * 0.09f),
    )
    // Diagonal ice glare & crystal crack lines
    drawLine(
      color = Color.White.copy(alpha = 0.85f * alpha),
      start = Offset(origin.x + drawSize.width * 0.18f, origin.y + drawSize.height * 0.36f),
      end = Offset(origin.x + drawSize.width * 0.42f, origin.y + drawSize.height * 0.16f),
      strokeWidth = cellSize * 0.06f,
    )
    drawLine(
      color = Color.White.copy(alpha = 0.72f * alpha),
      start = Offset(origin.x + drawSize.width * 0.56f, origin.y + drawSize.height * 0.82f),
      end = Offset(origin.x + drawSize.width * 0.84f, origin.y + drawSize.height * 0.54f),
      strokeWidth = cellSize * 0.05f,
    )
  }
}

private data class BlastShard(
  val normX: Float,
  val normY: Float,
  val velX: Float,
  val velY: Float,
  val sizeScale: Float,
  val colorIndex: Int,
  val isSpark: Boolean,
)

private fun buildBlastShards(
  rows: Set<Int>,
  cols: Set<Int>,
  gridSize: Int,
  seed: Int,
): List<BlastShard> {
  if (rows.isEmpty() && cols.isEmpty()) return emptyList()
  val rng = kotlin.random.Random(seed * 7919 + rows.hashCode() * 31 + cols.hashCode())
  val origins = mutableListOf<Pair<Int, Int>>()
  for (r in rows) {
    for (c in 0 until gridSize) origins.add(r to c)
  }
  for (c in cols) {
    for (r in 0 until gridSize) {
      if (r !in rows) origins.add(r to c)
    }
  }
  val result = ArrayList<BlastShard>(origins.size * 2)
  for ((r, c) in origins) {
    val cx = (c + 0.5f) / gridSize
    val cy = (r + 0.5f) / gridSize
    repeat(2) { idx ->
      val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
      val speed = 0.08f + rng.nextFloat() * 0.28f
      result.add(
        BlastShard(
          normX = cx + (rng.nextFloat() - 0.5f) * 0.04f,
          normY = cy + (rng.nextFloat() - 0.5f) * 0.04f,
          velX = cos(angle) * speed,
          velY = sin(angle) * speed - 0.08f,
          sizeScale = 0.25f + rng.nextFloat() * 0.35f,
          colorIndex = rng.nextInt(BlockPalettes.size),
          isSpark = idx == 1,
        )
      )
    }
  }
  return result
}

@Composable
fun BlockBoardView(
  board: List<List<BoardCell>>,
  previewCells: Set<Pair<Int, Int>>,
  previewColorIndex: Int?,
  previewClearRows: Set<Int>,
  previewClearCols: Set<Int>,
  blastAnimKey: Int,
  lastClearedRows: Set<Int>,
  lastClearedCols: Set<Int>,
  modifier: Modifier = Modifier,
  gridSize: Int = board.size.coerceAtLeast(BOARD_SIZE.coerceAtMost(6)),
  activeSkin: ActiveBlockSkin = ActiveBlockSkin.Classic,
  explosionEffect: ExplosionEffectStyle = ExplosionEffectStyle.CLASSIC,
  effectPrimaryColor: Color? = null,
  effectSecondaryColor: Color? = null,
  gravityFallAnimKey: Int = 0,
  fallingBlocks: List<GravityBlockMove> = emptyList(),
) {
  val effectiveGridSize = board.size.coerceAtLeast(1)
  val blastProgress = remember { Animatable(1f) }
  val fallProgress = remember { Animatable(1f) }
  val fallingDestSet =
    remember(gravityFallAnimKey, fallingBlocks) {
      if (gravityFallAnimKey > 0) fallingBlocks.map { it.toRow to it.toCol }.toSet()
      else emptySet()
    }
  val shards =
    remember(blastAnimKey, lastClearedRows, lastClearedCols, effectiveGridSize) {
      if (blastAnimKey > 0) {
        buildBlastShards(lastClearedRows, lastClearedCols, effectiveGridSize, blastAnimKey)
      } else {
        emptyList()
      }
    }

  LaunchedEffect(blastAnimKey) {
    if (blastAnimKey > 0) {
      blastProgress.snapTo(0f)
      blastProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      )
    }
  }

  LaunchedEffect(gravityFallAnimKey) {
    if (gravityFallAnimKey > 0 && fallingBlocks.isNotEmpty()) {
      fallProgress.snapTo(0f)
      fallProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 225, easing = FastOutLinearInEasing),
      )
    } else {
      fallProgress.snapTo(1f)
    }
  }

  val isFalling = gravityFallAnimKey > 0 && fallingBlocks.isNotEmpty() && fallProgress.value < 0.999f
  val isBlasting = blastAnimKey > 0 && blastProgress.value < 0.99f
  val flashFade = if (isBlasting) (1f - blastProgress.value).coerceIn(0f, 1f) else 0f
  val effectAccent =
    effectPrimaryColor
      ?: when (explosionEffect) {
        ExplosionEffectStyle.CLASSIC -> GoldenAmber
        ExplosionEffectStyle.LASER -> ElectricCyan
        ExplosionEffectStyle.FIREWORKS -> CoralFlame
        ExplosionEffectStyle.PIXEL -> EmeraldMint
        ExplosionEffectStyle.CONFETTI -> RoyalViolet
        ExplosionEffectStyle.SUPERNOVA -> GoldenAmber
        ExplosionEffectStyle.BLACK_HOLE -> RoyalViolet
        ExplosionEffectStyle.RAINBOW_LIGHTNING -> ElectricCyan
      }
  val borderColor =
    if (flashFade > 0.05f) {
      lerp(SurfaceBoardBorder, effectAccent, flashFade * 0.85f)
    } else {
      SurfaceBoardBorder
    }

  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .background(SurfaceBoard, RoundedCornerShape(22.dp))
        .border(if (flashFade > 0.1f) 3.dp else 2.dp, borderColor, RoundedCornerShape(22.dp))
        .padding(8.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val gap = size.width * 0.015f
      val cellSize = (size.width - gap * (effectiveGridSize - 1)) / effectiveGridSize
      val cellCorner = CornerRadius(cellSize * 0.18f, cellSize * 0.18f)

      // 1. Draw recessed grid cells and occupied blocks
      for (r in 0 until effectiveGridSize) {
        for (c in 0 until effectiveGridSize) {
          val x = c * (cellSize + gap)
          val y = r * (cellSize + gap)
          val topLeft = Offset(x, y)

          drawRoundRect(
            color = CellEmpty,
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = cellCorner,
          )
          drawRoundRect(
            color = CellEmptyBorder.copy(alpha = 0.6f),
            topLeft = topLeft,
            size = Size(cellSize, cellSize),
            cornerRadius = cellCorner,
            style = Stroke(width = 1.dp.toPx()),
          )

          val cell = board[r][c]
          val inClearPreview = r in previewClearRows || c in previewClearCols
          val hiddenForFall = isFalling && (r to c) in fallingDestSet
          if (cell.isOccupied && !hiddenForFall) {
            val drawColor =
              if (inClearPreview && previewColorIndex != null && !cell.isStone && !cell.isGold) previewColorIndex
              else (cell.colorIndex ?: 0)
            drawGlossyCell(
              topLeft = topLeft,
              cellSize = cellSize,
              colorIndex = drawColor,
              hasGem = cell.hasGem,
              bombTurns = cell.bombTurns,
              iceHits = cell.iceHits,
              isStone = cell.isStone,
              isGold = cell.isGold,
              alpha = if (inClearPreview && !cell.isStone) 0.92f else 1f,
              activeSkin = activeSkin,
            )
            if (inClearPreview && !cell.isStone) {
              drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = topLeft,
                size = Size(cellSize, cellSize),
                cornerRadius = cellCorner,
                style = Stroke(width = 2.dp.toPx()),
              )
            }
          }
        }
      }

      // 1b. Draw fast-falling gravity blocks smoothly sliding into place
      if (isFalling) {
        val t = fallProgress.value.coerceIn(0f, 1f)
        for (move in fallingBlocks) {
          val curRow = move.fromRow + (move.toRow - move.fromRow) * t
          val curCol = move.fromCol + (move.toCol - move.fromCol) * t
          val fx = curCol * (cellSize + gap)
          val fy = curRow * (cellSize + gap)
          if (t in 0.08f..0.95f) {
            val prevT = (t - 0.14f).coerceAtLeast(0f)
            val tx = (move.fromCol + (move.toCol - move.fromCol) * prevT) * (cellSize + gap)
            val ty = (move.fromRow + (move.toRow - move.fromRow) * prevT) * (cellSize + gap)
            drawGlossyCell(
              topLeft = Offset(tx, ty),
              cellSize = cellSize,
              colorIndex = move.cell.colorIndex ?: 0,
              hasGem = false,
              alpha = 0.24f * (1f - t * 0.4f),
              activeSkin = activeSkin,
            )
          }
          drawGlossyCell(
            topLeft = Offset(fx, fy),
            cellSize = cellSize,
            colorIndex = move.cell.colorIndex ?: 0,
            hasGem = move.cell.hasGem,
            bombTurns = move.cell.bombTurns,
            iceHits = move.cell.iceHits,
            isStone = move.cell.isStone,
            isGold = move.cell.isGold,
            alpha = 1f,
            activeSkin = activeSkin,
          )
        }
      }

      // 2. Draw ghost preview cells for dragged piece
      if (previewColorIndex != null && previewCells.isNotEmpty()) {
        for ((r, c) in previewCells) {
          if (r in 0 until effectiveGridSize && c in 0 until effectiveGridSize) {
            val x = c * (cellSize + gap)
            val y = r * (cellSize + gap)
            drawGlossyCell(
              topLeft = Offset(x, y),
              cellSize = cellSize,
              colorIndex = previewColorIndex,
              hasGem = false,
              alpha = 0.48f,
              activeSkin = activeSkin,
            )
            drawRoundRect(
              color = Color.White.copy(alpha = 0.7f),
              topLeft = Offset(x, y),
              size = Size(cellSize, cellSize),
              cornerRadius = cellCorner,
              style = Stroke(width = 1.5.dp.toPx()),
            )
          }
        }
      }

      // 3. Draw juicy line-clear shockwaves + exploding particle shards themed by explosionEffect
      if (isBlasting) {
        val t = blastProgress.value
        val beamAlpha = (1f - t * 1.15f).coerceIn(0f, 1f)
        if (beamAlpha > 0.01f) {
          val beamBase =
            effectPrimaryColor
              ?: when (explosionEffect) {
                ExplosionEffectStyle.CLASSIC -> GoldenAmber
                ExplosionEffectStyle.LASER -> ElectricCyan
                ExplosionEffectStyle.FIREWORKS -> CoralFlame
                ExplosionEffectStyle.PIXEL -> EmeraldMint
                ExplosionEffectStyle.CONFETTI -> RoyalViolet
                ExplosionEffectStyle.SUPERNOVA -> GoldenAmber
                ExplosionEffectStyle.BLACK_HOLE -> RoyalViolet
                ExplosionEffectStyle.RAINBOW_LIGHTNING -> ElectricCyan
              }
          val outerGlow = beamBase.copy(alpha = beamAlpha * 0.52f)
          val coreBeam = (effectSecondaryColor ?: Color.White).copy(alpha = beamAlpha * 0.94f)
          val expand = cellSize * (if (explosionEffect == ExplosionEffectStyle.LASER) 0.24f else 0.16f) * t

          for (r in lastClearedRows) {
            val y = r * (cellSize + gap)
            drawRoundRect(
              color = outerGlow,
              topLeft = Offset(0f, y - expand),
              size = Size(size.width, cellSize + expand * 2f),
              cornerRadius = cellCorner,
            )
            drawRoundRect(
              color = coreBeam,
              topLeft = Offset(0f, y + cellSize * (0.25f * t)),
              size = Size(size.width, cellSize * (1f - 0.5f * t)),
              cornerRadius = cellCorner,
            )
            if (explosionEffect == ExplosionEffectStyle.LASER) {
              val cy = y + cellSize / 2f
              drawLine(
                color = (effectPrimaryColor ?: ElectricCyan).copy(alpha = beamAlpha),
                start = Offset(0f, cy),
                end = Offset(size.width, cy),
                strokeWidth = cellSize * 0.22f * (1f - t * 0.6f),
              )
            }
          }
          for (c in lastClearedCols) {
            val x = c * (cellSize + gap)
            drawRoundRect(
              color = outerGlow,
              topLeft = Offset(x - expand, 0f),
              size = Size(cellSize + expand * 2f, size.height),
              cornerRadius = cellCorner,
            )
            drawRoundRect(
              color = coreBeam,
              topLeft = Offset(x + cellSize * (0.25f * t), 0f),
              size = Size(cellSize * (1f - 0.5f * t), size.height),
              cornerRadius = cellCorner,
            )
            if (explosionEffect == ExplosionEffectStyle.LASER) {
              val cx = x + cellSize / 2f
              drawLine(
                color = (effectPrimaryColor ?: ElectricCyan).copy(alpha = beamAlpha),
                start = Offset(cx, 0f),
                end = Offset(cx, size.height),
                strokeWidth = cellSize * 0.22f * (1f - t * 0.6f),
              )
            }
          }
        }

        // Fireworks & Supernova expanding shockwave rings + Black Hole vortex
        if (explosionEffect == ExplosionEffectStyle.FIREWORKS ||
          explosionEffect == ExplosionEffectStyle.SUPERNOVA ||
          explosionEffect == ExplosionEffectStyle.BLACK_HOLE
        ) {
          val ringAlpha = (1f - t).coerceIn(0f, 1f)
          val ringColor =
            effectPrimaryColor
              ?: when (explosionEffect) {
                ExplosionEffectStyle.SUPERNOVA -> GoldenAmber
                ExplosionEffectStyle.BLACK_HOLE -> RoyalViolet
                else -> GoldenAmber
              }
          val secondRingColor =
            effectSecondaryColor
              ?: when (explosionEffect) {
                ExplosionEffectStyle.SUPERNOVA -> Color.White
                ExplosionEffectStyle.BLACK_HOLE -> ElectricCyan
                else -> CoralFlame
              }
          for (r in lastClearedRows) {
            val cy = r * (cellSize + gap) + cellSize / 2f
            val cx = size.width / 2f
            val radiusFactor =
              if (explosionEffect == ExplosionEffectStyle.BLACK_HOLE) (1f - t * 0.7f) else t
            drawCircle(
              color = ringColor.copy(alpha = ringAlpha * 0.8f),
              radius = size.width * 0.48f * radiusFactor,
              center = Offset(cx, cy),
              style = Stroke(width = 4.5.dp.toPx() * (1f - t * 0.5f)),
            )
          }
          for (c in lastClearedCols) {
            val cx = c * (cellSize + gap) + cellSize / 2f
            val cy = size.height / 2f
            val radiusFactor =
              if (explosionEffect == ExplosionEffectStyle.BLACK_HOLE) (1f - t * 0.7f) else t
            drawCircle(
              color = secondRingColor.copy(alpha = ringAlpha * 0.8f),
              radius = size.height * 0.48f * radiusFactor,
              center = Offset(cx, cy),
              style = Stroke(width = 4.5.dp.toPx() * (1f - t * 0.5f)),
            )
          }
        }

        // Flying particle shards & sparks styled by explosionEffect
        val shardAlpha = (1f - t).coerceIn(0f, 1f)
        if (shardAlpha > 0.02f) {
          val gravity =
            when (explosionEffect) {
              ExplosionEffectStyle.CONFETTI -> 0.48f * t * t
              ExplosionEffectStyle.LASER -> 0.08f * t * t
              else -> 0.36f * t * t
            }
          val palettes = activeSkin.palettes.ifEmpty { BlockPalettes }
          for (shard in shards) {
            val speedMult = if (explosionEffect == ExplosionEffectStyle.FIREWORKS) 1.45f else 1f
            val px = (shard.normX + shard.velX * speedMult * t) * size.width
            val py = (shard.normY + shard.velY * speedMult * t + gravity) * size.height
            val pSize = cellSize * shard.sizeScale * (1f - 0.45f * t)
            val palette = palettes[shard.colorIndex.mod(palettes.size)]
            when (explosionEffect) {
              ExplosionEffectStyle.LASER -> {
                val endX = px + shard.velX * size.width * 0.14f
                val endY = py + shard.velY * size.height * 0.14f
                drawLine(
                  color = if (shard.isSpark) Color.White.copy(alpha = shardAlpha) else ElectricCyan.copy(alpha = shardAlpha),
                  start = Offset(px, py),
                  end = Offset(endX, endY),
                  strokeWidth = (pSize * 0.32f).coerceAtLeast(2f),
                )
              }
              ExplosionEffectStyle.FIREWORKS -> {
                val c = if (shard.isSpark) GoldenAmber else palette.highlight
                drawCircle(
                  color = c.copy(alpha = shardAlpha * 0.95f),
                  radius = pSize * 0.56f,
                  center = Offset(px, py),
                )
                drawCircle(
                  color = Color.White.copy(alpha = shardAlpha * 0.85f),
                  radius = pSize * 0.22f,
                  center = Offset(px, py),
                )
              }
              ExplosionEffectStyle.PIXEL -> {
                val snapStep = (cellSize * 0.18f).coerceAtLeast(4f)
                val qx = (px / snapStep).roundToInt() * snapStep
                val qy = (py / snapStep).roundToInt() * snapStep
                val pixColor = if (shard.isSpark) EmeraldMint else palette.base
                drawRect(
                  color = pixColor.copy(alpha = shardAlpha),
                  topLeft = Offset(qx - pSize / 2f, qy - pSize / 2f),
                  size = Size(pSize * 1.05f, pSize * 1.05f),
                )
              }
              ExplosionEffectStyle.CONFETTI -> {
                val ribbonW = pSize * (if (shard.isSpark) 1.35f else 0.55f)
                val ribbonH = pSize * (if (shard.isSpark) 0.48f else 1.35f)
                drawRoundRect(
                  color = palette.highlight.copy(alpha = shardAlpha),
                  topLeft = Offset(px - ribbonW / 2f, py - ribbonH / 2f),
                  size = Size(ribbonW, ribbonH),
                  cornerRadius = CornerRadius(ribbonW * 0.2f, ribbonW * 0.2f),
                )
              }
              ExplosionEffectStyle.CLASSIC -> {
                if (shard.isSpark) {
                  drawCircle(
                    color = Color.White.copy(alpha = shardAlpha * 0.9f),
                    radius = pSize * 0.52f,
                    center = Offset(px, py),
                  )
                } else {
                  drawRoundRect(
                    color = palette.highlight.copy(alpha = shardAlpha),
                    topLeft = Offset(px - pSize / 2f, py - pSize / 2f),
                    size = Size(pSize, pSize),
                    cornerRadius = CornerRadius(pSize * 0.28f, pSize * 0.28f),
                  )
                }
              }
              ExplosionEffectStyle.SUPERNOVA -> {
                val starColor = if (shard.isSpark) Color.White else GoldenAmber
                drawCircle(
                  color = starColor.copy(alpha = shardAlpha),
                  radius = pSize * 0.75f,
                  center = Offset(px, py),
                )
                drawLine(
                  color = GoldenAmber.copy(alpha = shardAlpha * 0.85f),
                  start = Offset(px - pSize, py),
                  end = Offset(px + pSize, py),
                  strokeWidth = 2.dp.toPx(),
                )
                drawLine(
                  color = Color.White.copy(alpha = shardAlpha * 0.85f),
                  start = Offset(px, py - pSize),
                  end = Offset(px, py + pSize),
                  strokeWidth = 2.dp.toPx(),
                )
              }
              ExplosionEffectStyle.BLACK_HOLE -> {
                val vortexColor = if (shard.isSpark) ElectricCyan else RoyalViolet
                drawCircle(
                  color = Color.Black.copy(alpha = shardAlpha * 0.85f),
                  radius = pSize * 0.6f,
                  center = Offset(px, py),
                )
                drawCircle(
                  color = vortexColor.copy(alpha = shardAlpha),
                  radius = pSize * 0.65f,
                  center = Offset(px, py),
                  style = Stroke(width = 2.5.dp.toPx()),
                )
              }
              ExplosionEffectStyle.RAINBOW_LIGHTNING -> {
                val rainbow = BlockPalettes[shard.colorIndex.mod(BlockPalettes.size)].highlight
                val zigX = px + shard.velX * size.width * 0.16f
                val zigY = py + shard.velY * size.height * 0.16f
                val midX = (px + zigX) / 2f + (if (shard.isSpark) 8f else -8f)
                val midY = (py + zigY) / 2f - 6f
                drawLine(
                  color = rainbow.copy(alpha = shardAlpha),
                  start = Offset(px, py),
                  end = Offset(midX, midY),
                  strokeWidth = 3.dp.toPx(),
                )
                drawLine(
                  color = Color.White.copy(alpha = shardAlpha * 0.9f),
                  start = Offset(midX, midY),
                  end = Offset(zigX, zigY),
                  strokeWidth = 2.dp.toPx(),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PieceShapeCanvas(
  shape: BlockShape,
  cellSize: Dp,
  alpha: Float = 1f,
  activeSkin: ActiveBlockSkin = ActiveBlockSkin.Classic,
  modifier: Modifier = Modifier,
) {
  val gap = cellSize * 0.1f
  val width = cellSize * shape.cols + gap * (shape.cols - 1).coerceAtLeast(0)
  val height = cellSize * shape.rows + gap * (shape.rows - 1).coerceAtLeast(0)

  Canvas(modifier = modifier.size(width = width, height = height)) {
    val cellPx = cellSize.toPx()
    val gapPx = gap.toPx()
    for (offset in shape.offsets) {
      val x = offset.col * (cellPx + gapPx)
      val y = offset.row * (cellPx + gapPx)
      drawGlossyCell(
        topLeft = Offset(x, y),
        cellSize = cellPx,
        colorIndex = shape.colorIndex,
        hasGem = false,
        alpha = alpha,
        activeSkin = activeSkin,
      )
    }
  }
}
