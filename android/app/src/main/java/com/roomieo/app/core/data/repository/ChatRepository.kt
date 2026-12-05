package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

interface ChatRepository {
    val conversations: StateFlow<Map<String, List<ChatMessage>>>
    val typingMatchIds: StateFlow<Set<String>>

    fun getMessages(matchId: String): List<ChatMessage>
    suspend fun sendMessage(matchId: String, text: String): Result<ChatMessage>
    suspend fun simulateIncomingReply(matchId: String, senderName: String): Result<ChatMessage>
    fun deleteConversation(matchId: String)
}

class MockChatRepository(
    private val matchRepository: MatchRepository = MockMatchRepository.instance
) : ChatRepository {

    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    private val seedConversations: Map<String, List<ChatMessage>> = mapOf(
        "match-mock-03" to listOf(
            ChatMessage(
                id = "msg-k-1",
                matchId = "match-mock-03",
                text = "Hi! Saw we both work in tech and prefer a chill, clean flat.",
                isFromCurrentUser = true,
                timestamp = "10:30 AM",
                dateLabel = "Today",
                isRead = true
            ),
            ChatMessage(
                id = "msg-k-2",
                matchId = "match-mock-03",
                text = "Hey! Are you still looking around Jakhan?",
                isFromCurrentUser = false,
                timestamp = "10:42 AM",
                dateLabel = "Today",
                isRead = false
            )
        ),
        "match-mock-12" to listOf(
            ChatMessage(
                id = "msg-t-1",
                matchId = "match-mock-12",
                text = "Hi Tanya, loved your 2BHK listing near Pacific Mall! Is the room still available?",
                isFromCurrentUser = true,
                timestamp = "04:15 PM",
                dateLabel = "Yesterday",
                isRead = true
            ),
            ChatMessage(
                id = "msg-t-2",
                matchId = "match-mock-12",
                text = "Hey! Yes it is. Would you like to drop by this weekend to see the flat?",
                isFromCurrentUser = false,
                timestamp = "04:28 PM",
                dateLabel = "Yesterday",
                isRead = true
            ),
            ChatMessage(
                id = "msg-t-3",
                matchId = "match-mock-12",
                text = "Sure, Saturday afternoon works for a flat visit.",
                isFromCurrentUser = false,
                timestamp = "04:30 PM",
                dateLabel = "Yesterday",
                isRead = true
            )
        )
    )

    private val _conversations = MutableStateFlow(seedConversations)
    override val conversations: StateFlow<Map<String, List<ChatMessage>>> = _conversations.asStateFlow()

    private val _typingMatchIds = MutableStateFlow<Set<String>>(emptySet())
    override val typingMatchIds: StateFlow<Set<String>> = _typingMatchIds.asStateFlow()

    companion object {
        val instance: MockChatRepository by lazy { MockChatRepository() }
    }

    override fun getMessages(matchId: String): List<ChatMessage> {
        return _conversations.value[matchId].orEmpty()
    }

    override suspend fun sendMessage(matchId: String, text: String): Result<ChatMessage> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }

        val timeLabel = LocalTime.now().format(timeFormatter)
        val newMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            text = trimmed,
            isFromCurrentUser = true,
            timestamp = timeLabel,
            dateLabel = "Today",
            isRead = true
        )

        val currentList = _conversations.value[matchId].orEmpty()
        _conversations.value = _conversations.value + (matchId to (currentList + newMessage))
        matchRepository.updateLastMessage(matchId, trimmed, timeLabel, incrementUnread = false)

        return Result.success(newMessage)
    }

    override suspend fun simulateIncomingReply(matchId: String, senderName: String): Result<ChatMessage> {
        _typingMatchIds.value = _typingMatchIds.value + matchId
        delay(900)
        _typingMatchIds.value = _typingMatchIds.value - matchId

        val replies = listOf(
            "Sounds good! When are you planning to move in?",
            "Nice! Let's coordinate a quick call or flat visit in the app.",
            "That aligns well with my routine too. What's your budget range?",
            "Great! Feel free to ask anything about the locality or rules."
        )
        val currentList = _conversations.value[matchId].orEmpty()
        val replyText = replies[currentList.size % replies.size]
        val timeLabel = LocalTime.now().format(timeFormatter)

        val reply = ChatMessage(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            text = replyText,
            isFromCurrentUser = false,
            timestamp = timeLabel,
            dateLabel = "Today",
            isRead = true
        )

        _conversations.value = _conversations.value + (matchId to (currentList + reply))
        matchRepository.updateLastMessage(matchId, replyText, timeLabel, incrementUnread = false)

        return Result.success(reply)
    }

    override fun deleteConversation(matchId: String) {
        _conversations.value = _conversations.value - matchId
    }
}
