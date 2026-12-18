package com.example.game

data class CellOffset(val row: Int, val col: Int)

data class BlockShape(
  val id: String,
  val offsets: List<CellOffset>,
  val colorIndex: Int,
  val displayName: String = "",
) {
  val rows: Int = (offsets.maxOfOrNull { it.row } ?: 0) + 1
  val cols: Int = (offsets.maxOfOrNull { it.col } ?: 0) + 1
  val cellCount: Int = offsets.size
}

enum class LevelGoalType {
  SCORE,
  GEMS,
}

data class LevelDefinition(
  val number: Int,
  val title: String,
  val subtitle: String,
  val goalType: LevelGoalType,
  val targetScore: Int,
  val targetGems: Int,
  val starThresholds: Triple<Int, Int, Int>,
  val presetCells: Map<Pair<Int, Int>, Int>,
  val gemCells: Map<Pair<Int, Int>, Int>,
)

object BlockShapesCatalog {
  private fun offsets(vararg pairs: Pair<Int, Int>): List<CellOffset> =
    pairs.map { CellOffset(it.first, it.second) }

  val allShapes: List<BlockShape> =
    listOf(
      // Single & small lines
      BlockShape("dot_1", offsets(0 to 0), 2),
      BlockShape("line_h2", offsets(0 to 0, 0 to 1), 0),
      BlockShape("line_v2", offsets(0 to 0, 1 to 0), 0),
      BlockShape("line_h3", offsets(0 to 0, 0 to 1, 0 to 2), 3),
      BlockShape("line_v3", offsets(0 to 0, 1 to 0, 2 to 0), 3),
      BlockShape("line_h4", offsets(0 to 0, 0 to 1, 0 to 2, 0 to 3), 2),
      BlockShape("line_v4", offsets(0 to 0, 1 to 0, 2 to 0, 3 to 0), 2),
      BlockShape("line_h5", offsets(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4), 4),
      BlockShape("line_v5", offsets(0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0), 4),

      // Squares & rectangles
      BlockShape("sq_2x2", offsets(0 to 0, 0 to 1, 1 to 0, 1 to 1), 1),
      BlockShape(
        "sq_3x3",
        offsets(
          0 to 0, 0 to 1, 0 to 2,
          1 to 0, 1 to 1, 1 to 2,
          2 to 0, 2 to 1, 2 to 2,
        ),
        6,
      ),
      BlockShape("rect_2x3", offsets(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2), 5),
      BlockShape("rect_3x2", offsets(0 to 0, 0 to 1, 1 to 0, 1 to 1, 2 to 0, 2 to 1), 5),

      // Small corners (3 cells)
      BlockShape("corner_tl", offsets(0 to 0, 0 to 1, 1 to 0), 1),
      BlockShape("corner_tr", offsets(0 to 0, 0 to 1, 1 to 1), 1),
      BlockShape("corner_bl", offsets(0 to 0, 1 to 0, 1 to 1), 4),
      BlockShape("corner_br", offsets(0 to 1, 1 to 0, 1 to 1), 4),

      // Big corners (5 cells)
      BlockShape("big_l_tl", offsets(0 to 0, 0 to 1, 0 to 2, 1 to 0, 2 to 0), 0),
      BlockShape("big_l_tr", offsets(0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2), 0),
      BlockShape("big_l_bl", offsets(0 to 0, 1 to 0, 2 to 0, 2 to 1, 2 to 2), 6),
      BlockShape("big_l_br", offsets(0 to 2, 1 to 2, 2 to 0, 2 to 1, 2 to 2), 6),

      // T-shapes (4 cells)
      BlockShape("t_down", offsets(0 to 0, 0 to 1, 0 to 2, 1 to 1), 4),
      BlockShape("t_up", offsets(0 to 1, 1 to 0, 1 to 1, 1 to 2), 4),
      BlockShape("t_right", offsets(0 to 0, 1 to 0, 2 to 0, 1 to 1), 3),
      BlockShape("t_left", offsets(0 to 1, 1 to 0, 1 to 1, 2 to 1), 3),

      // Z / S shapes (4 cells)
      BlockShape("z_h", offsets(0 to 0, 0 to 1, 1 to 1, 1 to 2), 5),
      BlockShape("s_h", offsets(0 to 1, 0 to 2, 1 to 0, 1 to 1), 5),
      BlockShape("z_v", offsets(0 to 1, 1 to 0, 1 to 1, 2 to 0), 2),
      BlockShape("s_v", offsets(0 to 0, 1 to 0, 1 to 1, 2 to 1), 2),

      // L-shapes (4 cells)
      BlockShape("l_1", offsets(0 to 0, 1 to 0, 2 to 0, 2 to 1), 6),
      BlockShape("l_2", offsets(0 to 1, 1 to 1, 2 to 0, 2 to 1), 6),
    )

