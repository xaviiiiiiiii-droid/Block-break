package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val GLOBAL_RULES_DOC_ID = "global"
private const val PERSONAL_RULES_DOC_ID = "main"

private val VALID_TRACK_IDS =
  setOf("CLASSIC", "ARCADE_NEON", "LOFI_CHILL", "BOSS_EPIC", "RETRO_8BIT", "COSMIC_SPACE", "SILENT")

class RulesRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
  }

  private fun rulesPayload(config: GameRulesConfig, uid: String, isPersonal: Boolean): Map<String, Any> {
    val safeTrack = config.musicTrackId.takeIf { it in VALID_TRACK_IDS } ?: "CLASSIC"
    return mapOf(
      "personalOverrideEnabled" to (if (isPersonal) config.personalOverrideEnabled else false),
      "customGameTitle" to config.customGameTitle.trim().take(40),
      "musicTrackId" to safeTrack,
      "musicTempoPercent" to config.musicTempoPercent.coerceIn(70L, 150L),
      "musicVolumePercent" to config.musicVolumePercent.coerceIn(0L, 100L),
      "sfxPitchPercent" to config.sfxPitchPercent.coerceIn(70L, 150L),
      "defaultBoardSize" to config.defaultBoardSize.coerceIn(6L, 12L),
      "traySize" to config.traySize.coerceIn(2L, 4L),
      "pointsPerBlock" to config.pointsPerBlock.coerceIn(1L, 500L),
      "pointsPerLine" to config.pointsPerLine.coerceIn(5L, 1000L),
      "emptyBoardBonus" to config.emptyBoardBonus.coerceIn(0L, 5000L),
      "comboScalePercent" to config.comboScalePercent.coerceIn(50L, 500L),
      "keepComboOnNoClear" to config.keepComboOnNoClear,
      "globalGravityEnabled" to config.globalGravityEnabled,
      "allowPieceRotation" to config.allowPieceRotation,
      "autoRescueEnabled" to config.autoRescueEnabled,
      "maxPieceDimension" to config.maxPieceDimension.coerceIn(2L, 10L),
      "coinsPerLine" to config.coinsPerLine.coerceIn(0L, 50L),
      "goldBlockChancePercent" to config.goldBlockChancePercent.coerceIn(0L, 50L),
      "bombSpawnEnabled" to config.bombSpawnEnabled,
      "bombSpawnIntervalMoves" to config.bombSpawnIntervalMoves.coerceIn(2L, 15L),
      "activeMapId" to config.activeMapId.trim().take(128),
      "activeDifficultyId" to config.activeDifficultyId.trim().ifBlank { "normal" }.take(128),
      "updatedBy" to uid,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }

  fun observeGlobalRules(): Flow<GameRulesConfig> = flow {
    requireUserId()
    val docRef = db.collection("game_rules").document(GLOBAL_RULES_DOC_ID)
    emitAll(
      docRef
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(
              GameRulesConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: GameRulesConfig(id = GLOBAL_RULES_DOC_ID)
          } else {
            GameRulesConfig(id = GLOBAL_RULES_DOC_ID)
          }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.GET, docRef.path)
          }
          emit(GameRulesConfig(id = GLOBAL_RULES_DOC_ID))
        }
    )
  }

  fun observePersonalRules(userId: String, isOwner: Boolean): Flow<GameRulesConfig> {
    if (!isOwner) return flowOf(GameRulesConfig(id = PERSONAL_RULES_DOC_ID, personalOverrideEnabled = false))
    return flow {
      val uid = requireUserId()
      check(uid == userId) { "Sesión cambiada; lectura rechazada." }
      val docRef =
        db.collection("users").document(uid).collection("personal_rules").document(PERSONAL_RULES_DOC_ID)
      emitAll(
        docRef
          .snapshots()
          .map { snap ->
            if (snap.exists()) {
              snap.toObject(
                GameRulesConfig::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              ) ?: GameRulesConfig(id = PERSONAL_RULES_DOC_ID)
            } else {
              GameRulesConfig(id = PERSONAL_RULES_DOC_ID, personalOverrideEnabled = false)
            }
          }
          .catch { error ->
            val fsErr =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val ex = fsErr ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
              handleFirestoreError(ex, OperationType.GET, docRef.path)
            }
            emit(GameRulesConfig(id = PERSONAL_RULES_DOC_ID, personalOverrideEnabled = false))
          }
      )
    }
  }

  suspend fun saveGlobalRules(config: GameRulesConfig): Result<Unit> {
    val docPath = "game_rules/$GLOBAL_RULES_DOC_ID"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("game_rules").document(GLOBAL_RULES_DOC_ID)
      docRef.set(rulesPayload(config, uid, isPersonal = false)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun savePersonalRules(config: GameRulesConfig): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/personal_rules/$PERSONAL_RULES_DOC_ID"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users").document(uid).collection("personal_rules").document(PERSONAL_RULES_DOC_ID)
      docPath = docRef.path
      docRef.set(rulesPayload(config, uid, isPersonal = true)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeCustomGameModes(isOwner: Boolean): Flow<List<CustomGameMode>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_game_modes").whereEqualTo("active", true)
      } else {
        db.collection("custom_game_modes")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomGameMode::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_game_modes")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomGameMode(mode: CustomGameMode): Result<Unit> {
    var docPath = "custom_game_modes/new"
    return try {
      val uid = requireUserId()
      val cleanName = mode.name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el modo de juego." }
      val modeId = "mode_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_game_modes").document(modeId)
      docPath = docRef.path
      val safeScope = if (mode.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      val safeHex = mode.accentHex.trim().takeIf { it.length in 4..10 } ?: "#FF3B5C"
      docRef
        .set(
          mapOf(
            "modeId" to modeId,
            "name" to cleanName,
            "subtitle" to mode.subtitle.trim().take(120),
            "accentHex" to safeHex,
            "boardSize" to mode.boardSize.coerceIn(6L, 12L),
            "mapId" to mode.mapId.trim().take(128),
            "difficultyId" to mode.difficultyId.trim().ifBlank { "normal" }.take(128),
            "gravityEnabled" to mode.gravityEnabled,
            "allowRotation" to mode.allowRotation,
            "bombsEnabled" to mode.bombsEnabled,
            "keepCombo" to mode.keepCombo,
            "autoRescue" to mode.autoRescue,
            "traySize" to mode.traySize.coerceIn(2L, 4L),
            "timeLimitSec" to mode.timeLimitSec.coerceIn(0L, 3600L),
            "moveLimit" to mode.moveLimit.coerceIn(0L, 500L),
            "targetScore" to mode.targetScore.coerceIn(0L, 1_000_000L),
            "targetGems" to mode.targetGems.coerceIn(0L, 40L),
            "targetLines" to mode.targetLines.coerceIn(0L, 500L),
            "scoreMultiplier" to mode.scoreMultiplier.coerceIn(1L, 20L),
            "coinMultiplier" to mode.coinMultiplier.coerceIn(1L, 10L),
            "pointsPerBlock" to mode.pointsPerBlock.coerceIn(1L, 500L),
            "pointsPerLine" to mode.pointsPerLine.coerceIn(5L, 1000L),
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomGameMode(modeId: String): Result<Unit> {
    val docPath = "custom_game_modes/$modeId"
    return try {
      requireUserId()
      db.collection("custom_game_modes").document(modeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeCustomDifficulties(isOwner: Boolean): Flow<List<CustomDifficulty>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_difficulties").whereEqualTo("active", true)
      } else {
        db.collection("custom_difficulties")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomDifficulty::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_difficulties")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomDifficulty(diff: CustomDifficulty): Result<Unit> {
    var docPath = "custom_difficulties/new"
    return try {
      val uid = requireUserId()
      val cleanName = diff.name.trim().take(36)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para la dificultad." }
      val diffId = "diff_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_difficulties").document(diffId)
      docPath = docRef.path
      val safeScope = if (diff.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      val safeHex = diff.accentHex.trim().takeIf { it.length in 4..10 } ?: "#FF4D6D"
      docRef
        .set(
          mapOf(
            "difficultyId" to diffId,
            "name" to cleanName,
            "subtitle" to diff.subtitle.trim().take(100),
            "accentHex" to safeHex,
            "smartFitPercent" to diff.smartFitPercent.coerceIn(0L, 100L),
            "scoreMultiplier" to diff.scoreMultiplier.coerceIn(1L, 10L),
            "coinMultiplier" to diff.coinMultiplier.coerceIn(1L, 10L),
            "maxPieceDim" to diff.maxPieceDim.coerceIn(2L, 10L),
            "startingTrashBlocks" to diff.startingTrashBlocks.coerceIn(0L, 24L),
            "bombTurns" to diff.bombTurns.coerceIn(0L, 15L),
            "gravityEnabled" to diff.gravityEnabled,
            "timeLimitSec" to diff.timeLimitSec.coerceIn(0L, 600L),
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomDifficulty(difficultyId: String): Result<Unit> {
    val docPath = "custom_difficulties/$difficultyId"
    return try {
      requireUserId()
      db.collection("custom_difficulties").document(difficultyId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeCustomMaps(isOwner: Boolean): Flow<List<CustomMap>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_maps").whereEqualTo("active", true)
      } else {
        db.collection("custom_maps")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomMap::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_maps")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomMap(
    name: String,
    subtitle: String,
    boardSize: Int,
    tilemapData: String,
    visibilityScope: String,
  ): Result<Unit> {
    var docPath = "custom_maps/new"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el mapa." }
      val cleanMap = tilemapData.trim().take(1500)
      require(cleanMap.length >= 10) { "Mapa inválido." }
      val mapId = "map_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_maps").document(mapId)
      docPath = docRef.path
      val safeScope = if (visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      docRef
        .set(
          mapOf(
            "mapId" to mapId,
            "name" to cleanName,
            "subtitle" to subtitle.trim().take(100),
            "boardSize" to boardSize.coerceIn(6, 12).toLong(),
            "tilemapData" to cleanMap,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomMap(mapId: String): Result<Unit> {
    val docPath = "custom_maps/$mapId"
    return try {
      requireUserId()
      db.collection("custom_maps").document(mapId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM TRAILS ====================

  fun observeCustomTrails(isOwner: Boolean): Flow<List<CustomTrail>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_trails").whereEqualTo("active", true)
      } else {
        db.collection("custom_trails")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomTrail::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_trails")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomTrail(trail: CustomTrail): Result<Unit> {
    var docPath = "custom_trails/new"
    return try {
      val uid = requireUserId()
      val cleanName = trail.name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para la estela." }
      val trailId = "ctrail_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_trails").document(trailId)
      docPath = docRef.path
      val validStyles = setOf("SPARKLE", "NEON", "FIRE", "RAINBOW", "GALAXY")
      val safeStyle = trail.baseStyle.takeIf { it in validStyles } ?: "NEON"
      val safePrimary = trail.primaryHex.trim().takeIf { it.length in 4..10 } ?: "#00E5FF"
      val safeSecondary = trail.secondaryHex.trim().takeIf { it.length in 4..10 } ?: "#9B5DE5"
      val safeScope = if (trail.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      docRef
        .set(
          mapOf(
            "trailId" to trailId,
            "name" to cleanName,
            "description" to trail.description.trim().take(120),
            "baseStyle" to safeStyle,
            "primaryHex" to safePrimary,
            "secondaryHex" to safeSecondary,
            "priceCoins" to trail.priceCoins.coerceIn(0L, 1_000_000L),
            "exclusive" to trail.exclusive,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomTrail(trailId: String): Result<Unit> {
    val docPath = "custom_trails/$trailId"
    return try {
      requireUserId()
      db.collection("custom_trails").document(trailId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM EFFECTS (EXPLOSIONS) ====================

  fun observeCustomEffects(isOwner: Boolean): Flow<List<CustomEffect>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_effects").whereEqualTo("active", true)
      } else {
        db.collection("custom_effects")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomEffect::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_effects")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomEffect(effect: CustomEffect): Result<Unit> {
    var docPath = "custom_effects/new"
    return try {
      val uid = requireUserId()
      val cleanName = effect.name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para la explosión." }
      val effectId = "cfx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_effects").document(effectId)
      docPath = docRef.path
      val validStyles =
        setOf(
          "CLASSIC",
          "LASER",
          "FIREWORKS",
          "PIXEL",
          "CONFETTI",
          "SUPERNOVA",
          "BLACK_HOLE",
          "RAINBOW_LIGHTNING",
        )
      val safeStyle = effect.baseStyle.takeIf { it in validStyles } ?: "SUPERNOVA"
      val safePrimary = effect.primaryHex.trim().takeIf { it.length in 4..10 } ?: "#FFD166"
      val safeSecondary = effect.secondaryHex.trim().takeIf { it.length in 4..10 } ?: "#FF3B5C"
      val safeScope = if (effect.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      docRef
        .set(
          mapOf(
            "effectId" to effectId,
            "name" to cleanName,
            "description" to effect.description.trim().take(120),
            "baseStyle" to safeStyle,
            "primaryHex" to safePrimary,
            "secondaryHex" to safeSecondary,
            "priceCoins" to effect.priceCoins.coerceIn(0L, 1_000_000L),
            "exclusive" to effect.exclusive,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomEffect(effectId: String): Result<Unit> {
    val docPath = "custom_effects/$effectId"
    return try {
      requireUserId()
      db.collection("custom_effects").document(effectId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM RANKS (LEAGUE DIVISIONS) ====================

  fun observeCustomRanks(isOwner: Boolean): Flow<List<CustomRank>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_ranks").whereEqualTo("active", true)
      } else {
        db.collection("custom_ranks")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomRank::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedBy { it.minLp }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_ranks")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomRank(rank: CustomRank): Result<Unit> {
    var docPath = "custom_ranks/new"
    return try {
      val uid = requireUserId()
      val cleanName = rank.name.trim().take(36)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el rango." }
      val rankId = "crank_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_ranks").document(rankId)
      docPath = docRef.path
      val safePrimary = rank.primaryHex.trim().takeIf { it.length in 4..10 } ?: "#00F5D4"
      val safeSecondary = rank.secondaryHex.trim().takeIf { it.length in 4..10 } ?: "#9B5DE5"
      val safeScope = if (rank.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      docRef
        .set(
          mapOf(
            "rankId" to rankId,
            "name" to cleanName,
            "tagline" to rank.tagline.trim().take(80),
            "minLp" to rank.minLp.coerceIn(0L, 999_999L),
            "primaryHex" to safePrimary,
            "secondaryHex" to safeSecondary,
            "rewardCoins" to rank.rewardCoins.coerceIn(0L, 50_000L),
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomRank(rankId: String): Result<Unit> {
    val docPath = "custom_ranks/$rankId"
    return try {
      requireUserId()
      db.collection("custom_ranks").document(rankId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM BOSSES ====================

  fun observeCustomBosses(isOwner: Boolean): Flow<List<CustomBoss>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_bosses").whereEqualTo("active", true)
      } else {
        db.collection("custom_bosses")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomBoss::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_bosses")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomBoss(boss: CustomBoss): Result<Unit> {
    var docPath = "custom_bosses/new"
    return try {
      val uid = requireUserId()
      val cleanName = boss.name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el jefe." }
      val bossId = "cboss_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_bosses").document(bossId)
      docPath = docRef.path
      val validStyles = setOf("GOLEM", "SPECTER", "TITAN", "SKULL", "EMPEROR")
      val safeStyle = boss.baseStyle.takeIf { it in validStyles } ?: "SKULL"
      val validAttacks = setOf("SPAWN_BLOCKS", "DELETE_BLOCKS", "FREEZE_BLOCKS", "SPAWN_BOMBS", "SPAWN_STONE")
      val safeAttack = boss.attackType.takeIf { it in validAttacks } ?: "SPAWN_BLOCKS"
      val safeAccent = boss.accentHex.trim().takeIf { it.length in 4..10 } ?: "#FF3B5C"
      val safeFace = boss.faceImageBase64.take(120_000)
      val safeScope = if (boss.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      val safeMin = boss.timedDeleteMin.coerceIn(0L, 144L)
      val safeMax = boss.timedDeleteMax.coerceIn(safeMin, 144L)
      val safeAnimationsJson = boss.animationsJson.take(450_000)
      val safeScreamEventsJson = boss.screamEventsJson.take(200_000)
      docRef
        .set(
          mapOf(
            "bossId" to bossId,
            "name" to cleanName,
            "subtitle" to boss.subtitle.trim().take(140),
            "accentHex" to safeAccent,
            "baseStyle" to safeStyle,
            "faceImageBase64" to safeFace,
            "maxHp" to boss.maxHp.coerceIn(1L, 100_000_000L),
            "damagePerLineBase" to boss.damagePerLineBase.coerceIn(0L, 10_000_000L),
            "attackPreset" to boss.attackPreset.trim().take(40),
            "attackType" to safeAttack,
            "attackIntervalMoves" to boss.attackIntervalMoves.coerceIn(1L, 999L),
            "attackBlockCount" to boss.attackBlockCount.coerceIn(1L, 144L),
            "timedAttackIntervalSec" to boss.timedAttackIntervalSec.coerceIn(0L, 3600L),
            "timedDeleteMin" to safeMin,
            "timedDeleteMax" to safeMax,
            "halfHpEnrageEnabled" to boss.halfHpEnrageEnabled,
            "nearDeathEnrageEnabled" to boss.nearDeathEnrageEnabled,
            "nearDeathPointPenalty" to boss.nearDeathPointPenalty.coerceIn(0L, 1_000_000L),
            "nearDeathArmorPercent" to boss.nearDeathArmorPercent.coerceIn(0L, 95L),
            "rewardCoins" to boss.rewardCoins.coerceIn(0L, 1_000_000L),
            "screamsEnabled" to boss.screamsEnabled,
            "animationsJson" to safeAnimationsJson,
            "screamEventsJson" to safeScreamEventsJson,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomBoss(bossId: String): Result<Unit> {
    val docPath = "custom_bosses/$bossId"
    return try {
      requireUserId()
      db.collection("custom_bosses").document(bossId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM CHESTS ====================

  fun observeCustomChests(isOwner: Boolean): Flow<List<CustomChest>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_chests").whereEqualTo("active", true)
      } else {
        db.collection("custom_chests")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomChest::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_chests")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomChest(chest: CustomChest): Result<Unit> {
    var docPath = "custom_chests/new"
    return try {
      val uid = requireUserId()
      val cleanName = chest.name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el cofre." }
      val chestId = "cchest_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_chests").document(chestId)
      docPath = docRef.path
      val safeStart = chest.gradientStartHex.trim().takeIf { it.length in 4..10 } ?: "#FF2E4C"
      val safeEnd = chest.gradientEndHex.trim().takeIf { it.length in 4..10 } ?: "#22C55E"
      val validDirs = setOf("VERTICAL", "HORIZONTAL", "DIAGONAL")
      val safeDir = chest.gradientDirection.uppercase().takeIf { it in validDirs } ?: "DIAGONAL"
      val safeImg = chest.imageBase64.take(120_000)
      val safeLoot = chest.lootItemsJson.ifBlank { "[]" }.take(450_000)
      val safeScope = if (chest.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"
      val safeExpires = if (chest.limitedTime) chest.expiresAtMillis.coerceAtLeast(0L) else 0L

      docRef
        .set(
          mapOf(
            "chestId" to chestId,
            "name" to cleanName,
            "subtitle" to chest.subtitle.trim().take(140),
            "priceCoins" to chest.priceCoins.coerceIn(0L, 1_000_000L),
            "gradientStartHex" to safeStart,
            "gradientEndHex" to safeEnd,
            "gradientDirection" to safeDir,
            "imageBase64" to safeImg,
            "limitedTime" to chest.limitedTime,
            "expiresAtMillis" to safeExpires,
            "lootItemsJson" to safeLoot,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomChest(chestId: String): Result<Unit> {
    val docPath = "custom_chests/$chestId"
    return try {
      requireUserId()
      db.collection("custom_chests").document(chestId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  // ==================== CUSTOM ACHIEVEMENTS / EMBLEMS ====================

  fun observeCustomAchievements(isOwner: Boolean): Flow<List<CustomAchievement>> = flow {
    requireUserId()
    val query =
      if (isOwner) {
        db.collection("custom_achievements").whereEqualTo("active", true)
      } else {
        db.collection("custom_achievements")
          .whereEqualTo("active", true)
          .whereEqualTo("visibilityScope", "GLOBAL")
      }
    emitAll(
      query
        .snapshots()
        .map { snap ->
          snap
            .toObjects(
              CustomAchievement::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val fsErr =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          val ex = fsErr ?: (error as? Exception)
          if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, "custom_achievements")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun publishCustomAchievement(achievement: CustomAchievement): Result<Unit> {
    var docPath = "custom_achievements/new"
    return try {
      val uid = requireUserId()
      val cleanTitle = achievement.title.trim().take(50)
      val cleanBadge = achievement.badgeName.trim().take(30).ifBlank { cleanTitle.take(18) }
      require(cleanTitle.isNotEmpty()) { "Ingresa un nombre para el logro." }
      val achId = "cach_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      val docRef = db.collection("custom_achievements").document(achId)
      docPath = docRef.path

      val validTiers = setOf("BRONZE", "SILVER", "GOLD", "MYTHIC")
      val safeTier = achievement.tier.uppercase().takeIf { it in validTiers } ?: "GOLD"
      val validIcons = setOf(
        "STAR", "BOLT", "FLAME", "CROWN", "GEM", "SHIELD",
        "TROPHY", "ROCKET", "MEDAL", "SKULL", "FAVORITE", "AUTO_AWESOME",
      )
      val safeIcon = achievement.iconKind.uppercase().takeIf { it in validIcons } ?: "STAR"
      val safeAccent = achievement.accentHex.trim().takeIf { it.length in 4..10 } ?: "#FFD166"
      val safeSecondary = achievement.secondaryHex.trim().takeIf { it.length in 4..10 } ?: "#9B5DE5"
      val validShapes = setOf("CIRCLE", "SHIELD", "DIAMOND", "HEXAGON", "STAR_BURST")
      val safeShape = achievement.emblemShape.uppercase().takeIf { it in validShapes } ?: "CIRCLE"
      val validConds = setOf(
        "LINES_CLEARED", "HIGH_SCORE", "COMPLETE_LEVEL", "LEVELS_COMPLETED",
        "REACH_RANK", "COMBO_STREAK", "DEFEAT_BOSSES", "OPEN_CHESTS",
        "PLAY_GAMES", "COLLECT_COSMETICS", "MINIGAME_BLITZ_SCORE",
        "MINIGAME_GRAVITY_SCORE", "OWN_COINS",
      )
      val safeCond = achievement.conditionType.uppercase().takeIf { it in validConds } ?: "LINES_CLEARED"
      val safeTarget = achievement.targetValue.coerceIn(1L, 100_000_000L)
      val safeMeta = achievement.targetMeta.trim().take(60)
      val safeReward = achievement.rewardCoins.coerceIn(0L, 100_000L)
      val safeScope = if (achievement.visibilityScope == "PERSONAL") "PERSONAL" else "GLOBAL"

      docRef
        .set(
          mapOf(
            "achievementId" to achId,
            "title" to cleanTitle,
            "description" to achievement.description.trim().take(140),
            "badgeName" to cleanBadge,
            "tier" to safeTier,
            "iconKind" to safeIcon,
            "accentHex" to safeAccent,
            "secondaryHex" to safeSecondary,
            "emblemShape" to safeShape,
            "conditionType" to safeCond,
            "targetValue" to safeTarget,
            "targetMeta" to safeMeta,
            "rewardCoins" to safeReward,
            "visibilityScope" to safeScope,
            "active" to true,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomAchievement(achievementId: String): Result<Unit> {
    val docPath = "custom_achievements/$achievementId"
    return try {
      requireUserId()
      db.collection("custom_achievements").document(achievementId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
