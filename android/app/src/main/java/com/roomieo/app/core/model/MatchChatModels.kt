package com.roomieo.app.core.model

data class MatchItem(
    val id: String,
    val profile: DiscoverProfile,
    val matchedAtLabel: String,
    val lastMessage: String? = null,
    val lastMessageTime: String? = null,
    val unreadCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val matchId: String,
    val text: String,
    val isFromCurrentUser: Boolean,
    val timestamp: String,
    val dateLabel: String = "Today",
    val isRead: Boolean = true
)