  val smallShapes: List<BlockShape> = allShapes.filter { it.cellCount <= 4 }
}

object NormalLevelsCatalog {
  val levels: List<LevelDefinition> =
    listOf(
      LevelDefinition(
        number = 1,
        title = "Calentamiento",
        subtitle = "Alcanza 200 puntos",
        goalType = LevelGoalType.SCORE,
        targetScore = 200,
        targetGems = 0,
        starThresholds = Triple(200, 320, 480),
        presetCells =
          mapOf(
            (3 to 3) to 2,
            (3 to 4) to 2,
            (4 to 3) to 3,
            (4 to 4) to 3,
          ),
        gemCells = emptyMap(),
      ),
      LevelDefinition(
        number = 2,
        title = "Lluvia de Gemas",
        subtitle = "Recoge 4 gemas",
        goalType = LevelGoalType.GEMS,
        targetScore = 0,
        targetGems = 4,
        starThresholds = Triple(150, 280, 420),
        presetCells =
          mapOf(
            (1 to 2) to 4,
            (1 to 5) to 4,
            (6 to 2) to 4,
            (6 to 5) to 4,
          ),
        gemCells =
          mapOf(
            (2 to 2) to 1,
            (2 to 5) to 1,
            (5 to 2) to 1,
            (5 to 5) to 1,
          ),
      ),
      LevelDefinition(
        number = 3,
        title = "El Puente",
        subtitle = "Alcanza 450 puntos",
        goalType = LevelGoalType.SCORE,
        targetScore = 450,
        targetGems = 0,
        starThresholds = Triple(450, 620, 820),
        presetCells =
          mapOf(
            (3 to 0) to 0,
            (3 to 1) to 0,
            (3 to 6) to 0,
            (3 to 7) to 0,
            (4 to 0) to 6,
            (4 to 1) to 6,
            (4 to 6) to 6,
            (4 to 7) to 6,
          ),
        gemCells = emptyMap(),
      ),
      LevelDefinition(
        number = 4,
        title = "Torre de Cristal",
        subtitle = "Recoge 6 gemas",
        goalType = LevelGoalType.GEMS,
        targetScore = 0,
        targetGems = 6,
        starThresholds = Triple(250, 420, 620),
        presetCells =
          mapOf(
            (0 to 3) to 3,
            (0 to 4) to 3,
            (7 to 3) to 3,
            (7 to 4) to 3,
            (3 to 3) to 5,
            (4 to 4) to 5,
          ),
        gemCells =
          mapOf(
            (1 to 1) to 2,
            (1 to 6) to 2,
            (3 to 4) to 1,
            (4 to 3) to 1,
            (6 to 1) to 4,
            (6 to 6) to 4,
          ),
      ),
      LevelDefinition(
        number = 5,
        title = "Esquinas Gemelas",
        subtitle = "Alcanza 700 puntos",
        goalType = LevelGoalType.SCORE,
        targetScore = 700,
        targetGems = 0,
        starThresholds = Triple(700, 950, 1250),
        presetCells =
          mapOf(
            (0 to 0) to 4,
            (0 to 1) to 4,
            (1 to 0) to 4,
            (0 to 7) to 2,
            (0 to 6) to 2,
            (1 to 7) to 2,
            (7 to 0) to 1,
            (6 to 0) to 1,
            (7 to 1) to 1,
            (7 to 7) to 0,
            (6 to 7) to 0,
            (7 to 6) to 0,
          ),
        gemCells = emptyMap(),
      ),
      LevelDefinition(
        number = 6,
        title = "Gran Maestro",
        subtitle = "Recoge 8 gemas y 600 pts",
        goalType = LevelGoalType.GEMS,
        targetScore = 600,
        targetGems = 8,
        starThresholds = Triple(600, 900, 1250),
        presetCells =
          mapOf(
            (2 to 3) to 0,
            (2 to 4) to 0,
            (5 to 3) to 0,
            (5 to 4) to 0,
            (3 to 2) to 6,
            (4 to 2) to 6,
            (3 to 5) to 6,
            (4 to 5) to 6,
          ),
        gemCells =
          mapOf(
            (0 to 2) to 1,
            (0 to 5) to 1,
            (2 to 0) to 2,
            (2 to 7) to 2,
            (5 to 0) to 3,
            (5 to 7) to 3,
            (7 to 2) to 4,
            (7 to 5) to 4,
          ),
      ),
    )

  fun findLevel(number: Int): LevelDefinition =
    levels.firstOrNull { it.number == number } ?: levels.first()
}
