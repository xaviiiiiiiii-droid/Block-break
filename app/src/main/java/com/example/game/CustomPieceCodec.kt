package com.example.game

import com.example.data.CustomPiece

object CustomPieceCodec {
  const val MAX_EFFECTIVE_DIM = 10

  data class EncodedPiece(
    val rows: Int,
    val cols: Int,
    val cellsData: String,
    val offsets: List<CellOffset>,
    val wasClamped: Boolean,
  )

  /**
   * Normalizes painted cells to (0,0), expands each cell by [scale] x [scale],
   * and clamps to [MAX_EFFECTIVE_DIM] x [MAX_EFFECTIVE_DIM] so pieces always fit on 8x8 boards.
   */
  fun buildScaledOffsets(
    rawCells: Set<Pair<Int, Int>>,
    scale: Int,
  ): EncodedPiece {
    val safeScale = scale.coerceIn(1, 3)
    if (rawCells.isEmpty()) {
      return EncodedPiece(1, 1, "0:0", listOf(CellOffset(0, 0)), false)
    }
    val minR = rawCells.minOf { it.first }
    val minC = rawCells.minOf { it.second }
    val normalized = rawCells.map { (r, c) -> (r - minR) to (c - minC) }

    val expanded = linkedSetOf<Pair<Int, Int>>()
    var clamped = false
    for ((nr, nc) in normalized) {
      for (dr in 0 until safeScale) {
        for (dc in 0 until safeScale) {
          val er = nr * safeScale + dr
          val ec = nc * safeScale + dc
          if (er < MAX_EFFECTIVE_DIM && ec < MAX_EFFECTIVE_DIM) {
            expanded.add(er to ec)
          } else {
            clamped = true
          }
        }
      }
    }

    val sorted =
      expanded
        .ifEmpty { setOf(0 to 0) }
        .sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
    val offsets = sorted.map { CellOffset(it.first, it.second) }
    val rows = (offsets.maxOfOrNull { it.row } ?: 0) + 1
    val cols = (offsets.maxOfOrNull { it.col } ?: 0) + 1
    val encoded = offsets.joinToString(";") { "${it.row}:${it.col}" }
    return EncodedPiece(
      rows = rows.coerceIn(1, MAX_EFFECTIVE_DIM),
      cols = cols.coerceIn(1, MAX_EFFECTIVE_DIM),
      cellsData = encoded,
      offsets = offsets,
      wasClamped = clamped,
    )
  }

  fun decodeOffsets(cellsData: String): List<CellOffset> {
    if (cellsData.isBlank()) return listOf(CellOffset(0, 0))
    val parsed =
      cellsData
        .split(';')
        .mapNotNull { token ->
          val parts = token.trim().split(':')
          if (parts.size != 2) return@mapNotNull null
          val r = parts[0].toIntOrNull() ?: return@mapNotNull null
          val c = parts[1].toIntOrNull() ?: return@mapNotNull null
          if (r in 0 until MAX_EFFECTIVE_DIM && c in 0 until MAX_EFFECTIVE_DIM) {
            CellOffset(r, c)
          } else {
            null
          }
        }
        .distinct()
    return parsed.ifEmpty { listOf(CellOffset(0, 0)) }
  }

  fun toBlockShape(piece: CustomPiece): BlockShape {
    val offsets = decodeOffsets(piece.cellsData)
    val id = piece.pieceId.ifBlank { piece.id }
    return BlockShape(
      id = id,
      offsets = offsets,
      colorIndex = piece.colorIndex.toInt().coerceIn(0, 6),
      displayName = piece.name.ifBlank { "Pieza" },
    )
  }

  /** Built-in preset templates for quick piece creation in the Piece Editor. */
  val presets: List<Pair<String, Set<Pair<Int, Int>>>> =
    listOf(
      "Cruz +" to setOf(0 to 1, 1 to 0, 1 to 1, 1 to 2, 2 to 1),
      "Marco" to setOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 2, 2 to 0, 2 to 1, 2 to 2),
      "Escalera" to setOf(0 to 0, 1 to 0, 1 to 1, 2 to 1, 2 to 2),
      "Corazón" to setOf(0 to 1, 0 to 3, 1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4, 2 to 1, 2 to 2, 2 to 3, 3 to 2),
      "4×4 Mega" to
        (0..3).flatMap { r -> (0..3).map { c -> r to c } }.toSet(),
      "8×8 Bloque" to
        (0..7).flatMap { r -> (0..7).map { c -> r to c } }.toSet(),
      "10×10 Total" to
        (0..9).flatMap { r -> (0..9).map { c -> r to c } }.toSet(),
    )

  /** Friendly Spanish short label for built-in or custom shapes (used in Admin Piece Spawner). */
  fun friendlyName(shape: BlockShape): String {
    if (shape.displayName.isNotBlank()) return shape.displayName
    return when (shape.id) {
      "dot_1" -> "1×1"
      "line_h2" -> "1×2 H"
      "line_v2" -> "2×1 V"
      "line_h3" -> "1×3 H"
      "line_v3" -> "3×1 V"
      "line_h4" -> "1×4 H"
      "line_v4" -> "4×1 V"
      "line_h5" -> "1×5 H"
      "line_v5" -> "5×1 V"
      "sq_2x2" -> "2×2"
      "sq_3x3" -> "3×3"
      "rect_2x3" -> "2×3"
      "rect_3x2" -> "3×2"
      "corner_tl" -> "Esq ⌜"
      "corner_tr" -> "Esq ⌝"
      "corner_bl" -> "Esq ⌞"
      "corner_br" -> "Esq ⌟"
      "big_l_tl" -> "L 3×3 ⌜"
      "big_l_tr" -> "L 3×3 ⌝"
      "big_l_bl" -> "L 3×3 ⌞"
      "big_l_br" -> "L 3×3 ⌟"
      "t_down" -> "T ↓"
      "t_up" -> "T ↑"
      "t_right" -> "T →"
      "t_left" -> "T ←"
      "z_h" -> "Z H"
      "s_h" -> "S H"
      "z_v" -> "Z V"
      "s_v" -> "S V"
      "l_1" -> "L Der"
      "l_2" -> "L Izq"
      else -> "${shape.rows}×${shape.cols}"
    }
  }
}
