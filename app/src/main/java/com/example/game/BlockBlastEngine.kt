package com.example.game

import kotlin.random.Random

const val BOARD_SIZE = 8

data class BoardCell(
  val colorIndex: Int? = null,
  val hasGem: Boolean = false,
  val bombTurns: Int? = null,
  val iceHits: Int = 0,
  val isStone: Boolean = false,
  val isGold: Boolean = false,
) {
  val isOccupied: Boolean get() = colorIndex != null || isStone
  val hasBomb: Boolean get() = bombTurns != null
  val isFrozen: Boolean get() = iceHits > 0
}

data class TrayPiece(
  val uid: Long,
  val shape: BlockShape,
  val placed: Boolean = false,
)

data class PlacementResult(
  val newBoard: List<List<BoardCell>>,
  val clearedRows: Set<Int>,
  val clearedCols: Set<Int>,
  val gemsCollected: Int,
  val bombsDefused: Int = 0,
  val iceMelted: Int = 0,
  val goldCleared: Int = 0,
  val pointsEarned: Int,
  val newCombo: Int,
  val isBoardEmptyClear: Boolean,
)

enum class GravityDirection(val labelEs: String, val arrow: String) {
  DOWN("Abajo", "↓"),
  LEFT("Izquierda", "←"),
  UP("Arriba", "↑"),
  RIGHT("Derecha", "→");

  fun nextClockwise(): GravityDirection =
    when (this) {
      DOWN -> LEFT
      LEFT -> UP
      UP -> RIGHT
      RIGHT -> DOWN
    }
}

data class GravityBlockMove(
  val fromRow: Int,
  val fromCol: Int,
  val toRow: Int,
  val toCol: Int,
  val cell: BoardCell,
)

data class GravityCascadeResult(
  val finalBoard: List<List<BoardCell>>,
  val cascadeClears: Int,
  val clearedRows: Set<Int>,
  val clearedCols: Set<Int>,
  val bonusPoints: Int,
  val gemsCollected: Int = 0,
  val bombsDefused: Int = 0,
  val iceMelted: Int = 0,
  val goldCleared: Int = 0,
  val fallMoves: List<GravityBlockMove> = emptyList(),
)

object BlockBlastEngine {

  fun emptyBoard(boardSize: Int = BOARD_SIZE): List<List<BoardCell>> =
    List(boardSize) { List(boardSize) { BoardCell() } }

  fun boardForLevel(level: LevelDefinition): List<List<BoardCell>> {
    return List(BOARD_SIZE) { r ->
      List(BOARD_SIZE) { c ->
        val pos = r to c
        when {
          pos in level.gemCells -> BoardCell(colorIndex = level.gemCells[pos], hasGem = true)
          pos in level.presetCells -> BoardCell(colorIndex = level.presetCells[pos], hasGem = false)
          else -> BoardCell()
        }
      }
    }
  }

  fun canPlace(
    board: List<List<BoardCell>>,
    shape: BlockShape,
    anchorRow: Int,
    anchorCol: Int,
  ): Boolean {
    val gridSize = board.size
    for (offset in shape.offsets) {
      val r = anchorRow + offset.row
      val c = anchorCol + offset.col
      if (r !in 0 until gridSize || c !in 0 until gridSize) return false
      if (board[r][c].isOccupied) return false
    }
    return true
  }

  fun previewClears(
    board: List<List<BoardCell>>,
    shape: BlockShape,
    anchorRow: Int,
    anchorCol: Int,
  ): Pair<Set<Int>, Set<Int>> {
    if (!canPlace(board, shape, anchorRow, anchorCol)) {
      return emptySet<Int>() to emptySet()
    }
    val gridSize = board.size
    val placementSet =
      shape.offsets.map { (anchorRow + it.row) to (anchorCol + it.col) }.toSet()

    val fullRows = mutableSetOf<Int>()
    for (r in 0 until gridSize) {
      val complete =
        (0 until gridSize).all { c -> board[r][c].isOccupied || (r to c) in placementSet }
      if (complete) fullRows.add(r)
    }

    val fullCols = mutableSetOf<Int>()
    for (c in 0 until gridSize) {
      val complete =
        (0 until gridSize).all { r -> board[r][c].isOccupied || (r to c) in placementSet }
      if (complete) fullCols.add(c)
    }

    return fullRows to fullCols
  }

