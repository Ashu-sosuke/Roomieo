package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.SwipeDirection
import com.roomieo.app.core.model.SwipeResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SwipeRepository {
    val swipedProfileIds: StateFlow<Set<String>>
    val matchedProfiles: StateFlow<List<DiscoverProfile>>

    suspend fun recordSwipe(profile: DiscoverProfile, direction: SwipeDirection): Result<SwipeResult>
    suspend fun resetSwipes()
}

class MockSwipeRepository : SwipeRepository {

    private val _swipedProfileIds = MutableStateFlow<Set<String>>(emptySet())
    override val swipedProfileIds: StateFlow<Set<String>> = _swipedProfileIds.asStateFlow()

    private val _matchedProfiles = MutableStateFlow<List<DiscoverProfile>>(emptyList())
    override val matchedProfiles: StateFlow<List<DiscoverProfile>> = _matchedProfiles.asStateFlow()

    companion object {
        val instance: MockSwipeRepository by lazy { MockSwipeRepository() }
    }

    override suspend fun recordSwipe(
        profile: DiscoverProfile,
        direction: SwipeDirection
    ): Result<SwipeResult> {
        _swipedProfileIds.value = _swipedProfileIds.value + profile.id

        val isMatch = direction == SwipeDirection.LIKE && profile.likesCurrentUser
        if (isMatch && _matchedProfiles.value.none { it.id == profile.id }) {
            _matchedProfiles.value = listOf(profile) + _matchedProfiles.value
        }

        return Result.success(
            SwipeResult(
                profileId = profile.id,
                direction = direction,
                isMatch = isMatch,
                matchedProfile = if (isMatch) profile else null
            )
        )
    }

    override suspend fun resetSwipes() {
        _swipedProfileIds.value = emptySet()
    }
}
