package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val wallet: Double = 0.0,
    val level: Long = 1L,
    val task: Long = 1L,
    val best: Long = 0L,
    val better: Long = 0L,
    val bad: Long = 0L,
    val betterPending: Long = 0L,
    val selectedFamilyIndex: Long = 0L,
    val selectedGender: String = "Male",
    val rank: String = "Normal",
    val inventory: List<String> = listOf("Basic Cloth"),
    val equippedItems: List<String> = listOf("Basic Cloth"),
    val rewardedMissions: List<String> = emptyList(),
    val purchaseHistory: List<String> = emptyList(),
    val activeFace: String = "Natural",
    val activeCloth: String = "Basic Cloth",
    val activeVoicePack: String = "Default",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWalletTx(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val prevBalance: Double = 0.0,
    val delta: Double = 0.0,
    val newBalance: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPublicPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val rank: String = "Normal",
    val gender: String = "Male",
    val level: Long = 1L,
    val online: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFriendRequest(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val fromName: String = "",
    val toName: String = "",
    val status: String = "pending",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val recipientId: String = "",
    val senderName: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudSquadRoom(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val roomName: String = "",
    val status: String = "lobby",
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val readyUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