  fun comboMultiplier(combo: Int): Int =
    when {
      combo <= 0 -> 1
      combo == 1 -> 2
      combo == 2 -> 4
      combo == 3 -> 5
      combo == 4 -> 8
      else -> 8 + (combo - 4) * 2
    }

  fun rotateShape90(shape: BlockShape): BlockShape {
    val rotated = shape.offsets.map { CellOffset(row = it.col, col = (shape.rows - 1) - it.row) }
    val minRow = rotated.minOf { it.row }
    val minCol = rotated.minOf { it.col }
    val normalized =
      rotated
        .map { CellOffset(it.row - minRow, it.col - minCol) }
        .sortedWith(compareBy<CellOffset> { it.row }.thenBy { it.col })
    return shape.copy(offsets = normalized)
  }

  fun placePiece(
    board: List<List<BoardCell>>,
    shape: BlockShape,
    anchorRow: Int,
    anchorCol: Int,
    currentCombo: Int,
    rules: EngineRules = EngineRules(),
  ): PlacementResult {
    val gridSize = board.size
    val grid = board.map { it.toMutableList() }
    for (offset in shape.offsets) {
      val r = anchorRow + offset.row
      val c = anchorCol + offset.col
      grid[r][c] = BoardCell(colorIndex = shape.colorIndex, hasGem = false)
    }

    val fullRows =
      (0 until gridSize).filter { r -> (0 until gridSize).all { c -> grid[r][c].isOccupied } }.toSet()
    val fullCols =
      (0 until gridSize).filter { c -> (0 until gridSize).all { r -> grid[r][c].isOccupied } }.toSet()

    var gemsCollected = 0
    var bombsDefused = 0
    var iceMelted = 0
    var goldCleared = 0
    for (r in 0 until gridSize) {
      for (c in 0 until gridSize) {
        if (r in fullRows || c in fullCols) {
          val cell = grid[r][c]
          when {
            cell.isStone -> {
              // Indestructible stone walls remain intact when a line clears through them
            }
            cell.iceHits > 0 -> {
              iceMelted++
              grid[r][c] = cell.copy(iceHits = (cell.iceHits - 1).coerceAtLeast(0))
            }
            else -> {
              if (cell.hasGem) gemsCollected++
              if (cell.hasBomb) bombsDefused++
              if (cell.isGold) goldCleared++
              grid[r][c] = BoardCell()
            }
          }
        }
      }
    }

    val linesCleared = fullRows.size + fullCols.size
    val newCombo =
      when {
        linesCleared > 0 -> currentCombo + 1
        rules.keepComboOnNoClear -> currentCombo
        else -> 0
      }
    val isBoardEmptyClear =
      linesCleared > 0 && grid.all { row -> row.all { !it.isOccupied || it.isStone } }

    val placementPoints = rules.pointsPerBlock.coerceIn(1, 500)
    val scaledComboMult =
      if (linesCleared > 0) {
        ((comboMultiplier(newCombo) * rules.comboScalePercent.coerceIn(50, 500)) / 100).coerceAtLeast(1)
      } else {
        1
      }
    val lineBonus =
      if (linesCleared > 0) {
        (linesCleared * rules.pointsPerLine.coerceIn(5, 1000)) * scaledComboMult
      } else {
        0
      }
    val emptyBoardBonus = if (isBoardEmptyClear) rules.emptyBoardBonus.coerceIn(0, 5000) else 0
    val gemBonus = gemsCollected * 30
    val bombBonus = bombsDefused * 120
    val goldBonus = goldCleared * 150
    val iceBonus = iceMelted * 40

    return PlacementResult(
      newBoard = grid.map { it.toList() },
      clearedRows = fullRows,
      clearedCols = fullCols,
      gemsCollected = gemsCollected,
      bombsDefused = bombsDefused,
      iceMelted = iceMelted,
      goldCleared = goldCleared,
      pointsEarned = placementPoints + lineBonus + emptyBoardBonus + gemBonus + bombBonus + goldBonus + iceBonus,
      newCombo = newCombo,
      isBoardEmptyClear = isBoardEmptyClear,
    )
  }

