package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.CustomDifficulty
import com.example.data.CustomMap
import com.example.data.GameRulesConfig
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.RoyalViolet
import kotlin.random.Random

data class MusicTrackOption(
  val id: String,
  val title: String,
  val subtitle: String,
  val accentColor: Color,
)

object MusicTracksCatalog {
  val all: List<MusicTrackOption> =
    listOf(
      MusicTrackOption(
        id = "CLASSIC",
        title = "Clásica Original",
        subtitle = "Tema oficial alegre de Block Blast",
        accentColor = ElectricCyan,
      ),
      MusicTrackOption(
        id = "ARCADE_NEON",
        title = "Arcade Neón",
        subtitle = "Sintetizador rápido estilo synthwave 128 BPM",
        accentColor = RoyalViolet,
      ),
      MusicTrackOption(
        id = "LOFI_CHILL",
        title = "Lo-Fi Chill",
        subtitle = "Acordes suaves y relajantes para pensar",
        accentColor = EmeraldMint,
      ),
      MusicTrackOption(
        id = "BOSS_EPIC",
        title = "Batalla Épica",
        subtitle = "Ritmo intenso de jefe con bajos profundos",
        accentColor = CoralFlame,
      ),
      MusicTrackOption(
        id = "RETRO_8BIT",
        title = "Retro 8-Bit",
        subtitle = "Chiptune clásico de consola arcade",
        accentColor = GoldenAmber,
      ),
      MusicTrackOption(
        id = "COSMIC_SPACE",
        title = "Espacio Cósmico",
        subtitle = "Campanas espaciales y atmósfera galáctica",
        accentColor = Color(0xFF64B5F6),
      ),
      MusicTrackOption(
        id = "SILENT",
        title = "Sin Música",
        subtitle = "Silencia la música dejando solo efectos",
        accentColor = Color(0xFF90A4AE),
      ),
    )

  fun findById(id: String): MusicTrackOption = all.firstOrNull { it.id == id } ?: all.first()
}

data class ResolvedDifficulty(
  val id: String,
  val name: String,
  val subtitle: String,
  val accentColor: Color,
  val smartFitPercent: Int,
  val scoreMultiplier: Int,
  val coinMultiplier: Int,
  val maxPieceDim: Int,
  val startingTrashBlocks: Int,
  val bombTurns: Int,
  val gravityEnabled: Boolean,
  val timeLimitSec: Int,
  val isBuiltIn: Boolean,
  val visibilityScope: String = "GLOBAL",
)

object BuiltInDifficultiesCatalog {
  val builtIn: List<ResolvedDifficulty> =
    listOf(
      ResolvedDifficulty(
        id = "chill",
        name = "Relajado",
        subtitle = "Piezas amigables y más espacio para combos",
        accentColor = EmeraldMint,
        smartFitPercent = 95,
        scoreMultiplier = 1,
        coinMultiplier = 1,
        maxPieceDim = 4,
        startingTrashBlocks = 0,
        bombTurns = 0,
        gravityEnabled = false,
        timeLimitSec = 0,
        isBuiltIn = true,
      ),
      ResolvedDifficulty(
        id = "normal",
        name = "Normal",
        subtitle = "Experiencia balanceada clásica",
        accentColor = ElectricCyan,
        smartFitPercent = 70,
        scoreMultiplier = 1,
        coinMultiplier = 1,
        maxPieceDim = 10,
        startingTrashBlocks = 0,
        bombTurns = 0,
        gravityEnabled = false,
        timeLimitSec = 0,
        isBuiltIn = true,
      ),
      ResolvedDifficulty(
        id = "hard",
        name = "Difícil",
        subtitle = "6 bloques iniciales, piezas exigentes y ×2 puntos",
        accentColor = GoldenAmber,
        smartFitPercent = 45,
        scoreMultiplier = 2,
        coinMultiplier = 2,
        maxPieceDim = 10,
        startingTrashBlocks = 6,
        bombTurns = 0,
        gravityEnabled = false,
        timeLimitSec = 0,
        isBuiltIn = true,
      ),
      ResolvedDifficulty(
        id = "nightmare",
        name = "Pesadilla",
        subtitle = "10 bloques iniciales, bombas cada 6 turnos y ×3 puntos",
        accentColor = CoralFlame,
        smartFitPercent = 25,
        scoreMultiplier = 3,
        coinMultiplier = 3,
        maxPieceDim = 10,
        startingTrashBlocks = 10,
        bombTurns = 6,
        gravityEnabled = false,
        timeLimitSec = 0,
        isBuiltIn = true,
      ),
    )

