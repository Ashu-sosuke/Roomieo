package com.roomieo.app.core.data.repository

import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReportRecord(
    val id: String,
    val targetUserId: String,
    val targetUserName: String,
    val reason: String,
    val dateLabel: String,
    val status: String = "Under Review"
)

interface SafetySettingsRepository {
    val isDarkMode: StateFlow<Boolean?>
    val notificationsEnabled: StateFlow<Boolean>
    val reportHistory: StateFlow<List<ReportRecord>>

    fun setDarkMode(enabled: Boolean?)
    fun setNotificationsEnabled(enabled: Boolean)
    fun addReport(userId: String, userName: String, reason: String)
    fun getBlockedProfiles(): List<DiscoverProfile>
    fun unblockUser(userId: String)
}

class MockSafetySettingsRepository(
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance
) : SafetySettingsRepository {

    // null = follow system, true = dark, false = light
    private val _isDarkMode = MutableStateFlow<Boolean?>(null)
    override val isDarkMode: StateFlow<Boolean?> = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    override val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _reportHistory = MutableStateFlow<List<ReportRecord>>(emptyList())
    override val reportHistory: StateFlow<List<ReportRecord>> = _reportHistory.asStateFlow()

    companion object {
        val instance: MockSafetySettingsRepository by lazy { MockSafetySettingsRepository() }
    }

    override fun setDarkMode(enabled: Boolean?) {
        _isDarkMode.value = enabled
    }

    override fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
    }

    override fun addReport(userId: String, userName: String, reason: String) {
        val record = ReportRecord(
            id = "rep-${_reportHistory.value.size + 1}",
            targetUserId = userId,
            targetUserName = userName,
            reason = reason,
            dateLabel = "Today"
        )
        _reportHistory.value = listOf(record) + _reportHistory.value
    }

    override fun getBlockedProfiles(): List<DiscoverProfile> {
        val blockedIds = discoverRepository.blockedUserIds.value
        return MockDiscoverData.profiles.filter { it.id in blockedIds }
    }

    override fun unblockUser(userId: String) {
        discoverRepository.unblockUser(userId)
    }
}