  /** Drops every non-stone occupied block straight down inside its column (stone walls stay anchored). */
  fun applyGravity(board: List<List<BoardCell>>): List<List<BoardCell>> =
    applyDirectionalGravity(board, GravityDirection.DOWN)

  /** Shifts every non-stone occupied block toward [direction] (stone walls stay anchored). */
  fun applyDirectionalGravity(
    board: List<List<BoardCell>>,
    direction: GravityDirection,
  ): List<List<BoardCell>> {
    val gridSize = board.size
    val origins = Array(gridSize) { r -> Array<Pair<Int, Int>?>(gridSize) { c -> if (board[r][c].isOccupied) r to c else null } }
    return applyDirectionalGravityWithOrigins(board, origins, direction).first
  }

  private fun applyDirectionalGravityWithOrigins(
    board: List<List<BoardCell>>,
    origins: Array<Array<Pair<Int, Int>?>>,
    direction: GravityDirection,
  ): Pair<List<List<BoardCell>>, Array<Array<Pair<Int, Int>?>>> {
    val gridSize = board.size
    val next = MutableList(gridSize) { MutableList(gridSize) { BoardCell() } }
    val nextOrigins = Array(gridSize) { Array<Pair<Int, Int>?>(gridSize) { null } }

    when (direction) {
      GravityDirection.DOWN -> {
        for (c in 0 until gridSize) {
          var writeRow = gridSize - 1
          for (r in gridSize - 1 downTo 0) {
            val cell = board[r][c]
            if (cell.isStone) {
              next[r][c] = cell
              nextOrigins[r][c] = origins[r][c]
              writeRow = r - 1
            } else if (cell.isOccupied) {
              while (writeRow >= 0 && board[writeRow][c].isStone) writeRow--
              if (writeRow >= 0) {
                next[writeRow][c] = cell
                nextOrigins[writeRow][c] = origins[r][c]
                writeRow--
              }
            }
          }
        }
      }
      GravityDirection.UP -> {
        for (c in 0 until gridSize) {
          var writeRow = 0
          for (r in 0 until gridSize) {
            val cell = board[r][c]
            if (cell.isStone) {
              next[r][c] = cell
              nextOrigins[r][c] = origins[r][c]
              writeRow = r + 1
            } else if (cell.isOccupied) {
              while (writeRow < gridSize && board[writeRow][c].isStone) writeRow++
              if (writeRow < gridSize) {
                next[writeRow][c] = cell
                nextOrigins[writeRow][c] = origins[r][c]
                writeRow++
              }
            }
          }
        }
      }
      GravityDirection.RIGHT -> {
        for (r in 0 until gridSize) {
          var writeCol = gridSize - 1
          for (c in gridSize - 1 downTo 0) {
            val cell = board[r][c]
            if (cell.isStone) {
              next[r][c] = cell
              nextOrigins[r][c] = origins[r][c]
              writeCol = c - 1
            } else if (cell.isOccupied) {
              while (writeCol >= 0 && board[r][writeCol].isStone) writeCol--
              if (writeCol >= 0) {
                next[r][writeCol] = cell
                nextOrigins[r][writeCol] = origins[r][c]
                writeCol--
              }
            }
          }
        }
      }
      GravityDirection.LEFT -> {
        for (r in 0 until gridSize) {
          var writeCol = 0
          for (c in 0 until gridSize) {
            val cell = board[r][c]
            if (cell.isStone) {
              next[r][c] = cell
              nextOrigins[r][c] = origins[r][c]
              writeCol = c + 1
            } else if (cell.isOccupied) {
              while (writeCol < gridSize && board[r][writeCol].isStone) writeCol++
              if (writeCol < gridSize) {
                next[r][writeCol] = cell
                nextOrigins[r][writeCol] = origins[r][c]
                writeCol++
              }
            }
          }
        }
      }
    }
    return next.map { it.toList() } to nextOrigins
  }

  private fun buildFallMoves(
    finalBoard: List<List<BoardCell>>,
    origins: Array<Array<Pair<Int, Int>?>>,
  ): List<GravityBlockMove> {
    val moves = mutableListOf<GravityBlockMove>()
    for (r in finalBoard.indices) {
      for (c in finalBoard[r].indices) {
        val cell = finalBoard[r][c]
        if (cell.isOccupied && !cell.isStone) {
          val orig = origins[r][c]
          if (orig != null && (orig.first != r || orig.second != c)) {
            moves.add(
              GravityBlockMove(
                fromRow = orig.first,
                fromCol = orig.second,
                toRow = r,
                toCol = c,
                cell = cell,
              )
            )
          }
        }
      }
    }
    return moves
  }