  fun combine(customDifficulties: List<CustomDifficulty>): List<ResolvedDifficulty> {
    val customResolved =
      customDifficulties.map { d ->
        ResolvedDifficulty(
          id = d.difficultyId.ifBlank { d.id },
          name = d.name.ifBlank { "Dificultad" },
          subtitle = d.subtitle.ifBlank { "Dificultad personalizada" },
          accentColor = parseHexColor(d.accentHex, CoralFlame),
          smartFitPercent = d.smartFitPercent.toInt().coerceIn(0, 100),
          scoreMultiplier = d.scoreMultiplier.toInt().coerceIn(1, 10),
          coinMultiplier = d.coinMultiplier.toInt().coerceIn(1, 10),
          maxPieceDim = d.maxPieceDim.toInt().coerceIn(2, 10),
          startingTrashBlocks = d.startingTrashBlocks.toInt().coerceIn(0, 24),
          bombTurns = d.bombTurns.toInt().coerceIn(0, 15),
          gravityEnabled = d.gravityEnabled,
          timeLimitSec = d.timeLimitSec.toInt().coerceIn(0, 600),
          isBuiltIn = false,
          visibilityScope = d.visibilityScope,
        )
      }
    return builtIn + customResolved
  }

  fun resolve(id: String, customDifficulties: List<CustomDifficulty>): ResolvedDifficulty {
    val all = combine(customDifficulties)
    return all.firstOrNull { it.id == id } ?: builtIn[1]
  }
}

data class BuiltInMapPreset(
  val id: String,
  val name: String,
  val subtitle: String,
  val accentColor: Color,
)

object BuiltInMapPresets {
  val all: List<BuiltInMapPreset> =
    listOf(
      BuiltInMapPreset("", "Tablero Vacío", "Clásico limpio sin obstáculos", ElectricCyan),
      BuiltInMapPreset("preset_cross", "Cruz Central", "4 muros de piedra en las esquinas y oro al centro", GoldenAmber),
      BuiltInMapPreset("preset_fortress", "Fortaleza", "Pilares de piedra simétricos para estrategia pro", RoyalViolet),
      BuiltInMapPreset("preset_ice_islands", "Islas de Hielo", "Bloques congelados y gemas en el tablero", Color(0xFF7CE8FF)),
      BuiltInMapPreset("preset_gold_core", "Núcleo Dorado", "Bloques de oro listos para combos masivos", EmeraldMint),
    )

  fun buildBoard(
    mapId: String,
    boardSize: Int,
    customMaps: List<CustomMap>,
  ): List<List<BoardCell>> {
    val custom = customMaps.firstOrNull { it.mapId == mapId || it.id == mapId }
    if (custom != null) {
      val customSize = custom.boardSize.toInt().coerceIn(6, 12)
      return CustomLevelCodec.decodeBoard(custom.tilemapData, customSize)
    }

    val safeSize = boardSize.coerceIn(6, 12)
    val grid = MutableList(safeSize) { MutableList(safeSize) { BoardCell() } }
    val mid = safeSize / 2
    val last = safeSize - 1

    when (mapId) {
      "preset_cross" -> {
        grid[0][0] = BoardCell(colorIndex = 0, isStone = true)
        grid[0][last] = BoardCell(colorIndex = 0, isStone = true)
        grid[last][0] = BoardCell(colorIndex = 0, isStone = true)
        grid[last][last] = BoardCell(colorIndex = 0, isStone = true)
        grid[mid - 1][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid][mid] = BoardCell(colorIndex = 5, isGold = true)
      }
      "preset_fortress" -> {
        grid[1][1] = BoardCell(colorIndex = 0, isStone = true)
        grid[1][last - 1] = BoardCell(colorIndex = 0, isStone = true)
        grid[last - 1][1] = BoardCell(colorIndex = 0, isStone = true)
        grid[last - 1][last - 1] = BoardCell(colorIndex = 0, isStone = true)
        grid[mid - 1][mid] = BoardCell(colorIndex = 4, hasGem = true)
        grid[mid][mid - 1] = BoardCell(colorIndex = 4, hasGem = true)
      }
      "preset_ice_islands" -> {
        for (c in 1 until last step 2) {
          grid[1][c] = BoardCell(colorIndex = 1, iceHits = 1)
          grid[last - 1][c] = BoardCell(colorIndex = 1, iceHits = 1)
        }
        grid[mid][mid] = BoardCell(colorIndex = 3, hasGem = true)
        grid[mid - 1][mid - 1] = BoardCell(colorIndex = 2, hasGem = true)
      }
      "preset_gold_core" -> {
        grid[mid - 1][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid - 1][mid] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid][mid - 1] = BoardCell(colorIndex = 5, isGold = true)
        grid[mid][mid] = BoardCell(colorIndex = 5, isGold = true)
      }
    }
    return grid.map { it.toList() }
  }

  fun sprinkleTrashBlocks(
    board: List<List<BoardCell>>,
    count: Int,
    random: Random = Random.Default,
  ): List<List<BoardCell>> {
    if (count <= 0) return board
    val grid = board.map { it.toMutableList() }
    val empty = mutableListOf<Pair<Int, Int>>()
    for (r in grid.indices) {
      for (c in grid[r].indices) {
        if (!grid[r][c].isOccupied) empty.add(r to c)
      }
    }
    empty.shuffled(random).take(count.coerceAtMost(empty.size / 2)).forEach { (r, c) ->
      grid[r][c] = BoardCell(colorIndex = random.nextInt(7))
    }
    return grid.map { it.toList() }
  }
}

