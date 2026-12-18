package com.example

import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.game.AchievementsCatalog
import com.example.game.BOARD_SIZE
import com.example.game.BlockBlastEngine
import com.example.game.BlockShape
import com.example.game.BoardCell
import com.example.game.BossCatalog
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailsCatalog
import com.example.game.CellOffset
import com.example.game.ChestRewardRoller
import com.example.game.CosmeticKind
import com.example.game.CustomLevelCodec
import com.example.game.CustomLevelGoalTemplate
import com.example.game.LeagueTier
import com.example.game.LeaguesCatalog
import com.example.game.MysteryChestRoller
import com.example.game.NormalLevelsCatalog
import com.example.game.ShopMysteryChestType
import com.example.game.TrayPiece
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockBlastEngineTest {

  @Test
  fun placePiece_clearsFullRowAndCollectsGems() {
    val grid = BlockBlastEngine.emptyBoard().map { it.toMutableList() }
    for (c in 0 until BOARD_SIZE - 1) {
      grid[0][c] = BoardCell(colorIndex = 1, hasGem = c == 2)
    }
    val dot = BlockShape("dot", listOf(CellOffset(0, 0)), 2)

    val result =
      BlockBlastEngine.placePiece(
        board = grid.map { it.toList() },
        shape = dot,
        anchorRow = 0,
        anchorCol = BOARD_SIZE - 1,
        currentCombo = 0,
      )

    assertEquals(setOf(0), result.clearedRows)
    assertEquals(1, result.gemsCollected)
    assertEquals(1, result.newCombo)
    assertTrue(result.newBoard[0].all { !it.isOccupied })
    assertEquals(335, result.pointsEarned)
  }

  @Test
  fun placePiece_usesUpdatedBasePointsAndComboMultipliers() {
    val empty = BlockBlastEngine.emptyBoard()
    val twoBlock = BlockShape("h2", listOf(CellOffset(0, 0), CellOffset(0, 1)), 1)
    val noLineResult = BlockBlastEngine.placePiece(empty, twoBlock, 0, 0, currentCombo = 0)
    assertEquals(5, noLineResult.pointsEarned)
    assertEquals(0, noLineResult.newCombo)

    fun makeAlmostFullRow(): List<List<BoardCell>> {
      val grid = BlockBlastEngine.emptyBoard().map { it.toMutableList() }
      for (c in 0 until BOARD_SIZE - 1) {
        grid[0][c] = BoardCell(colorIndex = 2)
      }
      // Keep one extra cell on row 1 so clearing row 0 doesn't trigger emptyBoardBonus (+250)
      grid[1][0] = BoardCell(colorIndex = 1)
      return grid.map { it.toList() }
    }
    val dot = BlockShape("dot", listOf(CellOffset(0, 0)), 2)

    assertEquals(5 + 25 * 2, BlockBlastEngine.placePiece(makeAlmostFullRow(), dot, 0, BOARD_SIZE - 1, currentCombo = 0).pointsEarned)
    assertEquals(5 + 25 * 4, BlockBlastEngine.placePiece(makeAlmostFullRow(), dot, 0, BOARD_SIZE - 1, currentCombo = 1).pointsEarned)
    assertEquals(5 + 25 * 5, BlockBlastEngine.placePiece(makeAlmostFullRow(), dot, 0, BOARD_SIZE - 1, currentCombo = 2).pointsEarned)
    assertEquals(5 + 25 * 8, BlockBlastEngine.placePiece(makeAlmostFullRow(), dot, 0, BOARD_SIZE - 1, currentCombo = 3).pointsEarned)
  }

  @Test
  fun hasAnyValidMove_detectsGameOverWhenBoardFull() {
    val fullBoard = List(BOARD_SIZE) { List(BOARD_SIZE) { BoardCell(colorIndex = 0) } }
    val dot = TrayPiece(1L, BlockShape("dot", listOf(CellOffset(0, 0)), 0), placed = false)
    assertFalse(BlockBlastEngine.hasAnyValidMove(fullBoard, listOf(dot)))
  }

  @Test
  fun normalLevelsCatalog_hasSixUniqueLevels() {
    assertEquals(6, NormalLevelsCatalog.levels.size)
    assertEquals(listOf(1, 2, 3, 4, 5, 6), NormalLevelsCatalog.levels.map { it.number })
  }

  @Test
  fun miniBoard6x6_clearsFullRowCorrectly() {
    val mini = BlockBlastEngine.emptyBoard(6).map { it.toMutableList() }
    for (c in 0 until 5) {
      mini[2][c] = BoardCell(colorIndex = 3)
    }
    val dot = BlockShape("dot", listOf(CellOffset(0, 0)), 3)
    val result = BlockBlastEngine.placePiece(mini.map { it.toList() }, dot, 2, 5, 0)
    assertEquals(setOf(2), result.clearedRows)
    assertEquals(6, result.newBoard.size)
    assertTrue(result.newBoard[2].all { !it.isOccupied })
  }

  @Test
  fun chestRewardRoller_usesOneInFifteenChanceAndRewardsCoins() {
    assertEquals(15, ChestRewardRoller.CHEST_DENOMINATOR)
    val rng = Random(42)
    var wins = 0
    repeat(1500) {
      val reward = ChestRewardRoller.maybeRollChest(rng)
      if (reward != null) {
        wins++
        assertTrue(reward.coins in 15..300)
      }
    }
    assertTrue(wins in 60..145)
    assertNotNull(ChestRewardRoller.rollGuaranteedChest(Random(1)))
    assertNull(ChestRewardRoller.maybeRollChest(object : Random() {
      override fun nextBits(bitCount: Int): Int = 1
      override fun nextInt(until: Int): Int = 1
    }))
  }

  @Test
  fun chestRewardRoller_supportsSeasonalEventDenominator() {
    assertNotNull(ChestRewardRoller.maybeRollChest(denominator = 1, random = Random(7)))
    var eventWins = 0
    val rng = Random(99)
    repeat(500) {
      if (ChestRewardRoller.maybeRollChest(denominator = 5, random = rng) != null) {
        eventWins++
      }
    }
    assertTrue(eventWins in 70..135)
  }

  @Test
  fun mysteryChestRoller_rollsCoinsAndUnownedCosmeticOrBonus() {
    val starterWallet = PlayerWallet()
    var unlockedAny = false
    repeat(30) { idx ->
      val outcome =
        MysteryChestRoller.roll(
          chestType = ShopMysteryChestType.LEGENDARY,
          wallet = starterWallet,
          customSkins = emptyList(),
          customBackgrounds = emptyList(),
          hiddenSkinIds = emptyList(),
          hiddenBackgroundIds = emptyList(),
          random = Random(idx + 1),
        )
      assertTrue(outcome.reward.coins in 180..520)
      if (outcome.unlockedId != null && outcome.unlockedKind != null) {
        unlockedAny = true
        assertTrue(
          outcome.unlockedKind in
            listOf(
              CosmeticKind.SKIN,
              CosmeticKind.EFFECT,
              CosmeticKind.TRAIL,
              CosmeticKind.BACKGROUND,
            )
        )
      }
    }
    assertTrue(unlockedAny)

    // When all built-in items are already owned, cosmetic roll grants +60 bonus coins
    val fullWallet =
      PlayerWallet(
        ownedSkinIds = BuiltInSkinsCatalog.all.map { it.id },
        ownedEffectIds = BuiltInEffectsCatalog.all.map { it.id },
        ownedTrailIds = BuiltInTrailsCatalog.all.map { it.id },
        ownedBackgroundIds = BuiltInBackgroundsCatalog.all.map { it.id },
      )
    val guaranteedCosmeticRng = object : Random() {
      override fun nextBits(bitCount: Int): Int = 0
      override fun nextInt(from: Int, until: Int): Int = from
      override fun nextInt(until: Int): Int = 0
    }
    val bonusOutcome =
      MysteryChestRoller.roll(
        chestType = ShopMysteryChestType.COMMON,
        wallet = fullWallet,
        customSkins = emptyList(),
        customBackgrounds = emptyList(),
        hiddenSkinIds = emptyList(),
        hiddenBackgroundIds = emptyList(),
        random = guaranteedCosmeticRng,
      )
    assertNull(bonusOutcome.unlockedId)
    assertEquals(ShopMysteryChestType.COMMON.minCoins + 60, bonusOutcome.reward.coins)
  }

  @Test
  fun achievementsCatalog_tracksBossAndScoreProgress() {
    val bossAch = AchievementsCatalog.findById("ach_boss_1")
    val scoreAch = AchievementsCatalog.findById("ach_score_500")
    assertNotNull(bossAch)
    assertNotNull(scoreAch)

    val stats = PlayerStats(bestEndlessScore = 620L, totalGamesPlayed = 2L, totalLinesCleared = 55L)
    val wallet = PlayerWallet(bossesDefeated = 2L, chestsOpened = 6L)

    assertEquals(2, AchievementsCatalog.computeProgress(bossAch!!, stats, emptyList(), wallet, null))
    assertEquals(620, AchievementsCatalog.computeProgress(scoreAch!!, stats, emptyList(), wallet, null))
  }

  @Test
  fun bossCatalog_scalesHpAndRewardsAcrossRounds() {
    val boss1 = BossCatalog.bossForRound(1)
    val boss2 = BossCatalog.bossForRound(2)
    val boss4 = BossCatalog.bossForRound(4)

    assertTrue(boss2.maxHp > boss1.maxHp)
    assertTrue(boss4.maxHp > boss2.maxHp)
    assertTrue(boss4.rewardCoins > boss1.rewardCoins)
  }

  @Test
  fun placePiece_defusesBombAndAwardsBonus() {
    val grid = BlockBlastEngine.emptyBoard().map { it.toMutableList() }
    for (c in 0 until BOARD_SIZE - 1) {
      grid[0][c] = BoardCell(colorIndex = 1, bombTurns = if (c == 3) 4 else null)
    }
    grid[1][0] = BoardCell(colorIndex = 2)
    val dot = BlockShape("dot", listOf(CellOffset(0, 0)), 2)

    val result = BlockBlastEngine.placePiece(grid.map { it.toList() }, dot, 0, BOARD_SIZE - 1, 0)
    assertEquals(1, result.bombsDefused)
    assertEquals(5 + 25 * 2 + 120, result.pointsEarned)
    assertTrue(result.newBoard[0].all { !it.isOccupied })
  }

  @Test
  fun gravityDrop_pullsBlocksDownAndResolvesCascades() {
    val grid = BlockBlastEngine.emptyBoard(6).map { it.toMutableList() }
    // Place blocks suspended at row 0..1 across all 6 columns -> falling to bottom row 5 fills row 5
    for (c in 0 until 6) {
      grid[c % 2][c] = BoardCell(colorIndex = c % 7)
    }
    val cascade = BlockBlastEngine.resolveGravityCascades(grid.map { it.toList() })
    assertEquals(1, cascade.cascadeClears)
    assertEquals(80, cascade.bonusPoints)
    assertTrue(cascade.finalBoard.all { row -> row.all { !it.isOccupied } })
  }

  @Test
  fun leaguesCatalog_computesDivisionsAndClaimableRewards() {
    val bronze = LeaguesCatalog.rankForPoints(0)
    assertEquals(LeagueTier.BRONZE, bronze.tier)
    assertEquals("III", bronze.divisionLabel)

    val gold = LeaguesCatalog.rankForPoints(1500)
    assertEquals(LeagueTier.GOLD, gold.tier)
    assertEquals(3, LeaguesCatalog.unclaimedLeagueRewardsCount(gold, emptyList()))
    assertEquals(2, LeaguesCatalog.unclaimedLeagueRewardsCount(gold, listOf(LeagueTier.BRONZE.id)))

    val mythic = LeaguesCatalog.rankForPoints(9000)
    assertEquals(LeagueTier.MYTHIC, mythic.tier)
    assertEquals("★", mythic.divisionLabel)
    assertNull(mythic.tier.nextTierLp)
  }

  @Test
  fun customLevelCodec_encodesAndDecodesAllTilemapObjects() {
    val grid = BlockBlastEngine.emptyBoard(6).map { it.toMutableList() }
    grid[0][0] = BoardCell(colorIndex = 2)
    grid[0][1] = BoardCell(colorIndex = 4, hasGem = true)
    grid[0][2] = BoardCell(colorIndex = 0, bombTurns = 6)
    grid[0][3] = BoardCell(colorIndex = 1, iceHits = 1)
    grid[0][4] = BoardCell(colorIndex = null, isStone = true)
    grid[0][5] = BoardCell(colorIndex = 2, isGold = true)

    val encoded = CustomLevelCodec.encodeBoard(grid.map { it.toList() })
    val decoded = CustomLevelCodec.decodeBoard(encoded, 6)
    val counts = CustomLevelCodec.countObjects(decoded)

    assertEquals(6, decoded.size)
    assertEquals(2, decoded[0][0].colorIndex)
    assertTrue(decoded[0][1].hasGem)
    assertEquals(6, decoded[0][2].bombTurns)
    assertEquals(1, decoded[0][3].iceHits)
    assertTrue(decoded[0][4].isStone)
    assertTrue(decoded[0][5].isGold)
    assertEquals(1, counts.gems)
    assertEquals(1, counts.bombs)
    assertEquals(1, counts.ice)
    assertEquals(1, counts.stones)
    assertEquals(1, counts.gold)

    val gemTemplate = CustomLevelCodec.generateTemplateBoard(CustomLevelGoalTemplate.GEMS, 8)
    assertTrue(CustomLevelCodec.countObjects(gemTemplate).gems >= 4)
  }

  @Test
  fun placePiece_handlesStoneIceAndGoldTilemapMechanics() {
    val grid = BlockBlastEngine.emptyBoard(6).map { it.toMutableList() }
    grid[0][0] = BoardCell(colorIndex = null, isStone = true)
    grid[0][1] = BoardCell(colorIndex = 1, iceHits = 1)
    grid[0][2] = BoardCell(colorIndex = 2, isGold = true)
    grid[0][3] = BoardCell(colorIndex = 3)
    grid[0][4] = BoardCell(colorIndex = 4)
    grid[1][0] = BoardCell(colorIndex = 1)
    val dot = BlockShape("dot", listOf(CellOffset(0, 0)), 0)

    val result = BlockBlastEngine.placePiece(grid.map { it.toList() }, dot, 0, 5, 0)
    assertEquals(setOf(0), result.clearedRows)
    assertEquals(1, result.iceMelted)
    assertEquals(1, result.goldCleared)
    // Stone stays intact, frosted block melts down to normal block (iceHits = 0), gold and normal blocks clear
    assertTrue(result.newBoard[0][0].isStone)
    assertTrue(result.newBoard[0][1].isOccupied)
    assertEquals(0, result.newBoard[0][1].iceHits)
    assertFalse(result.newBoard[0][2].isOccupied)
    assertFalse(result.newBoard[0][3].isOccupied)
    // Points: 5 (block) + 50 (1 line * 25 * x2) + 40 (ice melted) + 150 (gold) = 245
    assertEquals(245, result.pointsEarned)
  }
}
