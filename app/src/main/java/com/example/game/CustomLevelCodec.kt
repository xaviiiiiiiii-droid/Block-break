package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet

enum class CustomLevelMode(
  val id: String,
  val displayName: String,
  val description: String,
  val defaultBoardSize: Int,
  val accentColor: Color,
) {
  CLASSIC(
    id = "CLASSIC",
    displayName = "Clásico 8×8",
    description = "Reglas clásicas de Block Blast sobre tablero 8×8",
    defaultBoardSize = 8,
    accentColor = ElectricCyan,
  ),
  GRAVITY(
    id = "GRAVITY",
    displayName = "Gravedad Loca",
    description = "Los bloques caen al fondo tras cada jugada creando cascadas",
    defaultBoardSize = 8,
    accentColor = Color(0xFF4AD9FF),
  ),
  MINI_6X6(
    id = "MINI_6X6",
    displayName = "Relámpago 6×6",
    description = "Tablero compacto 6×6 de ritmo rápido",
    defaultBoardSize = 6,
    accentColor = EmeraldMint,
  ),
  CHAOS_10X10(
    id = "CHAOS_10X10",
    displayName = "Caos 10×10",
    description = "Tablero colosal 10×10 con puntos ×2",
    defaultBoardSize = 10,
    accentColor = RoyalViolet,
  ),
  BOMBS_MODE(
    id = "BOMBS_MODE",
    displayName = "Bombas Activas",
    description = "Las bombas en el mapa bajan 1 turno en cada jugada",
    defaultBoardSize = 8,
    accentColor = CoralFlame,
  );

  companion object {
    fun fromId(id: String): CustomLevelMode = entries.firstOrNull { it.id == id } ?: CLASSIC
  }
}

enum class CustomLevelGoalTemplate(
  val id: String,
  val title: String,
  val shortLabel: String,
  val description: String,
  val defaultTarget: Int,
  val accentColor: Color,
) {
  GEMS(
    id = "GEMS",
    title = "Destruye las gemas",
    shortLabel = "Gemas",
    description = "Limpia líneas sobre las gemas del mapa para recogerlas",
    defaultTarget = 6,
    accentColor = RoyalViolet,
  ),
  SCORE(
    id = "SCORE",
    title = "Alcanza el puntaje",
    shortLabel = "Puntos",
    description = "Suma la cantidad objetivo de puntos antes de quedarte sin espacio",
    defaultTarget = 500,
    accentColor = GoldenAmber,
  ),
  LINES(
    id = "LINES",
    title = "Completa líneas",
    shortLabel = "Líneas",
    description = "Despeja filas o columnas hasta cumplir la meta",
    defaultTarget = 8,
    accentColor = ElectricCyan,
  ),
  BOMBS(
    id = "BOMBS",
    title = "Desactiva bombas",
    shortLabel = "Bombas",
    description = "Desactiva las bombas del mapa antes de que lleguen a 0",
    defaultTarget = 4,
    accentColor = CoralFlame,
  ),
  ICE(
    id = "ICE",
    title = "Rompe el hielo",
    shortLabel = "Hielo",
    description = "Derrite todos los bloques congelados (requieren 2 líneas)",
    defaultTarget = 6,
    accentColor = Color(0xFF8BF3FF),
  ),
  CLEAR_ALL(
    id = "CLEAR_ALL",
    title = "Limpia el tablero",
    shortLabel = "Despejar",
    description = "Elimina todos los bloques destruibles del nivel",
    defaultTarget = 0,
    accentColor = EmeraldMint,
  );

  companion object {
    fun fromId(id: String): CustomLevelGoalTemplate = entries.firstOrNull { it.id == id } ?: GEMS
  }
}

enum class TilemapBrush(
  val label: String,
  val shortLabel: String,
) {
  BLOCK("Bloque", "Bloque"),
  GEM("Gema", "Gema"),
  BOMB("Bomba", "Bomba"),
  ICE("Hielo (2x)", "Hielo"),
  STONE("Muro Piedra", "Piedra"),
  GOLD("Dorado (+150)", "Oro"),
  ERASER("Borrador", "Borrar"),
}

data class TilemapObjectCounts(
  val normalBlocks: Int = 0,
  val gems: Int = 0,
  val bombs: Int = 0,
  val ice: Int = 0,
  val stones: Int = 0,
  val gold: Int = 0,
) {
  val totalOccupied: Int get() = normalBlocks + gems + bombs + ice + stones + gold
  val destructibleCount: Int get() = normalBlocks + gems + bombs + ice + gold
}

