package com.example.ui.menu

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminEmail
import com.example.data.CustomAchievement
import com.example.data.CustomBackground
import com.example.data.CustomBoss
import com.example.data.CustomChest
import com.example.data.CustomDifficulty
import com.example.data.CustomEffect
import com.example.data.CustomGameMode
import com.example.data.CustomLevel
import com.example.data.CustomMap
import com.example.data.CustomPiece
import com.example.data.CustomRank
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.data.GameConfig
import com.example.data.GameRepository
import com.example.data.GameRulesConfig
import com.example.data.GiftedChest
import com.example.data.LevelProgress
import com.example.data.PlayerStats
import com.example.data.PlayerWallet
import com.example.data.ROOT_ADMIN_EMAIL
import com.example.data.RulesRepository
import com.example.data.UiState
import com.example.data.WorldLeaderboardEntry
import com.example.game.ChestReward
import com.example.game.ShopMysteryChestType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModel(
  private val repository: GameRepository,
  private val rulesRepository: RulesRepository,
  private val currentUserId: String,
  private val displayName: String,
  private val userEmail: String,
  private val isEmailVerified: Boolean,
) : ViewModel() {

  val isOwner: Boolean =
    isEmailVerified && userEmail.trim().lowercase() == ROOT_ADMIN_EMAIL

  private val retryTrigger = MutableStateFlow(0)

  private val _adminFeedback = MutableStateFlow<String?>(null)
  val adminFeedback: StateFlow<String?> = _adminFeedback.asStateFlow()

  private val _shopFeedback = MutableStateFlow<String?>(null)
  val shopFeedback: StateFlow<String?> = _shopFeedback.asStateFlow()

  private val _settingsFeedback = MutableStateFlow<String?>(null)
  val settingsFeedback: StateFlow<String?> = _settingsFeedback.asStateFlow()

  private val _rulesFeedback = MutableStateFlow<String?>(null)
  val rulesFeedback: StateFlow<String?> = _rulesFeedback.asStateFlow()

  private val _optimisticGlobalRules = MutableStateFlow<GameRulesConfig?>(null)
  private val _optimisticPersonalRules = MutableStateFlow<GameRulesConfig?>(null)

  private val _shopChestReward = MutableStateFlow<ChestReward?>(null)
  val shopChestReward: StateFlow<ChestReward?> = _shopChestReward.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensurePlayerProfile(displayName)
    }
  }

  val isAdmin: StateFlow<Boolean> =
    repository
      .observeIsAdmin(userEmail, isEmailVerified)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = false,
      )

  val gameConfig: StateFlow<GameConfig> =
    repository
      .observeGameConfig()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GameConfig(),
      )

  val wallet: StateFlow<PlayerWallet> =
    retryTrigger
      .flatMapLatest { repository.observePlayerWallet(currentUserId) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PlayerWallet(),
      )

  val customSkins: StateFlow<List<CustomSkin>> =
    retryTrigger
      .flatMapLatest { repository.observeCustomSkins() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customBackgrounds: StateFlow<List<CustomBackground>> =
    retryTrigger
      .flatMapLatest { repository.observeCustomBackgrounds() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customLevels: StateFlow<List<CustomLevel>> =
    retryTrigger
      .flatMapLatest { repository.observeCustomLevels() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customPieces: StateFlow<List<CustomPiece>> =
    retryTrigger
      .flatMapLatest { repository.observeCustomPieces() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val globalRules: StateFlow<GameRulesConfig> =
    combine(
        retryTrigger.flatMapLatest {
          rulesRepository.observeGlobalRules().onEach { remote ->
            val pending = _optimisticGlobalRules.value
            if (pending != null && remote.matchesRulesContent(pending)) {
              _optimisticGlobalRules.value = null
            }
          }
        },
        _optimisticGlobalRules,
      ) { remote, local -> local ?: remote }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GameRulesConfig(),
      )

  val personalRules: StateFlow<GameRulesConfig> =
    combine(
        retryTrigger.flatMapLatest {
          rulesRepository.observePersonalRules(currentUserId, isOwner).onEach { remote ->
            val pending = _optimisticPersonalRules.value
            if (pending != null && remote.matchesRulesContent(pending)) {
              _optimisticPersonalRules.value = null
            }
          }
        },
        _optimisticPersonalRules,
      ) { remote, local -> local ?: remote }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GameRulesConfig(personalOverrideEnabled = false),
      )

  val effectiveRules: StateFlow<GameRulesConfig> =
    combine(globalRules, personalRules) { global, personal ->
        if (isOwner && personal.personalOverrideEnabled) personal else global
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GameRulesConfig(),
      )

  val customGameModes: StateFlow<List<CustomGameMode>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomGameModes(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customDifficulties: StateFlow<List<CustomDifficulty>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomDifficulties(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customMaps: StateFlow<List<CustomMap>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomMaps(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customTrails: StateFlow<List<CustomTrail>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomTrails(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customEffects: StateFlow<List<CustomEffect>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomEffects(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customRanks: StateFlow<List<CustomRank>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomRanks(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customBosses: StateFlow<List<CustomBoss>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomBosses(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customChests: StateFlow<List<CustomChest>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomChests(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val customAchievements: StateFlow<List<CustomAchievement>> =
    retryTrigger
      .flatMapLatest { rulesRepository.observeCustomAchievements(isOwner) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val pendingGiftedChests: StateFlow<List<GiftedChest>> =
    retryTrigger
      .flatMapLatest { repository.observeGiftedChests(userEmail, isEmailVerified) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val adminEmailsState: StateFlow<UiState<List<AdminEmail>>> =
    isAdmin
      .flatMapLatest { admin ->
        if (!admin) {
          flowOf<UiState<List<AdminEmail>>>(UiState.Success(emptyList()))
        } else {
          repository
            .observeAdminEmails()
            .map<List<AdminEmail>, UiState<List<AdminEmail>>> { UiState.Success(it) }
            .catch { error ->
              val firestoreError =
                generateSequence(error) { it.cause }
                  .filterIsInstance<FirebaseFirestoreException>()
                  .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val rootError = firestoreError ?: error
              Log.w(TAG, "Error observing admin emails", rootError)
              emit(UiState.Error(rootError.localizedMessage ?: "Error al cargar administradores"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val statsState: StateFlow<UiState<PlayerStats>> =
    retryTrigger
      .flatMapLatest {
        repository
          .observePlayerStats(currentUserId)
          .map<PlayerStats, UiState<PlayerStats>> { UiState.Success(it) }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing player stats", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "No se pudo cargar tu puntuación"))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val levelsState: StateFlow<UiState<List<LevelProgress>>> =
    retryTrigger
      .flatMapLatest {
        repository
          .observeLevelProgress(currentUserId)
          .map<List<LevelProgress>, UiState<List<LevelProgress>>> { UiState.Success(it) }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing level progress", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "No se pudieron cargar los niveles"))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val leaderboardState: StateFlow<UiState<List<WorldLeaderboardEntry>>> =
    retryTrigger
      .flatMapLatest {
        repository
          .observeWorldLeaderboard()
          .map<List<WorldLeaderboardEntry>, UiState<List<WorldLeaderboardEntry>>> {
            UiState.Success(it)
          }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing world leaderboard", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "No se pudo cargar el ranking mundial"))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun retry() {
    retryTrigger.value += 1
    viewModelScope.launch {
      repository.ensurePlayerProfile(displayName)
    }
  }

  fun clearAdminFeedback() {
    _adminFeedback.value = null
  }

  fun clearShopFeedback() {
    _shopFeedback.value = null
  }

  fun clearSettingsFeedback() {
    _settingsFeedback.value = null
  }

  fun clearRulesFeedback() {
    _rulesFeedback.value = null
  }

  fun dismissShopChestReward() {
    _shopChestReward.value = null
  }

  fun saveGlobalRules(config: GameRulesConfig) {
    if (!isOwner) return
    val sanitized = config.copy(personalOverrideEnabled = false)
    _optimisticGlobalRules.value = sanitized
    viewModelScope.launch {
      val result = rulesRepository.saveGlobalRules(sanitized)
      if (result.isSuccess) {
        _rulesFeedback.value = "¡Reglas GLOBALES aplicadas para todos los jugadores!"
      } else {
        _optimisticGlobalRules.value = null
        _rulesFeedback.value =
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron guardar las reglas globales."
      }
    }
  }

  fun savePersonalRules(config: GameRulesConfig) {
    if (!isOwner) return
    _optimisticPersonalRules.value = config
    viewModelScope.launch {
      val result = rulesRepository.savePersonalRules(config)
      if (result.isSuccess) {
        _rulesFeedback.value =
          if (config.personalOverrideEnabled) "¡Reglas PERSONALES guardadas y activas solo para vos!"
          else "Reglas personales guardadas (usando Global)."
      } else {
        _optimisticPersonalRules.value = null
        _rulesFeedback.value =
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron guardar tus reglas personales."
      }
    }
  }

  private fun GameRulesConfig.matchesRulesContent(other: GameRulesConfig): Boolean {
    return personalOverrideEnabled == other.personalOverrideEnabled &&
      customGameTitle.trim().take(40) == other.customGameTitle.trim().take(40) &&
      musicTrackId == other.musicTrackId &&
      musicTempoPercent == other.musicTempoPercent &&
      musicVolumePercent == other.musicVolumePercent &&
      sfxPitchPercent == other.sfxPitchPercent &&
      defaultBoardSize == other.defaultBoardSize &&
      traySize == other.traySize &&
      pointsPerBlock == other.pointsPerBlock &&
      pointsPerLine == other.pointsPerLine &&
      emptyBoardBonus == other.emptyBoardBonus &&
      comboScalePercent == other.comboScalePercent &&
      keepComboOnNoClear == other.keepComboOnNoClear &&
      globalGravityEnabled == other.globalGravityEnabled &&
      allowPieceRotation == other.allowPieceRotation &&
      autoRescueEnabled == other.autoRescueEnabled &&
      maxPieceDimension == other.maxPieceDimension &&
      coinsPerLine == other.coinsPerLine &&
      goldBlockChancePercent == other.goldBlockChancePercent &&
      bombSpawnEnabled == other.bombSpawnEnabled &&
      bombSpawnIntervalMoves == other.bombSpawnIntervalMoves &&
      activeMapId.trim().take(128) == other.activeMapId.trim().take(128) &&
      activeDifficultyId.trim().ifBlank { "normal" }.take(128) ==
        other.activeDifficultyId.trim().ifBlank { "normal" }.take(128)
  }

  fun publishCustomGameMode(mode: CustomGameMode) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomGameMode(mode)
      val scopeLabel = if (mode.visibilityScope == "PERSONAL") "Solo para vos" else "Global"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Modo \"${mode.name}\" creado ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear el modo de juego."
    }
  }

  fun deleteCustomGameMode(modeId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomGameMode(modeId)
      _rulesFeedback.value =
        if (result.isSuccess) "Modo de juego eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el modo."
    }
  }

  fun publishCustomDifficulty(diff: CustomDifficulty) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomDifficulty(diff)
      val scopeLabel = if (diff.visibilityScope == "PERSONAL") "Solo para vos" else "Global"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Dificultad \"${diff.name}\" creada ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear la dificultad."
    }
  }

  fun deleteCustomDifficulty(difficultyId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomDifficulty(difficultyId)
      _rulesFeedback.value =
        if (result.isSuccess) "Dificultad eliminada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar la dificultad."
    }
  }

  fun publishCustomMap(
    name: String,
    subtitle: String,
    boardSize: Int,
    tilemapData: String,
    visibilityScope: String,
  ) {
    if (!isOwner) return
    viewModelScope.launch {
      val result =
        rulesRepository.publishCustomMap(name, subtitle, boardSize, tilemapData, visibilityScope)
      val scopeLabel = if (visibilityScope == "PERSONAL") "Solo para vos" else "Global"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Mapa \"$name\" (${boardSize}×${boardSize}) guardado ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el mapa."
    }
  }

  fun deleteCustomMap(mapId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomMap(mapId)
      _rulesFeedback.value =
        if (result.isSuccess) "Mapa eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el mapa."
    }
  }

  fun publishCustomTrail(trail: CustomTrail) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomTrail(trail)
      val scopeLabel = if (trail.visibilityScope == "PERSONAL") "Solo para vos" else "Global (Tienda)"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Estela \"${trail.name}\" creada ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear la estela."
    }
  }

  fun deleteCustomTrail(trailId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomTrail(trailId)
      _rulesFeedback.value =
        if (result.isSuccess) "Estela eliminada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar la estela."
    }
  }

  fun publishCustomEffect(effect: CustomEffect) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomEffect(effect)
      val scopeLabel = if (effect.visibilityScope == "PERSONAL") "Solo para vos" else "Global (Tienda)"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Explosión \"${effect.name}\" creada ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear la explosión."
    }
  }

  fun deleteCustomEffect(effectId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomEffect(effectId)
      _rulesFeedback.value =
        if (result.isSuccess) "Explosión eliminada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar la explosión."
    }
  }

  fun publishCustomRank(rank: CustomRank) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomRank(rank)
      val scopeLabel = if (rank.visibilityScope == "PERSONAL") "Solo para vos" else "Global (Ligas)"
      _rulesFeedback.value =
        if (result.isSuccess) "¡Rango \"${rank.name}\" (${rank.minLp} LP) creado ($scopeLabel)!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear el rango."
    }
  }

  fun deleteCustomRank(rankId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomRank(rankId)
      _rulesFeedback.value =
        if (result.isSuccess) "Rango eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el rango."
    }
  }

  fun buySkin(skinId: String, priceCoins: Int) {
    viewModelScope.launch {
      val result = repository.buySkin(skinId, priceCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Skin desbloqueada y equipada!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo comprar la skin."
    }
  }

  fun equipSkin(skinId: String) {
    viewModelScope.launch {
      val result = repository.equipSkin(skinId)
      _shopFeedback.value =
        if (result.isSuccess) "Skin equipada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo equipar la skin."
    }
  }

  fun buyEffect(effectId: String, priceCoins: Int) {
    viewModelScope.launch {
      val result = repository.buyEffect(effectId, priceCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Efecto desbloqueado y equipado!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo comprar el efecto."
    }
  }

  fun equipEffect(effectId: String) {
    viewModelScope.launch {
      val result = repository.equipEffect(effectId)
      _shopFeedback.value =
        if (result.isSuccess) "Efecto equipado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo equipar el efecto."
    }
  }

  fun buyTrail(trailId: String, priceCoins: Int) {
    viewModelScope.launch {
      val result = repository.buyTrail(trailId, priceCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Estela desbloqueada y equipada!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo comprar la estela."
    }
  }

  fun equipTrail(trailId: String) {
    viewModelScope.launch {
      val result = repository.equipTrail(trailId)
      _shopFeedback.value =
        if (result.isSuccess) "Estela equipada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo equipar la estela."
    }
  }

  fun buyBackground(backgroundId: String, priceCoins: Int) {
    viewModelScope.launch {
      val result = repository.buyBackground(backgroundId, priceCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Fondo desbloqueado y equipado!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo comprar el fondo."
    }
  }

  fun equipBackground(backgroundId: String) {
    viewModelScope.launch {
      val result = repository.equipBackground(backgroundId)
      _shopFeedback.value =
        if (result.isSuccess) "Fondo equipado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo equipar el fondo."
    }
  }

  fun claimAchievement(achievementId: String, rewardCoins: Int) {
    viewModelScope.launch {
      val result = repository.claimAchievement(achievementId, rewardCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Logro desbloqueado! +$rewardCoins monedas e insignia obtenida."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo reclamar el logro."
    }
  }

  fun claimLeagueReward(leagueId: String, rewardCoins: Int) {
    viewModelScope.launch {
      val result = repository.claimAchievement(leagueId, rewardCoins)
      _shopFeedback.value =
        if (result.isSuccess) "¡Premio de liga reclamado! +$rewardCoins monedas."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo reclamar el premio de liga."
    }
  }

  fun equipBadge(badgeId: String) {
    viewModelScope.launch {
      val result = repository.equipBadge(badgeId)
      _shopFeedback.value =
        if (result.isSuccess) "Insignia equipada en tu perfil."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo equipar la insignia."
    }
  }

  fun sendGiftedChest(
    recipientEmail: String,
    tier: String,
    coins: Int,
    skinId: String,
    effectId: String,
    trailId: String,
    backgroundId: String,
    unlockedSummary: String,
    note: String,
  ) {
    viewModelScope.launch {
      val result =
        repository.sendGiftedChest(
          recipientEmail = recipientEmail,
          tier = tier,
          coins = coins,
          skinId = skinId,
          effectId = effectId,
          trailId = trailId,
          backgroundId = backgroundId,
          unlockedSummary = unlockedSummary,
          note = note,
        )
      val msg =
        if (result.isSuccess) "¡Cofre enviado a ${recipientEmail.trim().lowercase()}!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo enviar el cofre."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun claimGiftedChest(chest: GiftedChest) {
    viewModelScope.launch {
      val result = repository.claimGiftedChest(chest)
      if (result.isFailure) {
        _shopFeedback.value =
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo recoger el cofre regalo."
      }
    }
  }

  fun openMysteryChest(chestType: ShopMysteryChestType) {
    viewModelScope.launch {
      val cfg = gameConfig.value
      val result =
        repository.openMysteryChest(
          chestType = chestType,
          customSkins = customSkins.value,
          customBackgrounds = customBackgrounds.value,
          hiddenSkinIds = cfg.hiddenSkinIds,
          hiddenBackgroundIds = cfg.hiddenBackgroundIds,
        )
      result
        .onSuccess { reward -> _shopChestReward.value = reward }
        .onFailure { err ->
          _shopFeedback.value = err.localizedMessage ?: "No se pudo abrir el cofre."
        }
    }
  }

  fun openCustomChest(chest: CustomChest) {
    viewModelScope.launch {
      val result = repository.openCustomChest(chest)
      result
        .onSuccess { reward -> _shopChestReward.value = reward }
        .onFailure { err ->
          _shopFeedback.value = err.localizedMessage ?: "No se pudo abrir el cofre personalizado."
        }
    }
  }

  fun previewChestReward(reward: ChestReward) {
    _shopChestReward.value = reward
  }

  fun previewCustomChest(chest: CustomChest) {
    val outcome = com.example.game.CustomChestCodec.rollCustomChest(chest, wallet.value)
    _shopChestReward.value = outcome.reward
  }

  fun uploadCustomSkin(
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    packMode: Boolean,
    imageBase64s: List<String>,
  ) {
    viewModelScope.launch {
      val result =
        repository.uploadCustomSkin(
          name = name,
          priceCoins = priceCoins,
          limitedTime = limitedTime,
          expiresAtMillis = expiresAtMillis,
          packMode = packMode,
          imageBase64s = imageBase64s,
        )
      val msg =
        if (result.isSuccess) "¡Skin publicada en la tienda!"
        else result.exceptionOrNull()?.localizedMessage ?: "Error al subir la skin."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun deleteCustomSkin(skinId: String) {
    viewModelScope.launch {
      val result = repository.deleteCustomSkin(skinId)
      val msg =
        if (result.isSuccess) "Skin eliminada de la tienda."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar la skin."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun setBuiltInSkinHidden(skinId: String, hidden: Boolean) {
    viewModelScope.launch {
      val result = repository.setBuiltInSkinHidden(skinId, hidden)
      _adminFeedback.value =
        if (result.isSuccess) {
          if (hidden) "Skin eliminada de la tienda." else "Skin restaurada en la tienda."
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar la skin."
        }
    }
  }

  fun uploadCustomBackground(
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    imageBase64: String,
  ) {
    viewModelScope.launch {
      val result =
        repository.uploadCustomBackground(
          name = name,
          priceCoins = priceCoins,
          limitedTime = limitedTime,
          expiresAtMillis = expiresAtMillis,
          imageBase64 = imageBase64,
        )
      val msg =
        if (result.isSuccess) "¡Fondo publicado en la tienda!"
        else result.exceptionOrNull()?.localizedMessage ?: "Error al subir el fondo."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun deleteCustomBackground(backgroundId: String) {
    viewModelScope.launch {
      val result = repository.deleteCustomBackground(backgroundId)
      val msg =
        if (result.isSuccess) "Fondo eliminado de la tienda."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el fondo."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun setBuiltInBackgroundHidden(backgroundId: String, hidden: Boolean) {
    viewModelScope.launch {
      val result = repository.setBuiltInBackgroundHidden(backgroundId, hidden)
      _adminFeedback.value =
        if (result.isSuccess) {
          if (hidden) "Fondo eliminado de la tienda." else "Fondo restaurado en la tienda."
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar el fondo."
        }
    }
  }

  fun publishCustomLevel(
    name: String,
    subtitle: String,
    mode: String,
    boardSize: Int,
    goalType: String,
    goalTarget: Int,
    timeLimitSec: Int,
    moveLimit: Int,
    rewardCoins: Int,
    rewardChest: Boolean,
    rewardSkinId: String,
    rewardCosmeticKind: String,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    tilemapData: String,
    placementCategory: String = "CUSTOM",
    unlockAfterLevel: Int = 0,
  ) {
    viewModelScope.launch {
      val result =
        repository.publishCustomLevel(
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
      val whereLabel =
        when (placementCategory) {
          "ADVENTURE" ->
            if (unlockAfterLevel == 0) "Niveles de Aventura (primero en desbloquear)"
            else "Niveles de Aventura (tras Nivel $unlockAfterLevel)"
          "NORMAL" -> "Niveles Normales"
          else -> "Niveles Personalizados"
        }
      _adminFeedback.value =
        if (result.isSuccess) "¡Nivel \"$name\" publicado en $whereLabel!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo publicar el nivel."
    }
  }

  fun deleteCustomLevel(levelId: String) {
    viewModelScope.launch {
      val result = repository.deleteCustomLevel(levelId)
      _adminFeedback.value =
        if (result.isSuccess) "Nivel eliminado correctamente."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el nivel."
    }
  }

  fun publishCustomPiece(
    name: String,
    colorIndex: Int,
    scale: Int,
    rows: Int,
    cols: Int,
    cellsData: String,
    includeInNormalPool: Boolean,
  ) {
    viewModelScope.launch {
      val result =
        repository.publishCustomPiece(
          name = name,
          colorIndex = colorIndex,
          scale = scale,
          rows = rows,
          cols = cols,
          cellsData = cellsData,
          includeInNormalPool = includeInNormalPool,
        )
      _adminFeedback.value =
        if (result.isSuccess) "¡Pieza \"$name\" (${rows}×${cols}, escala ×$scale) creada!"
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear la pieza."
    }
  }

  fun deleteCustomPiece(pieceId: String) {
    viewModelScope.launch {
      val result = repository.deleteCustomPiece(pieceId)
      _adminFeedback.value =
        if (result.isSuccess) "Pieza eliminada."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar la pieza."
    }
  }

  fun updateExtraGameConfig(startingCombo: Int, customPiecesEnabled: Boolean) {
    viewModelScope.launch {
      val result = repository.updateExtraGameConfig(startingCombo, customPiecesEnabled)
      _adminFeedback.value =
        if (result.isSuccess) {
          "Ajustes guardados: Combo inicial x$startingCombo · Piezas custom ${if (customPiecesEnabled) "ON" else "OFF"}."
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron guardar los ajustes."
        }
    }
  }

  fun applyEventPreset(presetId: String) {
    when (presetId) {
      "GOLD_RUSH" -> updateSeasonalEvent("Fiebre Dorada x5", coinMultiplier = 5, chestDenominator = 8, eventScoreMultiplier = 2)
      "CHEST_RAIN" -> updateSeasonalEvent("Lluvia de Cofres", coinMultiplier = 2, chestDenominator = 3, eventScoreMultiplier = 1)
      "EXTREME" -> updateSeasonalEvent("Modo Extremo x5", coinMultiplier = 4, chestDenominator = 5, eventScoreMultiplier = 5)
      else -> updateSeasonalEvent("", coinMultiplier = 1, chestDenominator = 15, eventScoreMultiplier = 1)
    }
  }

  fun updateSeasonalEvent(
    eventName: String,
    coinMultiplier: Int,
    chestDenominator: Int,
    eventScoreMultiplier: Int,
  ) {
    viewModelScope.launch {
      val result =
        repository.updateSeasonalEvent(
          eventName = eventName,
          coinMultiplier = coinMultiplier,
          chestDenominator = chestDenominator,
          eventScoreMultiplier = eventScoreMultiplier,
        )
      _adminFeedback.value =
        if (result.isSuccess) {
          if (eventName.isBlank() && coinMultiplier <= 1 && chestDenominator >= 15 && eventScoreMultiplier <= 1) {
            "Evento desactivado."
          } else {
            "¡Evento activado para todos los jugadores!"
          }
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar el evento."
        }
    }
  }

  fun resetPersonalProgress() {
    viewModelScope.launch {
      val result = repository.resetPersonalBestScore(displayName)
      _settingsFeedback.value =
        if (result.isSuccess) "Tu mejor puntuación personal fue reiniciada a 0."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo resetear tu progreso."
    }
  }

  fun deleteAllProgressAndItems() {
    viewModelScope.launch {
      val result = repository.deleteAllPlayerData(displayName)
      _settingsFeedback.value =
        if (result.isSuccess) "Se borraron todas tus skins, monedas, niveles y puntajes."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo borrar todo."
    }
  }

  fun adminGrantCoins(amount: Int) {
    viewModelScope.launch {
      val result = repository.grantMatchCoinsAndChest(coinsEarned = amount)
      _adminFeedback.value =
        if (result.isSuccess) "+$amount monedas agregadas a tu cuenta."
        else result.exceptionOrNull()?.localizedMessage ?: "Error al agregar monedas."
    }
  }

  fun addAdminEmail(email: String) {
    viewModelScope.launch {
      val result = repository.addAdminEmail(email)
      _adminFeedback.value =
        if (result.isSuccess) "Administrador agregado correctamente."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo agregar el correo."
    }
  }

  fun removeAdminEmail(email: String) {
    viewModelScope.launch {
      val result = repository.removeAdminEmail(email)
      if (result.isFailure) {
        _adminFeedback.value =
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo quitar el administrador."
      }
    }
  }

  fun updateGameConfig(defaultMultiplier: Int, unlockAllLevels: Boolean) {
    viewModelScope.launch {
      val result = repository.updateGameConfig(defaultMultiplier, unlockAllLevels)
      if (result.isFailure) {
        _adminFeedback.value =
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar la configuración."
      }
    }
  }

  fun adminSetBestScore(newScore: Int) {
    viewModelScope.launch {
      val result = repository.adminSetBestScore(displayName, newScore)
      _adminFeedback.value =
        if (result.isSuccess) "Mejor puntuación actualizada a $newScore."
        else result.exceptionOrNull()?.localizedMessage ?: "Error al actualizar puntuación."
    }
  }

  fun updateGlobalAnnouncement(announcementText: String) {
    viewModelScope.launch {
      val result = repository.updateGlobalAnnouncement(announcementText)
      _adminFeedback.value =
        if (result.isSuccess) {
          if (announcementText.isBlank()) "Anuncio global borrado."
          else "¡Anuncio publicado en el menú de todos los jugadores!"
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar el anuncio."
        }
    }
  }

  fun updateModeBalanceConfig(bossHpPercent: Int, blitzDurationSec: Int) {
    viewModelScope.launch {
      val result = repository.updateModeBalanceConfig(bossHpPercent, blitzDurationSec)
      _adminFeedback.value =
        if (result.isSuccess) "Ajustes de Boss Rush ($bossHpPercent% vida) y Contrarreloj (${blitzDurationSec}s) guardados."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudieron guardar los ajustes."
    }
  }

  fun adminUnlockAllItemsAndBadges() {
    viewModelScope.launch {
      val result = repository.adminUnlockAllItemsAndBadges()
      _adminFeedback.value =
        if (result.isSuccess) "¡Modo Creador activado! Todas las skins, efectos, fondos e insignias desbloqueados."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo desbloquear todo."
    }
  }

  fun adminAddBossVictory() {
    viewModelScope.launch {
      val nextRound = (wallet.value.bestBossRound.toInt() + 1).coerceAtLeast(1)
      val result = repository.recordBossDefeated(bossRound = nextRound, coinsReward = 100)
      _adminFeedback.value =
        if (result.isSuccess) "+1 Jefe vencido (Ronda $nextRound) y +100 monedas."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo registrar la victoria."
    }
  }

  fun adminAddFiveBossVictories() {
    viewModelScope.launch {
      var round = wallet.value.bestBossRound.toInt().coerceAtLeast(0)
      var lastResult: Result<Unit> = Result.success(Unit)
      repeat(5) {
        round += 1
        lastResult = repository.recordBossDefeated(bossRound = round, coinsReward = 100)
      }
      _adminFeedback.value =
        if (lastResult.isSuccess) "+5 Jefes vencidos (Ronda $round) y +500 monedas."
        else lastResult.exceptionOrNull()?.localizedMessage ?: "No se pudieron registrar las victorias."
    }
  }

  fun adminBoostLines(linesDelta: Int = 100) {
    viewModelScope.launch {
      val result =
        repository.recordEndlessSession(
          displayName = displayName,
          score = linesDelta * 25,
          linesCleared = linesDelta,
          incrementGamesPlayed = false,
          matchLinesTotal = linesDelta,
          bestLineClearInMove = 4,
          bestComboInMatch = 5,
        )
      _adminFeedback.value =
        if (result.isSuccess) "+$linesDelta líneas agregadas a tus estadísticas y ranking."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudieron agregar las líneas."
    }
  }

  fun adminCompleteAllAdventureLevels() {
    viewModelScope.launch {
      var lastResult: Result<Unit> = Result.success(Unit)
      for (lvl in 1..6) {
        lastResult =
          repository.recordLevelResult(
            displayName = displayName,
            levelNumber = lvl,
            score = 1500 + lvl * 250,
            stars = 3,
            completed = true,
            linesCleared = 12,
            bestLineClearInMove = 3,
          )
      }
      _adminFeedback.value =
        if (lastResult.isSuccess) "¡Los 6 niveles de Aventura completados con 3 estrellas!"
        else lastResult.exceptionOrNull()?.localizedMessage ?: "No se pudieron completar los niveles."
    }
  }

  fun publishCustomBoss(boss: CustomBoss) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.publishCustomBoss(boss)
      _rulesFeedback.value =
        if (result.isSuccess) {
          val scopeLabel = if (boss.visibilityScope == "PERSONAL") "Solo para mí" else "Global"
          "¡Jefe '${boss.name}' creado ($scopeLabel)!"
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear el jefe."
        }
    }
  }

  fun deleteCustomBoss(bossId: String) {
    if (!isOwner) return
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomBoss(bossId)
      _rulesFeedback.value =
        if (result.isSuccess) "Jefe personalizado eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el jefe."
    }
  }

  fun publishCustomChest(chest: CustomChest) {
    viewModelScope.launch {
      val safeChest =
        if (!isOwner && chest.visibilityScope == "PERSONAL") {
          chest.copy(visibilityScope = "GLOBAL")
        } else {
          chest
        }
      val result = rulesRepository.publishCustomChest(safeChest)
      val msg =
        if (result.isSuccess) {
          val scopeLabel = if (safeChest.visibilityScope == "PERSONAL") "Solo para mí" else "Global"
          "¡Cofre '${safeChest.name}' creado ($scopeLabel)!"
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear el cofre."
        }
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun deleteCustomChest(chestId: String) {
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomChest(chestId)
      val msg =
        if (result.isSuccess) "Cofre personalizado eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el cofre."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun publishCustomAchievement(achievement: CustomAchievement) {
    viewModelScope.launch {
      val safeAchievement =
        if (!isOwner && achievement.visibilityScope == "PERSONAL") {
          achievement.copy(visibilityScope = "GLOBAL")
        } else {
          achievement
        }
      val result = rulesRepository.publishCustomAchievement(safeAchievement)
      val msg =
        if (result.isSuccess) {
          val scopeLabel =
            if (safeAchievement.visibilityScope == "PERSONAL") "Solo para mí" else "Global"
          "¡Logro '${safeAchievement.title}' creado ($scopeLabel)!"
        } else {
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo crear el logro."
        }
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun deleteCustomAchievement(achievementId: String) {
    viewModelScope.launch {
      val result = rulesRepository.deleteCustomAchievement(achievementId)
      val msg =
        if (result.isSuccess) "Logro personalizado eliminado."
        else result.exceptionOrNull()?.localizedMessage ?: "No se pudo eliminar el logro."
      _adminFeedback.value = msg
      _rulesFeedback.value = msg
    }
  }

  fun adminResetStats() {
    viewModelScope.launch {
      val result = repository.adminResetStats(displayName)
      _adminFeedback.value =
        if (result.isSuccess) "Progreso reiniciado."
        else result.exceptionOrNull()?.localizedMessage ?: "Error al reiniciar."
    }
  }

  private companion object {
    const val TAG = "MenuVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