  /** Applies gravity in [direction] repeatedly while newly dropped blocks complete additional rows/columns. */
  fun resolveGravityCascades(
    board: List<List<BoardCell>>,
    direction: GravityDirection = GravityDirection.DOWN,
  ): GravityCascadeResult {
    val gridSize = board.size
    val initialOrigins =
      Array(gridSize) { r ->
        Array<Pair<Int, Int>?>(gridSize) { c -> if (board[r][c].isOccupied) r to c else null }
      }
    var (working, origins) = applyDirectionalGravityWithOrigins(board, initialOrigins, direction)
    var cascadeClears = 0
    var totalBonus = 0
    var totalGems = 0
    var totalBombs = 0
    var totalIce = 0
    var totalGold = 0
    val allRows = mutableSetOf<Int>()
    val allCols = mutableSetOf<Int>()

    repeat(6) {
      val fullRows =
        (0 until gridSize).filter { r -> (0 until gridSize).all { c -> working[r][c].isOccupied } }.toSet()
      val fullCols =
        (0 until gridSize).filter { c -> (0 until gridSize).all { r -> working[r][c].isOccupied } }.toSet()
      if (fullRows.isEmpty() && fullCols.isEmpty()) {
        return GravityCascadeResult(
          finalBoard = working,
          cascadeClears = cascadeClears,
          clearedRows = allRows,
          clearedCols = allCols,
          bonusPoints = totalBonus,
          gemsCollected = totalGems,
          bombsDefused = totalBombs,
          iceMelted = totalIce,
          goldCleared = totalGold,
          fallMoves = buildFallMoves(working, origins),
        )
      }
      val mutableGrid = working.map { it.toMutableList() }
      var changedAny = false
      for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
          if (r in fullRows || c in fullCols) {
            val cell = mutableGrid[r][c]
            when {
              cell.isStone -> Unit
              cell.iceHits > 0 -> {
                totalIce++
                totalBonus += 40
                mutableGrid[r][c] = cell.copy(iceHits = (cell.iceHits - 1).coerceAtLeast(0))
                changedAny = true
              }
              else -> {
                if (cell.hasGem) totalGems++
                if (cell.hasBomb) totalBombs++
                if (cell.isGold) {
                  totalGold++
                  totalBonus += 150
                }
                mutableGrid[r][c] = BoardCell()
                origins[r][c] = null
                changedAny = true
              }
            }
          }
        }
      }
      if (!changedAny) {
        return GravityCascadeResult(
          finalBoard = working,
          cascadeClears = cascadeClears,
          clearedRows = allRows,
          clearedCols = allCols,
          bonusPoints = totalBonus,
          gemsCollected = totalGems,
          bombsDefused = totalBombs,
          iceMelted = totalIce,
          goldCleared = totalGold,
          fallMoves = buildFallMoves(working, origins),
        )
      }
      allRows.addAll(fullRows)
      allCols.addAll(fullCols)
      val lines = fullRows.size + fullCols.size
      cascadeClears += lines
      totalBonus += lines * 80
      val nextPair = applyDirectionalGravityWithOrigins(mutableGrid.map { it.toList() }, origins, direction)
      working = nextPair.first
      origins = nextPair.second
    }
    return GravityCascadeResult(
      finalBoard = working,
      cascadeClears = cascadeClears,
      clearedRows = allRows,
      clearedCols = allCols,
      bonusPoints = totalBonus,
      gemsCollected = totalGems,
      bombsDefused = totalBombs,
      iceMelted = totalIce,
      goldCleared = totalGold,
      fallMoves = buildFallMoves(working, origins),
    )
  }

  fun canPlaceAnywhere(board: List<List<BoardCell>>, shape: BlockShape): Boolean {
    val gridSize = board.size
    for (r in 0 until gridSize) {
      for (c in 0 until gridSize) {
        if (canPlace(board, shape, r, c)) return true
      }
    }
    return false
  }

  fun hasAnyValidMove(
    board: List<List<BoardCell>>,
    trayPieces: List<TrayPiece>,
    allowRotation: Boolean = false,
  ): Boolean {
    return trayPieces.any { piece ->
      if (piece.placed) return@any false
      if (canPlaceAnywhere(board, piece.shape)) return@any true
      if (!allowRotation) return@any false
      var rotated = piece.shape
      repeat(3) {
        rotated = rotateShape90(rotated)
        if (canPlaceAnywhere(board, rotated)) return@any true
      }
      false
    }
  }

  fun generateSmartTray(
    board: List<List<BoardCell>>,
    nextIdStart: Long,
    random: Random = Random.Default,
    maxPieceDim: Int = 5,
    extraShapes: List<BlockShape> = emptyList(),
    traySize: Int = 3,
    smartFitPercent: Int = 70,
  ): List<TrayPiece> {
    val count = traySize.coerceIn(2, 4)
    val fitProb = smartFitPercent.coerceIn(0, 100) / 100f
    val combined = (BlockShapesCatalog.allShapes + extraShapes).distinctBy { it.id }
    val all = combined.filter { it.rows <= maxPieceDim && it.cols <= maxPieceDim }
      .ifEmpty { BlockShapesCatalog.smallShapes }
    val fitting = all.filter { canPlaceAnywhere(board, it) }

    val picked = mutableListOf<BlockShape>()
    if (fitting.isNotEmpty() && (fitProb >= 0.4f || random.nextFloat() < fitProb)) {
      picked.add(fitting[random.nextInt(fitting.size)])
    } else if (fitting.isNotEmpty() && random.nextFloat() < 0.5f) {
      picked.add(fitting[random.nextInt(fitting.size)])
    } else {
      picked.add(all[random.nextInt(all.size)])
    }

    while (picked.size < count) {
      val pool = if (random.nextFloat() < fitProb && fitting.isNotEmpty()) fitting else all
      picked.add(pool[random.nextInt(pool.size)])
    }

    return picked.shuffled(random).mapIndexed { idx, shape ->
      TrayPiece(uid = nextIdStart + idx, shape = shape, placed = false)
    }
  }

  /**
   * Generates a tray where each configured shape has an explicit spawn chance (%)
   * in [weightsByShapeId]. If the sum of configured percentages is under 100%, the remaining
   * percentage falls back to the normal [fallbackPool] (preferring fitting pieces). If the sum
   * is >= 100%, probabilities are normalized proportionally among configured shapes.
   */
  fun generateWeightedTray(
    board: List<List<BoardCell>>,
    nextIdStart: Long,
    allAvailableShapes: List<BlockShape>,
    weightsByShapeId: Map<String, Int>,
    random: Random = Random.Default,
    maxPieceDim: Int = 7,
    traySize: Int = 3,
  ): List<TrayPiece> {
    val count = traySize.coerceIn(2, 4)
    val byId = allAvailableShapes.associateBy { it.id }
    val weightedEntries =
      weightsByShapeId.entries
        .mapNotNull { (id, pct) ->
          val shape = byId[id] ?: return@mapNotNull null
          if (pct <= 0) return@mapNotNull null
          if (shape.rows > board.size || shape.cols > board.size) return@mapNotNull null
          shape to pct.coerceIn(1, 100)
        }

    if (weightedEntries.isEmpty()) {
      return generateSmartTray(board, nextIdStart, random, maxPieceDim, traySize = count)
    }

    val totalPct = weightedEntries.sumOf { it.second }
    val normalPool =
      allAvailableShapes.filter { it.rows <= maxPieceDim && it.cols <= maxPieceDim }
        .ifEmpty { BlockShapesCatalog.smallShapes }
    val fittingNormal = normalPool.filter { canPlaceAnywhere(board, it) }.ifEmpty { normalPool }

    val picked =
      List(count) {
        val rollMax = maxOf(100, totalPct)
        val roll = random.nextInt(rollMax)
        var acc = 0
        var chosen: BlockShape? = null
        for ((shape, weight) in weightedEntries) {
          acc += weight
          if (roll < acc) {
            chosen = shape
            break
          }
        }
        chosen ?: fittingNormal[random.nextInt(fittingNormal.size)]
      }

    return picked.mapIndexed { idx, shape ->
      TrayPiece(uid = nextIdStart + idx, shape = shape, placed = false)
    }
  }
}
