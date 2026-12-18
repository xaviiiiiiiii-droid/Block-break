package com.example.data

import android.content.Context
import com.example.R
import com.example.game.AchievementsCatalog
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailsCatalog
import com.example.game.ChestReward
import com.example.game.CosmeticKind
import com.example.game.MysteryChestRoller
import com.example.game.ShopMysteryChestType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

const val ROOT_ADMIN_EMAIL = "xavicharro3000@gmail.com"
private const val GLOBAL_CONFIG_DOC_ID = "global"
private const val WALLET_DOC_ID = "main"
private val EMAIL_REGEX = Regex("^[a-z0-9._%+\\-]+@[a-z0-9.\\-]+\\.[a-z]{2,}$")

class GameRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
  }

  private fun sanitizedDisplayName(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.isEmpty()) "Jugador" else trimmed.take(80)
  }

  fun observeIsAdmin(email: String, isEmailVerified: Boolean): Flow<Boolean> {
    val normalized = email.trim().lowercase()
    if (normalized.isEmpty() || !isEmailVerified) return flowOf(false)
    if (normalized == ROOT_ADMIN_EMAIL) return flowOf(true)
    if (!EMAIL_REGEX.matches(normalized)) return flowOf(false)

    val docRef = db.collection("admin_emails").document(normalized)
    return docRef
      .snapshots()
      .map { snapshot -> snapshot.exists() }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        if (firestoreError != null && auth.currentUser != null) {
          handleFirestoreError(firestoreError, OperationType.GET, docRef.path)
        }
        emit(false)
      }
  }

  fun observeGameConfig(): Flow<GameConfig> = flow {
    requireUserId()
    val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              GameConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: GameConfig(id = GLOBAL_CONFIG_DOC_ID)
          } else {
            GameConfig(id = GLOBAL_CONFIG_DOC_ID)
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          emit(GameConfig(id = GLOBAL_CONFIG_DOC_ID))
        }
    )
  }

  fun observeAdminEmails(): Flow<List<AdminEmail>> = flow {
    requireUserId()
    val colRef = db.collection("admin_emails")
    emitAll(
      colRef
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              AdminEmail::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedBy { it.email }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        }
    )
  }

  suspend fun addAdminEmail(rawEmail: String): Result<Unit> {
    val normalized = rawEmail.trim().lowercase()
    var docPath = "admin_emails/$normalized"
    return try {
      val uid = requireUserId()
      require(EMAIL_REGEX.matches(normalized) && normalized.length <= 120) {
        "Correo inválido."
      }
      if (normalized == ROOT_ADMIN_EMAIL) return Result.success(Unit)
      val docRef = db.collection("admin_emails").document(normalized)
      docPath = docRef.path
      docRef
        .set(
          mapOf(
            "email" to normalized,
            "addedBy" to uid,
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

  suspend fun removeAdminEmail(email: String): Result<Unit> {
    val normalized = email.trim().lowercase()
    var docPath = "admin_emails/$normalized"
    return try {
      requireUserId()
      require(normalized != ROOT_ADMIN_EMAIL) { "No se puede eliminar al administrador principal." }
      val docRef = db.collection("admin_emails").document(normalized)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateGameConfig(defaultMultiplier: Int, unlockAllLevels: Boolean): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      val safeMultiplier = defaultMultiplier.coerceIn(1, 50).toLong()
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      val payload =
        mapOf(
          "defaultMultiplier" to safeMultiplier,
          "unlockAllLevels" to unlockAllLevels,
          "updatedBy" to uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(payload).await()
      } else {
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateExtraGameConfig(
    startingCombo: Int,
    customPiecesEnabled: Boolean,
  ): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      val safeCombo = startingCombo.coerceIn(0, 10).toLong()
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "startingCombo" to safeCombo,
                "customPiecesEnabled" to customPiecesEnabled,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.update(
              docRef,
              mapOf(
                "startingCombo" to safeCombo,
                "customPiecesEnabled" to customPiecesEnabled,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setBuiltInSkinHidden(skinId: String, hidden: Boolean): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      require(skinId != "classic") { "La skin clásica base no se puede eliminar." }
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            val nextHidden = if (hidden) listOf(skinId) else emptyList()
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "hiddenSkinIds" to nextHidden,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevHidden =
              (snap.get("hiddenSkinIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val nextHidden =
              if (hidden) (prevHidden + skinId).distinct().take(20)
              else prevHidden.filterNot { it == skinId }
            tx.update(
              docRef,
              mapOf(
                "hiddenSkinIds" to nextHidden,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setBuiltInBackgroundHidden(backgroundId: String, hidden: Boolean): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      require(backgroundId != "bg_classic") { "El fondo clásico base no se puede eliminar." }
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            val nextHidden = if (hidden) listOf(backgroundId) else emptyList()
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "hiddenBackgroundIds" to nextHidden,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevHidden =
              (snap.get("hiddenBackgroundIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val nextHidden =
              if (hidden) (prevHidden + backgroundId).distinct().take(20)
              else prevHidden.filterNot { it == backgroundId }
            tx.update(
              docRef,
              mapOf(
                "hiddenBackgroundIds" to nextHidden,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateSeasonalEvent(
    eventName: String,
    coinMultiplier: Int,
    chestDenominator: Int,
    eventScoreMultiplier: Int,
  ): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      val cleanName = eventName.trim().take(60)
      val safeCoinMult = coinMultiplier.coerceIn(1, 10).toLong()
      val safeChestDenom = chestDenominator.coerceIn(1, 30).toLong()
      val safeScoreMult = eventScoreMultiplier.coerceIn(1, 10).toLong()
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "eventName" to cleanName,
                "coinMultiplier" to safeCoinMult,
                "chestDenominator" to safeChestDenom,
                "eventScoreMultiplier" to safeScoreMult,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.update(
              docRef,
              mapOf(
                "eventName" to cleanName,
                "coinMultiplier" to safeCoinMult,
                "chestDenominator" to safeChestDenom,
                "eventScoreMultiplier" to safeScoreMult,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateGlobalAnnouncement(announcementText: String): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      val cleanText = announcementText.trim().take(140)
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "announcementText" to cleanText,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.update(
              docRef,
              mapOf(
                "announcementText" to cleanText,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateModeBalanceConfig(bossHpPercent: Int, blitzDurationSec: Int): Result<Unit> {
    val docPath = "game_config/$GLOBAL_CONFIG_DOC_ID"
    return try {
      val uid = requireUserId()
      val safeHp = bossHpPercent.coerceIn(50, 300).toLong()
      val safeBlitz = blitzDurationSec.coerceIn(20, 180).toLong()
      val docRef = db.collection("game_config").document(GLOBAL_CONFIG_DOC_ID)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          if (!snap.exists()) {
            tx.set(
              docRef,
              mapOf(
                "defaultMultiplier" to 1L,
                "unlockAllLevels" to false,
                "bossHpPercent" to safeHp,
                "blitzDurationSec" to safeBlitz,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.update(
              docRef,
              mapOf(
                "bossHpPercent" to safeHp,
                "blitzDurationSec" to safeBlitz,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun adminSetBestScore(displayName: String, newBestScore: Int): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val safeScore = newBestScore.coerceIn(0, 10_000_000).toLong()
      val docRef = db.collection("users").document(uid)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = docRef.path
      val cleanName = sanitizedDisplayName(displayName)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          val lbSnap = tx.get(lbRef)
          val prevGames = if (snap.exists()) (snap.getLong("totalGamesPlayed") ?: 0L).coerceAtLeast(0L) else 0L
          val prevLines = if (snap.exists()) (snap.getLong("totalLinesCleared") ?: 0L).coerceAtLeast(0L) else 0L
          val prevLevel = if (snap.exists()) (snap.getLong("highestUnlockedLevel") ?: 1L).coerceIn(1L, 6L) else 1L

          if (!snap.exists()) {
            tx.set(
              docRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bestEndlessScore" to safeScore,
                "totalGamesPlayed" to 0L,
                "totalLinesCleared" to 0L,
                "highestUnlockedLevel" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.update(
              docRef,
              mapOf(
                "bestEndlessScore" to safeScore,
                "totalGamesPlayed" to prevGames,
                "totalLinesCleared" to prevLines,
                "highestUnlockedLevel" to prevLevel,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (!lbSnap.exists()) {
            tx.set(
              lbRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to safeScore,
                "bestLineClear" to 0L,
                "bestMatchLines" to 0L,
                "bestCombo" to 0L,
                "totalLinesCleared" to prevLines,
                "totalGamesPlayed" to prevGames,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevLbLine = (lbSnap.getLong("bestLineClear") ?: 0L).coerceIn(0L, 16L)
            val prevLbMatch = (lbSnap.getLong("bestMatchLines") ?: 0L).coerceIn(0L, 100_000L)
            val prevLbCombo = (lbSnap.getLong("bestCombo") ?: 0L).coerceIn(0L, 1000L)
            tx.update(
              lbRef,
              mapOf(
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to safeScore,
                "bestLineClear" to prevLbLine,
                "bestMatchLines" to prevLbMatch,
                "bestCombo" to prevLbCombo,
                "totalLinesCleared" to prevLines,
                "totalGamesPlayed" to prevGames,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun adminResetStats(displayName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = docRef.path
      val cleanName = sanitizedDisplayName(displayName)
      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          val lbSnap = tx.get(lbRef)
          if (snap.exists()) {
            tx.update(
              docRef,
              mapOf(
                "bestEndlessScore" to 0L,
                "totalGamesPlayed" to 0L,
                "totalLinesCleared" to 0L,
                "highestUnlockedLevel" to 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.set(
              docRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bestEndlessScore" to 0L,
                "totalGamesPlayed" to 0L,
                "totalLinesCleared" to 0L,
                "highestUnlockedLevel" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (lbSnap.exists()) {
            tx.update(
              lbRef,
              mapOf(
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to 0L,
                "bestLineClear" to 0L,
                "bestMatchLines" to 0L,
                "bestCombo" to 0L,
                "totalLinesCleared" to 0L,
                "totalGamesPlayed" to 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            tx.set(
              lbRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to 0L,
                "bestLineClear" to 0L,
                "bestMatchLines" to 0L,
                "bestCombo" to 0L,
                "totalLinesCleared" to 0L,
                "totalGamesPlayed" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  fun observePlayerStats(userId: String): Flow<PlayerStats> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Sesión cambiada; lectura rechazada." }
    val docRef = db.collection("users").document(uid)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              PlayerStats::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: PlayerStats(id = uid, userId = uid)
          } else {
            PlayerStats(id = uid, userId = uid)
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          throw error
        }
    )
  }

  fun observeLevelProgress(userId: String): Flow<List<LevelProgress>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Sesión cambiada; lectura rechazada." }
    val colRef = db.collection("users").document(uid).collection("level_progress")
    emitAll(
      colRef
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            LevelProgress::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        }
    )
  }

  fun observeWorldLeaderboard(): Flow<List<WorldLeaderboardEntry>> = flow {
    requireUserId()
    val query =
      db.collection("world_leaderboard")
        .whereEqualTo("published", true)
        .limit(100)
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            WorldLeaderboardEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "world_leaderboard")
          }
          throw error
        }
    )
  }

  suspend fun ensurePlayerProfile(displayName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = docRef.path
      val cleanName = sanitizedDisplayName(displayName)
      db.runTransaction { tx ->
          val existing = tx.get(docRef)
          val lbSnap = tx.get(lbRef)
          val bestScore = if (existing.exists()) (existing.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L) else 0L
          val gamesPlayed = if (existing.exists()) (existing.getLong("totalGamesPlayed") ?: 0L).coerceAtLeast(0L) else 0L
          val linesCleared = if (existing.exists()) (existing.getLong("totalLinesCleared") ?: 0L).coerceAtLeast(0L) else 0L

          if (!existing.exists()) {
            tx.set(
              docRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bestEndlessScore" to 0L,
                "totalGamesPlayed" to 0L,
                "totalLinesCleared" to 0L,
                "highestUnlockedLevel" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else if (existing.getString("displayName") != cleanName) {
            tx.update(
              docRef,
              mapOf(
                "displayName" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (!lbSnap.exists()) {
            tx.set(
              lbRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to bestScore,
                "bestLineClear" to 0L,
                "bestMatchLines" to 0L,
                "bestCombo" to 0L,
                "totalLinesCleared" to linesCleared,
                "totalGamesPlayed" to gamesPlayed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else if (lbSnap.getString("displayName") != cleanName) {
            tx.update(
              lbRef,
              mapOf(
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to maxOf(bestScore, (lbSnap.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L)),
                "bestLineClear" to (lbSnap.getLong("bestLineClear") ?: 0L).coerceIn(0L, 16L),
                "bestMatchLines" to (lbSnap.getLong("bestMatchLines") ?: 0L).coerceIn(0L, 100_000L),
                "bestCombo" to (lbSnap.getLong("bestCombo") ?: 0L).coerceIn(0L, 1000L),
                "totalLinesCleared" to maxOf(linesCleared, (lbSnap.getLong("totalLinesCleared") ?: 0L).coerceAtLeast(0L)),
                "totalGamesPlayed" to maxOf(gamesPlayed, (lbSnap.getLong("totalGamesPlayed") ?: 0L).coerceAtLeast(0L)),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun recordEndlessSession(
    displayName: String,
    score: Int,
    linesCleared: Int,
    incrementGamesPlayed: Boolean,
    matchLinesTotal: Int = linesCleared,
    bestLineClearInMove: Int = 0,
    bestComboInMatch: Int = 0,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = docRef.path
      val safeScore = score.coerceIn(0, 10_000_000).toLong()
      val safeLines = linesCleared.coerceIn(0, 100_000).toLong()
      val safeMatchLines = matchLinesTotal.coerceIn(0, 100_000).toLong()
      val safeLineMove = bestLineClearInMove.coerceIn(0, 16).toLong()
      val safeCombo = bestComboInMatch.coerceIn(0, 1000).toLong()
      val cleanName = sanitizedDisplayName(displayName)

      db.runTransaction { tx ->
          val snap = tx.get(docRef)
          val lbSnap = tx.get(lbRef)

          val finalBest: Long
          val finalGames: Long
          val finalLines: Long

          if (!snap.exists()) {
            finalBest = safeScore
            finalGames = if (incrementGamesPlayed) 1L else 0L
            finalLines = safeLines
            tx.set(
              docRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bestEndlessScore" to finalBest,
                "totalGamesPlayed" to finalGames,
                "totalLinesCleared" to finalLines,
                "highestUnlockedLevel" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevBest = (snap.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L)
            val prevGames = (snap.getLong("totalGamesPlayed") ?: 0L).coerceAtLeast(0L)
            val prevLines = (snap.getLong("totalLinesCleared") ?: 0L).coerceAtLeast(0L)
            val prevLevel = (snap.getLong("highestUnlockedLevel") ?: 1L).coerceIn(1L, 6L)

            finalBest = maxOf(prevBest, safeScore)
            finalGames =
              (prevGames + if (incrementGamesPlayed) 1L else 0L).coerceAtMost(1_000_000L)
            finalLines = (prevLines + safeLines).coerceAtMost(10_000_000L)

            tx.update(
              docRef,
              mapOf(
                "bestEndlessScore" to finalBest,
                "totalGamesPlayed" to finalGames,
                "totalLinesCleared" to finalLines,
                "highestUnlockedLevel" to prevLevel,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (!lbSnap.exists()) {
            tx.set(
              lbRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to finalBest,
                "bestLineClear" to safeLineMove,
                "bestMatchLines" to safeMatchLines,
                "bestCombo" to safeCombo,
                "totalLinesCleared" to finalLines,
                "totalGamesPlayed" to finalGames,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevLbBest = (lbSnap.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L)
            val prevLbLine = (lbSnap.getLong("bestLineClear") ?: 0L).coerceIn(0L, 16L)
            val prevLbMatch = (lbSnap.getLong("bestMatchLines") ?: 0L).coerceIn(0L, 100_000L)
            val prevLbCombo = (lbSnap.getLong("bestCombo") ?: 0L).coerceIn(0L, 1000L)
            tx.update(
              lbRef,
              mapOf(
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to maxOf(prevLbBest, finalBest),
                "bestLineClear" to maxOf(prevLbLine, safeLineMove),
                "bestMatchLines" to maxOf(prevLbMatch, safeMatchLines),
                "bestCombo" to maxOf(prevLbCombo, safeCombo),
                "totalLinesCleared" to finalLines,
                "totalGamesPlayed" to finalGames,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun recordLevelResult(
    displayName: String,
    levelNumber: Int,
    score: Int,
    stars: Int,
    completed: Boolean,
    linesCleared: Int,
    bestLineClearInMove: Int = 0,
    bestComboInMatch: Int = 0,
    totalLevels: Int = 6,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val safeLevel = levelNumber.coerceIn(1, totalLevels)
      val safeScore = score.coerceIn(0, 10_000_000).toLong()
      val safeStars = stars.coerceIn(0, 3).toLong()
      val safeLines = linesCleared.coerceIn(0, 100_000).toLong()
      val safeLineMove = bestLineClearInMove.coerceIn(0, 16).toLong()
      val safeCombo = bestComboInMatch.coerceIn(0, 1000).toLong()
      val cleanName = sanitizedDisplayName(displayName)

      val userRef = db.collection("users").document(uid)
      val levelDocId = "level_$safeLevel"
      val levelRef = userRef.collection("level_progress").document(levelDocId)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = levelRef.path

      db.runTransaction { tx ->
          val userSnap = tx.get(userRef)
          val levelSnap = tx.get(levelRef)
          val lbSnap = tx.get(lbRef)

          val finalEndlessBest: Long
          val finalGames: Long
          val finalLines: Long

          if (!userSnap.exists()) {
            val unlocked = if (completed) (safeLevel + 1).coerceAtMost(totalLevels).toLong() else 1L
            finalEndlessBest = 0L
            finalGames = 1L
            finalLines = safeLines
            tx.set(
              userRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bestEndlessScore" to 0L,
                "totalGamesPlayed" to 1L,
                "totalLinesCleared" to safeLines,
                "highestUnlockedLevel" to unlocked,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevBest = (userSnap.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L)
            val prevGames = (userSnap.getLong("totalGamesPlayed") ?: 0L).coerceAtLeast(0L)
            val prevLines = (userSnap.getLong("totalLinesCleared") ?: 0L).coerceAtLeast(0L)
            val prevUnlocked = (userSnap.getLong("highestUnlockedLevel") ?: 1L).coerceIn(1L, 6L)
            val newUnlocked =
              if (completed) maxOf(prevUnlocked, (safeLevel + 1).coerceAtMost(totalLevels).toLong())
              else prevUnlocked

            finalEndlessBest = prevBest
            finalGames = (prevGames + 1L).coerceAtMost(1_000_000L)
            finalLines = (prevLines + safeLines).coerceAtMost(10_000_000L)

            tx.update(
              userRef,
              mapOf(
                "bestEndlessScore" to prevBest,
                "totalGamesPlayed" to finalGames,
                "totalLinesCleared" to finalLines,
                "highestUnlockedLevel" to newUnlocked,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (!levelSnap.exists()) {
            tx.set(
              levelRef,
              mapOf(
                "levelNumber" to safeLevel.toLong(),
                "completed" to completed,
                "bestScore" to safeScore,
                "stars" to safeStars,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevCompleted = levelSnap.getBoolean("completed") ?: false
            val prevLevelBest = (levelSnap.getLong("bestScore") ?: 0L).coerceAtLeast(0L)
            val prevStars = (levelSnap.getLong("stars") ?: 0L).coerceIn(0L, 3L)

            tx.update(
              levelRef,
              mapOf(
                "completed" to (prevCompleted || completed),
                "bestScore" to maxOf(prevLevelBest, safeScore),
                "stars" to maxOf(prevStars, safeStars),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }

          if (!lbSnap.exists()) {
            tx.set(
              lbRef,
              mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to finalEndlessBest,
                "bestLineClear" to safeLineMove,
                "bestMatchLines" to safeLines,
                "bestCombo" to safeCombo,
                "totalLinesCleared" to finalLines,
                "totalGamesPlayed" to finalGames,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevLbBest = (lbSnap.getLong("bestEndlessScore") ?: 0L).coerceAtLeast(0L)
            val prevLbLine = (lbSnap.getLong("bestLineClear") ?: 0L).coerceIn(0L, 16L)
            val prevLbMatch = (lbSnap.getLong("bestMatchLines") ?: 0L).coerceIn(0L, 100_000L)
            val prevLbCombo = (lbSnap.getLong("bestCombo") ?: 0L).coerceIn(0L, 1000L)
            tx.update(
              lbRef,
              mapOf(
                "displayName" to cleanName,
                "published" to true,
                "bestEndlessScore" to maxOf(prevLbBest, finalEndlessBest),
                "bestLineClear" to maxOf(prevLbLine, safeLineMove),
                "bestMatchLines" to maxOf(prevLbMatch, safeLines),
                "bestCombo" to maxOf(prevLbCombo, safeCombo),
                "totalLinesCleared" to finalLines,
                "totalGamesPlayed" to finalGames,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observePlayerWallet(userId: String): Flow<PlayerWallet> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Sesión cambiada; lectura rechazada." }
    val docRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              PlayerWallet::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: PlayerWallet(id = WALLET_DOC_ID)
          } else {
            PlayerWallet(id = WALLET_DOC_ID)
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          emit(PlayerWallet(id = WALLET_DOC_ID))
        }
    )
  }

  fun observeCustomSkins(): Flow<List<CustomSkin>> = flow {
    requireUserId()
    val query = db.collection("custom_skins").whereEqualTo("active", true)
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CustomSkin::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_skins")
          }
          emit(emptyList())
        }
    )
  }

  fun observeCustomBackgrounds(): Flow<List<CustomBackground>> = flow {
    requireUserId()
    val query = db.collection("custom_backgrounds").whereEqualTo("active", true)
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CustomBackground::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_backgrounds")
          }
          emit(emptyList())
        }
    )
  }

  fun observeCustomLevels(): Flow<List<CustomLevel>> = flow {
    requireUserId()
    val query = db.collection("custom_levels").whereEqualTo("active", true)
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CustomLevel::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_levels")
          }
          emit(emptyList())
        }
    )
  }

  fun observeCustomPieces(): Flow<List<CustomPiece>> = flow {
    requireUserId()
    val query = db.collection("custom_pieces").whereEqualTo("active", true)
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CustomPiece::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_pieces")
          }
          emit(emptyList())
        }
    )
  }

  suspend fun grantMatchCoinsAndChest(
    coinsEarned: Int,
    chestCoins: Int = 0,
    minigameType: String? = null,
    minigameScore: Int = 0,
    gemRushWon: Boolean = false,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val totalAdd = (coinsEarned.coerceAtLeast(0) + chestCoins.coerceAtLeast(0)).toLong()
      val chestInc = if (chestCoins > 0) 1L else 0L
      val miniInc = if (minigameType != null) 1L else 0L

      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          if (!snap.exists()) {
            tx.set(
              walletRef,
              mapOf(
                "coins" to totalAdd.coerceIn(0L, 100_000_000L),
                "ownedSkinIds" to listOf("classic"),
                "equippedSkinId" to "classic",
                "ownedEffectIds" to listOf("fx_classic"),
                "equippedEffectId" to "fx_classic",
                "ownedTrailIds" to listOf("trail_none"),
                "equippedTrailId" to "trail_none",
                "ownedBackgroundIds" to listOf("bg_classic"),
                "equippedBackgroundId" to "bg_classic",
                "chestsOpened" to chestInc,
                "minigamesPlayed" to miniInc,
                "bestBlitzScore" to if (minigameType == "BLITZ") minigameScore.toLong() else 0L,
                "bestComboModeScore" to if (minigameType == "MINI6") minigameScore.toLong() else 0L,
                "gemRushWins" to if (minigameType == "GEMS" && gemRushWon) 1L else 0L,
                "bestBombDefusalScore" to if (minigameType == "BOMB") minigameScore.toLong() else 0L,
                "bestGravityScore" to if (minigameType == "GRAVITY") minigameScore.toLong() else 0L,
                "bestChaosScore" to if (minigameType == "CHAOS") minigameScore.toLong() else 0L,
                "unlockedAchievementIds" to emptyList<String>(),
                "equippedBadgeId" to "",
                "bossesDefeated" to 0L,
                "bestBossRound" to 0L,
                "completedCustomLevelIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          } else {
            val prevCoins = (snap.getLong("coins") ?: 0L).coerceAtLeast(0L)
            val prevChests = (snap.getLong("chestsOpened") ?: 0L).coerceAtLeast(0L)
            val prevMini = (snap.getLong("minigamesPlayed") ?: 0L).coerceAtLeast(0L)
            val prevBlitz = (snap.getLong("bestBlitzScore") ?: 0L).coerceAtLeast(0L)
            val prevCombo = (snap.getLong("bestComboModeScore") ?: 0L).coerceAtLeast(0L)
            val prevGemWins = (snap.getLong("gemRushWins") ?: 0L).coerceAtLeast(0L)
            val prevBomb = (snap.getLong("bestBombDefusalScore") ?: 0L).coerceAtLeast(0L)
            val prevGravity = (snap.getLong("bestGravityScore") ?: 0L).coerceAtLeast(0L)
            val prevChaos = (snap.getLong("bestChaosScore") ?: 0L).coerceAtLeast(0L)

            tx.update(
              walletRef,
              mapOf(
                "coins" to (prevCoins + totalAdd).coerceAtMost(100_000_000L),
                "chestsOpened" to (prevChests + chestInc).coerceAtMost(1_000_000L),
                "minigamesPlayed" to (prevMini + miniInc).coerceAtMost(1_000_000L),
                "bestBlitzScore" to
                  if (minigameType == "BLITZ") maxOf(prevBlitz, minigameScore.toLong()) else prevBlitz,
                "bestComboModeScore" to
                  if (minigameType == "MINI6") maxOf(prevCombo, minigameScore.toLong()) else prevCombo,
                "gemRushWins" to
                  if (minigameType == "GEMS" && gemRushWon) (prevGemWins + 1L) else prevGemWins,
                "bestBombDefusalScore" to
                  if (minigameType == "BOMB") maxOf(prevBomb, minigameScore.toLong()) else prevBomb,
                "bestGravityScore" to
                  if (minigameType == "GRAVITY") maxOf(prevGravity, minigameScore.toLong()) else prevGravity,
                "bestChaosScore" to
                  if (minigameType == "CHAOS") maxOf(prevChaos, minigameScore.toLong()) else prevChaos,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  private fun defaultWalletMap(coins: Long = 0L): Map<String, Any> =
    mapOf(
      "coins" to coins.coerceIn(0L, 100_000_000L),
      "ownedSkinIds" to listOf("classic"),
      "equippedSkinId" to "classic",
      "ownedEffectIds" to listOf("fx_classic"),
      "equippedEffectId" to "fx_classic",
      "ownedTrailIds" to listOf("trail_none"),
      "equippedTrailId" to "trail_none",
      "ownedBackgroundIds" to listOf("bg_classic"),
      "equippedBackgroundId" to "bg_classic",
      "chestsOpened" to 0L,
      "minigamesPlayed" to 0L,
      "bestBlitzScore" to 0L,
      "bestComboModeScore" to 0L,
      "gemRushWins" to 0L,
      "bestBombDefusalScore" to 0L,
      "bestGravityScore" to 0L,
      "bestChaosScore" to 0L,
      "unlockedAchievementIds" to emptyList<String>(),
      "equippedBadgeId" to "",
      "bossesDefeated" to 0L,
      "bestBossRound" to 0L,
      "completedCustomLevelIds" to emptyList<String>(),
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  private suspend fun buyCosmetic(
    ownedField: String,
    equippedField: String,
    defaultItem: String,
    itemId: String,
    priceCoins: Int,
    maxOwned: Int,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val price = priceCoins.coerceAtLeast(0).toLong()

      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
          val prevOwned =
            if (snap.exists()) {
              (snap.get(ownedField) as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf(defaultItem)
            } else {
              listOf(defaultItem)
            }

          if (itemId in prevOwned) {
            if (!snap.exists()) {
              tx.set(walletRef, defaultWalletMap(prevCoins) + mapOf(equippedField to itemId))
            } else {
              tx.update(
                walletRef,
                mapOf(
                  equippedField to itemId,
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
          } else {
            check(prevCoins >= price) { "No tienes suficientes monedas." }
            val updatedOwned = (prevOwned + itemId).distinct().take(maxOwned)
            if (!snap.exists()) {
              tx.set(
                walletRef,
                defaultWalletMap(prevCoins - price) +
                  mapOf(ownedField to updatedOwned, equippedField to itemId),
              )
            } else {
              tx.update(
                walletRef,
                mapOf(
                  "coins" to (prevCoins - price),
                  ownedField to updatedOwned,
                  equippedField to itemId,
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  private suspend fun equipCosmetic(
    ownedField: String,
    equippedField: String,
    defaultItem: String,
    itemId: String,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          if (!snap.exists()) {
            tx.set(walletRef, defaultWalletMap(0L))
          } else {
            val prevOwned =
              (snap.get(ownedField) as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf(defaultItem)
            val targetId = if (itemId in prevOwned) itemId else defaultItem
            tx.update(
              walletRef,
              mapOf(
                equippedField to targetId,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun buySkin(skinId: String, priceCoins: Int): Result<Unit> =
    buyCosmetic("ownedSkinIds", "equippedSkinId", "classic", skinId, priceCoins, 100)

  suspend fun equipSkin(skinId: String): Result<Unit> =
    equipCosmetic("ownedSkinIds", "equippedSkinId", "classic", skinId)

  suspend fun buyEffect(effectId: String, priceCoins: Int): Result<Unit> =
    buyCosmetic("ownedEffectIds", "equippedEffectId", "fx_classic", effectId, priceCoins, 100)

  suspend fun equipEffect(effectId: String): Result<Unit> =
    equipCosmetic("ownedEffectIds", "equippedEffectId", "fx_classic", effectId)

  suspend fun buyTrail(trailId: String, priceCoins: Int): Result<Unit> =
    buyCosmetic("ownedTrailIds", "equippedTrailId", "trail_none", trailId, priceCoins, 100)

  suspend fun equipTrail(trailId: String): Result<Unit> =
    equipCosmetic("ownedTrailIds", "equippedTrailId", "trail_none", trailId)

  suspend fun buyBackground(backgroundId: String, priceCoins: Int): Result<Unit> =
    buyCosmetic("ownedBackgroundIds", "equippedBackgroundId", "bg_classic", backgroundId, priceCoins, 100)

  suspend fun equipBackground(backgroundId: String): Result<Unit> =
    equipCosmetic("ownedBackgroundIds", "equippedBackgroundId", "bg_classic", backgroundId)

  suspend fun claimAchievement(achievementId: String, rewardCoins: Int): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val bonus = rewardCoins.coerceIn(0, 100_000).toLong()

      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
          val prevUnlocked =
            if (snap.exists()) {
              (snap.get("unlockedAchievementIds") as? List<*>)?.filterIsInstance<String>()
                ?: emptyList()
            } else emptyList()
          if (achievementId in prevUnlocked) return@runTransaction
          val prevBadge = if (snap.exists()) snap.getString("equippedBadgeId").orEmpty() else ""
          val nextUnlocked = (prevUnlocked + achievementId).distinct().take(120)
          val nextBadge =
            if (prevBadge.isBlank() && !achievementId.startsWith("league_")) achievementId else prevBadge
          val nextCoins = (prevCoins + bonus).coerceIn(0L, 100_000_000L)

          if (!snap.exists()) {
            tx.set(
              walletRef,
              defaultWalletMap(nextCoins) +
                mapOf(
                  "unlockedAchievementIds" to nextUnlocked,
                  "equippedBadgeId" to nextBadge,
                ),
            )
          } else {
            tx.update(
              walletRef,
              mapOf(
                "coins" to nextCoins,
                "unlockedAchievementIds" to nextUnlocked,
                "equippedBadgeId" to nextBadge,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun equipBadge(badgeId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          if (!snap.exists()) {
            tx.set(walletRef, defaultWalletMap(0L))
          } else {
            val unlocked =
              (snap.get("unlockedAchievementIds") as? List<*>)?.filterIsInstance<String>()
                ?: emptyList()
            val target = if (badgeId in unlocked) badgeId else ""
            tx.update(
              walletRef,
              mapOf(
                "equippedBadgeId" to target,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun recordBossDefeated(
    bossRound: Int,
    coinsReward: Int,
    bossId: String = "",
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val safeRound = bossRound.coerceIn(1, 10_000).toLong()
      val safeReward = coinsReward.coerceIn(0, 10_000).toLong()
      val cleanBossId = bossId.trim().take(128)

      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          if (!snap.exists()) {
            val initialCompleted = if (cleanBossId.isNotEmpty()) listOf(cleanBossId) else emptyList()
            tx.set(
              walletRef,
              defaultWalletMap(safeReward) +
                mapOf(
                  "bossesDefeated" to 1L,
                  "bestBossRound" to safeRound,
                  "completedBossIds" to initialCompleted,
                ),
            )
          } else {
            val prevCoins = (snap.getLong("coins") ?: 0L).coerceAtLeast(0L)
            val prevDefeated = (snap.getLong("bossesDefeated") ?: 0L).coerceAtLeast(0L)
            val prevBestRound = (snap.getLong("bestBossRound") ?: 0L).coerceAtLeast(0L)
            val prevCompleted =
              (snap.get("completedBossIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val updatedCompleted =
              if (cleanBossId.isNotEmpty() && cleanBossId !in prevCompleted && prevCompleted.size < 100) {
                prevCompleted + cleanBossId
              } else {
                prevCompleted
              }
            tx.update(
              walletRef,
              mapOf(
                "coins" to (prevCoins + safeReward).coerceAtMost(100_000_000L),
                "bossesDefeated" to (prevDefeated + 1L).coerceAtMost(1_000_000L),
                "bestBossRound" to maxOf(prevBestRound, safeRound),
                "completedBossIds" to updatedCompleted,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun adminUnlockAllItemsAndBadges(): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val allSkins = BuiltInSkinsCatalog.all.map { it.id }
      val allEffects = BuiltInEffectsCatalog.all.map { it.id }
      val allTrails = BuiltInTrailsCatalog.all.map { it.id }
      val allBgs = BuiltInBackgroundsCatalog.all.map { it.id }
      val allAchievements = AchievementsCatalog.all.map { it.id }

      db.runTransaction { tx ->
          val snap = tx.get(walletRef)
          val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
          val prevSkins =
            if (snap.exists()) (snap.get("ownedSkinIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            else emptyList()
          val prevEffects =
            if (snap.exists()) (snap.get("ownedEffectIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            else emptyList()
          val prevTrails =
            if (snap.exists()) (snap.get("ownedTrailIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            else emptyList()
          val prevBgs =
            if (snap.exists()) (snap.get("ownedBackgroundIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            else emptyList()
          val prevAch =
            if (snap.exists()) (snap.get("unlockedAchievementIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            else emptyList()

          val mergedSkins = (prevSkins + allSkins).distinct().take(100)
          val mergedEffects = (prevEffects + allEffects).distinct().take(50)
          val mergedTrails = (prevTrails + allTrails).distinct().take(50)
          val mergedBgs = (prevBgs + allBgs).distinct().take(100)
          val mergedAch = (prevAch + allAchievements).distinct().take(80)
          val nextCoins = maxOf(prevCoins, 5000L).coerceAtMost(100_000_000L)

          if (!snap.exists()) {
            tx.set(
              walletRef,
              defaultWalletMap(nextCoins) +
                mapOf(
                  "ownedSkinIds" to mergedSkins,
                  "ownedEffectIds" to mergedEffects,
                  "ownedTrailIds" to mergedTrails,
                  "ownedBackgroundIds" to mergedBgs,
                  "unlockedAchievementIds" to mergedAch,
                ),
            )
          } else {
            tx.update(
              walletRef,
              mapOf(
                "coins" to nextCoins,
                "ownedSkinIds" to mergedSkins,
                "ownedEffectIds" to mergedEffects,
                "ownedTrailIds" to mergedTrails,
                "ownedBackgroundIds" to mergedBgs,
                "unlockedAchievementIds" to mergedAch,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun openMysteryChest(
    chestType: ShopMysteryChestType,
    customSkins: List<CustomSkin>,
    customBackgrounds: List<CustomBackground>,
    hiddenSkinIds: List<String>,
    hiddenBackgroundIds: List<String>,
  ): Result<ChestReward> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path

      val reward =
        db.runTransaction { tx ->
            val snap = tx.get(walletRef)
            val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
            check(prevCoins >= chestType.priceCoins) { "No tienes suficientes monedas." }

            val prevSkins =
              if (snap.exists()) {
                (snap.get("ownedSkinIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("classic")
              } else listOf("classic")
            val prevEffects =
              if (snap.exists()) {
                (snap.get("ownedEffectIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("fx_classic")
              } else listOf("fx_classic")
            val prevTrails =
              if (snap.exists()) {
                (snap.get("ownedTrailIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("trail_none")
              } else listOf("trail_none")
            val prevBgs =
              if (snap.exists()) {
                (snap.get("ownedBackgroundIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("bg_classic")
              } else listOf("bg_classic")
            val prevChests = if (snap.exists()) (snap.getLong("chestsOpened") ?: 0L).coerceAtLeast(0L) else 0L

            val walletSnapshotForRoll =
              PlayerWallet(
                coins = prevCoins,
                ownedSkinIds = prevSkins,
                ownedEffectIds = prevEffects,
                ownedTrailIds = prevTrails,
                ownedBackgroundIds = prevBgs,
              )

            val outcome =
              MysteryChestRoller.roll(
                chestType = chestType,
                wallet = walletSnapshotForRoll,
                customSkins = customSkins,
                customBackgrounds = customBackgrounds,
                hiddenSkinIds = hiddenSkinIds,
                hiddenBackgroundIds = hiddenBackgroundIds,
              )

            val nextCoins =
              (prevCoins - chestType.priceCoins + outcome.reward.coins).coerceIn(0L, 100_000_000L)
            val nextSkins =
              if (outcome.unlockedKind == CosmeticKind.SKIN && outcome.unlockedId != null) {
                (prevSkins + outcome.unlockedId).distinct().take(100)
              } else prevSkins
            val nextEffects =
              if (outcome.unlockedKind == CosmeticKind.EFFECT && outcome.unlockedId != null) {
                (prevEffects + outcome.unlockedId).distinct().take(50)
              } else prevEffects
            val nextTrails =
              if (outcome.unlockedKind == CosmeticKind.TRAIL && outcome.unlockedId != null) {
                (prevTrails + outcome.unlockedId).distinct().take(50)
              } else prevTrails
            val nextBgs =
              if (outcome.unlockedKind == CosmeticKind.BACKGROUND && outcome.unlockedId != null) {
                (prevBgs + outcome.unlockedId).distinct().take(100)
              } else prevBgs

            if (!snap.exists()) {
              tx.set(
                walletRef,
                defaultWalletMap(nextCoins) +
                  mapOf(
                    "ownedSkinIds" to nextSkins,
                    "ownedEffectIds" to nextEffects,
                    "ownedTrailIds" to nextTrails,
                    "ownedBackgroundIds" to nextBgs,
                    "chestsOpened" to 1L,
                  ),
              )
            } else {
              tx.update(
                walletRef,
                mapOf(
                  "coins" to nextCoins,
                  "ownedSkinIds" to nextSkins,
                  "ownedEffectIds" to nextEffects,
                  "ownedTrailIds" to nextTrails,
                  "ownedBackgroundIds" to nextBgs,
                  "chestsOpened" to (prevChests + 1L).coerceAtMost(1_000_000L),
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
            outcome.reward
          }
          .await()
      Result.success(reward)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun openCustomChest(chest: CustomChest): Result<ChestReward> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      check(!com.example.game.CustomChestCodec.isExpired(chest)) { "Este cofre de tiempo limitado ya expiró." }
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path

      val reward =
        db.runTransaction { tx ->
            val snap = tx.get(walletRef)
            val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
            check(prevCoins >= chest.priceCoins) { "No tienes suficientes monedas." }

            val prevSkins =
              if (snap.exists()) {
                (snap.get("ownedSkinIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("classic")
              } else listOf("classic")
            val prevEffects =
              if (snap.exists()) {
                (snap.get("ownedEffectIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("fx_classic")
              } else listOf("fx_classic")
            val prevTrails =
              if (snap.exists()) {
                (snap.get("ownedTrailIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("trail_none")
              } else listOf("trail_none")
            val prevBgs =
              if (snap.exists()) {
                (snap.get("ownedBackgroundIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("bg_classic")
              } else listOf("bg_classic")
            val prevChests = if (snap.exists()) (snap.getLong("chestsOpened") ?: 0L).coerceAtLeast(0L) else 0L

            val walletSnapshotForRoll =
              PlayerWallet(
                coins = prevCoins,
                ownedSkinIds = prevSkins,
                ownedEffectIds = prevEffects,
                ownedTrailIds = prevTrails,
                ownedBackgroundIds = prevBgs,
              )

            val outcome = com.example.game.CustomChestCodec.rollCustomChest(chest, walletSnapshotForRoll)
            val nextCoins =
              (prevCoins - chest.priceCoins + outcome.reward.coins).coerceIn(0L, 100_000_000L)
            val nextSkins =
              if (outcome.unlockedKind == CosmeticKind.SKIN && outcome.unlockedId != null) {
                (prevSkins + outcome.unlockedId).distinct().take(100)
              } else prevSkins
            val nextEffects =
              if (outcome.unlockedKind == CosmeticKind.EFFECT && outcome.unlockedId != null) {
                (prevEffects + outcome.unlockedId).distinct().take(50)
              } else prevEffects
            val nextTrails =
              if (outcome.unlockedKind == CosmeticKind.TRAIL && outcome.unlockedId != null) {
                (prevTrails + outcome.unlockedId).distinct().take(50)
              } else prevTrails
            val nextBgs =
              if (outcome.unlockedKind == CosmeticKind.BACKGROUND && outcome.unlockedId != null) {
                (prevBgs + outcome.unlockedId).distinct().take(100)
              } else prevBgs

            if (!snap.exists()) {
              tx.set(
                walletRef,
                defaultWalletMap(nextCoins) +
                  mapOf(
                    "ownedSkinIds" to nextSkins,
                    "ownedEffectIds" to nextEffects,
                    "ownedTrailIds" to nextTrails,
                    "ownedBackgroundIds" to nextBgs,
                    "chestsOpened" to 1L,
                  ),
              )
            } else {
              tx.update(
                walletRef,
                mapOf(
                  "coins" to nextCoins,
                  "ownedSkinIds" to nextSkins,
                  "ownedEffectIds" to nextEffects,
                  "ownedTrailIds" to nextTrails,
                  "ownedBackgroundIds" to nextBgs,
                  "chestsOpened" to (prevChests + 1L).coerceAtMost(1_000_000L),
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
            outcome.reward
          }
          .await()
      Result.success(reward)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeGiftedChests(userEmail: String, isEmailVerified: Boolean): Flow<List<GiftedChest>> {
    val normalized = userEmail.trim().lowercase()
    if (normalized.isEmpty() || !isEmailVerified || !EMAIL_REGEX.matches(normalized)) {
      return flowOf(emptyList())
    }
    return flow {
      requireUserId()
      val query = db.collection("gifted_chests").whereEqualTo("recipientEmail", normalized)
      emitAll(
        query
          .snapshots()
          .map { snapshot ->
            snapshot
              .toObjects(
                GiftedChest::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )
              .sortedBy { it.createdAt?.seconds ?: 0L }
          }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser != null) {
              handleFirestoreError(exceptionToLog, OperationType.LIST, "gifted_chests")
            }
            emit(emptyList())
          }
      )
    }
  }

  suspend fun sendGiftedChest(
    recipientEmail: String,
    tier: String,
    coins: Int,
    skinId: String,
    effectId: String,
    trailId: String,
    backgroundId: String,
    unlockedSummary: String,
    note: String,
  ): Result<Unit> {
    val normalizedRecipient = recipientEmail.trim().lowercase()
    val chestId = "gift_${System.currentTimeMillis()}_${(100..999).random()}"
    val docPath = "gifted_chests/$chestId"
    return try {
      requireUserId()
      val senderEmail = auth.currentUser?.email?.trim()?.lowercase().orEmpty()
      require(EMAIL_REGEX.matches(normalizedRecipient) && normalizedRecipient.length <= 120) {
        "Ingresa un Gmail válido para el destinatario."
      }
      val safeTier = if (tier in setOf("SMALL", "MEDIUM", "JACKPOT")) tier else "JACKPOT"
      val safeCoins = coins.coerceIn(0, 100_000).toLong()
      val cleanSkin = skinId.trim().take(80)
      val cleanEffect = effectId.trim().take(80)
      val cleanTrail = trailId.trim().take(80)
      val cleanBg = backgroundId.trim().take(80)
      val cleanSummary = unlockedSummary.trim().take(160)
      val cleanNote = note.trim().take(100)

      db.collection("gifted_chests")
        .document(chestId)
        .set(
          mapOf(
            "chestId" to chestId,
            "recipientEmail" to normalizedRecipient,
            "tier" to safeTier,
            "coins" to safeCoins,
            "skinId" to cleanSkin,
            "effectId" to cleanEffect,
            "trailId" to cleanTrail,
            "backgroundId" to cleanBg,
            "unlockedSummary" to cleanSummary,
            "note" to cleanNote,
            "sentByEmail" to senderEmail.take(120),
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

  suspend fun claimGiftedChest(chest: GiftedChest): Result<Unit> {
    var docPath = "gifted_chests/${chest.chestId}"
    return try {
      val uid = requireUserId()
      val giftId = chest.chestId.ifBlank { chest.id }
      require(giftId.isNotBlank()) { "Cofre inválido." }
      val giftRef = db.collection("gifted_chests").document(giftId)
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = giftRef.path

      db.runTransaction { tx ->
          val giftSnap = tx.get(giftRef)
          if (!giftSnap.exists()) return@runTransaction
          val walletSnap = tx.get(walletRef)

          val prevCoins =
            if (walletSnap.exists()) (walletSnap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
          val prevSkins =
            if (walletSnap.exists()) {
              (walletSnap.get("ownedSkinIds") as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf("classic")
            } else listOf("classic")
          val prevEffects =
            if (walletSnap.exists()) {
              (walletSnap.get("ownedEffectIds") as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf("fx_classic")
            } else listOf("fx_classic")
          val prevTrails =
            if (walletSnap.exists()) {
              (walletSnap.get("ownedTrailIds") as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf("trail_none")
            } else listOf("trail_none")
          val prevBgs =
            if (walletSnap.exists()) {
              (walletSnap.get("ownedBackgroundIds") as? List<*>)?.filterIsInstance<String>()
                ?.takeIf { it.isNotEmpty() } ?: listOf("bg_classic")
            } else listOf("bg_classic")
          val prevChests =
            if (walletSnap.exists()) (walletSnap.getLong("chestsOpened") ?: 0L).coerceAtLeast(0L) else 0L

          val nextCoins = (prevCoins + chest.coins.coerceAtLeast(0L)).coerceIn(0L, 100_000_000L)
          val nextSkins =
            if (chest.skinId.isNotBlank()) (prevSkins + chest.skinId).distinct().take(100)
            else prevSkins
          val nextEffects =
            if (chest.effectId.isNotBlank()) (prevEffects + chest.effectId).distinct().take(50)
            else prevEffects
          val nextTrails =
            if (chest.trailId.isNotBlank()) (prevTrails + chest.trailId).distinct().take(50)
            else prevTrails
          val nextBgs =
            if (chest.backgroundId.isNotBlank()) (prevBgs + chest.backgroundId).distinct().take(100)
            else prevBgs

          if (!walletSnap.exists()) {
            tx.set(
              walletRef,
              defaultWalletMap(nextCoins) +
                mapOf(
                  "ownedSkinIds" to nextSkins,
                  "ownedEffectIds" to nextEffects,
                  "ownedTrailIds" to nextTrails,
                  "ownedBackgroundIds" to nextBgs,
                  "chestsOpened" to 1L,
                ),
            )
          } else {
            tx.update(
              walletRef,
              mapOf(
                "coins" to nextCoins,
                "ownedSkinIds" to nextSkins,
                "ownedEffectIds" to nextEffects,
                "ownedTrailIds" to nextTrails,
                "ownedBackgroundIds" to nextBgs,
                "chestsOpened" to (prevChests + 1L).coerceAtMost(1_000_000L),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
          tx.delete(giftRef)
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun uploadCustomSkin(
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    packMode: Boolean,
    imageBase64s: List<String>,
  ): Result<Unit> {
    val skinId = "custom_${System.currentTimeMillis()}"
    val docPath = "custom_skins/$skinId"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(50)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para la skin." }
      require(imageBase64s.isNotEmpty() && imageBase64s.size <= 7) {
        "Selecciona al menos una foto de tu galería."
      }
      val docRef = db.collection("custom_skins").document(skinId)
      docRef
        .set(
          mapOf(
            "skinId" to skinId,
            "name" to cleanName,
            "priceCoins" to priceCoins.coerceIn(0, 1_000_000).toLong(),
            "active" to true,
            "limitedTime" to limitedTime,
            "expiresAtMillis" to if (limitedTime) expiresAtMillis.coerceAtLeast(0L) else 0L,
            "packMode" to packMode,
            "imageBase64s" to imageBase64s,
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

  suspend fun deleteCustomSkin(skinId: String): Result<Unit> {
    val docPath = "custom_skins/$skinId"
    return try {
      requireUserId()
      db.collection("custom_skins").document(skinId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun uploadCustomBackground(
    name: String,
    priceCoins: Int,
    limitedTime: Boolean,
    expiresAtMillis: Long,
    imageBase64: String,
  ): Result<Unit> {
    val bgId = "bg_custom_${System.currentTimeMillis()}"
    val docPath = "custom_backgrounds/$bgId"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(50)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el fondo." }
      require(imageBase64.length >= 10) { "Selecciona una foto de tu galería." }
      db.collection("custom_backgrounds")
        .document(bgId)
        .set(
          mapOf(
            "backgroundId" to bgId,
            "name" to cleanName,
            "priceCoins" to priceCoins.coerceIn(0, 1_000_000).toLong(),
            "active" to true,
            "limitedTime" to limitedTime,
            "expiresAtMillis" to if (limitedTime) expiresAtMillis.coerceAtLeast(0L) else 0L,
            "imageBase64" to imageBase64,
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

  suspend fun deleteCustomBackground(backgroundId: String): Result<Unit> {
    val docPath = "custom_backgrounds/$backgroundId"
    return try {
      requireUserId()
      db.collection("custom_backgrounds").document(backgroundId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun publishCustomLevel(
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
  ): Result<Unit> {
    val levelId = "lvl_${System.currentTimeMillis()}"
    val docPath = "custom_levels/$levelId"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(50)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para el nivel." }
      val safeMode =
        if (mode in setOf("CLASSIC", "GRAVITY", "MINI_6X6", "CHAOS_10X10", "BOMBS_MODE")) mode
        else "CLASSIC"
      val safeSize = if (boardSize in setOf(6, 8, 10, 12)) boardSize.toLong() else 8L
      val safeGoalType =
        if (goalType in setOf("GEMS", "SCORE", "LINES", "BOMBS", "ICE", "CLEAR_ALL")) goalType
        else "GEMS"
      val safeKind =
        if (rewardCosmeticKind in setOf("", "SKIN", "EFFECT", "TRAIL", "BACKGROUND")) rewardCosmeticKind
        else ""
      val safePlacement =
        if (placementCategory in setOf("CUSTOM", "NORMAL", "ADVENTURE")) placementCategory
        else "CUSTOM"
      val safeUnlockAfter =
        if (safePlacement == "ADVENTURE") unlockAfterLevel.coerceIn(0, 20).toLong() else 0L
      val cleanTilemap = tilemapData.trim().take(1500)
      require(cleanTilemap.length >= 10) { "El mapa del nivel es demasiado corto." }

      db.collection("custom_levels")
        .document(levelId)
        .set(
          mapOf(
            "levelId" to levelId,
            "name" to cleanName,
            "subtitle" to subtitle.trim().take(120),
            "mode" to safeMode,
            "boardSize" to safeSize,
            "goalType" to safeGoalType,
            "goalTarget" to goalTarget.coerceIn(0, 1_000_000).toLong(),
            "timeLimitSec" to timeLimitSec.coerceIn(0, 3600).toLong(),
            "moveLimit" to moveLimit.coerceIn(0, 500).toLong(),
            "rewardCoins" to rewardCoins.coerceIn(0, 50_000).toLong(),
            "rewardChest" to rewardChest,
            "rewardSkinId" to rewardSkinId.trim().take(80),
            "rewardCosmeticKind" to safeKind,
            "limitedTime" to limitedTime,
            "expiresAtMillis" to if (limitedTime) expiresAtMillis.coerceAtLeast(0L) else 0L,
            "tilemapData" to cleanTilemap,
            "placementCategory" to safePlacement,
            "unlockAfterLevel" to safeUnlockAfter,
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

  suspend fun deleteCustomLevel(levelId: String): Result<Unit> {
    val docPath = "custom_levels/$levelId"
    return try {
      requireUserId()
      db.collection("custom_levels").document(levelId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun publishCustomPiece(
    name: String,
    colorIndex: Int,
    scale: Int,
    rows: Int,
    cols: Int,
    cellsData: String,
    includeInNormalPool: Boolean,
  ): Result<Unit> {
    val pieceId = "piece_${System.currentTimeMillis()}"
    val docPath = "custom_pieces/$pieceId"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(40)
      require(cleanName.isNotEmpty()) { "Ingresa un nombre para la pieza." }
      val cleanCells = cellsData.trim().take(900)
      require(cleanCells.length >= 3) { "Pinta al menos una celda para la pieza." }

      db.collection("custom_pieces")
        .document(pieceId)
        .set(
          mapOf(
            "pieceId" to pieceId,
            "name" to cleanName,
            "colorIndex" to colorIndex.coerceIn(0, 6).toLong(),
            "scale" to scale.coerceIn(1, 3).toLong(),
            "rows" to rows.coerceIn(1, 10).toLong(),
            "cols" to cols.coerceIn(1, 10).toLong(),
            "cellsData" to cleanCells,
            "includeInNormalPool" to includeInNormalPool,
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

  suspend fun deleteCustomPiece(pieceId: String): Result<Unit> {
    val docPath = "custom_pieces/$pieceId"
    return try {
      requireUserId()
      db.collection("custom_pieces").document(pieceId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  data class CustomLevelWinPayout(
    val isFirstWin: Boolean,
    val totalCoinsAwarded: Int,
    val unlockedItemLabel: String? = null,
  )

  suspend fun recordCustomLevelWin(
    level: CustomLevel,
    chestCoins: Int = 0,
  ): Result<CustomLevelWinPayout> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wallet/$WALLET_DOC_ID"
    return try {
      val uid = requireUserId()
      val walletRef = db.collection("users").document(uid).collection("wallet").document(WALLET_DOC_ID)
      docPath = walletRef.path
      val levelKey = level.levelId.ifBlank { level.id }

      val payout =
        db.runTransaction { tx ->
            val snap = tx.get(walletRef)
            val prevCoins = if (snap.exists()) (snap.getLong("coins") ?: 0L).coerceAtLeast(0L) else 0L
            val prevChests = if (snap.exists()) (snap.getLong("chestsOpened") ?: 0L).coerceAtLeast(0L) else 0L
            val prevCompleted =
              if (snap.exists()) {
                (snap.get("completedCustomLevelIds") as? List<*>)?.filterIsInstance<String>()
                  ?: emptyList()
              } else emptyList()
            val prevSkins =
              if (snap.exists()) {
                (snap.get("ownedSkinIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("classic")
              } else listOf("classic")
            val prevEffects =
              if (snap.exists()) {
                (snap.get("ownedEffectIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("fx_classic")
              } else listOf("fx_classic")
            val prevTrails =
              if (snap.exists()) {
                (snap.get("ownedTrailIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("trail_none")
              } else listOf("trail_none")
            val prevBgs =
              if (snap.exists()) {
                (snap.get("ownedBackgroundIds") as? List<*>)?.filterIsInstance<String>()
                  ?.takeIf { it.isNotEmpty() } ?: listOf("bg_classic")
              } else listOf("bg_classic")

            val isFirstWin = levelKey.isNotBlank() && levelKey !in prevCompleted
            val baseCoins =
              if (isFirstWin) level.rewardCoins.coerceIn(0L, 50_000L)
              else (level.rewardCoins / 4L).coerceIn(15L, 2_000L)
            val safeChestCoins = if (isFirstWin) chestCoins.coerceAtLeast(0).toLong() else 0L
            val chestInc = if (safeChestCoins > 0L) 1L else 0L
            val totalAdd = baseCoins + safeChestCoins
            val nextCoins = (prevCoins + totalAdd).coerceIn(0L, 100_000_000L)
            val nextCompleted =
              if (isFirstWin) (prevCompleted + levelKey).distinct().take(100) else prevCompleted

            var nextSkins = prevSkins
            var nextEffects = prevEffects
            var nextTrails = prevTrails
            var nextBgs = prevBgs
            var unlockedLabel: String? = null

            if (isFirstWin && level.rewardSkinId.isNotBlank()) {
              when (level.rewardCosmeticKind) {
                "SKIN" -> {
                  nextSkins = (prevSkins + level.rewardSkinId).distinct().take(100)
                  unlockedLabel =
                    "Skin: " + (BuiltInSkinsCatalog.findById(level.rewardSkinId)?.name ?: level.rewardSkinId)
                }
                "EFFECT" -> {
                  nextEffects = (prevEffects + level.rewardSkinId).distinct().take(50)
                  unlockedLabel = "Efecto: " + BuiltInEffectsCatalog.findById(level.rewardSkinId).name
                }
                "TRAIL" -> {
                  nextTrails = (prevTrails + level.rewardSkinId).distinct().take(50)
                  unlockedLabel = "Estela: " + BuiltInTrailsCatalog.findById(level.rewardSkinId).name
                }
                "BACKGROUND" -> {
                  nextBgs = (prevBgs + level.rewardSkinId).distinct().take(100)
                  unlockedLabel =
                    "Fondo: " + (BuiltInBackgroundsCatalog.findById(level.rewardSkinId)?.name ?: level.rewardSkinId)
                }
              }
            }

            if (!snap.exists()) {
              tx.set(
                walletRef,
                defaultWalletMap(nextCoins) +
                  mapOf(
                    "ownedSkinIds" to nextSkins,
                    "ownedEffectIds" to nextEffects,
                    "ownedTrailIds" to nextTrails,
                    "ownedBackgroundIds" to nextBgs,
                    "chestsOpened" to chestInc,
                    "completedCustomLevelIds" to nextCompleted,
                  ),
              )
            } else {
              tx.update(
                walletRef,
                mapOf(
                  "coins" to nextCoins,
                  "ownedSkinIds" to nextSkins,
                  "ownedEffectIds" to nextEffects,
                  "ownedTrailIds" to nextTrails,
                  "ownedBackgroundIds" to nextBgs,
                  "chestsOpened" to (prevChests + chestInc).coerceAtMost(1_000_000L),
                  "completedCustomLevelIds" to nextCompleted,
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
            CustomLevelWinPayout(
              isFirstWin = isFirstWin,
              totalCoinsAwarded = baseCoins.toInt(),
              unlockedItemLabel = unlockedLabel,
            )
          }
          .await()
      Result.success(payout)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  /** Resets ONLY the player's personal best score (keeps coins, skins, effects, backgrounds, levels). */
  suspend fun resetPersonalBestScore(displayName: String): Result<Unit> =
    adminSetBestScore(displayName = displayName, newBestScore = 0)

  /** Deletes ALL player data: coins, owned skins/effects/backgrounds, chests, level progress, and scores. */
  suspend fun deleteAllPlayerData(displayName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val userRef = db.collection("users").document(uid)
      val levelsSnap = userRef.collection("level_progress").get().await()
      val walletRef = userRef.collection("wallet").document(WALLET_DOC_ID)
      val lbRef = db.collection("world_leaderboard").document(uid)
      docPath = userRef.path
      val cleanName = sanitizedDisplayName(displayName)

      val batch = db.batch()
      for (lvlDoc in levelsSnap.documents) {
        batch.delete(lvlDoc.reference)
      }
      batch.delete(walletRef)
      batch.delete(lbRef)
      batch.delete(userRef)
      batch.commit().await()

      // Recreate clean fresh profile so UI listeners remain populated
      ensurePlayerProfile(cleanName)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
