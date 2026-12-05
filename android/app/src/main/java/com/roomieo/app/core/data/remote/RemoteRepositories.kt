package com.roomieo.app.core.data.remote

import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.ListingRepository
import com.roomieo.app.core.data.repository.MatchRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.data.repository.SwipeRepository
import com.roomieo.app.core.data.repository.VerificationRepository
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.MatchItem
import com.roomieo.app.core.model.SwipeDirection
import com.roomieo.app.core.model.SwipeResult
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.VerificationInfo
import com.roomieo.app.core.network.ApiException
import com.roomieo.app.core.network.ApiMappers
import com.roomieo.app.core.network.RoomieoApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class RemoteProfileRepository(
    private val apiClient: RoomieoApiClient
) : ProfileRepository {

    private val _currentProfile = MutableStateFlow(
        UserProfile(
            id = "pending",
            fullName = "",
            age = 22,
            gender = Gender.MALE,
            collegeOrWorkplace = "",
            occupation = "",
            locality = ""
        )
    )
    override val currentProfile: StateFlow<UserProfile> = _currentProfile.asStateFlow()

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> = runCatching {
        val payload = ApiMappers.toProfileCreateJson(profile)
        try {
            apiClient.request("POST", "/v1/profile", payload)
        } catch (e: ApiException) {
            if (e.statusCode == 409) {
                apiClient.request("PUT", "/v1/profile/me", payload)
            } else {
                throw e
            }
        }
        _currentProfile.value = profile
    }

    override suspend fun updateProfile(transform: (UserProfile) -> UserProfile): Result<UserProfile> = runCatching {
        val updated = transform(_currentProfile.value)
        val payload = ApiMappers.toProfileCreateJson(updated)
        apiClient.request("PUT", "/v1/profile/me", payload)
        _currentProfile.value = updated
        updated
    }
}

class RemoteDiscoverRepository(
    private val apiClient: RoomieoApiClient
) : DiscoverRepository {

    private val _filters = MutableStateFlow(DiscoverFilters())
    override val filters: StateFlow<DiscoverFilters> = _filters.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    override val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    private val cachedProfiles = mutableMapOf<String, DiscoverProfile>()

    override suspend fun getProfiles(filters: DiscoverFilters): Result<List<DiscoverProfile>> = runCatching {
        val params = buildList {
            if (filters.city.isNotBlank()) add("city=${filters.city}")
            if (filters.selectedAreas.size == 1) add("area=${filters.selectedAreas.first()}")
            if (filters.maxBudget < 35000) add("budget_max=${filters.maxBudget}")
            if (filters.girlsOnlyMode) add("girls_only=true")
        }.joinToString("&")

        val path = if (params.isEmpty()) "/v1/discover" else "/v1/discover?$params"
        val res = apiClient.request("GET", path)
        val items = JSONObject(res.body).optJSONArray("items") ?: JSONArray()

        buildList {
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val profileJson = item.getJSONObject("profile")
                val listingJson = item.optJSONObject("listing")
                val parsed = ApiMappers.parseDiscoverProfile(profileJson, listingJson)
                cachedProfiles[parsed.id] = parsed
                add(parsed)
            }
        }
    }

    override fun updateFilters(newFilters: DiscoverFilters) {
        _filters.value = newFilters
    }

    override fun resetFilters() {
        _filters.value = DiscoverFilters()
    }

    override fun blockOrReportUser(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
        cachedProfiles.remove(userId)
    }

    override fun unblockUser(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value - userId
    }

    override fun getProfileById(profileId: String): DiscoverProfile? = cachedProfiles[profileId]
}

class RemoteSwipeRepository(
    private val apiClient: RoomieoApiClient
) : SwipeRepository {

    private val _swipedProfileIds = MutableStateFlow<Set<String>>(emptySet())
    override val swipedProfileIds: StateFlow<Set<String>> = _swipedProfileIds.asStateFlow()

    private val _matchedProfiles = MutableStateFlow<List<DiscoverProfile>>(emptyList())
    override val matchedProfiles: StateFlow<List<DiscoverProfile>> = _matchedProfiles.asStateFlow()

    override suspend fun recordSwipe(profile: DiscoverProfile, direction: SwipeDirection): Result<SwipeResult> =
        runCatching {
            val dir = if (direction == SwipeDirection.LIKE) "like" else "skip"
            val body = JSONObject().apply {
                put("to_user", profile.id)
                put("direction", dir)
            }
            val res = apiClient.request("POST", "/v1/swipes", body)
            val json = JSONObject(res.body)
            val matched = json.optBoolean("matched", false)

            _swipedProfileIds.value = _swipedProfileIds.value + profile.id
            if (matched && _matchedProfiles.value.none { it.id == profile.id }) {
                _matchedProfiles.value = listOf(profile) + _matchedProfiles.value
            }

            SwipeResult(
                profileId = profile.id,
                direction = direction,
                isMatch = matched,
                matchedProfile = if (matched) profile else null
            )
        }

    override suspend fun resetSwipes() {
        _swipedProfileIds.value = emptySet()
    }
}

