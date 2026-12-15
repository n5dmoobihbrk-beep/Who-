package com.example.data

import android.content.Context
import com.example.R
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min

class ClassroomProgressRepository(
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
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل الوصول إلى البيانات.")
    }

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "تبدّل المستخدم الحالي؛ تم رفض القراءة." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PlayerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLevels(userId: String): Flow<List<LevelProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "تبدّل المستخدم الحالي؛ تم رفض القراءة." }
        val path = "users/$uid/levels"
        emitAll(
            db.collection("users").document(uid).collection("levels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LevelProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.levelNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(userId: String, displayName: String): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "تبدّل المستخدم الحالي." }
            val safeName = sanitizeDisplayName(displayName)
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            val existing = profileRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "unlockedLevel" to 1L,
                    "totalScore" to 0L,
                    "totalStars" to 0L,
                    "levelsCompleted" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                profileRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordLevelVictory(
        userId: String,
        displayName: String,
        levelNumber: Int,
        stars: Int,
        score: Int,
        timeLeftSec: Int,
    ): Result<Unit> {
        val levelDocId = "level_$levelNumber"
        var currentPath = "users/$userId/levels/$levelDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "تبدّل المستخدم الحالي." }
            require(levelNumber in 1..20) { "رقم المرحلة خارج النطاق." }
            val safeStars = stars.coerceIn(1, 3).toLong()
            val safeScore = score.coerceIn(0, 50_000).toLong()
            val safeTime = timeLeftSec.coerceIn(0, 300).toLong()
            val safeName = sanitizeDisplayName(displayName)

            val userRef = db.collection("users").document(uid)
            val levelsRef = userRef.collection("levels")
            val levelRef = levelsRef.document(levelDocId)
            currentPath = levelRef.path

            val existingLevelSnap = levelRef.get().await()
            if (!existingLevelSnap.exists()) {
                val createLevelPayload = mapOf(
                    "userId" to uid,
                    "levelNumber" to levelNumber.toLong(),
                    "stars" to safeStars,
                    "bestScore" to safeScore,
                    "bestTimeLeftSec" to safeTime,
                    "attempts" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                levelRef.set(createLevelPayload).await()
            } else {
                val prevStars = existingLevelSnap.getLong("stars") ?: 1L
                val prevScore = existingLevelSnap.getLong("bestScore") ?: 0L
                val prevTime = existingLevelSnap.getLong("bestTimeLeftSec") ?: 0L
                val prevAttempts = existingLevelSnap.getLong("attempts") ?: 1L
                val updateLevelPayload = mapOf(
                    "stars" to max(prevStars, safeStars),
                    "bestScore" to max(prevScore, safeScore),
                    "bestTimeLeftSec" to max(prevTime, safeTime),
                    "attempts" to min(10_000L, prevAttempts + 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                levelRef.update(updateLevelPayload).await()
            }

            currentPath = levelsRef.path
            val allLevels = levelsRef.get().await().documents
            val totalScore = allLevels.sumOf { (it.getLong("bestScore") ?: 0L) }.coerceIn(0L, 1_000_000L)
            val totalStars = allLevels.sumOf { (it.getLong("stars") ?: 0L) }.coerceIn(0L, 60L)
            val levelsCompleted = allLevels.size.toLong().coerceIn(0L, 20L)

            currentPath = userRef.path
            val profileSnap = userRef.get().await()
            val nextUnlocked = min(20L, (levelNumber + 1).toLong())
            if (!profileSnap.exists()) {
                val createProfilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "unlockedLevel" to nextUnlocked,
                    "totalScore" to totalScore,
                    "totalStars" to totalStars,
                    "levelsCompleted" to levelsCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.set(createProfilePayload).await()
            } else {
                val prevUnlocked = profileSnap.getLong("unlockedLevel") ?: 1L
                val updateProfilePayload = mapOf(
                    "displayName" to safeName,
                    "unlockedLevel" to max(prevUnlocked, nextUnlocked).coerceIn(1L, 20L),
                    "totalScore" to totalScore,
                    "totalStars" to totalStars,
                    "levelsCompleted" to levelsCompleted,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.update(updateProfilePayload).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    private fun sanitizeDisplayName(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "الأستاذ المحقق"
            trimmed.length > 60 -> trimmed.take(60)
            else -> trimmed
        }
    }
}
