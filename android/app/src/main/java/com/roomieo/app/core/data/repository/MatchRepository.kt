package com.roomieo.app.core.data.repository

import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.MatchItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface MatchRepository {
    val matches: StateFlow<List<MatchItem>>

    suspend fun getMatches(): Result<List<MatchItem>>
    fun addMatch(profile: DiscoverProfile): MatchItem
    fun getMatchById(matchId: String): MatchItem?
    fun updateLastMessage(matchId: String, message: String, timeLabel: String, incrementUnread: Boolean = false)
    fun markConversationRead(matchId: String)
    suspend fun unmatch(matchId: String): Result<Unit>
    suspend fun blockAndRemove(userId: String): Result<Unit>
}

class MockMatchRepository(
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance
) : MatchRepository {

    private val initialMatches: List<MatchItem> = buildList {
        val riya = MockDiscoverData.profiles.firstOrNull { it.fullName == "Riya" }
        val kabir = MockDiscoverData.profiles.firstOrNull { it.fullName == "Kabir" }
        val tanya = MockDiscoverData.profiles.firstOrNull { it.fullName == "Tanya" }

        if (riya != null) {
            add(
                MatchItem(
                    id = "match-${riya.id}",
                    profile = riya,
                    matchedAtLabel = "Just now",
                    lastMessage = null,
                    lastMessageTime = null,
                    unreadCount = 0
                )
            )
        }
        if (kabir != null) {
            add(
                MatchItem(
                    id = "match-${kabir.id}",
                    profile = kabir,
                    matchedAtLabel = "Yesterday",
                    lastMessage = "Hey! Are you still looking around Jakhan?",
                    lastMessageTime = "10:42 AM",
                    unreadCount = 1
                )
            )
        }
        if (tanya != null) {
            add(
                MatchItem(
                    id = "match-${tanya.id}",
                    profile = tanya,
                    matchedAtLabel = "2 days ago",
                    lastMessage = "Sure, Saturday afternoon works for a flat visit.",
                    lastMessageTime = "Yesterday",
                    unreadCount = 0
                )
            )
        }
    }

    private val _matches = MutableStateFlow(initialMatches)
    override val matches: StateFlow<List<MatchItem>> = _matches.asStateFlow()

    companion object {
        val instance: MockMatchRepository by lazy { MockMatchRepository() }
    }

    override suspend fun getMatches(): Result<List<MatchItem>> {
        val blocked = discoverRepository.blockedUserIds.value
        val active = _matches.value.filterNot { it.profile.id in blocked }
        return Result.success(active)
    }

    override fun addMatch(profile: DiscoverProfile): MatchItem {
        val existing = _matches.value.firstOrNull { it.profile.id == profile.id }
        if (existing != null) return existing

        val newItem = MatchItem(
            id = "match-${profile.id}",
            profile = profile,
            matchedAtLabel = "Just now",
            lastMessage = null,
            lastMessageTime = null,
            unreadCount = 0
        )
        _matches.value = listOf(newItem) + _matches.value
        return newItem
    }

    override fun getMatchById(matchId: String): MatchItem? {
        return _matches.value.firstOrNull { it.id == matchId }
    }

    override fun updateLastMessage(
        matchId: String,
        message: String,
        timeLabel: String,
        incrementUnread: Boolean
    ) {
        _matches.value = _matches.value.map { item ->
            if (item.id == matchId) {
                item.copy(
                    lastMessage = message,
                    lastMessageTime = timeLabel,
                    unreadCount = if (incrementUnread) item.unreadCount + 1 else item.unreadCount
                )
            } else {
                item
            }
        }
    }

    override fun markConversationRead(matchId: String) {
        _matches.value = _matches.value.map { item ->
            if (item.id == matchId) item.copy(unreadCount = 0) else item
        }
    }

    override suspend fun unmatch(matchId: String): Result<Unit> {
        _matches.value = _matches.value.filterNot { it.id == matchId }
        return Result.success(Unit)
    }

    override suspend fun blockAndRemove(userId: String): Result<Unit> {
        discoverRepository.blockOrReportUser(userId)
        _matches.value = _matches.value.filterNot { it.profile.id == userId }
        return Result.success(Unit)
    }
}
