package com.example.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomDifficulty
import com.example.data.CustomGameMode
import com.example.data.CustomLevel
import com.example.data.CustomMap
import com.example.data.GameRepository
import com.example.data.GameRulesConfig
import com.example.game.BOARD_SIZE
import com.example.game.BlockBlastEngine
import com.example.game.BlockShape
import com.example.game.BlockShapesCatalog
import com.example.game.BoardCell
import com.example.game.BossAttackType
import com.example.game.BossCatalog
import com.example.game.BossDef
import com.example.game.BuiltInDifficultiesCatalog
import com.example.game.BuiltInMapPresets
import com.example.game.ChestReward
import com.example.game.ChestRewardRoller
import com.example.game.ChestTier
import com.example.game.CustomLevelCodec
import com.example.game.CustomLevelGoalTemplate
import com.example.game.CustomLevelMode
import com.example.game.CustomMatchSpec
import com.example.game.EngineRules
import com.example.game.GravityBlockMove
import com.example.game.GravityDirection
import com.example.game.LevelDefinition
import com.example.game.LevelGoalType
import com.example.game.NormalLevelsCatalog
import com.example.game.TrayPiece
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MinigameType {
  BLITZ_60,
  GEM_HUNTER,
  MINI_6X6,
  BOMB_DEFUSAL,
  GRAVITY_DROP,
  SHIFTING_GRAVITY,
  MEGA_CHAOS,
}

sealed interface GameMode {
  data object Endless : GameMode

  data class NormalLevel(val levelNumber: Int) : GameMode

  data class Minigame(val type: MinigameType) : GameMode

  data object BossRush : GameMode

  data class CustomLevelPlay(val level: CustomLevel) : GameMode

  data class CustomModePlay(val customMode: CustomGameMode) : GameMode

  data class CustomMatchPlay(val spec: CustomMatchSpec) : GameMode
}

enum class GameStatus {
  PLAYING,
  GAME_OVER,
  LEVEL_COMPLETE,
}

data class GameUiState(
  val mode: GameMode = GameMode.Endless,
  val board: List<List<BoardCell>> = BlockBlastEngine.emptyBoard(),
  val trayPieces: List<TrayPiece> = emptyList(),
  val selectedPieceUid: Long? = null,
  val currentScore: Int = 0,
  val bestScore: Int = 0,
  val comboCount: Int = 0,
  val linesClearedTotal: Int = 0,
  val gemsCollected: Int = 0,
  val targetGems: Int = 0,
  val targetScore: Int = 0,
  val levelDef: LevelDefinition? = null,
  val adminMultiplier: Int = 1,
  val eventScoreMultiplier: Int = 1,
  val activeCoinMultiplier: Int = 1,
  val blastAnimKey: Int = 0,
  val lastClearCount: Int = 0,
  val lastPointsEarned: Int = 0,
  val bestLineClearInMove: Int = 0,
  val bestComboInMatch: Int = 0,
  val lastClearedRows: Set<Int> = emptySet(),
  val lastClearedCols: Set<Int> = emptySet(),
  val calloutText: String? = null,
  val calloutKey: Int = 0,
  val gameStatus: GameStatus = GameStatus.PLAYING,
  val earnedStars: Int = 0,
  val isNewBest: Boolean = false,
  val timeRemainingSec: Int? = null,
  val movesRemaining: Int? = null,
  val coinsEarnedThisMatch: Int = 0,
  val pendingChestReward: ChestReward? = null,
  val activeBoss: BossDef? = null,
  val bossRound: Int = 1,
  val bossName: String = "",
  val bossSubtitle: String = "",
  val bossHp: Int = 0,
  val bossMaxHp: Int = 0,
  val bossMovesUntilAttack: Int = 0,
  val bossAttackInterval: Int = 5,
  val bossPhase: Int = 0,
  val bossScreamAnimKey: Int = 0,
  val lastBossScreamPreset: String = "SKULL_SHRIEK",
  val lastBossScreamAudioUri: String = "",
  val activeBossAnimationName: String = "",
  val activeBossAnimationKey: Int = 0,
  val triggeredBossScreamIds: Set<String> = emptySet(),
  val bossTimedSecondsLeft: Int? = null,
  val bossBlocksThrown: Int = 0,
  val bossHasNextStage: Boolean = false,
  val bossesDefeatedInRun: Int = 0,
  val lastBossDamage: Int = 0,
  val bossHitAnimKey: Int = 0,
  val bossAttackAnimKey: Int = 0,
  val bossDefeatedAnimKey: Int = 0,
  val bombsDefusedCount: Int = 0,
  val activeBombsCount: Int = 0,
  val minBombTurns: Int? = null,
  val bombExploded: Boolean = false,
  val gravityCascadeCount: Int = 0,
  val gravityDirection: GravityDirection = GravityDirection.DOWN,
  val movesUntilGravityShift: Int = 5,
  val gravityFallAnimKey: Int = 0,
  val fallingBlocks: List<GravityBlockMove> = emptyList(),
  val blitzTotalDurationSec: Int = 60,
  val customLevel: CustomLevel? = null,
  val iceMeltedCount: Int = 0,
  val targetIce: Int = 0,
  val targetLines: Int = 0,
  val targetBombs: Int = 0,
  val customRewardSummary: String? = null,
  val godModeEnabled: Boolean = false,
  val liveGravityEnabled: Boolean = false,
  val autoRepeatTrayShapes: List<BlockShape>? = null,
  val weightedSpawnConfig: Map<String, Int> = emptyMap(),
  val availableCustomShapes: List<BlockShape> = emptyList(),
  val activeRules: EngineRules = EngineRules(),
  val activeDifficultyName: String = "Normal",
  val customMatchTitle: String? = null,
  val allowPieceRotation: Boolean = false,
)