object CustomLevelCodec {

  /** Encodes a square BoardCell grid into a compact comma-separated string (well under 800 chars). */
  fun encodeBoard(board: List<List<BoardCell>>): String {
    val size = board.size
    val tokens = ArrayList<String>(size * size)
    for (r in 0 until size) {
      for (c in 0 until size) {
        val cell = board[r][c]
        val token =
          when {
            !cell.isOccupied -> "."
            cell.isStone -> "S"
            cell.isGold -> "D"
            cell.bombTurns != null -> "M${cell.bombTurns.coerceIn(1, 20)}"
            cell.iceHits > 0 -> "I${(cell.colorIndex ?: 1).mod(7)}"
            cell.hasGem -> "G${(cell.colorIndex ?: 4).mod(7)}"
            else -> "B${(cell.colorIndex ?: 0).mod(7)}"
          }
        tokens.add(token)
      }
    }
    return tokens.joinToString(",")
  }

  /** Decodes a compact tilemap string back into a square BoardCell grid. */
  fun decodeBoard(tilemapData: String, boardSize: Int): List<List<BoardCell>> {
    val safeSize = boardSize.coerceIn(6, 12)
    val tokens = tilemapData.split(",")
    return List(safeSize) { r ->
      List(safeSize) { c ->
        val idx = r * safeSize + c
        val token = tokens.getOrNull(idx)?.trim().orEmpty()
        when {
          token.isEmpty() || token == "." -> BoardCell()
          token == "S" -> BoardCell(colorIndex = 0, isStone = true)
          token == "D" -> BoardCell(colorIndex = 5, isGold = true)
          token.startsWith("M") -> {
            val turns = token.drop(1).toIntOrNull()?.coerceIn(1, 20) ?: 7
            BoardCell(colorIndex = 0, bombTurns = turns)
          }
          token.startsWith("I") -> {
            val col = token.drop(1).toIntOrNull()?.mod(7) ?: 1
            BoardCell(colorIndex = col, iceHits = 1)
          }
          token.startsWith("G") -> {
            val col = token.drop(1).toIntOrNull()?.mod(7) ?: 4
            BoardCell(colorIndex = col, hasGem = true)
          }
          token.startsWith("B") -> {
            val col = token.drop(1).toIntOrNull()?.mod(7) ?: 0
            BoardCell(colorIndex = col)
          }
          else -> BoardCell()
        }
      }
    }
  }

  fun countObjects(board: List<List<BoardCell>>): TilemapObjectCounts {
    var normal = 0
    var gems = 0
    var bombs = 0
    var ice = 0
    var stones = 0
    var gold = 0
    for (row in board) {
      for (cell in row) {
        if (!cell.isOccupied) continue
        when {
          cell.isStone -> stones++
          cell.isGold -> gold++
          cell.bombTurns != null -> bombs++
          cell.iceHits > 0 -> ice++
          cell.hasGem -> gems++
          else -> normal++
        }
      }
    }
    return TilemapObjectCounts(normal, gems, bombs, ice, stones, gold)
  }

  /** Resizes an existing editor board while preserving centered tiles. */
  fun resizeBoard(board: List<List<BoardCell>>, newSize: Int): List<List<BoardCell>> {
    val safeSize = newSize.coerceIn(6, 12)
    if (board.size == safeSize) return board
    val result = MutableList(safeSize) { MutableList(safeSize) { BoardCell() } }
    val oldSize = board.size
    val copySize = minOf(oldSize, safeSize)
    val oldOffset = (oldSize - copySize) / 2
    val newOffset = (safeSize - copySize) / 2
    for (r in 0 until copySize) {
      for (c in 0 until copySize) {
        result[newOffset + r][newOffset + c] = board[oldOffset + r][oldOffset + c]
      }
    }
    return result.map { it.toList() }
  }

