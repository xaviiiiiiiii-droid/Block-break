package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalUseFallbackRippleImplementation
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.GameAudioManager
import com.example.data.GameRepository
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.RulesRepository
import com.example.data.UiState
import com.example.game.AchievementsCatalog
import com.example.game.BossCatalog
import com.example.game.BossDef
import com.example.game.BuiltInDifficultiesCatalog
import com.example.game.ChestReward
import com.example.game.ChestTier
import com.example.game.CustomPieceCodec
import com.example.game.LeaguesCatalog
import com.example.game.resolveActiveBlockSkin
import com.example.game.resolveActiveBoardBackground
import com.example.game.resolveActiveEffect
import com.example.game.resolveActiveTrail
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.game.ChestRewardDialog
import com.example.ui.game.GameScreen
import com.example.ui.game.GameViewModel
import com.example.ui.game.MinigameType
import com.example.ui.menu.AchievementEditorScreen
import com.example.ui.menu.AchievementsScreen
import com.example.ui.menu.AdminPanelScreen
import com.example.ui.menu.AdventureLevelsScreen
import com.example.ui.menu.BossEditorScreen
import com.example.ui.menu.BossRushLevelsScreen
import com.example.ui.menu.ChestEditorScreen
import com.example.ui.menu.InventoryScreen
import com.example.ui.menu.LeaguesScreen
import com.example.ui.menu.LevelEditorScreen
import com.example.ui.menu.MenuScreen
import com.example.ui.menu.MenuViewModel
import com.example.ui.menu.MinigamesScreen
import com.example.ui.menu.PieceEditorScreen
import com.example.ui.menu.RulesPanelScreen
import com.example.ui.menu.SettingsScreen
import com.example.ui.menu.ShopScreen
import com.example.ui.menu.WorldLeaderboardScreen
import com.example.ui.theme.BlockBlastTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private sealed interface AppDestination {
  data object Menu : AppDestination

  data object Adventure : AppDestination

  data object Minigames : AppDestination

  data object BossRushLevels : AppDestination

  data object Leagues : AppDestination

  data object Achievements : AppDestination

  data object Shop : AppDestination

  data object Inventory : AppDestination

  data object WorldLeaderboard : AppDestination

  data object Settings : AppDestination

  data object AdminPanel : AppDestination

  data object RulesPanel : AppDestination

  data object LevelEditor : AppDestination

  data object PieceEditor : AppDestination

  data object BossEditor : AppDestination

  data object ChestEditor : AppDestination

  data object AchievementEditor : AppDestination

  data object Game : AppDestination
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BlockBlastTheme {
        AppContent()
      }
    }
  }
}

@Composable
fun AppContent() {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val audioManager = remember(context) { GameAudioManager(context) }

  var musicEnabled by remember { mutableStateOf(true) }
  var sfxEnabled by remember { mutableStateOf(true) }
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(audioManager, lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> audioManager.onAppForegrounded()
        Lifecycle.Event.ON_PAUSE -> audioManager.onAppBackgrounded()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      audioManager.release()
    }
  }

  LaunchedEffect(musicEnabled) {
    audioManager.setMusicEnabled(musicEnabled)
  }

  LaunchedEffect(sfxEnabled) {
    audioManager.setSfxEnabled(sfxEnabled)
  }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val baseRipple = ripple()
  val soundClickIndication =
    remember(audioManager, baseRipple) {
      SoundClickIndicationFactory(
        delegate = baseRipple,
        onClickSound = audioManager::playUiClick,
      )
    }

  @OptIn(ExperimentalMaterial3Api::class)
  CompositionLocalProvider(
    LocalUseFallbackRippleImplementation provides true,
    LocalIndication provides soundClickIndication,
  ) {
    val user = currentUser
    if (user == null) {
      AuthScreen(
        onAuthSuccess = { currentUser = Firebase.auth.currentUser }
      )
    } else {
      val uid = user.uid
      val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Jugador"
      val userEmail = user.email.orEmpty()
      val isEmailVerified = user.isEmailVerified
      key(uid) {
        AuthenticatedBlockBlastApp(
          currentUserId = uid,
          displayName = displayName,
          userEmail = userEmail,
          isEmailVerified = isEmailVerified,
          audioManager = audioManager,
          musicEnabled = musicEnabled,
          sfxEnabled = sfxEnabled,
          onToggleMusic = { musicEnabled = !musicEnabled },
          onToggleSfx = { sfxEnabled = !sfxEnabled },
          onSignOut = {
            signOut(credentialManager = credentialManager, scope = scope)
          },
        )
      }
    }
  }
}

private class SoundClickIndicationFactory(
  private val delegate: IndicationNodeFactory,
  private val onClickSound: () -> Unit,
) : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode {
    val rippleNode = delegate.create(interactionSource)
    return SoundClickIndicationNode(interactionSource, rippleNode, onClickSound)
  }

  override fun equals(other: Any?): Boolean =
    other is SoundClickIndicationFactory &&
      delegate == other.delegate &&
      onClickSound == other.onClickSound

  override fun hashCode(): Int = 31 * delegate.hashCode() + onClickSound.hashCode()
}