class GameViewModel(
  private val repository: GameRepository,
  private val currentUserId: String,
  private val displayName: String,
) : ViewModel() {

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var nextPieceUid = 1L
  private var highestSyncedEndlessScore = 0
  private var sessionRecorded = false
  private var chestRolledForSession = false
  private var movesPlayedInSession = 0
  private var activeCoinMultiplier = 1
  private var activeChestDenominator = ChestRewardRoller.CHEST_DENOMINATOR
  private var activeEventScoreMultiplier = 1
  private var activeBossHpPercent = 100
  private var activeBlitzDurationSec = BLITZ_SECONDS
  private var activeAllCustomShapes: List<BlockShape> = emptyList()
  private var activePoolCustomShapes: List<BlockShape> = emptyList()
  private var activeStartingCombo = 0
  private var activeRulesConfig: GameRulesConfig = GameRulesConfig()
  private var activeCustomMaps: List<CustomMap> = emptyList()
  private var activeCustomDifficulties: List<CustomDifficulty> = emptyList()
  private var activeModeScoreMultiplier = 1
  private var activeModeCoinMultiplier = 1
  private var blitzTimerJob: Job? = null
  private var bossRealTimeJob: Job? = null

  private fun cancelActiveTimers() {
    blitzTimerJob?.cancel()
    bossRealTimeJob?.cancel()
  }

  private fun generateNextTray(
    board: List<List<BoardCell>>,
    maxPieceDim: Int,
    autoRepeatShapes: List<BlockShape>? = null,
    weightedConfig: Map<String, Int> = emptyMap(),
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    traySize: Int = 3,
    smartFitPercent: Int = 70,
  ): List<TrayPiece> {
    val safeTraySize = traySize.coerceIn(2, 4)
    val nextTray =
      when {
        autoRepeatShapes != null && autoRepeatShapes.size == 3 -> {
          autoRepeatShapes.mapIndexed { idx, shape ->
            TrayPiece(uid = nextPieceUid + idx, shape = shape, placed = false)
          }
        }
        weightedConfig.isNotEmpty() -> {
          val allShapes = (BlockShapesCatalog.allShapes + allCustomShapes).distinctBy { it.id }
          BlockBlastEngine.generateWeightedTray(
            board = board,
            nextIdStart = nextPieceUid,
            allAvailableShapes = allShapes,
            weightsByShapeId = weightedConfig,
            maxPieceDim = maxOf(maxPieceDim, 10),
            traySize = safeTraySize,
          )
        }
        else -> {
          BlockBlastEngine.generateSmartTray(
            board = board,
            nextIdStart = nextPieceUid,
            maxPieceDim = maxPieceDim,
            extraShapes = activePoolCustomShapes,
            traySize = safeTraySize,
            smartFitPercent = smartFitPercent,
          )
        }
      }
    nextPieceUid += nextTray.size.toLong()
    return nextTray
  }

  fun syncAvailableCustomShapes(
    allCustomShapes: List<BlockShape>,
    poolCustomShapes: List<BlockShape>,
  ) {
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    _uiState.update { it.copy(availableCustomShapes = allCustomShapes) }
  }

  fun syncGameRules(
    rulesConfig: GameRulesConfig,
    customMaps: List<CustomMap>,
    customDifficulties: List<CustomDifficulty>,
  ) {
    activeRulesConfig = rulesConfig
    activeCustomMaps = customMaps
    activeCustomDifficulties = customDifficulties
  }

  private fun resolveActiveDifficulty() =
    BuiltInDifficultiesCatalog.resolve(activeRulesConfig.activeDifficultyId, activeCustomDifficulties)

  fun startEndless(
    savedBestScore: Int,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
  ) {
    cancelActiveTimers()
    val diff = resolveActiveDifficulty()
    val engineRules = EngineRules.fromConfig(activeRulesConfig, diff)
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier = diff.scoreMultiplier.coerceIn(1, 10)
    activeModeCoinMultiplier = diff.coinMultiplier.coerceIn(1, 10)
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)

    val baseBoard =
      BuiltInMapPresets.buildBoard(
        mapId = activeRulesConfig.activeMapId,
        boardSize = activeRulesConfig.defaultBoardSize.toInt().coerceIn(6, 12),
        customMaps = activeCustomMaps,
      )
    val initialBoard = BuiltInMapPresets.sprinkleTrashBlocks(baseBoard, diff.startingTrashBlocks)
    val maxDim = minOf(if (initialBoard.size == 6) 4 else initialBoard.size.coerceAtMost(10), engineRules.maxPieceDimension)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = maxDim,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val (activeBombs, minBomb) = countBoardBombs(initialBoard)
    val diffTimer = diff.timeLimitSec.takeIf { it > 0 }
    highestSyncedEndlessScore = savedBestScore
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    _uiState.value =
      GameUiState(
        mode = GameMode.Endless,
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = savedBestScore,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = (activeCoinMultiplier * activeModeCoinMultiplier).coerceAtMost(20),
        gameStatus = GameStatus.PLAYING,
        timeRemainingSec = diffTimer,
        blitzTotalDurationSec = diffTimer ?: activeBlitzDurationSec,
        activeBombsCount = activeBombs,
        minBombTurns = minBomb,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        allowPieceRotation = engineRules.allowPieceRotation,
      )

    if (diffTimer != null) {
      startBlitzTimer()
    }
  }

  fun startNormalLevel(
    levelNumber: Int,
    savedLevelBest: Int,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
  ) {
    cancelActiveTimers()
    val diff = resolveActiveDifficulty()
    val engineRules = EngineRules.fromConfig(activeRulesConfig, diff)
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier = 1
    activeModeCoinMultiplier = 1
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)
    val levelDef = NormalLevelsCatalog.findLevel(levelNumber)
    val initialBoard = BlockBlastEngine.boardForLevel(levelDef)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = engineRules.maxPieceDimension,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    _uiState.value =
      GameUiState(
        mode = GameMode.NormalLevel(levelDef.number),
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = savedLevelBest,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        gemsCollected = 0,
        targetGems = levelDef.targetGems,
        targetScore = levelDef.targetScore,
        levelDef = levelDef,
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = activeCoinMultiplier,
        gameStatus = GameStatus.PLAYING,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        allowPieceRotation = engineRules.allowPieceRotation,
      )
  }

  fun startMinigame(
    type: MinigameType,
    savedBestScore: Int,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    blitzDurationSec: Int = BLITZ_SECONDS,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
  ) {
    cancelActiveTimers()
    val diff = resolveActiveDifficulty()
    val engineRules = EngineRules.fromConfig(activeRulesConfig, diff)
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier = 1
    activeModeCoinMultiplier = 1
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeBlitzDurationSec = blitzDurationSec.coerceIn(20, 180)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0
    val initialBoard =
      when (type) {
        MinigameType.BLITZ_60 -> BlockBlastEngine.emptyBoard(BOARD_SIZE)
        MinigameType.GEM_HUNTER -> buildGemHunterBoard()
        MinigameType.MINI_6X6 -> BlockBlastEngine.emptyBoard(6)
        MinigameType.BOMB_DEFUSAL -> buildBombDefusalBoard()
        MinigameType.GRAVITY_DROP -> BlockBlastEngine.emptyBoard(BOARD_SIZE)
        MinigameType.SHIFTING_GRAVITY -> BlockBlastEngine.emptyBoard(BOARD_SIZE)
        MinigameType.MEGA_CHAOS -> buildMegaChaosBoard()
      }
    val maxDim = minOf(if (type == MinigameType.MINI_6X6) 3 else initialBoard.size.coerceAtMost(10), engineRules.maxPieceDimension)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = maxDim,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val (activeBombs, minBomb) = countBoardBombs(initialBoard)

    _uiState.value =
      GameUiState(
        mode = GameMode.Minigame(type),
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = savedBestScore,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        gemsCollected = 0,
        targetGems = if (type == MinigameType.GEM_HUNTER) GEM_HUNTER_TARGET else 0,
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = activeCoinMultiplier,
        gameStatus = GameStatus.PLAYING,
        timeRemainingSec = if (type == MinigameType.BLITZ_60) activeBlitzDurationSec else null,
        blitzTotalDurationSec = activeBlitzDurationSec,
        movesRemaining = if (type == MinigameType.GEM_HUNTER) GEM_HUNTER_MOVES else null,
        activeBombsCount = activeBombs,
        minBombTurns = minBomb,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        allowPieceRotation = engineRules.allowPieceRotation,
        gravityDirection = GravityDirection.DOWN,
        movesUntilGravityShift = 5,
      )

    if (type == MinigameType.BLITZ_60) {
      startBlitzTimer()
    }
  }

  fun startBossRush(
    savedBestScore: Int,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    bossHpPercent: Int = 100,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
    bossDef: BossDef = BossCatalog.bossForRound(1),
    hasNextStage: Boolean = true,
  ) {
    cancelActiveTimers()
    val diff = resolveActiveDifficulty()
    val engineRules = EngineRules.fromConfig(activeRulesConfig, diff)
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier = 1
    activeModeCoinMultiplier = 1
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeBossHpPercent = bossHpPercent.coerceIn(50, 300)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    val initialBoard = BlockBlastEngine.emptyBoard(BOARD_SIZE)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = engineRules.maxPieceDimension,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val scaledHp = ((bossDef.maxHp.toLong() * activeBossHpPercent.toLong()) / 100L).coerceIn(1L, 100_000_000L).toInt()
    val timedSec = bossDef.timedAttackIntervalSec.takeIf { it > 0 }

    _uiState.value =
      GameUiState(
        mode = GameMode.BossRush,
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = savedBestScore,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = activeCoinMultiplier,
        gameStatus = GameStatus.PLAYING,
        activeBoss = bossDef,
        bossRound = bossDef.round,
        bossName = bossDef.name,
        bossSubtitle = bossDef.subtitle,
        bossHp = scaledHp,
        bossMaxHp = scaledHp,
        bossMovesUntilAttack = bossDef.attackInterval,
        bossAttackInterval = bossDef.attackInterval,
        bossPhase = 0,
        bossScreamAnimKey = 0,
        lastBossScreamPreset = "SKULL_SHRIEK",
        lastBossScreamAudioUri = "",
        activeBossAnimationName = "",
        activeBossAnimationKey = 0,
        triggeredBossScreamIds = emptySet(),
        bossTimedSecondsLeft = timedSec,
        bossBlocksThrown = 0,
        bossHasNextStage = hasNextStage,
        bossesDefeatedInRun = 0,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        allowPieceRotation = engineRules.allowPieceRotation,
      )

    if (timedSec != null) {
      startBossRealTimeAttackTimer(bossDef)
    }
  }

  private fun startBossRealTimeAttackTimer(boss: BossDef) {
    bossRealTimeJob?.cancel()
    val intervalSec = boss.timedAttackIntervalSec.coerceAtLeast(1)
    bossRealTimeJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val cur = _uiState.value
          if (cur.mode != GameMode.BossRush || cur.gameStatus != GameStatus.PLAYING) {
            break
          }
          val remaining = (cur.bossTimedSecondsLeft ?: intervalSec) - 1
          if (remaining > 0) {
            _uiState.update { it.copy(bossTimedSecondsLeft = remaining) }
          } else {
            val minDel = boss.timedDeleteMin.coerceIn(0, 144)
            val maxDel = boss.timedDeleteMax.coerceIn(minDel, 144)
            val toDelete =
              if (maxDel <= minDel) minDel
              else Random.nextInt(minDel, maxDel + 1)
            val (nextBoard, deleted) = deletePlayerBlocksForBossAttack(cur.board, toDelete)
            val msg =
              if (deleted > 0) "💀 ¡MALDICIÓN ${intervalSec}s! -$deleted bloques"
              else "💀 ¡${boss.name} lanzó su maldición!"
            _uiState.update {
              it.copy(
                board = nextBoard,
                bossTimedSecondsLeft = intervalSec,
                bossAttackAnimKey = it.bossAttackAnimKey + 1,
                calloutText = msg,
                calloutKey = it.calloutKey + 1,
              )
            }
          }
        }
      }
  }

  fun startCustomLevel(
    level: CustomLevel,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
  ) {
    cancelActiveTimers()
    val diff = resolveActiveDifficulty()
    val engineRules = EngineRules.fromConfig(activeRulesConfig, diff)
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier = 1
    activeModeCoinMultiplier = 1
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    val boardSize = level.boardSize.toInt().coerceIn(6, 12)
    val initialBoard = CustomLevelCodec.decodeBoard(level.tilemapData, boardSize)
    val maxDim = minOf(if (boardSize == 6) 3 else boardSize.coerceAtMost(10), engineRules.maxPieceDimension)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = maxDim,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val (activeBombs, minBomb) = countBoardBombs(initialBoard)
    val goalTemplate = CustomLevelGoalTemplate.fromId(level.goalType)
    val targetVal = level.goalTarget.toInt().coerceAtLeast(1)
    val timeSec = level.timeLimitSec.toInt().takeIf { it > 0 }
    val movesLim = level.moveLimit.toInt().takeIf { it > 0 }

    _uiState.value =
      GameUiState(
        mode = GameMode.CustomLevelPlay(level),
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = 0,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        gemsCollected = 0,
        targetGems = if (goalTemplate == CustomLevelGoalTemplate.GEMS) targetVal else 0,
        targetScore = if (goalTemplate == CustomLevelGoalTemplate.SCORE) targetVal else 0,
        targetLines = if (goalTemplate == CustomLevelGoalTemplate.LINES) targetVal else 0,
        targetBombs = if (goalTemplate == CustomLevelGoalTemplate.BOMBS) targetVal else 0,
        targetIce = if (goalTemplate == CustomLevelGoalTemplate.ICE) targetVal else 0,
        customLevel = level,
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = activeCoinMultiplier,
        gameStatus = GameStatus.PLAYING,
        timeRemainingSec = timeSec,
        blitzTotalDurationSec = timeSec ?: activeBlitzDurationSec,
        movesRemaining = movesLim,
        activeBombsCount = activeBombs,
        minBombTurns = minBomb,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        allowPieceRotation = engineRules.allowPieceRotation,
      )

    if (timeSec != null) {
      startBlitzTimer()
    }
  }

  fun startCustomGameMode(
    mode: CustomGameMode,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
    startingCombo: Int = 0,
  ) {
    cancelActiveTimers()
    val diff = BuiltInDifficultiesCatalog.resolve(mode.difficultyId, activeCustomDifficulties)
    val engineRules =
      EngineRules(
        pointsPerBlock = mode.pointsPerBlock.toInt().coerceIn(1, 500),
        pointsPerLine = mode.pointsPerLine.toInt().coerceIn(5, 1000),
        emptyBoardBonus = activeRulesConfig.emptyBoardBonus.toInt().coerceIn(0, 5000),
        comboScalePercent = activeRulesConfig.comboScalePercent.toInt().coerceIn(50, 500),
        keepComboOnNoClear = mode.keepCombo,
        traySize = mode.traySize.toInt().coerceIn(2, 4),
        smartFitPercent = diff.smartFitPercent.coerceIn(0, 100),
        maxPieceDimension = diff.maxPieceDim.coerceIn(2, 10),
        allowPieceRotation = mode.allowRotation,
        autoRescueEnabled = mode.autoRescue,
        globalGravityEnabled = mode.gravityEnabled || diff.gravityEnabled,
        coinsPerLine = activeRulesConfig.coinsPerLine.toInt().coerceIn(0, 50),
        goldBlockChancePercent = activeRulesConfig.goldBlockChancePercent.toInt().coerceIn(0, 50),
        bombSpawnEnabled = mode.bombsEnabled || diff.bombTurns > 0,
        bombSpawnIntervalMoves = activeRulesConfig.bombSpawnIntervalMoves.toInt().coerceIn(2, 15),
        bombInitialTurns = if (diff.bombTurns > 0) diff.bombTurns else BOMB_INITIAL_TURNS,
      )
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier =
      (mode.scoreMultiplier.toInt().coerceIn(1, 10) * diff.scoreMultiplier.coerceIn(1, 10)).coerceAtMost(50)
    activeModeCoinMultiplier =
      (mode.coinMultiplier.toInt().coerceIn(1, 10) * diff.coinMultiplier.coerceIn(1, 10)).coerceAtMost(20)
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = startingCombo.coerceIn(0, 10)
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    val baseBoard =
      BuiltInMapPresets.buildBoard(
        mapId = mode.mapId,
        boardSize = mode.boardSize.toInt().coerceIn(6, 12),
        customMaps = activeCustomMaps,
      )
    val initialBoard = BuiltInMapPresets.sprinkleTrashBlocks(baseBoard, diff.startingTrashBlocks)
    val maxDim = minOf(if (initialBoard.size == 6) 4 else initialBoard.size.coerceAtMost(10), engineRules.maxPieceDimension)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = maxDim,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val (activeBombs, minBomb) = countBoardBombs(initialBoard)
    val timeSec = mode.timeLimitSec.toInt().takeIf { it > 0 } ?: diff.timeLimitSec.takeIf { it > 0 }
    val movesLim = mode.moveLimit.toInt().takeIf { it > 0 }

    _uiState.value =
      GameUiState(
        mode = GameMode.CustomModePlay(mode),
        board = initialBoard,
        trayPieces = tray,
        currentScore = 0,
        bestScore = 0,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        gemsCollected = 0,
        targetScore = mode.targetScore.toInt().coerceAtLeast(0),
        targetGems = mode.targetGems.toInt().coerceAtLeast(0),
        targetLines = mode.targetLines.toInt().coerceAtLeast(0),
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = (activeCoinMultiplier * activeModeCoinMultiplier).coerceAtMost(20),
        gameStatus = GameStatus.PLAYING,
        timeRemainingSec = timeSec,
        blitzTotalDurationSec = timeSec ?: activeBlitzDurationSec,
        movesRemaining = movesLim,
        activeBombsCount = activeBombs,
        minBombTurns = minBomb,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        customMatchTitle = mode.name,
        allowPieceRotation = engineRules.allowPieceRotation,
      )

    if (timeSec != null) {
      startBlitzTimer()
    }
  }

  fun startCustomMatch(
    spec: CustomMatchSpec,
    defaultMultiplier: Int = 1,
    coinMultiplier: Int = 1,
    chestDenominator: Int = ChestRewardRoller.CHEST_DENOMINATOR,
    eventScoreMultiplier: Int = 1,
    allCustomShapes: List<BlockShape> = activeAllCustomShapes,
    poolCustomShapes: List<BlockShape> = activePoolCustomShapes,
  ) {
    cancelActiveTimers()
    val diff = BuiltInDifficultiesCatalog.resolve(spec.difficultyId, activeCustomDifficulties)
    val engineRules =
      EngineRules(
        pointsPerBlock = spec.pointsPerBlock.coerceIn(1, 500),
        pointsPerLine = spec.pointsPerLine.coerceIn(5, 1000),
        emptyBoardBonus = activeRulesConfig.emptyBoardBonus.toInt().coerceIn(0, 5000),
        comboScalePercent = activeRulesConfig.comboScalePercent.toInt().coerceIn(50, 500),
        keepComboOnNoClear = spec.keepCombo,
        traySize = spec.traySize.coerceIn(2, 4),
        smartFitPercent = diff.smartFitPercent.coerceIn(0, 100),
        maxPieceDimension = diff.maxPieceDim.coerceIn(2, 10),
        allowPieceRotation = spec.allowRotation,
        autoRescueEnabled = spec.autoRescue,
        globalGravityEnabled = spec.gravityEnabled || diff.gravityEnabled,
        coinsPerLine = activeRulesConfig.coinsPerLine.toInt().coerceIn(0, 50),
        goldBlockChancePercent = activeRulesConfig.goldBlockChancePercent.toInt().coerceIn(0, 50),
        bombSpawnEnabled = spec.bombsEnabled || diff.bombTurns > 0,
        bombSpawnIntervalMoves = activeRulesConfig.bombSpawnIntervalMoves.toInt().coerceIn(2, 15),
        bombInitialTurns = if (diff.bombTurns > 0) diff.bombTurns else BOMB_INITIAL_TURNS,
      )
    activeCoinMultiplier = coinMultiplier.coerceIn(1, 10)
    activeModeScoreMultiplier =
      (spec.scoreMultiplier.coerceIn(1, 10) * diff.scoreMultiplier.coerceIn(1, 10)).coerceAtMost(50)
    activeModeCoinMultiplier =
      (spec.coinMultiplier.coerceIn(1, 10) * diff.coinMultiplier.coerceIn(1, 10)).coerceAtMost(20)
    activeChestDenominator = chestDenominator.coerceIn(1, 30)
    activeEventScoreMultiplier = eventScoreMultiplier.coerceIn(1, 10)
    activeAllCustomShapes = allCustomShapes
    activePoolCustomShapes = poolCustomShapes
    activeStartingCombo = spec.startingCombo.coerceIn(0, 20)
    sessionRecorded = false
    chestRolledForSession = false
    movesPlayedInSession = 0

    val baseBoard =
      BuiltInMapPresets.buildBoard(
        mapId = spec.mapId,
        boardSize = spec.boardSize.coerceIn(6, 12),
        customMaps = activeCustomMaps,
      )
    val initialBoard = BuiltInMapPresets.sprinkleTrashBlocks(baseBoard, diff.startingTrashBlocks)
    val maxDim = minOf(if (initialBoard.size == 6) 4 else initialBoard.size.coerceAtMost(10), engineRules.maxPieceDimension)
    val tray =
      generateNextTray(
        board = initialBoard,
        maxPieceDim = maxDim,
        allCustomShapes = allCustomShapes,
        traySize = engineRules.traySize,
        smartFitPercent = engineRules.smartFitPercent,
      )
    val (activeBombs, minBomb) = countBoardBombs(initialBoard)
    val timeSec = spec.timeLimitSec.takeIf { it > 0 } ?: diff.timeLimitSec.takeIf { it > 0 }
    val movesLim = spec.moveLimit.takeIf { it > 0 }

    _uiState.value =
      GameUiState(
        mode = GameMode.CustomMatchPlay(spec),
        board = initialBoard,
        trayPieces = tray,
        currentScore = spec.startingScore.coerceIn(0, 1_000_000),
        bestScore = 0,
        comboCount = activeStartingCombo,
        linesClearedTotal = 0,
        gemsCollected = 0,
        targetScore = spec.targetScore.coerceAtLeast(0),
        targetGems = spec.targetGems.coerceAtLeast(0),
        targetLines = spec.targetLines.coerceAtLeast(0),
        adminMultiplier = defaultMultiplier.coerceIn(1, 50),
        eventScoreMultiplier = activeEventScoreMultiplier,
        activeCoinMultiplier = (activeCoinMultiplier * activeModeCoinMultiplier).coerceAtMost(20),
        gameStatus = GameStatus.PLAYING,
        timeRemainingSec = timeSec,
        blitzTotalDurationSec = timeSec ?: activeBlitzDurationSec,
        movesRemaining = movesLim,
        activeBombsCount = activeBombs,
        minBombTurns = minBomb,
        availableCustomShapes = allCustomShapes,
        activeRules = engineRules,
        activeDifficultyName = diff.name,
        customMatchTitle = spec.title.ifBlank { "Partida Personalizada" },
        allowPieceRotation = engineRules.allowPieceRotation,
      )

    if (timeSec != null) {
      startBlitzTimer()
    }
  }

  private fun startBlitzTimer() {
    cancelActiveTimers()
    blitzTimerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val current = _uiState.value
          if (current.timeRemainingSec == null || current.gameStatus != GameStatus.PLAYING) {
            break
          }
          val remaining = (current.timeRemainingSec) - 1
          if (remaining <= 0) {
            _uiState.update { it.copy(timeRemainingSec = 0, gameStatus = GameStatus.GAME_OVER) }
            persistIfNeeded(
              mode = current.mode,
              status = GameStatus.GAME_OVER,
              score = current.currentScore,
              linesCleared = current.linesClearedTotal,
              bestLineClearInMove = current.bestLineClearInMove,
              bestComboInMatch = current.bestComboInMatch,
              stars = 0,
            )
            break
          } else {
            _uiState.update { it.copy(timeRemainingSec = remaining) }
          }
        }
      }
  }

  private fun buildGemHunterBoard(): List<List<BoardCell>> {
    val grid = MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { BoardCell() } }
    val allPositions =
      (0 until BOARD_SIZE).flatMap { r -> (0 until BOARD_SIZE).map { c -> r to c } }.shuffled(Random.Default)
    var placed = 0
    for ((r, c) in allPositions) {
      val rowCount = (0 until BOARD_SIZE).count { grid[r][it].isOccupied }
      val colCount = (0 until BOARD_SIZE).count { grid[it][c].isOccupied }
      if (rowCount < 2 && colCount < 2) {
        grid[r][c] = BoardCell(colorIndex = Random.nextInt(7), hasGem = true)
        placed++
        if (placed >= GEM_HUNTER_TARGET) break
      }
    }
    return grid.map { it.toList() }
  }

  private fun buildBombDefusalBoard(): List<List<BoardCell>> {
    val grid = MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { BoardCell() } }
    val allPositions =
      (0 until BOARD_SIZE).flatMap { r -> (0 until BOARD_SIZE).map { c -> r to c } }.shuffled(Random.Default)
    allPositions.take(2).forEach { (r, c) ->
      grid[r][c] = BoardCell(colorIndex = 0, bombTurns = BOMB_INITIAL_TURNS)
    }
    return grid.map { it.toList() }
  }

  private fun buildMegaChaosBoard(): List<List<BoardCell>> {
    val grid = MutableList(CHAOS_BOARD_SIZE) { MutableList(CHAOS_BOARD_SIZE) { BoardCell() } }
    val allPositions =
      (0 until CHAOS_BOARD_SIZE)
        .flatMap { r -> (0 until CHAOS_BOARD_SIZE).map { c -> r to c } }
        .shuffled(Random.Default)
    allPositions.take(10).forEach { (r, c) ->
      grid[r][c] = BoardCell(colorIndex = Random.nextInt(7))
    }
    return grid.map { it.toList() }
  }

  private fun countBoardBombs(board: List<List<BoardCell>>): Pair<Int, Int?> {
    var count = 0
    var minTurns: Int? = null
    for (row in board) {
      for (cell in row) {
        val t = cell.bombTurns
        if (t != null) {
          count++
          minTurns = if (minTurns == null) t else minOf(minTurns, t)
        }
      }
    }
    return count to minTurns
  }

  private fun tickAndSpawnBombs(
    board: List<List<BoardCell>>,
    shouldSpawnNewBomb: Boolean,
    keepAtLeastOneBomb: Boolean = true,
    initialTurns: Int = BOMB_INITIAL_TURNS,
  ): Pair<List<List<BoardCell>>, Boolean> {
    val grid = board.map { it.toMutableList() }
    var exploded = false
    var activeBombs = 0
    val emptyCells = mutableListOf<Pair<Int, Int>>()

    for (r in grid.indices) {
      for (c in grid[r].indices) {
        val cell = grid[r][c]
        if (cell.bombTurns != null) {
          val nextTurns = cell.bombTurns - 1
          if (nextTurns <= 0) {
            exploded = true
            grid[r][c] = cell.copy(bombTurns = 0)
          } else {
            grid[r][c] = cell.copy(bombTurns = nextTurns)
            activeBombs++
          }
        } else if (!cell.isOccupied) {
          emptyCells.add(r to c)
        }
      }
    }

    val needSpawn = shouldSpawnNewBomb || (keepAtLeastOneBomb && activeBombs == 0)
    if (!exploded && needSpawn && activeBombs < 4 && emptyCells.isNotEmpty()) {
      val (r, c) = emptyCells[Random.nextInt(emptyCells.size)]
      grid[r][c] = BoardCell(colorIndex = 0, bombTurns = initialTurns.coerceIn(2, 15))
    }

    return grid.map { it.toList() } to exploded
  }

  fun restartCurrentGame() {
    val state = _uiState.value
    when (val mode = state.mode) {
      GameMode.Endless ->
        startEndless(
          savedBestScore = state.bestScore,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
        )
      is GameMode.NormalLevel ->
        startNormalLevel(
          levelNumber = mode.levelNumber,
          savedLevelBest = state.bestScore,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
        )
      is GameMode.Minigame ->
        startMinigame(
          type = mode.type,
          savedBestScore = state.bestScore,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
          blitzDurationSec = activeBlitzDurationSec,
        )
      GameMode.BossRush ->
        startBossRush(
          savedBestScore = state.bestScore,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
          bossHpPercent = activeBossHpPercent,
          bossDef = state.activeBoss ?: BossCatalog.bossForRound(state.bossRound),
          hasNextStage = state.bossHasNextStage,
        )
      is GameMode.CustomLevelPlay ->
        startCustomLevel(
          level = mode.level,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
        )
      is GameMode.CustomModePlay ->
        startCustomGameMode(
          mode = mode.customMode,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
        )
      is GameMode.CustomMatchPlay ->
        startCustomMatch(
          spec = mode.spec,
          defaultMultiplier = state.adminMultiplier,
          coinMultiplier = activeCoinMultiplier,
          chestDenominator = activeChestDenominator,
          eventScoreMultiplier = activeEventScoreMultiplier,
        )
    }
  }

  fun dismissChestReward() {
    _uiState.update { it.copy(pendingChestReward = null) }
  }

  fun selectPiece(uid: Long?) {
    _uiState.update { state ->
      if (state.gameStatus != GameStatus.PLAYING) state
      else state.copy(selectedPieceUid = if (state.selectedPieceUid == uid) null else uid)
    }
  }

  fun rotateTrayPiece(pieceUid: Long) {
    _uiState.update { state ->
      if (state.gameStatus != GameStatus.PLAYING || !state.allowPieceRotation) return@update state
      val updated =
        state.trayPieces.map { tp ->
          if (tp.uid == pieceUid && !tp.placed) {
            tp.copy(shape = BlockBlastEngine.rotateShape90(tp.shape))
          } else {
            tp
          }
        }
      state.copy(trayPieces = updated)
    }
  }

  fun setAdminMultiplier(multiplier: Int) {
    _uiState.update { it.copy(adminMultiplier = multiplier.coerceIn(1, 50)) }
  }

  fun setTrayPieceShape(slotIndex: Int, shape: BlockShape) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    if (slotIndex !in state.trayPieces.indices) return
    val newPiece = TrayPiece(uid = nextPieceUid++, shape = shape, placed = false)
    val updatedTray =
      state.trayPieces.mapIndexed { index, existing ->
        if (index == slotIndex) newPiece else existing
      }
    val oldUid = state.trayPieces[slotIndex].uid
    val nextSelected = if (state.selectedPieceUid == oldUid) null else state.selectedPieceUid
    _uiState.update {
      it.copy(
        trayPieces = updatedTray,
        selectedPieceUid = nextSelected,
      )
    }
  }

  /** Auto mode: sets all 3 tray slots at once (and optionally repeats them on every refill). */
  fun setTrayAllThreeShapes(
    shape0: BlockShape,
    shape1: BlockShape,
    shape2: BlockShape,
    repeatEveryTray: Boolean = false,
  ) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val trio = listOf(shape0, shape1, shape2)
    val nextTray =
      trio.map { shape -> TrayPiece(uid = nextPieceUid++, shape = shape, placed = false) }
    _uiState.update {
      it.copy(
        trayPieces = nextTray,
        selectedPieceUid = null,
        autoRepeatTrayShapes = if (repeatEveryTray) trio else null,
        weightedSpawnConfig = if (repeatEveryTray) emptyMap() else it.weightedSpawnConfig,
        calloutText = if (repeatEveryTray) "AUTO FIJO ACTIVO" else "¡3 PIEZAS COLOCADAS!",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  /** Random % mode: sets custom weighted spawn probabilities for selected pieces. */
  fun setWeightedPiecePool(
    weightsByShapeId: Map<String, Int>,
    refreshTrayNow: Boolean = true,
  ) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val cleaned = weightsByShapeId.filterValues { it > 0 }.mapValues { it.value.coerceIn(1, 100) }
    val maxDim = if (state.board.size == 6) 3 else state.board.size.coerceAtMost(10)
    val refreshedTray =
      if (refreshTrayNow && cleaned.isNotEmpty()) {
        generateNextTray(
          board = state.board,
          maxPieceDim = maxDim,
          autoRepeatShapes = null,
          weightedConfig = cleaned,
          allCustomShapes = state.availableCustomShapes,
        )
      } else {
        state.trayPieces
      }
    _uiState.update {
      it.copy(
        trayPieces = refreshedTray,
        selectedPieceUid = null,
        autoRepeatTrayShapes = null,
        weightedSpawnConfig = cleaned,
        calloutText = if (cleaned.isNotEmpty()) "RANDOM % ACTIVO (${cleaned.size})" else "RANDOM NORMAL",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun clearPieceSpawnOverrides() {
    _uiState.update {
      it.copy(
        autoRepeatTrayShapes = null,
        weightedSpawnConfig = emptyMap(),
        calloutText = "SPAWN NORMAL",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun setGodMode(enabled: Boolean) {
    _uiState.update {
      it.copy(
        godModeEnabled = enabled,
        calloutText = if (enabled) "🛡️ MODO DIOS ACTIVADO" else "MODO DIOS DESACTIVADO",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun setLiveGravity(enabled: Boolean) {
    _uiState.update {
      it.copy(
        liveGravityEnabled = enabled,
        calloutText = if (enabled) "⬇️ GRAVEDAD ACTIVA" else "GRAVEDAD NORMAL",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminSetCombo(combo: Int) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val safe = combo.coerceIn(0, 50)
    _uiState.update {
      it.copy(
        comboCount = safe,
        bestComboInMatch = maxOf(it.bestComboInMatch, safe),
        calloutText = if (safe > 0) "🔥 COMBO x$safe" else "COMBO REINICIADO",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminSpawnGoldBlocks(count: Int = 3) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val grid = state.board.map { it.toMutableList() }
    val empty = mutableListOf<Pair<Int, Int>>()
    for (r in grid.indices) {
      for (c in grid[r].indices) {
        if (!grid[r][c].isOccupied) empty.add(r to c)
      }
    }
    val chosen = empty.shuffled(Random.Default).take(count.coerceIn(1, 10))
    chosen.forEach { (r, c) ->
      grid[r][c] = BoardCell(colorIndex = 1, isGold = true)
    }
    _uiState.update {
      it.copy(
        board = grid.map { row -> row.toList() },
        calloutText = "✨ +${chosen.size} BLOQUES DE ORO",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminMeltAllIce() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    var melted = 0
    val nextBoard =
      state.board.map { row ->
        row.map { cell ->
          if (cell.iceHits > 0) {
            melted += cell.iceHits
            cell.copy(iceHits = 0)
          } else {
            cell
          }
        }
      }
    _uiState.update {
      it.copy(
        board = nextBoard,
        iceMeltedCount = it.iceMeltedCount + melted,
        calloutText = "☀️ HIELO DERRETIDO",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminRollInstantChest() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val reward =
      ChestReward(
        tier = ChestTier.JACKPOT,
        coins = Random.nextInt(150, 451),
        headline = "¡Cofre Sorpresa de Admin!",
      )
    _uiState.update {
      it.copy(
        pendingChestReward = reward,
        coinsEarnedThisMatch = it.coinsEarnedThisMatch + reward.coins,
      )
    }
    viewModelScope.launch {
      repository.grantMatchCoinsAndChest(coinsEarned = 0, chestCoins = reward.coins)
    }
  }

  fun adminRescueDotTray() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val dot = BlockShapesCatalog.allShapes.first { it.id == "dot_1" }
    val nextTray = List(3) { TrayPiece(uid = nextPieceUid++, shape = dot, placed = false) }
    _uiState.update {
      it.copy(
        trayPieces = nextTray,
        selectedPieceUid = null,
        calloutText = "🆘 RESCATE 1×1",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminRefreshTray() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val maxDim = if (state.board.size == 6) 3 else state.board.size.coerceAtMost(10)
    val nextTray =
      generateNextTray(
        board = state.board,
        maxPieceDim = maxDim,
        autoRepeatShapes = state.autoRepeatTrayShapes,
        weightedConfig = state.weightedSpawnConfig,
        allCustomShapes = state.availableCustomShapes,
      )
    _uiState.update {
      it.copy(
        trayPieces = nextTray,
        selectedPieceUid = null,
        calloutText = "🔄 BANDEJA NUEVA",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminAddPoints(points: Int) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING || points <= 0) return
    val newScore = (state.currentScore + points).coerceAtMost(10_000_000)
    val newBest = maxOf(state.bestScore, newScore)
    val beatRecord = newScore > state.bestScore && state.bestScore > 0

    val levelDef = state.levelDef
    val customLevel = state.customLevel
    val levelCompleted =
      if (state.mode is GameMode.NormalLevel && levelDef != null) {
        when (levelDef.goalType) {
          LevelGoalType.SCORE -> newScore >= levelDef.targetScore
          LevelGoalType.GEMS ->
            state.gemsCollected >= levelDef.targetGems && newScore >= levelDef.targetScore
        }
      } else if (state.mode is GameMode.CustomLevelPlay && customLevel != null) {
        CustomLevelGoalTemplate.fromId(customLevel.goalType) == CustomLevelGoalTemplate.SCORE &&
          newScore >= state.targetScore.coerceAtLeast(1)
      } else {
        false
      }

    val nextStatus = if (levelCompleted) GameStatus.LEVEL_COMPLETE else GameStatus.PLAYING
    val stars =
      if (levelCompleted && levelDef != null) {
        when {
          newScore >= levelDef.starThresholds.third -> 3
          newScore >= levelDef.starThresholds.second -> 2
          else -> 1
        }
      } else {
        0
      }

    _uiState.update {
      it.copy(
        currentScore = newScore,
        bestScore = newBest,
        calloutText = "+$points ADMIN",
        calloutKey = it.calloutKey + 1,
        gameStatus = nextStatus,
        earnedStars = stars,
        isNewBest =
          it.isNewBest ||
            beatRecord ||
            (state.mode == GameMode.Endless && state.bestScore == 0 && newScore > 0),
      )
    }

    persistIfNeeded(
      mode = state.mode,
      status = nextStatus,
      score = newScore,
      linesCleared = state.linesClearedTotal,
      bestLineClearInMove = state.bestLineClearInMove,
      bestComboInMatch = state.bestComboInMatch,
      stars = stars,
    )
  }

  fun adminClearBoard() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    _uiState.update {
      it.copy(
        board = BlockBlastEngine.emptyBoard(state.board.size.coerceAtLeast(1)),
        comboCount = 0,
        calloutText = "¡TABLERO LIMPIO!",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminCompleteLevel() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return

    val levelDef = state.levelDef
    if (state.mode is GameMode.NormalLevel && levelDef != null) {
      val finalScore = maxOf(state.currentScore, levelDef.starThresholds.third)
      val newBest = maxOf(state.bestScore, finalScore)

      _uiState.update {
        it.copy(
          currentScore = finalScore,
          bestScore = newBest,
          gemsCollected = state.targetGems,
          gameStatus = GameStatus.LEVEL_COMPLETE,
          earnedStars = 3,
        )
      }

      persistIfNeeded(
        mode = state.mode,
        status = GameStatus.LEVEL_COMPLETE,
        score = finalScore,
        linesCleared = state.linesClearedTotal,
        bestLineClearInMove = state.bestLineClearInMove,
        bestComboInMatch = state.bestComboInMatch,
        stars = 3,
      )
      return
    }

    val customLevel = state.customLevel
    if (state.mode is GameMode.CustomLevelPlay && customLevel != null) {
      cancelActiveTimers()
      val finalScore = maxOf(state.currentScore, state.targetScore)
      _uiState.update {
        it.copy(
          currentScore = finalScore,
          bestScore = maxOf(it.bestScore, finalScore),
          gemsCollected = maxOf(it.gemsCollected, it.targetGems),
          linesClearedTotal = maxOf(it.linesClearedTotal, it.targetLines),
          bombsDefusedCount = maxOf(it.bombsDefusedCount, it.targetBombs),
          iceMeltedCount = maxOf(it.iceMeltedCount, it.targetIce),
          gameStatus = GameStatus.LEVEL_COMPLETE,
          earnedStars = 3,
        )
      }
      persistIfNeeded(
        mode = state.mode,
        status = GameStatus.LEVEL_COMPLETE,
        score = finalScore,
        linesCleared = maxOf(state.linesClearedTotal, state.targetLines),
        bestLineClearInMove = state.bestLineClearInMove,
        bestComboInMatch = state.bestComboInMatch,
        stars = 3,
      )
    }
  }

  fun adminDamageBoss(damage: Int = 250) {
    val state = _uiState.value
    if (state.mode != GameMode.BossRush || state.gameStatus != GameStatus.PLAYING) return
    val currentBoss = state.activeBoss ?: BossCatalog.bossForRound(state.bossRound)
    val nextHp = (state.bossHp - damage).coerceAtLeast(0)
    if (nextHp <= 0) {
      cancelActiveTimers()
      val rewardCoins = (currentBoss.rewardCoins * activeCoinMultiplier).coerceAtMost(5000)
      viewModelScope.launch {
        repository.recordBossDefeated(
          bossRound = currentBoss.round,
          coinsReward = rewardCoins,
          bossId = currentBoss.id,
        )
      }
      _uiState.update {
        it.copy(
          bossHp = 0,
          bossesDefeatedInRun = it.bossesDefeatedInRun + 1,
          lastBossDamage = damage,
          bossHitAnimKey = it.bossHitAnimKey + 1,
          bossDefeatedAnimKey = it.bossDefeatedAnimKey + 1,
          coinsEarnedThisMatch = it.coinsEarnedThisMatch + rewardCoins,
          gameStatus = GameStatus.LEVEL_COMPLETE,
          earnedStars = 3,
          calloutText = "¡${currentBoss.name.uppercase()} DERROTADO! +$rewardCoins 🪙",
          calloutKey = it.calloutKey + 1,
        )
      }
    } else {
      var workingBoard = state.board
      var nextPhase = state.bossPhase
      var nextScreamKey = state.bossScreamAnimKey
      var nextScreamPreset = state.lastBossScreamPreset
      var nextScreamAudioUri = state.lastBossScreamAudioUri
      var nextAnimName = state.activeBossAnimationName
      var nextAnimKey = state.activeBossAnimationKey
      var nextTriggeredIds = state.triggeredBossScreamIds
      var nextScore = state.currentScore
      var callout = "-$damage HP AL JEFE"
      val halfThreshold = state.bossMaxHp / 2
      val nearDeathThreshold = (state.bossMaxHp * 20) / 100
      if (currentBoss.nearDeathEnrageEnabled && nextPhase < 2 && nextHp <= nearDeathThreshold) {
        nextPhase = 2
        if (currentBoss.screamsEnabled) {
          nextScreamKey += 1
          nextScreamPreset = "DEMON_ROAR"
          nextScreamAudioUri = ""
        }
        workingBoard = replaceBoardWithBossStoneClusters(workingBoard.size, largeClusters = true)
        nextScore = (nextScore - currentBoss.nearDeathPointPenalty).coerceAtLeast(0)
        callout = "💀🟢🔥 ¡¡¡GRAAAHHH!!! ¡FUEGO VERDE (-${currentBoss.nearDeathPointPenalty} PTS)!"
      } else if (currentBoss.halfHpEnrageEnabled && nextPhase == 0 && nextHp <= halfThreshold) {
        nextPhase = 1
        if (currentBoss.screamsEnabled) {
          nextScreamKey += 1
          nextScreamPreset = "SKULL_SHRIEK"
          nextScreamAudioUri = ""
        }
        workingBoard = replaceBoardWithBossStoneClusters(workingBoard.size, largeClusters = false)
        callout = "💀🔥 ¡¡¡AAAHHH!!! ¡FUEGO Y PIEDRAS!"
      }
      if (currentBoss.screamsEnabled && currentBoss.screamTriggers.isNotEmpty()) {
        val newlyReached =
          currentBoss.screamTriggers
            .filter { it.id !in nextTriggeredIds && nextHp <= it.triggerHp }
            .sortedBy { it.triggerHp }
        if (newlyReached.isNotEmpty()) {
          nextTriggeredIds = nextTriggeredIds + newlyReached.map { it.id }
          val chosen = newlyReached.first()
          nextScreamKey = state.bossScreamAnimKey + 1
          nextScreamPreset = chosen.soundPresetId
          nextScreamAudioUri = chosen.customAudioUri
          if (chosen.animationName.isNotBlank()) {
            nextAnimName = chosen.animationName
            nextAnimKey += 1
          }
          callout = "🔊 ¡${currentBoss.name.uppercase()} GRITA (${chosen.triggerHp} HP)!"
        }
      }
      _uiState.update {
        it.copy(
          board = workingBoard,
          currentScore = nextScore,
          bossHp = nextHp,
          bossPhase = nextPhase,
          bossScreamAnimKey = nextScreamKey,
          lastBossScreamPreset = nextScreamPreset,
          lastBossScreamAudioUri = nextScreamAudioUri,
          activeBossAnimationName = nextAnimName,
          activeBossAnimationKey = nextAnimKey,
          triggeredBossScreamIds = nextTriggeredIds,
          lastBossDamage = damage,
          bossHitAnimKey = it.bossHitAnimKey + 1,
          calloutText = callout,
          calloutKey = it.calloutKey + 1,
        )
      }
    }
  }

  fun adminDefuseAllBombs() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    if (state.mode != GameMode.Minigame(MinigameType.BOMB_DEFUSAL) && state.activeBombsCount <= 0) {
      return
    }
    val cleaned =
      state.board.map { row ->
        row.map { cell -> if (cell.hasBomb) BoardCell() else cell }
      }
    _uiState.update {
      it.copy(
        board = cleaned,
        activeBombsCount = 0,
        minBombTurns = null,
        calloutText = "¡BOMBAS DESACTIVADAS!",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun adminAddBlitzTime(extraSeconds: Int = 15) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return
    val cur = state.timeRemainingSec ?: return
    val next = (cur + extraSeconds).coerceAtMost(3600)
    _uiState.update {
      it.copy(
        timeRemainingSec = next,
        blitzTotalDurationSec = maxOf(it.blitzTotalDurationSec, next),
        calloutText = "+${extraSeconds}s EXTRA",
        calloutKey = it.calloutKey + 1,
      )
    }
  }

  fun placePieceAt(pieceUid: Long, anchorRow: Int, anchorCol: Int): Boolean {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING) return false
    val piece = state.trayPieces.firstOrNull { it.uid == pieceUid && !it.placed } ?: return false
    if (!BlockBlastEngine.canPlace(state.board, piece.shape, anchorRow, anchorCol)) return false
    movesPlayedInSession++

    val result =
      BlockBlastEngine.placePiece(
        board = state.board,
        shape = piece.shape,
        anchorRow = anchorRow,
        anchorCol = anchorCol,
        currentCombo = state.comboCount,
        rules = state.activeRules,
      )

    val customLevel = state.customLevel
    val chaosModeMult =
      if (state.mode == GameMode.Minigame(MinigameType.MEGA_CHAOS) ||
        customLevel?.mode == CustomLevelMode.CHAOS_10X10.id
      ) 2 else 1
    val totalMultiplier =
      (state.adminMultiplier * state.eventScoreMultiplier * chaosModeMult * activeModeScoreMultiplier)
        .coerceIn(1, 500)
    var earnedPoints = result.pointsEarned * totalMultiplier
    var linesCount = result.clearedRows.size + result.clearedCols.size
    var clearedRowsAll = result.clearedRows
    var clearedColsAll = result.clearedCols
    val newGems = state.gemsCollected + result.gemsCollected
    var nextIceMelted = state.iceMeltedCount + result.iceMelted
    val nextMovesRemaining = state.movesRemaining?.let { (it - 1).coerceAtLeast(0) }

    var workingBoard = result.newBoard
    var callout =
      when {
        result.goldCleared > 0 -> "¡DORADO! +${result.goldCleared * 150}"
        result.iceMelted > 0 && linesCount > 0 -> "¡HIELO ROTO x${result.iceMelted}!"
        else -> buildCallout(linesCount, result.newCombo, result.isBoardEmptyClear)
      }
    var nextGravityCascades = state.gravityCascadeCount
    var nextBombsDefused = state.bombsDefusedCount + result.bombsDefused
    var bombExploded = false

    // Gravity mode: apply directional gravity and trigger automatic cascade clears
    val isShiftingGravity = state.mode == GameMode.Minigame(MinigameType.SHIFTING_GRAVITY)
    var nextGravityDirection = state.gravityDirection
    var nextMovesUntilGravityShift = state.movesUntilGravityShift
    var nextFallMoves: List<GravityBlockMove> = emptyList()
    var gravityDidMove = false

    val gravityEnabled =
      state.liveGravityEnabled ||
        state.activeRules.globalGravityEnabled ||
        state.mode == GameMode.Minigame(MinigameType.GRAVITY_DROP) ||
        isShiftingGravity ||
        customLevel?.mode == CustomLevelMode.GRAVITY.id
    if (gravityEnabled) {
      var directionShiftedNow = false
      if (isShiftingGravity) {
        val remaining = state.movesUntilGravityShift - 1
        if (remaining <= 0) {
          nextGravityDirection = state.gravityDirection.nextClockwise()
          nextMovesUntilGravityShift = 5
          directionShiftedNow = true
        } else {
          nextMovesUntilGravityShift = remaining
        }
      }
      val cascade = BlockBlastEngine.resolveGravityCascades(workingBoard, nextGravityDirection)
      workingBoard = cascade.finalBoard
      nextIceMelted += cascade.iceMelted
      if (cascade.fallMoves.isNotEmpty()) {
        nextFallMoves = cascade.fallMoves
        gravityDidMove = true
      }
      if (directionShiftedNow) {
        callout = "¡GRAVEDAD ${nextGravityDirection.arrow} ${nextGravityDirection.labelEs.uppercase()}!"
      }
      if (cascade.cascadeClears > 0) {
        linesCount += cascade.cascadeClears
        clearedRowsAll = clearedRowsAll + cascade.clearedRows
        clearedColsAll = clearedColsAll + cascade.clearedCols
        earnedPoints += cascade.bonusPoints * totalMultiplier
        nextGravityCascades += cascade.cascadeClears
        callout =
          if (directionShiftedNow) "¡GRAVEDAD ${nextGravityDirection.arrow} · CASCADA x${cascade.cascadeClears}!"
          else "¡CASCADA x${cascade.cascadeClears}!"
      }
    }

    // Random gold block spawn rule from Panel de Reglas
    if (state.activeRules.goldBlockChancePercent > 0 &&
      Random.nextInt(100) < state.activeRules.goldBlockChancePercent
    ) {
      val emptyCells = mutableListOf<Pair<Int, Int>>()
      for (r in workingBoard.indices) {
        for (c in workingBoard[r].indices) {
          if (!workingBoard[r][c].isOccupied) emptyCells.add(r to c)
        }
      }
      if (emptyCells.isNotEmpty()) {
        val (gr, gc) = emptyCells[Random.nextInt(emptyCells.size)]
        val mutableGrid = workingBoard.map { it.toMutableList() }
        mutableGrid[gr][gc] = BoardCell(colorIndex = 1, isGold = true)
        workingBoard = mutableGrid.map { it.toList() }
      }
    }

    // Bomb mechanics: Bomb Defusal minigame, custom levels with bombs, OR Panel de Reglas bombs
    val isBombMinigame = state.mode == GameMode.Minigame(MinigameType.BOMB_DEFUSAL)
    val isCustomBombActive =
      customLevel != null &&
        (customLevel.mode == CustomLevelMode.BOMBS_MODE.id ||
          state.activeBombsCount > 0 ||
          customLevel.goalType == CustomLevelGoalTemplate.BOMBS.id)
    val isRulesBombActive = state.activeRules.bombSpawnEnabled || state.activeBombsCount > 0
    if (isBombMinigame || isCustomBombActive || isRulesBombActive) {
      if (result.bombsDefused > 0) {
        callout =
          if (result.bombsDefused > 1) "¡${result.bombsDefused} BOMBAS DESACTIVADAS!"
          else "¡BOMBA DESACTIVADA! +120"
      }
      val shouldSpawn =
        when {
          isBombMinigame -> movesPlayedInSession % 3 == 0
          customLevel?.mode == CustomLevelMode.BOMBS_MODE.id &&
            customLevel.goalType != CustomLevelGoalTemplate.BOMBS.id -> movesPlayedInSession % 4 == 0
          state.activeRules.bombSpawnEnabled ->
            movesPlayedInSession % state.activeRules.bombSpawnIntervalMoves.coerceIn(2, 15) == 0
          else -> false
        }
      val (tickedBoard, didExplode) =
        tickAndSpawnBombs(
          board = workingBoard,
          shouldSpawnNewBomb = shouldSpawn,
          keepAtLeastOneBomb = isBombMinigame,
          initialTurns = state.activeRules.bombInitialTurns,
        )
      workingBoard = tickedBoard
      bombExploded = if (state.godModeEnabled || state.activeRules.autoRescueEnabled) false else didExplode
      if (bombExploded) {
        callout = "¡BOOM! EXPLOTÓ UNA BOMBA"
      }
    }

    val newTotalLines = state.linesClearedTotal + linesCount
    val maxDim = minOf(if (workingBoard.size == 6) 4 else workingBoard.size.coerceAtMost(10), state.activeRules.maxPieceDimension)
    var updatedTray = state.trayPieces.map { if (it.uid == pieceUid) it.copy(placed = true) else it }
    if (updatedTray.all { it.placed }) {
      updatedTray =
        generateNextTray(
          board = workingBoard,
          maxPieceDim = maxDim,
          autoRepeatShapes = state.autoRepeatTrayShapes,
          weightedConfig = state.weightedSpawnConfig,
          allCustomShapes = state.availableCustomShapes,
          traySize = state.activeRules.traySize,
          smartFitPercent = state.activeRules.smartFitPercent,
        )
    }

    // Boss Rush combat, phases & attack handling
    var nextBossRound = state.bossRound
    var nextBossName = state.bossName
    var nextBossSubtitle = state.bossSubtitle
    var nextBossHp = state.bossHp
    var nextBossMaxHp = state.bossMaxHp
    var nextBossMovesUntilAttack = state.bossMovesUntilAttack
    var nextBossAttackInterval = state.bossAttackInterval
    var nextBossPhase = state.bossPhase
    var nextBossScreamAnimKey = state.bossScreamAnimKey
    var nextBossScreamPreset = state.lastBossScreamPreset
    var nextBossScreamAudioUri = state.lastBossScreamAudioUri
    var nextBossAnimationName = state.activeBossAnimationName
    var nextBossAnimationKey = state.activeBossAnimationKey
    var nextTriggeredBossScreamIds = state.triggeredBossScreamIds
    var nextBossBlocksThrown = state.bossBlocksThrown
    var nextBossesDefeated = state.bossesDefeatedInRun
    var nextLastBossDamage = state.lastBossDamage
    var nextBossHitAnimKey = state.bossHitAnimKey
    var nextBossAttackAnimKey = state.bossAttackAnimKey
    var nextBossDefeatedAnimKey = state.bossDefeatedAnimKey
    var bonusBossScore = 0
    var bossScorePenalty = 0
    var bonusBossCoins = 0
    var bossDefeatedVictory = false

    if (state.mode == GameMode.BossRush) {
      val currentBoss = state.activeBoss ?: BossCatalog.bossForRound(state.bossRound)
      var phaseTriggeredThisMove = false

      if (linesCount > 0) {
        nextBossBlocksThrown += linesCount
        val baseDamage =
          if (currentBoss.damagePerLineBase > 0) {
            val comboExtra = ((result.newCombo - 1).coerceAtLeast(0)) * 6
            val emptyExtra = if (result.isBoardEmptyClear) 50 else 0
            (linesCount * currentBoss.damagePerLineBase + comboExtra + emptyExtra) * totalMultiplier
          } else {
            (linesCount * 35 * BlockBlastEngine.comboMultiplier(result.newCombo) +
              if (result.isBoardEmptyClear) 120 else 0) * totalMultiplier
          }
        val armorPct =
          if (nextBossPhase >= 2 && currentBoss.nearDeathEnrageEnabled) {
            currentBoss.nearDeathArmorPercent.coerceIn(0, 75)
          } else {
            0
          }
        val damage =
          if (armorPct > 0) {
            ((baseDamage * (100 - armorPct)) / 100).coerceAtLeast(15)
          } else {
            baseDamage
          }

        nextLastBossDamage = damage
        nextBossHitAnimKey += 1
        val remainingHp = (state.bossHp - damage).coerceAtLeast(0)
        if (remainingHp <= 0) {
          cancelActiveTimers()
          val rewardCoins = (currentBoss.rewardCoins * activeCoinMultiplier).coerceAtMost(5000)
          bonusBossCoins = rewardCoins
          bonusBossScore = 300 * currentBoss.round
          nextBossHp = 0
          nextBossesDefeated += 1
          nextBossDefeatedAnimKey += 1
          bossDefeatedVictory = true
          callout = "¡${currentBoss.name.uppercase()} DERROTADO! +$rewardCoins 🪙"
          viewModelScope.launch {
            repository.recordBossDefeated(
              bossRound = currentBoss.round,
              coinsReward = rewardCoins,
              bossId = currentBoss.id,
            )
          }
        } else {
          nextBossHp = remainingHp
          val halfThreshold = state.bossMaxHp / 2
          val nearDeathThreshold = (state.bossMaxHp * 20) / 100
          if (currentBoss.nearDeathEnrageEnabled && nextBossPhase < 2 && remainingHp <= nearDeathThreshold) {
            nextBossPhase = 2
            if (currentBoss.screamsEnabled) {
              nextBossScreamAnimKey += 1
              nextBossScreamPreset = "DEMON_ROAR"
              nextBossScreamAudioUri = ""
            }
            phaseTriggeredThisMove = true
            workingBoard = replaceBoardWithBossStoneClusters(workingBoard.size, largeClusters = true)
            bossScorePenalty = currentBoss.nearDeathPointPenalty
            nextBossAttackInterval = (currentBoss.attackInterval - 1).coerceAtLeast(2)
            nextBossMovesUntilAttack = nextBossAttackInterval
            callout = "💀🟢🔥 ¡¡¡GRAAAHHH!!! ¡FUEGO VERDE (-${currentBoss.nearDeathPointPenalty} PTS)!"
          } else if (currentBoss.halfHpEnrageEnabled && nextBossPhase == 0 && remainingHp <= halfThreshold) {
            nextBossPhase = 1
            if (currentBoss.screamsEnabled) {
              nextBossScreamAnimKey += 1
              nextBossScreamPreset = "SKULL_SHRIEK"
              nextBossScreamAudioUri = ""
            }
            phaseTriggeredThisMove = true
            workingBoard = replaceBoardWithBossStoneClusters(workingBoard.size, largeClusters = false)
            nextBossMovesUntilAttack = currentBoss.attackInterval
            callout = "💀🔥 ¡¡¡AAAHHH!!! ¡FUEGO Y PIEDRAS!"
          }

          if (currentBoss.screamsEnabled && currentBoss.screamTriggers.isNotEmpty()) {
            val newlyReached =
              currentBoss.screamTriggers
                .filter { it.id !in nextTriggeredBossScreamIds && remainingHp <= it.triggerHp }
                .sortedBy { it.triggerHp }
            if (newlyReached.isNotEmpty()) {
              nextTriggeredBossScreamIds = nextTriggeredBossScreamIds + newlyReached.map { it.id }
              val chosen = newlyReached.first()
              nextBossScreamAnimKey = state.bossScreamAnimKey + 1
              nextBossScreamPreset = chosen.soundPresetId
              nextBossScreamAudioUri = chosen.customAudioUri
              if (chosen.animationName.isNotBlank()) {
                nextBossAnimationName = chosen.animationName
                nextBossAnimationKey += 1
              }
              if (!phaseTriggeredThisMove) {
                callout = "🔊 ¡${currentBoss.name.uppercase()} GRITA (${chosen.triggerHp} HP)!"
              }
            }
          }
        }
      }

      if (!bossDefeatedVictory && !phaseTriggeredThisMove) {
        val countdown = state.bossMovesUntilAttack - 1
        val effectiveInterval =
          if (nextBossPhase >= 2 && currentBoss.nearDeathEnrageEnabled) {
            (currentBoss.attackInterval - 1).coerceAtLeast(2)
          } else {
            currentBoss.attackInterval
          }
        if (countdown <= 0) {
          val extraCount = if (nextBossPhase >= 2 && currentBoss.nearDeathEnrageEnabled) 1 else 0
          val (attackedBoard, attackCallout) =
            executeBossTurnAttack(
              board = workingBoard,
              boss = currentBoss,
              extraBlocks = extraCount,
            )
          workingBoard = attackedBoard
          nextBossAttackInterval = effectiveInterval
          nextBossMovesUntilAttack = effectiveInterval
          nextBossAttackAnimKey += 1
          if (attackCallout != null) {
            callout = attackCallout
          }
        } else {
          nextBossMovesUntilAttack = countdown
        }
      }
    }

    val newScore =
      (state.currentScore + earnedPoints + bonusBossScore - bossScorePenalty).coerceIn(0, 10_000_000)
    val newBest = maxOf(state.bestScore, newScore)
    val beatRecord = newScore > state.bestScore && state.bestScore > 0

    val levelDef = state.levelDef
    val levelCompleted =
      if (bossDefeatedVictory) {
        true
      } else if (state.mode is GameMode.NormalLevel && levelDef != null) {
        when (levelDef.goalType) {
          LevelGoalType.SCORE -> newScore >= levelDef.targetScore
          LevelGoalType.GEMS ->
            newGems >= levelDef.targetGems && newScore >= levelDef.targetScore
        }
      } else if (state.mode is GameMode.CustomLevelPlay && customLevel != null) {
        when (CustomLevelGoalTemplate.fromId(customLevel.goalType)) {
          CustomLevelGoalTemplate.GEMS -> newGems >= state.targetGems.coerceAtLeast(1)
          CustomLevelGoalTemplate.SCORE -> newScore >= state.targetScore.coerceAtLeast(1)
          CustomLevelGoalTemplate.LINES -> newTotalLines >= state.targetLines.coerceAtLeast(1)
          CustomLevelGoalTemplate.BOMBS -> nextBombsDefused >= state.targetBombs.coerceAtLeast(1)
          CustomLevelGoalTemplate.ICE -> nextIceMelted >= state.targetIce.coerceAtLeast(1)
          CustomLevelGoalTemplate.CLEAR_ALL ->
            workingBoard.all { row -> row.all { !it.isOccupied || it.isStone } }
        }
      } else if (state.mode is GameMode.CustomModePlay || state.mode is GameMode.CustomMatchPlay) {
        val hasGoal = state.targetScore > 0 || state.targetGems > 0 || state.targetLines > 0
        hasGoal &&
          (state.targetScore <= 0 || newScore >= state.targetScore) &&
          (state.targetGems <= 0 || newGems >= state.targetGems) &&
          (state.targetLines <= 0 || newTotalLines >= state.targetLines)
      } else {
        state.mode == GameMode.Minigame(MinigameType.GEM_HUNTER) && newGems >= state.targetGems
      }

    // God Mode / Auto-Rescue rule: never allow a blocked board or dead tray
    val rescueActive = state.godModeEnabled || state.activeRules.autoRescueEnabled
    if (!levelCompleted && rescueActive && !BlockBlastEngine.hasAnyValidMove(workingBoard, updatedTray, state.allowPieceRotation)) {
      val dot = BlockShapesCatalog.allShapes.first { it.id == "dot_1" }
      updatedTray =
        updatedTray.map { tp ->
          if (!tp.placed) TrayPiece(uid = nextPieceUid++, shape = dot, placed = false) else tp
        }
      if (!BlockBlastEngine.hasAnyValidMove(workingBoard, updatedTray, state.allowPieceRotation)) {
        workingBoard = clearRandomCellsForBossVictory(workingBoard, 6)
      }
      callout = if (state.godModeEnabled) "🛡️ RESCATE MODO DIOS" else "🆘 AUTO-RESCATE"
    }

    val noMovesLeft =
      if (rescueActive) {
        nextMovesRemaining != null && nextMovesRemaining <= 0
      } else {
        bombExploded ||
          !BlockBlastEngine.hasAnyValidMove(workingBoard, updatedTray, state.allowPieceRotation) ||
          (nextMovesRemaining != null && nextMovesRemaining <= 0)
      }

    val nextStatus =
      when {
        levelCompleted -> GameStatus.LEVEL_COMPLETE
        noMovesLeft -> GameStatus.GAME_OVER
        else -> GameStatus.PLAYING
      }

    if (nextStatus != GameStatus.PLAYING) {
      cancelActiveTimers()
    }

    val stars =
      if (levelCompleted && levelDef != null) {
        when {
          newScore >= levelDef.starThresholds.third -> 3
          newScore >= levelDef.starThresholds.second -> 2
          else -> 1
        }
      } else if (levelCompleted) {
        3
      } else {
        0
      }

    val newBestLineMove = maxOf(state.bestLineClearInMove, linesCount)
    val newBestCombo = maxOf(state.bestComboInMatch, result.newCombo)
    val (activeBombs, minBombTurns) = countBoardBombs(workingBoard)

    _uiState.update {
      it.copy(
        board = workingBoard,
        trayPieces = updatedTray,
        selectedPieceUid = null,
        currentScore = newScore,
        bestScore = newBest,
        comboCount = result.newCombo,
        linesClearedTotal = newTotalLines,
        gemsCollected = newGems,
        movesRemaining = nextMovesRemaining,
        blastAnimKey = if (linesCount > 0) it.blastAnimKey + 1 else it.blastAnimKey,
        lastClearCount = if (linesCount > 0) linesCount else it.lastClearCount,
        lastPointsEarned = if (linesCount > 0) earnedPoints else it.lastPointsEarned,
        bestLineClearInMove = newBestLineMove,
        bestComboInMatch = newBestCombo,
        lastClearedRows = clearedRowsAll,
        lastClearedCols = clearedColsAll,
        calloutText = callout ?: it.calloutText,
        calloutKey = if (callout != null) it.calloutKey + 1 else it.calloutKey,
        gameStatus = nextStatus,
        earnedStars = stars,
        coinsEarnedThisMatch = it.coinsEarnedThisMatch + bonusBossCoins,
        bossRound = nextBossRound,
        bossName = nextBossName,
        bossSubtitle = nextBossSubtitle,
        bossHp = nextBossHp,
        bossMaxHp = nextBossMaxHp,
        bossMovesUntilAttack = nextBossMovesUntilAttack,
        bossAttackInterval = nextBossAttackInterval,
        bossPhase = nextBossPhase,
        bossScreamAnimKey = nextBossScreamAnimKey,
        lastBossScreamPreset = nextBossScreamPreset,
        lastBossScreamAudioUri = nextBossScreamAudioUri,
        activeBossAnimationName = nextBossAnimationName,
        activeBossAnimationKey = nextBossAnimationKey,
        triggeredBossScreamIds = nextTriggeredBossScreamIds,
        bossBlocksThrown = nextBossBlocksThrown,
        bossesDefeatedInRun = nextBossesDefeated,
        lastBossDamage = nextLastBossDamage,
        bossHitAnimKey = nextBossHitAnimKey,
        bossAttackAnimKey = nextBossAttackAnimKey,
        bossDefeatedAnimKey = nextBossDefeatedAnimKey,
        bombsDefusedCount = nextBombsDefused,
        activeBombsCount = activeBombs,
        minBombTurns = minBombTurns,
        bombExploded = bombExploded,
        gravityCascadeCount = nextGravityCascades,
        gravityDirection = nextGravityDirection,
        movesUntilGravityShift = nextMovesUntilGravityShift,
        gravityFallAnimKey = if (gravityDidMove) it.gravityFallAnimKey + 1 else it.gravityFallAnimKey,
        fallingBlocks = if (gravityDidMove) nextFallMoves else emptyList(),
        iceMeltedCount = nextIceMelted,
        isNewBest =
          it.isNewBest ||
            beatRecord ||
            ((state.mode == GameMode.Endless || state.mode is GameMode.Minigame || state.mode == GameMode.BossRush) &&
              state.bestScore == 0 &&
              newScore > 0),
      )
    }

    persistIfNeeded(
      mode = state.mode,
      status = nextStatus,
      score = newScore,
      linesCleared = newTotalLines,
      bestLineClearInMove = newBestLineMove,
      bestComboInMatch = newBestCombo,
      stars = stars,
    )
    return true
  }

  private fun clearRandomCellsForBossVictory(
    board: List<List<BoardCell>>,
    count: Int,
  ): List<List<BoardCell>> {
    val grid = board.map { it.toMutableList() }
    val occupied = mutableListOf<Pair<Int, Int>>()
    for (r in grid.indices) {
      for (c in grid[r].indices) {
        if (grid[r][c].isOccupied) occupied.add(r to c)
      }
    }
    occupied.shuffled(Random.Default).take(count).forEach { (r, c) ->
      grid[r][c] = BoardCell()
    }
    return grid.map { it.toList() }
  }

  private fun executeBossTurnAttack(
    board: List<List<BoardCell>>,
    boss: BossDef,
    extraBlocks: Int = 0,
  ): Pair<List<List<BoardCell>>, String?> {
    val count = (boss.hazardBlocks + extraBlocks).coerceIn(1, 144)
    return when (boss.attackType) {
      BossAttackType.DELETE_BLOCKS -> {
        val (nextBoard, deleted) = deletePlayerBlocksForBossAttack(board, count)
        val msg =
          if (deleted > 0) "💀 ¡${boss.name} BORRA $deleted BLOQUES!"
          else "💀 ¡${boss.name} atacó tu tablero!"
        nextBoard to msg
      }
      BossAttackType.FREEZE_BLOCKS -> {
        val grid = board.map { it.toMutableList() }
        val targets = mutableListOf<Pair<Int, Int>>()
        for (r in grid.indices) {
          for (c in grid[r].indices) {
            val cell = grid[r][c]
            if (cell.isOccupied && !cell.isStone && !cell.isFrozen) {
              targets.add(r to c)
            }
          }
        }
        val chosen = targets.shuffled(Random.Default).take(count)
        if (chosen.isNotEmpty()) {
          chosen.forEach { (r, c) -> grid[r][c] = grid[r][c].copy(iceHits = 1) }
          grid.map { it.toList() } to "❄️ ¡${boss.name} CONGELA ${chosen.size} BLOQUES!"
        } else {
          val (fallbackBoard, spawned) = spawnBossHazardBlocks(board, count.coerceAtMost(2), boss.round, frozen = true)
          fallbackBoard to if (spawned > 0) "❄️ ¡${boss.name} INVOCA $spawned HIELOS!" else null
        }
      }
      BossAttackType.SPAWN_BOMBS -> {
        val grid = board.map { it.toMutableList() }
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in grid.indices) {
          for (c in grid[r].indices) {
            if (!grid[r][c].isOccupied) empty.add(r to c)
          }
        }
        val chosen = empty.shuffled(Random.Default).take(count.coerceAtMost(3))
        chosen.forEach { (r, c) ->
          grid[r][c] = BoardCell(colorIndex = 0, bombTurns = 7)
        }
        grid.map { it.toList() } to if (chosen.isNotEmpty()) "💣 ¡${boss.name} LANZA ${chosen.size} BOMBAS!" else null
      }
      BossAttackType.SPAWN_STONE -> {
        val grid = board.map { it.toMutableList() }
        val existingStone = grid.sumOf { row -> row.count { it.isStone } }
        val allowed = (10 - existingStone).coerceAtLeast(0).coerceAtMost(count)
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in grid.indices) {
          for (c in grid[r].indices) {
            if (!grid[r][c].isOccupied) empty.add(r to c)
          }
        }
        val chosen = empty.shuffled(Random.Default).take(allowed)
        chosen.forEach { (r, c) -> grid[r][c] = BoardCell(isStone = true) }
        grid.map { it.toList() } to if (chosen.isNotEmpty()) "🪨 ¡${boss.name} PONE ${chosen.size} PIEDRAS!" else null
      }
      BossAttackType.SPAWN_BLOCKS -> {
        val (nextBoard, spawned) = spawnBossHazardBlocks(board, count, boss.round)
        nextBoard to if (spawned > 0) "¡${boss.name} ATACA! +$spawned bloques" else null
      }
    }
  }

  private fun deletePlayerBlocksForBossAttack(
    board: List<List<BoardCell>>,
    count: Int,
  ): Pair<List<List<BoardCell>>, Int> {
    if (count <= 0) return board to 0
    val grid = board.map { it.toMutableList() }
    val removable = mutableListOf<Pair<Int, Int>>()
    for (r in grid.indices) {
      for (c in grid[r].indices) {
        val cell = grid[r][c]
        if (cell.isOccupied && !cell.isStone) {
          removable.add(r to c)
        }
      }
    }
    val chosen = removable.shuffled(Random.Default).take(count)
    chosen.forEach { (r, c) -> grid[r][c] = BoardCell() }
    return grid.map { it.toList() } to chosen.size
  }

  /**
   * Clears ALL blocks on the board and places indestructible stone block clusters:
   * - Half-HP phase (`largeClusters = false`): small stone clusters (two 1x1 + one 1x2 = 4 cells).
   * - Near-death phase (`largeClusters = true`): larger stone clusters (one 2x2 + one 1x3 + one 2x1 = 9 cells).
   * Always leaves generous open space so pieces remain playable.
   */
  private fun replaceBoardWithBossStoneClusters(
    gridSize: Int,
    largeClusters: Boolean,
  ): List<List<BoardCell>> {
    val grid = MutableList(gridSize) { MutableList(gridSize) { BoardCell() } }
    val clusters: List<List<Pair<Int, Int>>> =
      if (!largeClusters) {
        // Small stone blocks (1x1, 1x1, 1x2)
        listOf(
          listOf(0 to 0),
          listOf(0 to 0, 0 to 1),
          listOf(0 to 0),
        )
      } else {
        // Larger stone blocks (2x2, 1x3, 2x1)
        listOf(
          listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
          listOf(0 to 0, 0 to 1, 0 to 2),
          listOf(0 to 0, 1 to 0),
        )
      }
    // Distribute clusters in distinct quadrants so center/other areas stay open for 3x3 pieces
    val zones =
      listOf(
        Pair(0 until (gridSize / 2), 0 until (gridSize / 2)),
        Pair((gridSize / 2) until gridSize, (gridSize / 2) until gridSize),
        Pair(0 until (gridSize / 2), (gridSize / 2) until gridSize),
      ).shuffled(Random.Default)

    clusters.forEachIndexed { idx, shape ->
      val (rowRange, colRange) = zones[idx % zones.size]
      val maxDr = shape.maxOf { it.first }
      val maxDc = shape.maxOf { it.second }
      val candidates = mutableListOf<Pair<Int, Int>>()
      for (r in rowRange) {
        for (c in colRange) {
          if (r + maxDr < gridSize && c + maxDc < gridSize) {
            val free = shape.all { (dr, dc) -> !grid[r + dr][c + dc].isStone }
            if (free) candidates.add(r to c)
          }
        }
      }
      val anchor = candidates.randomOrNull(Random.Default)
      if (anchor != null) {
        shape.forEach { (dr, dc) ->
          grid[anchor.first + dr][anchor.second + dc] = BoardCell(isStone = true)
        }
      }
    }
    return grid.map { it.toList() }
  }

  private fun spawnBossHazardBlocks(
    board: List<List<BoardCell>>,
    count: Int,
    bossRound: Int,
    frozen: Boolean = false,
  ): Pair<List<List<BoardCell>>, Int> {
    val grid = board.map { it.toMutableList() }
    val empty = mutableListOf<Pair<Int, Int>>()
    for (r in grid.indices) {
      for (c in grid[r].indices) {
        if (!grid[r][c].isOccupied) empty.add(r to c)
      }
    }
    val chosen = empty.shuffled(Random.Default).take(count)
    val hazardColor = (bossRound + 4).mod(7)
    chosen.forEach { (r, c) ->
      grid[r][c] = BoardCell(colorIndex = hazardColor, hasGem = false, iceHits = if (frozen) 1 else 0)
    }
    return grid.map { it.toList() } to chosen.size
  }

  private fun buildCallout(linesCount: Int, combo: Int, isEmptyClear: Boolean): String? {
    return when {
      isEmptyClear -> "¡TABLERO LIMPIO! +250"
      linesCount >= 4 -> "¡MEGA BLAST x$linesCount!"
      linesCount == 3 -> "¡TRIPLE BLAST!"
      linesCount == 2 -> "¡DOBLE BLAST!"
      combo >= 2 -> "¡COMBO x$combo!"
      linesCount == 1 -> "¡GENIAL!"
      else -> null
    }
  }

  private fun minigameTagFor(mode: GameMode): String? =
    when (mode) {
      is GameMode.Minigame ->
        when (mode.type) {
          MinigameType.BLITZ_60 -> "BLITZ"
          MinigameType.GEM_HUNTER -> "GEMS"
          MinigameType.MINI_6X6 -> "MINI6"
          MinigameType.BOMB_DEFUSAL -> "BOMB"
          MinigameType.GRAVITY_DROP -> "GRAVITY"
          MinigameType.SHIFTING_GRAVITY -> "GRAVITY"
          MinigameType.MEGA_CHAOS -> "CHAOS"
        }
      GameMode.BossRush -> "BOSS"
      else -> null
    }

  private fun grantCoinsAndMaybeRollChest(
    score: Int,
    linesCleared: Int,
    isWin: Boolean,
    minigameType: String?,
    allowZeroScoreChest: Boolean = false,
  ) {
    if (chestRolledForSession) return
    if (score <= 0 && !isWin && !allowZeroScoreChest) return
    chestRolledForSession = true
    val coinsPerLine = _uiState.value.activeRules.coinsPerLine.coerceIn(0, 50)
    val baseCoins =
      if (score > 0 || isWin) {
        val raw = (score / 30 + linesCleared * maxOf(1, coinsPerLine) + if (isWin) 12 else 0).coerceAtLeast(5).coerceAtMost(500)
        (raw * activeCoinMultiplier * activeModeCoinMultiplier).coerceAtMost(2000)
      } else {
        0
      }
    val chest = ChestRewardRoller.maybeRollChest(denominator = activeChestDenominator)
    _uiState.update {
      it.copy(
        coinsEarnedThisMatch = baseCoins,
        pendingChestReward = chest ?: it.pendingChestReward,
      )
    }
    if (baseCoins > 0 || chest != null || minigameType != null) {
      viewModelScope.launch {
        repository.grantMatchCoinsAndChest(
          coinsEarned = baseCoins,
          chestCoins = chest?.coins ?: 0,
          minigameType = minigameType,
          minigameScore = score,
          gemRushWon = minigameType == "GEMS" && isWin,
        )
      }
    }
  }

  private fun persistIfNeeded(
    mode: GameMode,
    status: GameStatus,
    score: Int,
    linesCleared: Int,
    bestLineClearInMove: Int,
    bestComboInMatch: Int,
    stars: Int,
  ) {
    when (mode) {
      GameMode.Endless -> {
        if (status == GameStatus.GAME_OVER && !sessionRecorded) {
          sessionRecorded = true
          highestSyncedEndlessScore = maxOf(highestSyncedEndlessScore, score)
          viewModelScope.launch {
            repository.recordEndlessSession(
              displayName = displayName,
              score = score,
              linesCleared = linesCleared,
              incrementGamesPlayed = true,
              matchLinesTotal = linesCleared,
              bestLineClearInMove = bestLineClearInMove,
              bestComboInMatch = bestComboInMatch,
            )
          }
          grantCoinsAndMaybeRollChest(
            score = score,
            linesCleared = linesCleared,
            isWin = false,
            minigameType = null,
            allowZeroScoreChest = true,
          )
        } else if (status == GameStatus.PLAYING && score > highestSyncedEndlessScore + 40) {
          highestSyncedEndlessScore = score
          viewModelScope.launch {
            repository.recordEndlessSession(
              displayName = displayName,
              score = score,
              linesCleared = 0,
              incrementGamesPlayed = false,
              matchLinesTotal = linesCleared,
              bestLineClearInMove = bestLineClearInMove,
              bestComboInMatch = bestComboInMatch,
            )
          }
        }
      }
      is GameMode.NormalLevel -> {
        if ((status == GameStatus.LEVEL_COMPLETE || status == GameStatus.GAME_OVER) && !sessionRecorded) {
          sessionRecorded = true
          val won = status == GameStatus.LEVEL_COMPLETE
          viewModelScope.launch {
            repository.recordLevelResult(
              displayName = displayName,
              levelNumber = mode.levelNumber,
              score = score,
              stars = stars,
              completed = won,
              linesCleared = linesCleared,
              bestLineClearInMove = bestLineClearInMove,
              bestComboInMatch = bestComboInMatch,
            )
          }
          grantCoinsAndMaybeRollChest(
            score = score,
            linesCleared = linesCleared,
            isWin = won,
            minigameType = null,
            allowZeroScoreChest = true,
          )
        }
      }
      is GameMode.Minigame -> {
        if ((status == GameStatus.LEVEL_COMPLETE || status == GameStatus.GAME_OVER) && !sessionRecorded) {
          sessionRecorded = true
          val won = status == GameStatus.LEVEL_COMPLETE
          grantCoinsAndMaybeRollChest(
            score = score,
            linesCleared = linesCleared,
            isWin = won,
            minigameType = minigameTagFor(mode),
            allowZeroScoreChest = true,
          )
        }
      }
      GameMode.BossRush -> {
        if (status == GameStatus.GAME_OVER && !sessionRecorded) {
          sessionRecorded = true
          grantCoinsAndMaybeRollChest(
            score = score,
            linesCleared = linesCleared,
            isWin = false,
            minigameType = null,
            allowZeroScoreChest = true,
          )
        }
      }
      is GameMode.CustomLevelPlay -> {
        if ((status == GameStatus.LEVEL_COMPLETE || status == GameStatus.GAME_OVER) && !sessionRecorded) {
          sessionRecorded = true
          if (status == GameStatus.LEVEL_COMPLETE) {
            chestRolledForSession = true
            val bonusChest =
              if (mode.level.rewardChest) {
                ChestReward(
                  tier = ChestTier.JACKPOT,
                  coins = Random.nextInt(80, 181),
                  headline = "¡Cofre del Nivel ${mode.level.name}!",
                )
              } else {
                null
              }
            viewModelScope.launch {
              val res =
                repository.recordCustomLevelWin(
                  level = mode.level,
                  chestCoins = bonusChest?.coins ?: 0,
                )
              res.onSuccess { payout ->
                _uiState.update { cur ->
                  cur.copy(
                    coinsEarnedThisMatch = payout.totalCoinsAwarded,
                    customRewardSummary = payout.unlockedItemLabel,
                    pendingChestReward =
                      if (payout.isFirstWin && bonusChest != null) bonusChest
                      else cur.pendingChestReward,
                  )
                }
              }
            }
          } else {
            grantCoinsAndMaybeRollChest(
              score = score,
              linesCleared = linesCleared,
              isWin = false,
              minigameType = null,
              allowZeroScoreChest = true,
            )
          }
        }
      }
      is GameMode.CustomModePlay, is GameMode.CustomMatchPlay -> {
        if ((status == GameStatus.LEVEL_COMPLETE || status == GameStatus.GAME_OVER) && !sessionRecorded) {
          sessionRecorded = true
          grantCoinsAndMaybeRollChest(
            score = score,
            linesCleared = linesCleared,
            isWin = status == GameStatus.LEVEL_COMPLETE,
            minigameType = null,
            allowZeroScoreChest = true,
          )
        }
      }
    }
  }

  fun saveEndlessBeforeExit() {
    cancelActiveTimers()
    val state = _uiState.value
    val playedMatch = movesPlayedInSession > 0 || state.currentScore > 0
    if (!sessionRecorded && playedMatch) {
      sessionRecorded = true
      if (state.mode == GameMode.Endless && state.currentScore > 0) {
        viewModelScope.launch {
          repository.recordEndlessSession(
            displayName = displayName,
            score = state.currentScore,
            linesCleared = state.linesClearedTotal,
            incrementGamesPlayed = state.currentScore > highestSyncedEndlessScore,
            matchLinesTotal = state.linesClearedTotal,
            bestLineClearInMove = state.bestLineClearInMove,
            bestComboInMatch = state.bestComboInMatch,
          )
        }
      }
      grantCoinsAndMaybeRollChest(
        score = state.currentScore,
        linesCleared = state.linesClearedTotal,
        isWin = false,
        minigameType = minigameTagFor(state.mode),
        allowZeroScoreChest = true,
      )
    }
  }

  override fun onCleared() {
    cancelActiveTimers()
    super.onCleared()
  }

  private companion object {
    const val BLITZ_SECONDS = 60
    const val GEM_HUNTER_TARGET = 8
    const val GEM_HUNTER_MOVES = 18
    const val BOMB_INITIAL_TURNS = 7
    const val CHAOS_BOARD_SIZE = 10
  }
}
