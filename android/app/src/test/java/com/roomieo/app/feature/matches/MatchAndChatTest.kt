package com.roomieo.app.feature.matches

import com.roomieo.app.core.data.repository.MockChatRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverFilters
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MatchAndChatTest {

    private lateinit var discoverRepository: MockDiscoverRepository
    private lateinit var matchRepository: MockMatchRepository
    private lateinit var chatRepository: MockChatRepository

    @Before
    fun setup() {
        discoverRepository = MockDiscoverRepository()
        matchRepository = MockMatchRepository(discoverRepository)
        chatRepository = MockChatRepository(matchRepository)
    }

    @Test
    fun matches_preSeededContainsNewMatchAndActiveConversations() {
        val state = MatchesUiState(allMatches = matchRepository.matches.value)
        assertTrue("Should have at least 1 new match", state.newMatches.isNotEmpty())
        assertTrue("Should have active conversations", state.activeConversations.isNotEmpty())
    }

    @Test
    fun matches_searchFiltersByNameAndArea() {
        val state = MatchesUiState(
            allMatches = matchRepository.matches.value,
            searchQuery = "Kabir"
        )
        assertEquals(1, state.activeConversations.size)
        assertEquals("Kabir", state.activeConversations.first().profile.fullName)

        val areaState = MatchesUiState(
            allMatches = matchRepository.matches.value,
            searchQuery = "Rajpur Road"
        )
        assertTrue(areaState.newMatches.any { it.profile.area == "Rajpur Road" } ||
            areaState.activeConversations.any { it.profile.area == "Rajpur Road" })
    }

    @Test
    fun addMatch_addsToMatchesWithoutDuplicates() {
        val initialCount = matchRepository.matches.value.size
        val aarav = MockDiscoverData.profiles.first { it.fullName == "Aarav" }

        val added = matchRepository.addMatch(aarav)
        assertEquals(initialCount + 1, matchRepository.matches.value.size)

        // Adding same profile again should not duplicate
        val duplicate = matchRepository.addMatch(aarav)
        assertEquals(added.id, duplicate.id)
        assertEquals(initialCount + 1, matchRepository.matches.value.size)
    }

    @Test
    fun chat_sendMessage_addsToConversationAndUpdatesLastMessage() = runBlocking {
        val riyaMatch = matchRepository.matches.value.first { it.profile.fullName == "Riya" }
        val result = chatRepository.sendMessage(riyaMatch.id, "Hi Riya! Loved your sunlit 2BHK.")

        assertTrue(result.isSuccess)
        val messages = chatRepository.getMessages(riyaMatch.id)
        assertEquals(1, messages.size)
        assertEquals("Hi Riya! Loved your sunlit 2BHK.", messages.first().text)
        assertTrue(messages.first().isFromCurrentUser)

        val updatedMatch = matchRepository.getMatchById(riyaMatch.id)
        assertEquals("Hi Riya! Loved your sunlit 2BHK.", updatedMatch?.lastMessage)
    }

    @Test
    fun chat_emptyMessage_isRejected() = runBlocking {
        val match = matchRepository.matches.value.first()
        val result = chatRepository.sendMessage(match.id, "   ")
        assertTrue(result.isFailure)
    }

    @Test
    fun unmatch_removesMatchAndDeletesConversation() = runBlocking {
        val kabirMatch = matchRepository.matches.value.first { it.profile.fullName == "Kabir" }
        matchRepository.unmatch(kabirMatch.id)
        chatRepository.deleteConversation(kabirMatch.id)

        assertFalse(matchRepository.matches.value.any { it.id == kabirMatch.id })
        assertTrue(chatRepository.getMessages(kabirMatch.id).isEmpty())
    }

    @Test
    fun blockUser_removesFromBothMatchesAndDiscover() = runBlocking {
        val tanyaMatch = matchRepository.matches.value.first { it.profile.fullName == "Tanya" }
        matchRepository.blockAndRemove(tanyaMatch.profile.id)

        assertFalse(matchRepository.matches.value.any { it.profile.id == tanyaMatch.profile.id })
        val discoverProfiles = discoverRepository.getProfiles(DiscoverFilters()).getOrThrow()
        assertFalse(discoverProfiles.any { it.id == tanyaMatch.profile.id })
    }
}
