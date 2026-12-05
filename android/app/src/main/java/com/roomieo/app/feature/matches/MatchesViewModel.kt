package com.roomieo.app.feature.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.MatchRepository
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.model.MatchItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchesUiState(
    val allMatches: List<MatchItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    private val filtered: List<MatchItem>
        get() = if (searchQuery.isBlank()) {
            allMatches
        } else {
            val q = searchQuery.trim().lowercase()
            allMatches.filter {
                it.profile.fullName.lowercase().contains(q) ||
                    it.profile.area.lowercase().contains(q) ||
                    it.profile.collegeOrWorkplace.lowercase().contains(q)
            }
        }

    val newMatches: List<MatchItem>
        get() = filtered.filter { it.lastMessage == null }

    val activeConversations: List<MatchItem>
        get() = filtered.filter { it.lastMessage != null }

    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && filtered.isEmpty()

    val totalUnreadCount: Int
        get() = allMatches.sumOf { it.unreadCount }
}

class MatchesViewModel(
    private val matchRepository: MatchRepository = MockMatchRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    init {
        observeMatches()
    }

    private fun observeMatches() {
        viewModelScope.launch {
            matchRepository.matches.collect { list ->
                _uiState.update {
                    it.copy(
                        allMatches = list,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = matchRepository.getMatches()
            result.onSuccess { list ->
                _uiState.update { it.copy(allMatches = list, isLoading = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = err.message ?: "Unable to load matches")
                }
            }
        }
    }
}
