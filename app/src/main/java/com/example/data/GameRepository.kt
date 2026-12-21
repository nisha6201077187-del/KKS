package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ConvoyPosition
import com.example.model.ConvoyRoom
import com.example.model.HornType
import com.example.model.TimeMode
import com.example.model.UserProfile
import com.example.model.WeatherMode
import com.google.firebase.Firebase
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
import kotlin.random.Random

class GameRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun currentUserIdOrNull(): String? = auth.currentUser?.uid

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(defaultDisplayName: String?): Result<UserProfile> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) return Result.success(existing)
            }
            val safeName = defaultDisplayName
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.take(50) ?: "Karan Singh"
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "driverAvatar" to "boy",
                "coins" to 3000L,
                "totalKm" to 0L,
                "passengersServed" to 0L,
                "selectedVehicleId" to "bus_surya",
                "selectedHorn" to HornType.AIR_HORN.name,
                "lightsEnabled" to listOf("headlights", "roof_bar", "side_garland", "destination_led"),
                "decorEnabled" to listOf("marigold", "karan_livery", "brass_crest"),
                "unlockedVehicleIds" to listOf("bus_surya", "car_karan", "tractor_kisan"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = safeName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val safeFields = fields.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(safeFields).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeOpenConvoys(): Flow<List<ConvoyRoom>> = flow {
        val uid = requireUserId()
        val path = "convoys"
        emitAll(
            db.collection("convoys")
                .whereEqualTo("status", "open")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ConvoyRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createConvoy(
        hostName: String,
        routeCode: String,
        weatherMode: WeatherMode,
        timeMode: TimeMode,
        maxPlayers: Long = 6L
    ): Result<ConvoyRoom> {
        var docPath = "convoys"
        return try {
            val uid = requireUserId()
            val safeHostName = hostName.trim().ifEmpty { "Karan Singh" }.take(50)
            val codeChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val roomCode = buildString {
                repeat(6) { append(codeChars[Random.nextInt(codeChars.length)]) }
            }
            val docRef = db.collection("convoys").document()
            docPath = docRef.path
            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to safeHostName,
                "roomCode" to roomCode,
                "routeCode" to routeCode.take(12),
                "weatherMode" to weatherMode.name,
                "timeMode" to timeMode.name,
                "status" to "open",
                "memberUids" to listOf(uid),
                "maxPlayers" to maxPlayers.coerceIn(2L, 8L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                ConvoyRoom(
                    id = docRef.id,
                    hostUid = uid,
                    hostName = safeHostName,
                    roomCode = roomCode,
                    routeCode = routeCode,
                    weatherMode = weatherMode.name,
                    timeMode = timeMode.name,
                    status = "open",
                    memberUids = listOf(uid),
                    maxPlayers = maxPlayers.coerceIn(2L, 8L)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinConvoy(convoy: ConvoyRoom): Result<ConvoyRoom> {
        var docPath = "convoys/${convoy.id}"
        return try {
            val uid = requireUserId()
            if (uid in convoy.memberUids) return Result.success(convoy)
            if (convoy.memberUids.size >= convoy.maxPlayers.toInt()) {
                return Result.failure(IllegalStateException("Convoy is full"))
            }
            val updatedMembers = convoy.memberUids + uid
            db.collection("convoys").document(convoy.id)
                .update(
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(convoy.copy(memberUids = updatedMembers))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun leaveConvoy(convoy: ConvoyRoom): Result<Unit> {
        var docPath = "convoys/${convoy.id}"
        return try {
            val uid = requireUserId()
            // Remove own telemetry first
            try {
                db.collection("convoys").document(convoy.id)
                    .collection("positions").document(uid)
                    .delete().await()
            } catch (_: Exception) {
                // Ignore if no telemetry doc was written yet
            }
            if (uid == convoy.hostUid) {
                db.collection("convoys").document(convoy.id)
                    .update(
                        mapOf(
                            "status" to "closed",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } else if (uid in convoy.memberUids) {
                val updatedMembers = convoy.memberUids.filter { it != uid }
                if (updatedMembers.isNotEmpty()) {
                    db.collection("convoys").document(convoy.id)
                        .update(
                            mapOf(
                                "memberUids" to updatedMembers,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeConvoyPositions(convoyId: String): Flow<List<ConvoyPosition>> = flow {
        val uid = requireUserId()
        val path = "convoys/$convoyId/positions"
        emitAll(
            db.collection("convoys").document(convoyId)
                .collection("positions")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ConvoyPosition::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun publishPosition(
        convoyId: String,
        memberUids: List<String>,
        displayName: String,
        driverAvatar: String,
        vehicleId: String,
        routeCode: String,
        distanceMeters: Double,
        lanePosition: Double,
        speedKmh: Double,
        honking: Boolean,
        lightsOn: Boolean
    ): Result<Unit> {
        var docPath = "convoys/$convoyId/positions/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "convoys/$convoyId/positions/$uid"
            val effectiveMembers = (memberUids + uid).distinct().take(8)
            val payload = mapOf(
                "playerId" to uid,
                "displayName" to displayName.trim().ifEmpty { "Karan Singh" }.take(50),
                "driverAvatar" to if (driverAvatar == "girl") "girl" else "boy",
                "vehicleId" to vehicleId.take(40),
                "routeCode" to routeCode.take(12),
                "distanceMeters" to distanceMeters.coerceIn(0.0, 1000000.0),
                "lanePosition" to lanePosition.coerceIn(-1.5, 1.5),
                "speedKmh" to speedKmh.coerceIn(0.0, 260.0),
                "honking" to honking,
                "lightsOn" to lightsOn,
                "memberUids" to effectiveMembers,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("convoys").document(convoyId)
                .collection("positions").document(uid)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
