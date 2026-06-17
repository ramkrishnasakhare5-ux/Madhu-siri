package com.madhusiri.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import com.madhusiri.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.*

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ─── Collections ─────────────────────────────────────────────────────────
    private val usersCol    = db.collection("users")
    private val hivesCol    = db.collection("hives")
    private val alertsCol   = db.collection("spray_alerts")
    private val logsCol     = db.collection("hive_health_logs")

    val currentUserId get() = auth.currentUser?.uid
    val isLoggedIn    get() = auth.currentUser != null

    // ─── Auth ─────────────────────────────────────────────────────────────────

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        updateFcmToken()
    }

    suspend fun register(
        email: String, password: String,
        name: String, phone: String,
        role: UserRole, village: String
    ): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user!!.uid
        val token = getFcmToken()
        val user = User(uid = uid, name = name, phone = phone, role = role,
            village = village, fcmToken = token)
        usersCol.document(uid).set(user).await()
    }

    suspend fun logout() {
        auth.signOut()
    }

    suspend fun getCurrentUser(): User? {
        val uid = currentUserId ?: return null
        return usersCol.document(uid).get().await().toObject(User::class.java)
    }

    private suspend fun getFcmToken(): String = runCatching {
        FirebaseMessaging.getInstance().token.await()
    }.getOrDefault("")

    private suspend fun updateFcmToken() {
        val uid = currentUserId ?: return
        val token = getFcmToken()
        if (token.isNotEmpty()) {
            usersCol.document(uid).update("fcmToken", token).await()
        }
    }

    // ─── Hives ────────────────────────────────────────────────────────────────

    fun getHivesFlow(): Flow<List<Hive>> = callbackFlow {
        val listener = hivesCol
            .addSnapshotListener { snap, _ ->
                val hives = snap?.documents?.mapNotNull { it.toObject(Hive::class.java) } ?: emptyList()
                trySend(hives)
            }
        awaitClose { listener.remove() }
    }

    fun getAllHivesFlow(): Flow<List<Hive>> = callbackFlow {
        val listener = hivesCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val hives = snap?.documents?.mapNotNull { it.toObject(Hive::class.java) } ?: emptyList()
                trySend(hives)
            }
        awaitClose { listener.remove() }
    }

    fun getMyHivesFlow(): Flow<List<Hive>> = callbackFlow {
        val uid = currentUserId
        if (uid == null) { trySend(emptyList()); close(); return@callbackFlow }
        val listener = hivesCol
            .whereEqualTo("ownerId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val hives = snap?.documents?.mapNotNull { it.toObject(Hive::class.java) } ?: emptyList()
                trySend(hives)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getHive(hiveId: String): Hive? =
        hivesCol.document(hiveId).get().await().toObject(Hive::class.java)

    suspend fun addHive(hive: Hive): Result<String> = runCatching {
        val ref = hivesCol.document()
        hivesCol.document(ref.id).set(hive.copy(id = ref.id)).await()
        ref.id
    }

    suspend fun updateHive(hive: Hive): Result<Unit> = runCatching {
        hivesCol.document(hive.id).set(hive).await()
    }

    suspend fun deleteHive(hiveId: String): Result<Unit> = runCatching {
        hivesCol.document(hiveId).delete().await()
    }

    // ─── Spray Alerts ─────────────────────────────────────────────────────────

    fun getActiveAlertsFlow(): Flow<List<SprayAlert>> = callbackFlow {
        val listener = alertsCol
            .whereEqualTo("status", AlertStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val alerts = snap?.documents?.mapNotNull { it.toObject(SprayAlert::class.java) } ?: emptyList()
                trySend(alerts)
            }
        awaitClose { listener.remove() }
    }

    fun getAllAlertsFlow(): Flow<List<SprayAlert>> = callbackFlow {
        val listener = alertsCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, _ ->
                val alerts = snap?.documents?.mapNotNull { it.toObject(SprayAlert::class.java) } ?: emptyList()
                trySend(alerts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createSprayAlert(alert: SprayAlert): Result<Unit> = runCatching {
        val ref = alertsCol.document()
        alertsCol.document(ref.id).set(alert.copy(id = ref.id)).await()
    }

    suspend fun cancelAlert(alertId: String): Result<Unit> = runCatching {
        alertsCol.document(alertId).update("status", AlertStatus.CANCELLED.name).await()
    }

    // ─── Hive Health Logs ─────────────────────────────────────────────────────

    fun getHealthLogsFlow(hiveId: String): Flow<List<HiveHealthLog>> = callbackFlow {
        val listener = logsCol
            .whereEqualTo("hiveId", hiveId)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val logs = snap?.documents?.mapNotNull { it.toObject(HiveHealthLog::class.java) } ?: emptyList()
                trySend(logs)
            }
        awaitClose { listener.remove() }
    }

    fun getMyHealthLogsFlow(): Flow<List<HiveHealthLog>> = callbackFlow {
        val uid = currentUserId
        if (uid == null) { trySend(emptyList()); close(); return@callbackFlow }
        val listener = logsCol
            .whereEqualTo("ownerId", uid)
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, _ ->
                val logs = snap?.documents?.mapNotNull { it.toObject(HiveHealthLog::class.java) } ?: emptyList()
                trySend(logs)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addHealthLog(log: HiveHealthLog): Result<Unit> = runCatching {
        val ref = logsCol.document()
        logsCol.document(ref.id).set(log.copy(id = ref.id)).await()
    }

    // ─── Geo Utils ────────────────────────────────────────────────────────────

    fun distanceKm(p1: GeoPoint, p2: GeoPoint): Double {
        val R = 6371.0
        val dLat = Math.toRadians(p2.latitude - p1.latitude)
        val dLon = Math.toRadians(p2.longitude - p1.longitude)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(p1.latitude)) * cos(Math.toRadians(p2.latitude)) *
                sin(dLon / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    suspend fun getBeekeepersNearLocation(location: GeoPoint, radiusKm: Double): List<User> {
        val allBeekeepers = usersCol
            .whereEqualTo("role", UserRole.BEEKEEPER.name)
            .get().await()
            .documents.mapNotNull { it.toObject(User::class.java) }

        val nearbyHives = hivesCol.get().await()
            .documents.mapNotNull { it.toObject(Hive::class.java) }
            .filter { distanceKm(it.location, location) <= radiusKm }

        val nearbyOwnerIds = nearbyHives.map { it.ownerId }.toSet()
        return allBeekeepers.filter { it.uid in nearbyOwnerIds }
    }
}