private class SoundClickIndicationNode(
  private val interactionSource: InteractionSource,
  rippleNode: DelegatableNode,
  private val onClickSound: () -> Unit,
) : DelegatingNode() {
  init {
    delegate(rippleNode)
  }

  override fun onAttach() {
    coroutineScope.launch {
      interactionSource.interactions.collect { interaction ->
        if (interaction is PressInteraction.Release) {
          onClickSound()
        }
      }
    }
  }
}

@Composable
private fun AuthenticatedBlockBlastApp(
  currentUserId: String,
  displayName: String,
  userEmail: String,
  isEmailVerified: Boolean,
  audioManager: GameAudioManager,
  musicEnabled: Boolean,
  sfxEnabled: Boolean,
  onToggleMusic: () -> Unit,
  onToggleSfx: () -> Unit,
  onSignOut: () -> Unit,
) {
  val menuViewModel: MenuViewModel =
    viewModel(
      key = "menu_${currentUserId}_${userEmail}_$isEmailVerified",
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY])
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            MenuViewModel(
              repository = GameRepository(db),
              rulesRepository = RulesRepository(db),
              currentUserId = currentUserId,
              displayName = displayName,
              userEmail = userEmail,
              isEmailVerified = isEmailVerified,
            )
          }
        },
    )

  val gameViewModel: GameViewModel =
    viewModel(
      key = "game_$currentUserId",
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY])
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            GameViewModel(GameRepository(db), currentUserId, displayName)
          }
        },
    )

  val statsState by menuViewModel.statsState.collectAsStateWithLifecycle()
  val levelsState by menuViewModel.levelsState.collectAsStateWithLifecycle()
  val leaderboardState by menuViewModel.leaderboardState.collectAsStateWithLifecycle()
  val wallet by menuViewModel.wallet.collectAsStateWithLifecycle()
  val customSkins by menuViewModel.customSkins.collectAsStateWithLifecycle()
  val customBackgrounds by menuViewModel.customBackgrounds.collectAsStateWithLifecycle()
  val customLevels by menuViewModel.customLevels.collectAsStateWithLifecycle()
  val customPieces by menuViewModel.customPieces.collectAsStateWithLifecycle()
  val shopFeedback by menuViewModel.shopFeedback.collectAsStateWithLifecycle()
  val settingsFeedback by menuViewModel.settingsFeedback.collectAsStateWithLifecycle()
  val shopChestReward by menuViewModel.shopChestReward.collectAsStateWithLifecycle()
  val isAdmin by menuViewModel.isAdmin.collectAsStateWithLifecycle()
  val gameConfig by menuViewModel.gameConfig.collectAsStateWithLifecycle()
  val adminEmailsState by menuViewModel.adminEmailsState.collectAsStateWithLifecycle()
  val adminFeedback by menuViewModel.adminFeedback.collectAsStateWithLifecycle()
  val pendingGiftedChests by menuViewModel.pendingGiftedChests.collectAsStateWithLifecycle()
  val globalRules by menuViewModel.globalRules.collectAsStateWithLifecycle()
  val personalRules by menuViewModel.personalRules.collectAsStateWithLifecycle()
  val effectiveRules by menuViewModel.effectiveRules.collectAsStateWithLifecycle()
  val customGameModes by menuViewModel.customGameModes.collectAsStateWithLifecycle()
  val customDifficulties by menuViewModel.customDifficulties.collectAsStateWithLifecycle()
  val customMaps by menuViewModel.customMaps.collectAsStateWithLifecycle()
  val customTrails by menuViewModel.customTrails.collectAsStateWithLifecycle()
  val customEffects by menuViewModel.customEffects.collectAsStateWithLifecycle()
  val customRanks by menuViewModel.customRanks.collectAsStateWithLifecycle()
  val customBosses by menuViewModel.customBosses.collectAsStateWithLifecycle()
  val customChests by menuViewModel.customChests.collectAsStateWithLifecycle()
  val customAchievements by menuViewModel.customAchievements.collectAsStateWithLifecycle()
  val rulesFeedback by menuViewModel.rulesFeedback.collectAsStateWithLifecycle()
  val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
  var hasPersonalAudioFile by remember { mutableStateOf(false) }

  val allCampaignBosses =
    remember(customBosses) { BossCatalog.allCampaignBosses(customBosses) }

  val activeDifficulty =
    remember(effectiveRules.activeDifficultyId, customDifficulties) {
      BuiltInDifficultiesCatalog.resolve(effectiveRules.activeDifficultyId, customDifficulties)
    }

  LaunchedEffect(
    effectiveRules.musicTrackId,
    effectiveRules.musicTempoPercent,
    effectiveRules.musicVolumePercent,
    effectiveRules.sfxPitchPercent,
  ) {
    audioManager.applyMusicRules(
      trackId = effectiveRules.musicTrackId,
      tempoPercent = effectiveRules.musicTempoPercent.toInt(),
      volumePercent = effectiveRules.musicVolumePercent.toInt(),
      sfxPitchPct = effectiveRules.sfxPitchPercent.toInt(),
    )
  }

  LaunchedEffect(effectiveRules, customMaps, customDifficulties) {
    gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
  }

  val allCustomShapes =
    remember(customPieces) { customPieces.map { CustomPieceCodec.toBlockShape(it) } }
  val poolCustomShapes =
    remember(customPieces, gameConfig.customPiecesEnabled) {
      if (!gameConfig.customPiecesEnabled) emptyList()
      else customPieces.filter { it.includeInNormalPool }.map { CustomPieceCodec.toBlockShape(it) }
    }
  LaunchedEffect(allCustomShapes, poolCustomShapes) {
    gameViewModel.syncAvailableCustomShapes(allCustomShapes, poolCustomShapes)
  }

  val activeSkin =
    remember(wallet.equippedSkinId, customSkins, gameConfig.hiddenSkinIds) {
      resolveActiveBlockSkin(wallet.equippedSkinId, customSkins, gameConfig.hiddenSkinIds)
    }
  val activeBackground =
    remember(wallet.equippedBackgroundId, customBackgrounds, gameConfig.hiddenBackgroundIds) {
      resolveActiveBoardBackground(
        wallet.equippedBackgroundId,
        customBackgrounds,
        gameConfig.hiddenBackgroundIds,
      )
    }
  val activeEffectConfig =
    remember(wallet.equippedEffectId, customEffects) {
      resolveActiveEffect(wallet.equippedEffectId, customEffects)
    }
  val activeTrailConfig =
    remember(wallet.equippedTrailId, customTrails) {
      resolveActiveTrail(wallet.equippedTrailId, customTrails)
    }

  val currentStats = (statsState as? UiState.Success)?.data ?: PlayerStats(displayName = displayName)
  val currentLevels = (levelsState as? UiState.Success)?.data ?: emptyList()
  val myLeaderboard =
    remember(leaderboardState, currentUserId) {
      (leaderboardState as? UiState.Success)?.data?.firstOrNull { it.userId == currentUserId }
    }
  val leagueRank =
    remember(currentStats, wallet, myLeaderboard, customRanks) {
      LeaguesCatalog.computePlayerRank(currentStats, wallet, myLeaderboard, customRanks)
    }
  val unclaimedLeaguesCount =
    remember(leagueRank, wallet.unlockedAchievementIds, customRanks) {
      LeaguesCatalog.unclaimedLeagueRewardsCount(
        leagueRank,
        wallet.unlockedAchievementIds,
        customRanks,
      )
    }
  val unclaimedAchievementsCount =
    remember(currentStats, currentLevels, wallet, myLeaderboard, customAchievements, leagueRank.leaguePoints) {
      AchievementsCatalog.allWithCustom(customAchievements).count { def ->
        def.id !in wallet.unlockedAchievementIds &&
          AchievementsCatalog.computeProgress(
            def = def,
            stats = currentStats,
            levels = currentLevels,
            wallet = wallet,
            myLeaderboard = myLeaderboard,
            leaguePoints = leagueRank.leaguePoints,
          ) >= def.targetProgress
      }
    }

  var destination by remember { mutableStateOf<AppDestination>(AppDestination.Menu) }
  var editorReturnDestination by remember { mutableStateOf<AppDestination>(AppDestination.AdminPanel) }
  var gameReturnDestination by remember { mutableStateOf<AppDestination>(AppDestination.Menu) }
  var hapticsEnabled by remember { mutableStateOf(true) }
  var comboMusicScaleEnabled by remember { mutableStateOf(true) }
  LaunchedEffect(comboMusicScaleEnabled) {
    audioManager.setComboMusicScaleEnabled(comboMusicScaleEnabled)
  }

  val launchBossFight: (BossDef, AppDestination) -> Unit = { bossDef, returnDest ->
    val currentIdx = allCampaignBosses.indexOfFirst { it.id == bossDef.id }
    val hasNext = currentIdx >= 0 && currentIdx + 1 < allCampaignBosses.size
    gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
    gameViewModel.startBossRush(
      savedBestScore = currentStats.bestEndlessScore.toInt(),
      defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
      coinMultiplier = gameConfig.coinMultiplier.toInt(),
      chestDenominator = gameConfig.chestDenominator.toInt(),
      eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
      bossHpPercent = gameConfig.bossHpPercent.toInt(),
      allCustomShapes = allCustomShapes,
      poolCustomShapes = poolCustomShapes,
      startingCombo = gameConfig.startingCombo.toInt(),
      bossDef = bossDef,
      hasNextStage = hasNext,
    )
    gameReturnDestination = returnDest
    destination = AppDestination.Game
  }

  AnimatedContent(
    targetState = destination,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "screen_transition",
  ) { target ->
    when (target) {
      AppDestination.Menu -> {
        MenuScreen(
          displayName = displayName,
          isAdmin = isAdmin,
          isOwner = menuViewModel.isOwner,
          coins = wallet.coins,
          equippedBadgeId = wallet.equippedBadgeId,
          customAchievements = customAchievements,
          leagueRank = leagueRank,
          unclaimedLeaguesCount = unclaimedLeaguesCount,
          unclaimedAchievementsCount = unclaimedAchievementsCount,
          gameConfig = gameConfig,
          effectiveRules = effectiveRules,
          activeDifficultyName = activeDifficulty.name,
          personalRulesActive = menuViewModel.isOwner && personalRules.personalOverrideEnabled,
          customModesCount = customGameModes.size,
          statsState = statsState,
          levelsState = levelsState,
          onPlayNormalMode = { bestScore ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startEndless(
              savedBestScore = bestScore,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onOpenAdventureMode = { destination = AppDestination.Adventure },
          onOpenMinigames = { destination = AppDestination.Minigames },
          onOpenLeagues = { destination = AppDestination.Leagues },
          onOpenAchievements = { destination = AppDestination.Achievements },
          onOpenShop = { destination = AppDestination.Shop },
          onOpenInventory = { destination = AppDestination.Inventory },
          onOpenWorldLeaderboard = { destination = AppDestination.WorldLeaderboard },
          onOpenSettings = { destination = AppDestination.Settings },
          onOpenAdminPanel = {
            if (isAdmin) {
              destination = AppDestination.AdminPanel
            }
          },
          onOpenRulesPanel = {
            if (menuViewModel.isOwner) {
              destination = AppDestination.RulesPanel
            }
          },
          onRetrySync = { menuViewModel.retry() },
        )
      }
      AppDestination.Adventure -> {
        AdventureLevelsScreen(
          statsState = statsState,
          levelsState = levelsState,
          unlockAllLevels = gameConfig.unlockAllLevels,
          customLevels = customLevels,
          completedCustomLevelIds = wallet.completedCustomLevelIds,
          onPlayLevel = { levelNumber, levelBest ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startNormalLevel(
              levelNumber = levelNumber,
              savedLevelBest = levelBest,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onPlayCustomLevel = { customLevel ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startCustomLevel(
              level = customLevel,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.Minigames -> {
        MinigamesScreen(
          wallet = wallet,
          blitzDurationSec = gameConfig.blitzDurationSec.toInt(),
          customGameModes = customGameModes,
          onStartBossRush = { destination = AppDestination.BossRushLevels },
          onStartMinigame = { type ->
            val savedBest =
              when (type) {
                MinigameType.BLITZ_60 -> wallet.bestBlitzScore.toInt()
                MinigameType.GEM_HUNTER -> 0
                MinigameType.MINI_6X6 -> wallet.bestComboModeScore.toInt()
                MinigameType.BOMB_DEFUSAL -> wallet.bestBombDefusalScore.toInt()
                MinigameType.GRAVITY_DROP -> wallet.bestGravityScore.toInt()
                MinigameType.SHIFTING_GRAVITY -> wallet.bestGravityScore.toInt()
                MinigameType.MEGA_CHAOS -> wallet.bestChaosScore.toInt()
              }
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startMinigame(
              type = type,
              savedBestScore = savedBest,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              blitzDurationSec = gameConfig.blitzDurationSec.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onStartCustomGameMode = { customMode ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startCustomGameMode(
              mode = customMode,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.BossRushLevels -> {
        BossRushLevelsScreen(
          wallet = wallet,
          unlockAllLevels = gameConfig.unlockAllLevels,
          bossHpPercent = gameConfig.bossHpPercent.toInt(),
          customBosses = customBosses,
          onPlayBoss = { bossDef -> launchBossFight(bossDef, AppDestination.BossRushLevels) },
          onBack = { destination = AppDestination.Minigames },
        )
      }
      AppDestination.Leagues -> {
        LeaguesScreen(
          displayName = displayName,
          stats = currentStats,
          wallet = wallet,
          myLeaderboard = myLeaderboard,
          customRanks = customRanks,
          feedbackMessage = shopFeedback,
          onClearFeedback = menuViewModel::clearShopFeedback,
          onClaimLeagueReward = menuViewModel::claimLeagueReward,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.Achievements -> {
        AchievementsScreen(
          stats = currentStats,
          levels = currentLevels,
          wallet = wallet,
          myLeaderboard = myLeaderboard,
          customAchievements = customAchievements,
          leaguePoints = leagueRank.leaguePoints,
          feedbackMessage = shopFeedback,
          onClearFeedback = menuViewModel::clearShopFeedback,
          onClaimAchievement = menuViewModel::claimAchievement,
          onEquipBadge = menuViewModel::equipBadge,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.Shop -> {
        ShopScreen(
          wallet = wallet,
          gameConfig = gameConfig,
          customSkins = customSkins,
          customBackgrounds = customBackgrounds,
          customEffects = customEffects,
          customTrails = customTrails,
          customChests = customChests,
          feedbackMessage = shopFeedback,
          onClearFeedback = menuViewModel::clearShopFeedback,
          onBuySkin = menuViewModel::buySkin,
          onEquipSkin = menuViewModel::equipSkin,
          onBuyEffect = menuViewModel::buyEffect,
          onEquipEffect = menuViewModel::equipEffect,
          onBuyTrail = menuViewModel::buyTrail,
          onEquipTrail = menuViewModel::equipTrail,
          onBuyBackground = menuViewModel::buyBackground,
          onEquipBackground = menuViewModel::equipBackground,
          onOpenMysteryChest = menuViewModel::openMysteryChest,
          onOpenCustomChest = menuViewModel::openCustomChest,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.Inventory -> {
        InventoryScreen(
          wallet = wallet,
          gameConfig = gameConfig,
          customSkins = customSkins,
          customBackgrounds = customBackgrounds,
          customEffects = customEffects,
          customTrails = customTrails,
          feedbackMessage = shopFeedback,
          onClearFeedback = menuViewModel::clearShopFeedback,
          onEquipSkin = menuViewModel::equipSkin,
          onEquipTrail = menuViewModel::equipTrail,
          onEquipEffect = menuViewModel::equipEffect,
          onEquipBackground = menuViewModel::equipBackground,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.WorldLeaderboard -> {
        WorldLeaderboardScreen(
          currentUserId = currentUserId,
          leaderboardState = leaderboardState,
          onRetry = { menuViewModel.retry() },
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.Settings -> {
        SettingsScreen(
          displayName = displayName,
          musicEnabled = musicEnabled,
          sfxEnabled = sfxEnabled,
          comboMusicScaleEnabled = comboMusicScaleEnabled,
          hapticsEnabled = hapticsEnabled,
          feedbackMessage = settingsFeedback,
          onClearFeedback = menuViewModel::clearSettingsFeedback,
          onToggleMusic = onToggleMusic,
          onToggleSfx = onToggleSfx,
          onToggleComboMusicScale = { comboMusicScaleEnabled = !comboMusicScaleEnabled },
          onToggleHaptics = { hapticsEnabled = !hapticsEnabled },
          onResetProgress = menuViewModel::resetPersonalProgress,
          onDeleteAllData = menuViewModel::deleteAllProgressAndItems,
          onSignOut = onSignOut,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.AdminPanel -> {
        val currentBestScore =
          (statsState as? UiState.Success)?.data?.bestEndlessScore?.toInt() ?: 0
        AdminPanelScreen(
          adminEmailsState = adminEmailsState,
          gameConfig = gameConfig,
          customSkins = customSkins,
          customBackgrounds = customBackgrounds,
          currentBestScore = currentBestScore,
          feedbackMessage = adminFeedback,
          onClearFeedback = menuViewModel::clearAdminFeedback,
          onAddAdminEmail = menuViewModel::addAdminEmail,
          onRemoveAdminEmail = menuViewModel::removeAdminEmail,
          onUpdateGameConfig = menuViewModel::updateGameConfig,
          onUpdateSeasonalEvent = menuViewModel::updateSeasonalEvent,
          onSetBestScore = menuViewModel::adminSetBestScore,
          onResetStats = menuViewModel::adminResetStats,
          onGrantCoins = menuViewModel::adminGrantCoins,
          onUploadCustomSkin = menuViewModel::uploadCustomSkin,
          onDeleteCustomSkin = menuViewModel::deleteCustomSkin,
          onToggleBuiltInSkinHidden = menuViewModel::setBuiltInSkinHidden,
          onUploadCustomBackground = menuViewModel::uploadCustomBackground,
          onDeleteCustomBackground = menuViewModel::deleteCustomBackground,
          onToggleBuiltInBackgroundHidden = menuViewModel::setBuiltInBackgroundHidden,
          adminCurrentEmail = userEmail,
          onSendGiftedChest = menuViewModel::sendGiftedChest,
          onUpdateAnnouncement = menuViewModel::updateGlobalAnnouncement,
          onUpdateModeBalance = menuViewModel::updateModeBalanceConfig,
          onUnlockAllItems = menuViewModel::adminUnlockAllItemsAndBadges,
          onAddBossVictory = menuViewModel::adminAddBossVictory,
          onAddFiveBossVictories = menuViewModel::adminAddFiveBossVictories,
          onBoostLines = { menuViewModel.adminBoostLines(100) },
          onCompleteAllAdventureLevels = menuViewModel::adminCompleteAllAdventureLevels,
          customLevels = customLevels,
          onOpenLevelEditor = {
            editorReturnDestination = AppDestination.AdminPanel
            destination = AppDestination.LevelEditor
          },
          onPlayCustomLevel = { customLevel ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startCustomLevel(
              level = customLevel,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onDeleteCustomLevel = menuViewModel::deleteCustomLevel,
          customPieces = customPieces,
          onOpenPieceEditor = {
            editorReturnDestination = AppDestination.AdminPanel
            destination = AppDestination.PieceEditor
          },
          onDeleteCustomPiece = menuViewModel::deleteCustomPiece,
          customChests = customChests,
          onOpenChestEditor = {
            editorReturnDestination = AppDestination.AdminPanel
            destination = AppDestination.ChestEditor
          },
          onPreviewCustomChest = menuViewModel::previewCustomChest,
          onDeleteCustomChest = menuViewModel::deleteCustomChest,
          customAchievements = customAchievements,
          onOpenAchievementEditor = {
            editorReturnDestination = AppDestination.AdminPanel
            destination = AppDestination.AchievementEditor
          },
          onDeleteCustomAchievement = menuViewModel::deleteCustomAchievement,
          onUpdateExtraGameConfig = menuViewModel::updateExtraGameConfig,
          onApplyEventPreset = menuViewModel::applyEventPreset,
          onBack = { destination = AppDestination.Menu },
        )
      }
      AppDestination.RulesPanel -> {
        if (!menuViewModel.isOwner) {
          destination = AppDestination.Menu
        } else {
          RulesPanelScreen(
            ownerEmail = userEmail,
            globalRules = globalRules,
            personalRules = personalRules,
            customGameModes = customGameModes,
            customDifficulties = customDifficulties,
            customMaps = customMaps,
            customSkins = customSkins,
            customBackgrounds = customBackgrounds,
            customLevels = customLevels,
            customPieces = customPieces,
            customTrails = customTrails,
            customEffects = customEffects,
            customRanks = customRanks,
            customBosses = customBosses,
            customChests = customChests,
            customAchievements = customAchievements,
            hasPersonalAudioFile = hasPersonalAudioFile,
            feedbackMessage = rulesFeedback,
            onClearFeedback = menuViewModel::clearRulesFeedback,
            onSaveGlobalRules = menuViewModel::saveGlobalRules,
            onSavePersonalRules = menuViewModel::savePersonalRules,
            onPreviewMusic = { trackId, tempo, volume, sfxPitch ->
              audioManager.applyMusicRules(trackId, tempo, volume, sfxPitch)
            },
            onSelectPersonalAudioUri = { uri ->
              hasPersonalAudioFile = uri != null
              audioManager.setPersonalCustomAudioUri(uri)
            },
            onPublishCustomGameMode = menuViewModel::publishCustomGameMode,
            onDeleteCustomGameMode = menuViewModel::deleteCustomGameMode,
            onPublishCustomDifficulty = menuViewModel::publishCustomDifficulty,
            onDeleteCustomDifficulty = menuViewModel::deleteCustomDifficulty,
            onPublishCustomMap = menuViewModel::publishCustomMap,
            onDeleteCustomMap = menuViewModel::deleteCustomMap,
            onPublishCustomTrail = menuViewModel::publishCustomTrail,
            onDeleteCustomTrail = menuViewModel::deleteCustomTrail,
            onPublishCustomEffect = menuViewModel::publishCustomEffect,
            onDeleteCustomEffect = menuViewModel::deleteCustomEffect,
            onPublishCustomRank = menuViewModel::publishCustomRank,
            onDeleteCustomRank = menuViewModel::deleteCustomRank,
            onUploadCustomSkin = menuViewModel::uploadCustomSkin,
            onDeleteCustomSkin = menuViewModel::deleteCustomSkin,
            onUploadCustomBackground = menuViewModel::uploadCustomBackground,
            onDeleteCustomBackground = menuViewModel::deleteCustomBackground,
            onOpenLevelEditor = {
              editorReturnDestination = AppDestination.RulesPanel
              destination = AppDestination.LevelEditor
            },
            onPlayCustomLevel = { customLevel ->
              gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
              gameViewModel.startCustomLevel(
                level = customLevel,
                defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
                coinMultiplier = gameConfig.coinMultiplier.toInt(),
                chestDenominator = gameConfig.chestDenominator.toInt(),
                eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
                allCustomShapes = allCustomShapes,
                poolCustomShapes = poolCustomShapes,
                startingCombo = gameConfig.startingCombo.toInt(),
              )
              destination = AppDestination.Game
            },
            onDeleteCustomLevel = menuViewModel::deleteCustomLevel,
            onOpenPieceEditor = {
              editorReturnDestination = AppDestination.RulesPanel
              destination = AppDestination.PieceEditor
            },
            onDeleteCustomPiece = menuViewModel::deleteCustomPiece,
            onOpenBossEditor = { destination = AppDestination.BossEditor },
            onPlayCustomBoss = { customBoss ->
              launchBossFight(
                BossCatalog.fromCustomBoss(customBoss, stageNumber = BossCatalog.builtInBosses.size + 1),
                AppDestination.RulesPanel,
              )
            },
            onDeleteCustomBoss = menuViewModel::deleteCustomBoss,
            onOpenChestEditor = {
              editorReturnDestination = AppDestination.RulesPanel
              destination = AppDestination.ChestEditor
            },
            onPreviewCustomChest = menuViewModel::previewCustomChest,
            onDeleteCustomChest = menuViewModel::deleteCustomChest,
            onOpenAchievementEditor = {
              editorReturnDestination = AppDestination.RulesPanel
              destination = AppDestination.AchievementEditor
            },
            onDeleteCustomAchievement = menuViewModel::deleteCustomAchievement,
            onSendGiftedChest = menuViewModel::sendGiftedChest,
            onPlayCustomMode = { customMode ->
              gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
              gameViewModel.startCustomGameMode(
                mode = customMode,
                defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
                coinMultiplier = gameConfig.coinMultiplier.toInt(),
                chestDenominator = gameConfig.chestDenominator.toInt(),
                eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
                allCustomShapes = allCustomShapes,
                poolCustomShapes = poolCustomShapes,
                startingCombo = gameConfig.startingCombo.toInt(),
              )
              destination = AppDestination.Game
            },
            onLaunchCustomMatch = { spec ->
              gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
              gameViewModel.startCustomMatch(
                spec = spec,
                defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
                coinMultiplier = gameConfig.coinMultiplier.toInt(),
                chestDenominator = gameConfig.chestDenominator.toInt(),
                eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
                allCustomShapes = allCustomShapes,
                poolCustomShapes = poolCustomShapes,
              )
              destination = AppDestination.Game
            },
            onBack = { destination = AppDestination.Menu },
          )
        }
      }
      AppDestination.LevelEditor -> {
        LevelEditorScreen(
          onPublishLevel = {
            name,
            subtitle,
            mode,
            boardSize,
            goalType,
            goalTarget,
            timeLimitSec,
            moveLimit,
            rewardCoins,
            rewardChest,
            rewardSkinId,
            rewardCosmeticKind,
            limitedTime,
            expiresAtMillis,
            tilemapData,
            placementCategory,
            unlockAfterLevel,
            ->
            menuViewModel.publishCustomLevel(
              name = name,
              subtitle = subtitle,
              mode = mode,
              boardSize = boardSize,
              goalType = goalType,
              goalTarget = goalTarget,
              timeLimitSec = timeLimitSec,
              moveLimit = moveLimit,
              rewardCoins = rewardCoins,
              rewardChest = rewardChest,
              rewardSkinId = rewardSkinId,
              rewardCosmeticKind = rewardCosmeticKind,
              limitedTime = limitedTime,
              expiresAtMillis = expiresAtMillis,
              tilemapData = tilemapData,
              placementCategory = placementCategory,
              unlockAfterLevel = unlockAfterLevel,
            )
            destination = editorReturnDestination
          },
          onTestPlayLevel = { draftLevel ->
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startCustomLevel(
              level = draftLevel,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
            destination = AppDestination.Game
          },
          onBack = { destination = editorReturnDestination },
        )
      }
      AppDestination.PieceEditor -> {
        PieceEditorScreen(
          onPublishPiece = { name, colorIndex, scale, rows, cols, cellsData, includeInNormalPool ->
            menuViewModel.publishCustomPiece(
              name = name,
              colorIndex = colorIndex,
              scale = scale,
              rows = rows,
              cols = cols,
              cellsData = cellsData,
              includeInNormalPool = includeInNormalPool,
            )
            destination = editorReturnDestination
          },
          onBack = { destination = editorReturnDestination },
        )
      }
      AppDestination.BossEditor -> {
        BossEditorScreen(
          onPublishBoss = { boss ->
            menuViewModel.publishCustomBoss(boss)
            destination = AppDestination.RulesPanel
          },
          onTestPlayBoss = { draftBoss ->
            launchBossFight(draftBoss, AppDestination.BossEditor)
          },
          onPreviewScreamSound = { presetId, audioUri ->
            audioManager.playBossScreamSound(presetId, audioUri)
          },
          onBack = { destination = AppDestination.RulesPanel },
        )
      }
      AppDestination.ChestEditor -> {
        ChestEditorScreen(
          isOwner = menuViewModel.isOwner,
          isSaving = false,
          onPublishCustomChest = { chest ->
            menuViewModel.publishCustomChest(chest)
            destination = editorReturnDestination
          },
          onPreviewChestReward = menuViewModel::previewChestReward,
          onBack = { destination = editorReturnDestination },
        )
      }
      AppDestination.AchievementEditor -> {
        AchievementEditorScreen(
          isOwner = menuViewModel.isOwner,
          customRanks = customRanks,
          onPublishAchievement = { achievement ->
            menuViewModel.publishCustomAchievement(achievement)
            destination = editorReturnDestination
          },
          onBack = { destination = editorReturnDestination },
        )
      }
      AppDestination.Game -> {
        val levelProgressMap: Map<Int, LevelProgress> =
          (levelsState as? UiState.Success)?.data?.associateBy { it.levelNumber.toInt() }.orEmpty()

        GameScreen(
          uiState = gameUiState,
          playerName = displayName,
          activeSkin = activeSkin,
          activeBackground = activeBackground,
          activeEffect = activeEffectConfig.style,
          activeTrail = activeTrailConfig.style,
          activeEffectPrimaryColor = activeEffectConfig.primaryColor,
          activeEffectSecondaryColor = activeEffectConfig.secondaryColor,
          activeTrailPrimaryColor = activeTrailConfig.primaryColor,
          activeTrailSecondaryColor = activeTrailConfig.secondaryColor,
          isAdmin = isAdmin,
          hapticsEnabled = hapticsEnabled,
          onGrabBlockSound = audioManager::playGrabBlock,
          onLineClearSound = { combo -> audioManager.playLineCleared(combo) },
          onGameOverSound = audioManager::playGameOver,
          onBossScreamSound = { presetId, audioUri ->
            audioManager.playBossScreamSound(presetId, audioUri)
          },
          onSelectPiece = gameViewModel::selectPiece,
          onRotatePiece = gameViewModel::rotateTrayPiece,
          onPlacePiece = { pieceUid, row, col ->
            val placed = gameViewModel.placePieceAt(pieceUid, row, col)
            if (placed) {
              audioManager.playPlaceBlock()
            }
            placed
          },
          onRestart = gameViewModel::restartCurrentGame,
          onNextLevel = { nextNum ->
            val nextBest = levelProgressMap[nextNum]?.bestScore?.toInt() ?: 0
            gameViewModel.syncGameRules(effectiveRules, customMaps, customDifficulties)
            gameViewModel.startNormalLevel(
              levelNumber = nextNum,
              savedLevelBest = nextBest,
              defaultMultiplier = gameConfig.defaultMultiplier.toInt(),
              coinMultiplier = gameConfig.coinMultiplier.toInt(),
              chestDenominator = gameConfig.chestDenominator.toInt(),
              eventScoreMultiplier = gameConfig.eventScoreMultiplier.toInt(),
              allCustomShapes = allCustomShapes,
              poolCustomShapes = poolCustomShapes,
              startingCombo = gameConfig.startingCombo.toInt(),
            )
          },
          onNextBoss = {
            val activeId = gameUiState.activeBoss?.id
            val idx = allCampaignBosses.indexOfFirst { it.id == activeId }
            val nextBoss = if (idx >= 0 && idx + 1 < allCampaignBosses.size) allCampaignBosses[idx + 1] else null
            if (nextBoss != null) {
              launchBossFight(nextBoss, gameReturnDestination)
            } else {
              destination = AppDestination.BossRushLevels
            }
          },
          onSetAdminMultiplier = gameViewModel::setAdminMultiplier,
          onSetTrayShape = gameViewModel::setTrayPieceShape,
          onSetTrayAllThree = gameViewModel::setTrayAllThreeShapes,
          onSetWeightedPool = { weights -> gameViewModel.setWeightedPiecePool(weights, refreshTrayNow = true) },
          onClearPieceOverrides = gameViewModel::clearPieceSpawnOverrides,
          onToggleGodMode = gameViewModel::setGodMode,
          onToggleLiveGravity = gameViewModel::setLiveGravity,
          onAdminSetCombo = gameViewModel::adminSetCombo,
          onAdminAddPoints = gameViewModel::adminAddPoints,
          onAdminSpawnGold = { gameViewModel.adminSpawnGoldBlocks(3) },
          onAdminMeltIce = gameViewModel::adminMeltAllIce,
          onAdminInstantChest = gameViewModel::adminRollInstantChest,
          onAdminRescueDotTray = gameViewModel::adminRescueDotTray,
          onAdminRefreshTray = gameViewModel::adminRefreshTray,
          onAdminClearBoard = gameViewModel::adminClearBoard,
          onAdminCompleteLevel = gameViewModel::adminCompleteLevel,
          onAdminDamageBoss = gameViewModel::adminDamageBoss,
          onAdminDefuseBombs = gameViewModel::adminDefuseAllBombs,
          onAdminAddBlitzTime = gameViewModel::adminAddBlitzTime,
          onExitToMenu = {
            gameViewModel.saveEndlessBeforeExit()
            val targetReturn = gameReturnDestination
            gameReturnDestination = AppDestination.Menu
            destination = targetReturn
          },
        )
      }
    }
  }

  val activeGift = pendingGiftedChests.firstOrNull()
  val giftAsReward =
    remember(activeGift) {
      activeGift?.let { gift ->
        val tier =
          when (gift.tier) {
            "SMALL" -> ChestTier.SMALL
            "MEDIUM" -> ChestTier.MEDIUM
            else -> ChestTier.JACKPOT
          }
        ChestReward(
          tier = tier,
          coins = gift.coins.toInt(),
          unlockedItemName = gift.unlockedSummary.takeIf { it.isNotBlank() },
          headline = "¡Regalo de Administrador!",
          senderNote =
            gift.note.takeIf { it.isNotBlank() }
              ?: gift.sentByEmail.takeIf { it.isNotBlank() }?.let { "Enviado por $it" },
        )
      }
    }
  val pendingChest = shopChestReward ?: gameUiState.pendingChestReward ?: giftAsReward
  if (pendingChest != null) {
    ChestRewardDialog(
      chestReward = pendingChest,
      onRouletteClickSound = { pitch -> audioManager.playChestRouletteClick(pitch) },
      onFlashBurstSound = { rarityIdx -> audioManager.playChestOpenBurst(rarityIdx) },
      onCollect = {
        when {
          shopChestReward != null -> menuViewModel.dismissShopChestReward()
          gameUiState.pendingChestReward != null -> gameViewModel.dismissChestReward()
          activeGift != null -> menuViewModel.claimGiftedChest(activeGift)
        }
      },
    )
  }
}
