package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.Category
import com.example.data.model.DefaultSeedData
import com.example.data.model.FavoriteItem
import com.example.data.model.Institution
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationState
import com.example.data.model.PopupSettings
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

class FreeStudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeInstitutions(): Flow<List<Institution>> = flow {
        requireUserId()
        val path = "institutions"
        emitAll(
            db.collection(path)
                .whereEqualTo("enabled", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Institution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayOrder }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeCategories(): Flow<List<Category>> = flow {
        requireUserId()
        val path = "categories"
        emitAll(
            db.collection(path)
                .whereEqualTo("enabled", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayOrder }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "favorites"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, expectedUid = uid)
                    throw error
                }
        )
    }

    fun observeNotifications(): Flow<List<NotificationItem>> = flow {
        requireUserId()
        val path = "notifications"
        emitAll(
            db.collection(path)
                .whereEqualTo("enabled", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeNotificationStates(userId: String): Flow<List<NotificationState>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/notification_states"
        emitAll(
            db.collection("users").document(uid).collection("notification_states")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NotificationState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, expectedUid = uid)
                    throw error
                }
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        requireUserId()
        val path = "app_settings/global"
        emitAll(
            db.collection("app_settings").document("global")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: DefaultSeedData.defaultAppSettings
                    } else {
                        DefaultSeedData.defaultAppSettings
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observePopupSettings(popupId: String, fallback: PopupSettings): Flow<PopupSettings> = flow {
        requireUserId()
        val path = "popup_settings/$popupId"
        emitAll(
            db.collection("popup_settings").document(popupId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(PopupSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: fallback
                    } else {
                        fallback
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, expectedUid = uid)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() }?.take(100) ?: "Free Study Learner"),
                    "email" to (user.email?.take(160)),
                    "photoUrl" to (user.photoUrl?.toString()?.takeIf { it.startsWith("https://") }?.take(1000)),
                    "appearanceMode" to "light",
                    "soundEnabled" to true,
                    "notificationsEnabled" to true,
                    "language" to "en",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        userId: String,
        appearanceMode: String? = null,
        soundEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        language: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            appearanceMode?.let {
                require(it in listOf("light", "dark", "system"))
                updates["appearanceMode"] = it
            }
            soundEnabled?.let { updates["soundEnabled"] = it }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }
            language?.let {
                require(it in listOf("en", "hi"))
                updates["language"] = it
            }
            val docRef = db.collection("users").document(uid)
            if (docRef.get().await().exists()) {
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        userId: String,
        institution: Institution,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        val safeInstId = institution.id.ifBlank { return Result.failure(IllegalArgumentException("Blank institution ID")) }
        val favDocId = "${userId}_${safeInstId}"
        val path = "favorites/$favDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("favorites").document(favDocId)
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val safeUrl = if (institution.websiteUrl.startsWith("https://")) {
                    institution.websiteUrl.take(1000)
                } else {
                    "https://freestudy.codxraj.site"
                }
                val payload = mapOf(
                    "userId" to uid,
                    "institutionId" to safeInstId,
                    "institutionName" to institution.name.take(100).ifBlank { "Institution" },
                    "institutionDescription" to institution.description.take(300),
                    "websiteUrl" to safeUrl,
                    "customTitle" to institution.customTitle.take(100).ifBlank { institution.name.take(100) },
                    "logoUrl" to institution.logoUrl.takeIf { it.startsWith("https://") }?.take(1000),
                    "logoKey" to institution.logoKey.take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setNotificationState(
        userId: String,
        notificationId: String,
        read: Boolean,
        dismissed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/notification_states/$notificationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(notificationId.isNotBlank())
            val docRef = db.collection("users").document(uid)
                .collection("notification_states").document(notificationId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "read" to read,
                        "dismissed" to dismissed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "notificationId" to notificationId,
                        "read" to read,
                        "dismissed" to dismissed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(userId: String, notificationIds: List<String>): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            notificationIds.forEach { nid ->
                if (nid.isNotBlank()) {
                    setNotificationState(uid, nid, read = true, dismissed = false).getOrThrow()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/notification_states")
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String? = null
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        val currentUid = auth.currentUser?.uid
        if (currentUid != null && (expectedUid == null || expectedUid == currentUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