  /** Generates a ready-to-play starter tilemap layout for each objective template. */
  fun generateTemplateBoard(
    template: CustomLevelGoalTemplate,
    boardSize: Int,
    bombTurns: Int = 8,
  ): List<List<BoardCell>> {
    val safeSize = boardSize.coerceIn(6, 12)
    val grid = MutableList(safeSize) { MutableList(safeSize) { BoardCell() } }
    val mid = safeSize / 2
    val last = safeSize - 1

    when (template) {
      CustomLevelGoalTemplate.GEMS -> {
        val gemPositions =
          listOf(
            1 to 1,
            1 to (last - 1),
            (mid - 1) to mid,
            mid to (mid - 1),
            (last - 1) to 1,
            (last - 1) to (last - 1),
          )
        gemPositions.forEachIndexed { idx, (r, c) ->
          if (r in 0 until safeSize && c in 0 until safeSize) {
            grid[r][c] = BoardCell(colorIndex = (idx + 2) % 7, hasGem = true)
          }
        }
        grid[0][mid] = BoardCell(colorIndex = 5, isGold = true)
        grid[last][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
      }
      CustomLevelGoalTemplate.SCORE -> {
        // Golden cross in the center with stone corners for tactical scoring
        grid[0][0] = BoardCell(colorIndex = 0, isStone = true)
        grid[0][last] = BoardCell(colorIndex = 0, isStone = true)
        grid[last][0] = BoardCell(colorIndex = 0, isStone = true)
        grid[last][last] = BoardCell(colorIndex = 0, isStone = true)
        grid[mid - 1][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid - 1][mid] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid][mid] = BoardCell(colorIndex = 5, isGold = true)
      }
      CustomLevelGoalTemplate.LINES -> {
        // Checkerboard starter blocks leaving easy line-clear openings
        for (c in 0 until safeSize) {
          if (c != mid && c != mid - 1) {
            grid[mid - 1][c] = BoardCell(colorIndex = c % 7)
            grid[mid][c] = BoardCell(colorIndex = (c + 2) % 7)
          }
        }
        grid[1][mid] = BoardCell(colorIndex = 5, isGold = true)
        grid[last - 1][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
      }
      CustomLevelGoalTemplate.BOMBS -> {
        val bombSpots =
          listOf(
            1 to 1,
            1 to (last - 1),
            (last - 1) to 1,
            (last - 1) to (last - 1),
          )
        bombSpots.forEach { (r, c) ->
          grid[r][c] = BoardCell(colorIndex = 0, bombTurns = bombTurns.coerceIn(4, 15))
        }
        grid[mid - 1][mid - 1] = BoardCell(colorIndex = 2)
        grid[mid][mid] = BoardCell(colorIndex = 3)
      }
      CustomLevelGoalTemplate.ICE -> {
        // Frozen fortress ring in the center
        for (r in (mid - 1)..mid) {
          for (c in 1 until last) {
            if (c != mid) {
              grid[r][c] = BoardCell(colorIndex = 1, iceHits = 1)
            }
          }
        }
        grid[1][mid - 1] = BoardCell(colorIndex = 1, iceHits = 1)
        grid[last - 1][mid] = BoardCell(colorIndex = 1, iceHits = 1)
      }
      CustomLevelGoalTemplate.CLEAR_ALL -> {
        // Cleanable inner diamond pattern
        val pts =
          listOf(
            (mid - 2) to (mid - 1),
            (mid - 2) to mid,
            (mid - 1) to (mid - 2),
            (mid - 1) to (mid + 1),
            mid to (mid - 2),
            mid to (mid + 1),
            (mid + 1) to (mid - 1),
            (mid + 1) to mid,
          )
        pts.forEachIndexed { i, (r, c) ->
          if (r in 0 until safeSize && c in 0 until safeSize) {
            grid[r][c] = BoardCell(colorIndex = i % 7, isGold = i % 3 == 0)
          }
        }
      }
    }
    return grid.map { it.toList() }
  }

  fun formatGoalSummary(goalType: String, goalTarget: Int): String =
    when (CustomLevelGoalTemplate.fromId(goalType)) {
      CustomLevelGoalTemplate.GEMS -> "Destruye $goalTarget gemas"
      CustomLevelGoalTemplate.SCORE -> "Llega a $goalTarget pts"
      CustomLevelGoalTemplate.LINES -> "Completa $goalTarget líneas"
      CustomLevelGoalTemplate.BOMBS -> "Desactiva $goalTarget bombas"
      CustomLevelGoalTemplate.ICE -> "Rompe $goalTarget bloques de hielo"
      CustomLevelGoalTemplate.CLEAR_ALL -> "Despeja todo el tablero"
    }
}
