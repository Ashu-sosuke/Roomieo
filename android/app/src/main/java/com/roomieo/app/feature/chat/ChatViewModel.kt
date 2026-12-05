package com.roomieo.app.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.ChatRepository
import com.roomieo.app.core.data.repository.MatchRepository
import com.roomieo.app.core.data.repository.MockChatRepository
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.model.ChatMessage
import com.roomieo.app.core.model.MatchItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val matchItem: MatchItem? = null,
    val messages: List<ChatMessage> = emptyList(),
    val composerText: String = "",
    val isTyping: Boolean = false,
    val isLoading: Boolean = false
) {
    val canSend: Boolean
        get() = composerText.isNotBlank() && matchItem != null
}

sealed interface ChatNavigationEvent {
    data object NavigateBack : ChatNavigationEvent
}

class ChatViewModel(
    private val matchId: String,
    private val chatRepository: ChatRepository = MockChatRepository.instance,
    private val matchRepository: MatchRepository = MockMatchRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(matchItem = matchRepository.getMatchById(matchId))
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<ChatNavigationEvent>()
    val navigationEvent: SharedFlow<ChatNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        matchRepository.markConversationRead(matchId)
        observeConversation()
    }

    private fun observeConversation() {
        viewModelScope.launch {
            combine(
                chatRepository.conversations,
                chatRepository.typingMatchIds,
                matchRepository.matches
            ) { convMap, typingIds, matches ->
                Triple(
                    convMap[matchId].orEmpty(),
                    matchId in typingIds,
                    matches.firstOrNull { it.id == matchId }
                )
            }.collect { (msgs, typing, match) ->
                _uiState.update {
                    it.copy(
                        matchItem = match,
                        messages = msgs,
                        isTyping = typing
                    )
                }
            }
        }
    }

    fun onComposerTextChange(text: String) {
        _uiState.update { it.copy(composerText = text) }
    }

    fun sendMessage() {
        val current = _uiState.value
        val text = current.composerText.trim()
        val senderName = current.matchItem?.profile?.fullName ?: return
        if (text.isEmpty()) return

        _uiState.update { it.copy(composerText = "") }

        viewModelScope.launch {
            val result = chatRepository.sendMessage(matchId, text)
            if (result.isSuccess) {
                chatRepository.simulateIncomingReply(matchId, senderName)
            }
        }
    }

    fun unmatch() {
        viewModelScope.launch {
            matchRepository.unmatch(matchId)
            chatRepository.deleteConversation(matchId)
            _navigationEvent.emit(ChatNavigationEvent.NavigateBack)
        }
    }

    fun blockOrReportUser(reason: String? = null) {
        val profile = _uiState.value.matchItem?.profile ?: return
        viewModelScope.launch {
            if (reason != null) {
                MockSafetySettingsRepository.instance.addReport(profile.id, profile.fullName, reason)
            }
            matchRepository.blockAndRemove(profile.id)
            chatRepository.deleteConversation(matchId)
            _navigationEvent.emit(ChatNavigationEvent.NavigateBack)
        }
    }
}
