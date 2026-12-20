package com.example.model

enum class RequestStatus {
    NONE,
    REQUEST_SENT,
    CONNECTED,
    FRIEND
}

data class OnlinePlayer(
    val id: String,
    val name: String,
    val rank: String,
    var status: RequestStatus = RequestStatus.NONE,
    var unreadMessage: String? = null
)