class RemoteMatchRepository(
    private val apiClient: RoomieoApiClient
) : MatchRepository {

    private val _matches = MutableStateFlow<List<MatchItem>>(emptyList())
    override val matches: StateFlow<List<MatchItem>> = _matches.asStateFlow()

    override suspend fun getMatches(): Result<List<MatchItem>> = runCatching {
        val res = apiClient.request("GET", "/v1/matches")
        val items = JSONObject(res.body).optJSONArray("items") ?: JSONArray()
        val parsed = buildList {
            for (i in 0 until items.length()) {
                add(ApiMappers.parseMatchItem(items.getJSONObject(i)))
            }
        }
        _matches.value = parsed
        parsed
    }

    override fun addMatch(profile: DiscoverProfile): MatchItem {
        val existing = _matches.value.firstOrNull { it.profile.id == profile.id }
        if (existing != null) return existing
        val item = MatchItem(id = "match-${profile.id}", profile = profile, matchedAtLabel = "Just now")
        _matches.value = listOf(item) + _matches.value
        return item
    }

    override fun getMatchById(matchId: String): MatchItem? = _matches.value.firstOrNull { it.id == matchId }

    override fun updateLastMessage(matchId: String, message: String, timeLabel: String, incrementUnread: Boolean) {
        _matches.value = _matches.value.map {
            if (it.id == matchId) it.copy(lastMessage = message, lastMessageTime = timeLabel) else it
        }
    }

    override fun markConversationRead(matchId: String) {
        _matches.value = _matches.value.map {
            if (it.id == matchId) it.copy(unreadCount = 0) else it
        }
    }

    override suspend fun unmatch(matchId: String): Result<Unit> = runCatching {
        apiClient.request("POST", "/v1/matches/$matchId/unmatch")
        _matches.value = _matches.value.filterNot { it.id == matchId }
    }

    override suspend fun blockAndRemove(userId: String): Result<Unit> = runCatching {
        apiClient.request("POST", "/v1/block", JSONObject().put("blocked_id", userId))
        _matches.value = _matches.value.filterNot { it.profile.id == userId }
    }
}

class RemoteListingRepository(
    private val apiClient: RoomieoApiClient
) : ListingRepository {

    private val _myListing = MutableStateFlow<HostListing?>(null)
    override val myListing: StateFlow<HostListing?> = _myListing.asStateFlow()

    override suspend fun saveListing(listing: HostListing): Result<HostListing> = runCatching {
        val body = ApiMappers.toListingCreateJson(listing)
        val res = if (listing.id.startsWith("listing-")) {
            apiClient.request("POST", "/v1/listings", body)
        } else {
            apiClient.request("PUT", "/v1/listings/${listing.id}", body)
        }
        val saved = ApiMappers.parseListing(JSONObject(res.body))
        _myListing.value = saved
        saved
    }

    override suspend fun deleteListing(): Result<Unit> = runCatching {
        val current = _myListing.value ?: return@runCatching
        apiClient.request("DELETE", "/v1/listings/${current.id}")
        _myListing.value = null
    }
}

class RemoteVerificationRepository(
    private val apiClient: RoomieoApiClient
) : VerificationRepository {

    private val _verificationInfo = MutableStateFlow(VerificationInfo())
    override val verificationInfo: StateFlow<VerificationInfo> = _verificationInfo.asStateFlow()

    override suspend fun submitCollegeId(institutionName: String, documentName: String): Result<VerificationInfo> =
        submit("college_id", documentPath = documentName, value = institutionName)

    override suspend fun submitWorkEmail(workEmail: String): Result<VerificationInfo> =
        submit("office_email", documentPath = null, value = workEmail)

    override suspend fun submitLinkedIn(linkedInUrl: String): Result<VerificationInfo> =
        submit("linkedin", documentPath = null, value = linkedInUrl)

    private suspend fun submit(type: String, documentPath: String?, value: String): Result<VerificationInfo> =
        runCatching {
            val body = JSONObject().apply {
                put("type", type)
                if (documentPath != null) put("document_path", documentPath)
                if (value.isNotBlank()) put("value", value)
            }
            val res = apiClient.request("POST", "/v1/verification", body)
            val parsed = ApiMappers.parseVerification(JSONObject(res.body))
            _verificationInfo.value = parsed
            parsed
        }
}
