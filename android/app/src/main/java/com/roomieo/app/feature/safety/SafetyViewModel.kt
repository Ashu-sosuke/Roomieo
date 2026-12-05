package com.roomieo.app.feature.safety

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.data.repository.ReportRecord
import com.roomieo.app.core.data.repository.SafetySettingsRepository
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SafetyUiState(
    val blockedUsers: List<DiscoverProfile> = emptyList(),
    val reportHistory: List<ReportRecord> = emptyList()
)

class SafetyViewModel(
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance,
    private val safetySettingsRepository: SafetySettingsRepository = MockSafetySettingsRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(SafetyUiState())
    val uiState: StateFlow<SafetyUiState> = _uiState.asStateFlow()

    init {
        observeSafety()
    }

    private fun observeSafety() {
        viewModelScope.launch {
            combine(
                discoverRepository.blockedUserIds,
                safetySettingsRepository.reportHistory
            ) { blockedIds, reports ->
                val blockedProfiles = MockDiscoverData.profiles.filter { it.id in blockedIds }
                SafetyUiState(
                    blockedUsers = blockedProfiles,
                    reportHistory = reports
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun unblockUser(userId: String) {
        safetySettingsRepository.unblockUser(userId)
    }
}
