package com.example.firebase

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

class KarmaCloudRepository(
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
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    private fun sanitizeName(raw: String, fallback: String = "Player"): String {
        val trimmed = raw.trim().take(40)
        return if (trimmed.isEmpty()) fallback else trimmed
    }

    // ---- User Progress (users/{uid}) ----

    suspend fun loadUserProgress(userId: String): Result<CloudUserProgress?> {
        val path = "users/$userId"
        return try {
            val snap = db.collection("users").document(userId).get().await()
            val progress = snap.toObject(
                CloudUserProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(progress)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertUserProgress(
        displayName: String,
        wallet: Double,
        level: Int,
        task: Int,
        best: Int,
        better: Int,
        bad: Int,
        betterPending: Int,
        selectedFamilyIndex: Int,
        selectedGender: String,
        rank: String,
        inventory: List<String>,
        equippedItems: List<String>,
        rewardedMissions: List<String>,
        purchaseHistory: List<String>,
        activeFace: String,
        activeCloth: String,
        activeVoicePack: String
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            val safeRank = if (rank in listOf("Normal", "GARNET", "AMETHY")) rank else "Normal"
            val safeGender = if (selectedGender in listOf("Male", "Female")) selectedGender else "Male"

            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to sanitizeName(displayName),
                    "wallet" to wallet.coerceIn(0.0, 100000.0),
                    "level" to level.coerceIn(1, 10),
                    "task" to task.coerceIn(1, 10),
                    "best" to best.coerceAtLeast(0),
                    "better" to better.coerceAtLeast(0),
                    "bad" to bad.coerceAtLeast(0),
                    "betterPending" to betterPending.coerceIn(0, 5),
                    "selectedFamilyIndex" to selectedFamilyIndex.coerceIn(0, 9),
                    "selectedGender" to safeGender,
                    "rank" to safeRank,
                    "inventory" to inventory.take(60),
                    "equippedItems" to equippedItems.take(60),
                    "rewardedMissions" to rewardedMissions.take(150),
                    "purchaseHistory" to purchaseHistory.take(60),
                    "activeFace" to activeFace.take(40),
                    "activeCloth" to activeCloth.take(40),
                    "activeVoicePack" to activeVoicePack.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to sanitizeName(displayName),
                    "wallet" to wallet.coerceIn(0.0, 100000.0),
                    "level" to level.coerceIn(1, 10),
                    "task" to task.coerceIn(1, 10),
                    "best" to best.coerceAtLeast(0),
                    "better" to better.coerceAtLeast(0),
                    "bad" to bad.coerceAtLeast(0),
                    "betterPending" to betterPending.coerceIn(0, 5),
                    "selectedFamilyIndex" to selectedFamilyIndex.coerceIn(0, 9),
                    "selectedGender" to safeGender,
                    "rank" to safeRank,
                    "inventory" to inventory.take(60),
                    "equippedItems" to equippedItems.take(60),
                    "rewardedMissions" to rewardedMissions.take(150),
                    "purchaseHistory" to purchaseHistory.take(60),
                    "activeFace" to activeFace.take(40),
                    "activeCloth" to activeCloth.take(40),
                    "activeVoicePack" to activeVoicePack.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordWalletTransaction(
        txId: String,
        label: String,
        prevBalance: Double,
        delta: Double,
        newBalance: Double
    ): Result<Unit> {
        var path = "users/unknown/transactions/$txId"
        return try {
            val uid = requireUserId()
            val safeTxId = txId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val docRef = db.collection("users").document(uid)
                .collection("transactions").document(safeTxId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "label" to label.trim().take(80).ifEmpty { "Reward" },
                    "prevBalance" to prevBalance.coerceAtLeast(0.0),
                    "delta" to delta.coerceIn(0.0, 50.0),
                    "newBalance" to newBalance.coerceAtLeast(0.0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- Public Player Directory (players/{uid}) ----

    suspend fun publishPresence(
        name: String,
        rank: String,
        gender: String,
        level: Int,
        online: Boolean
    ): Result<Unit> {
        var path = "players/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("players").document(uid)
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to sanitizeName(name),
                "rank" to if (rank in listOf("Normal", "GARNET", "AMETHY")) rank else "Normal",
                "gender" to if (gender in listOf("Male", "Female")) gender else "Male",
                "level" to level.coerceIn(1, 10),
                "online" to online,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeOnlinePlayers(): Flow<List<CloudPublicPlayer>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("players")
                .whereEqualTo("online", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPublicPlayer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "players")
                    }
                    throw error
                }
        )
    }

    // ---- Friend Requests (friend_requests/{id}) ----

    fun observeFriendRequests(): Flow<List<CloudFriendRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("friend_requests")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudFriendRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "friend_requests")
                    }
                    throw error
                }
        )
    }

    suspend fun sendFriendRequest(
        toUid: String,
        fromName: String,
        toName: String
    ): Result<Unit> {
        var path = "friend_requests"
        return try {
            val uid = requireUserId()
            require(toUid != uid) { "Cannot add yourself as friend." }
            val pairId = listOf(uid, toUid).sorted().joinToString("_")
            val docRef = db.collection("friend_requests").document(pairId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf("status" to "pending", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "fromUid" to uid,
                        "toUid" to toUid,
                        "fromName" to sanitizeName(fromName),
                        "toName" to sanitizeName(toName),
                        "status" to "pending",
                        "memberUids" to listOf(uid, toUid),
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

    suspend fun updateFriendRequestStatus(requestId: String, status: String): Result<Unit> {
        val path = "friend_requests/$requestId"
        return try {
            requireUserId()
            require(status in listOf("pending", "accepted", "rejected", "blocked"))
            db.collection("friend_requests").document(requestId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Direct Messages (messages/{id}) ----

    fun observeMessages(): Flow<List<CloudChatMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "messages")
                    }
                    throw error
                }
        )
    }

    suspend fun sendDirectMessage(
        recipientUid: String,
        senderName: String,
        text: String
    ): Result<Unit> {
        var path = "messages"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(300)
            require(clean.isNotEmpty()) { "Message cannot be empty" }
            val docRef = db.collection("messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderId" to uid,
                    "recipientId" to recipientUid,
                    "senderName" to sanitizeName(senderName),
                    "text" to clean,
                    "memberUids" to listOf(uid, recipientUid),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- Multiplayer Squad Rooms (rooms/{roomId}) ----

    fun observeLobbyRooms(): Flow<List<CloudSquadRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("status", "lobby")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudSquadRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "rooms")
                    }
                    throw error
                }
        )
    }

    suspend fun createSquadRoom(roomName: String, hostName: String): Result<String> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rooms").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "hostUid" to uid,
                    "roomName" to roomName.trim().take(50).ifEmpty { "Karma Squad" },
                    "status" to "lobby",
                    "memberUids" to listOf(uid),
                    "memberNames" to listOf(sanitizeName(hostName)),
                    "readyUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinSquadRoom(room: CloudSquadRoom, playerName: String): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            if (room.memberUids.contains(uid)) return Result.success(Unit)
            require(room.memberUids.size < 4) { "Room is full (4/4)" }
            db.collection("rooms").document(room.id)
                .update(
                    mapOf(
                        "memberUids" to (room.memberUids + uid).distinct().take(4),
                        "memberNames" to (room.memberNames + sanitizeName(playerName)).take(4),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markRoomPlayerReady(room: CloudSquadRoom): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val updatedReady = (room.readyUids + uid).distinct().take(4)
            db.collection("rooms").document(room.id)
                .update(
                    mapOf(
                        "readyUids" to updatedReady,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