data class EngineRules(
  val pointsPerBlock: Int = 5,
  val pointsPerLine: Int = 25,
  val emptyBoardBonus: Int = 250,
  val comboScalePercent: Int = 100,
  val keepComboOnNoClear: Boolean = false,
  val traySize: Int = 3,
  val smartFitPercent: Int = 70,
  val maxPieceDimension: Int = 7,
  val allowPieceRotation: Boolean = false,
  val autoRescueEnabled: Boolean = false,
  val globalGravityEnabled: Boolean = false,
  val coinsPerLine: Int = 1,
  val goldBlockChancePercent: Int = 0,
  val bombSpawnEnabled: Boolean = false,
  val bombSpawnIntervalMoves: Int = 5,
  val bombInitialTurns: Int = 7,
) {
  companion object {
    fun fromConfig(
      rules: GameRulesConfig,
      difficulty: ResolvedDifficulty,
    ): EngineRules {
      val effectiveBombs = rules.bombSpawnEnabled || difficulty.bombTurns > 0
      val effectiveBombTurns = if (difficulty.bombTurns > 0) difficulty.bombTurns else 7
      return EngineRules(
        pointsPerBlock = rules.pointsPerBlock.toInt().coerceIn(1, 500),
        pointsPerLine = rules.pointsPerLine.toInt().coerceIn(5, 1000),
        emptyBoardBonus = rules.emptyBoardBonus.toInt().coerceIn(0, 5000),
        comboScalePercent = rules.comboScalePercent.toInt().coerceIn(50, 500),
        keepComboOnNoClear = rules.keepComboOnNoClear,
        traySize = rules.traySize.toInt().coerceIn(2, 4),
        smartFitPercent = difficulty.smartFitPercent.coerceIn(0, 100),
        maxPieceDimension = minOf(
          rules.maxPieceDimension.toInt().coerceIn(2, 10),
          difficulty.maxPieceDim.coerceIn(2, 10),
        ),
        allowPieceRotation = rules.allowPieceRotation,
        autoRescueEnabled = rules.autoRescueEnabled,
        globalGravityEnabled = rules.globalGravityEnabled || difficulty.gravityEnabled,
        coinsPerLine = rules.coinsPerLine.toInt().coerceIn(0, 50),
        goldBlockChancePercent = rules.goldBlockChancePercent.toInt().coerceIn(0, 50),
        bombSpawnEnabled = effectiveBombs,
        bombSpawnIntervalMoves = rules.bombSpawnIntervalMoves.toInt().coerceIn(2, 15),
        bombInitialTurns = effectiveBombTurns,
      )
    }
  }
}

data class CustomMatchSpec(
  val title: String = "Partida Personalizada",
  val boardSize: Int = 8,
  val mapId: String = "",
  val difficultyId: String = "normal",
  val gravityEnabled: Boolean = false,
  val allowRotation: Boolean = false,
  val bombsEnabled: Boolean = false,
  val keepCombo: Boolean = false,
  val autoRescue: Boolean = false,
  val traySize: Int = 3,
  val timeLimitSec: Int = 0,
  val moveLimit: Int = 0,
  val targetScore: Int = 0,
  val targetGems: Int = 0,
  val targetLines: Int = 0,
  val scoreMultiplier: Int = 1,
  val coinMultiplier: Int = 1,
  val startingScore: Int = 0,
  val startingCombo: Int = 0,
  val pointsPerBlock: Int = 5,
  val pointsPerLine: Int = 25,
)

fun parseHexColor(hex: String, fallback: Color): Color {
  return try {
    val clean = hex.trim().removePrefix("#")
    val parsed = clean.toLong(16)
    if (clean.length == 6) Color(0xFF000000L or parsed)
    else if (clean.length == 8) Color(parsed)
    else fallback
  } catch (_: Throwable) {
    fallback
  }
}
