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
            searchQuery = "Clement Town"
        )
        assertTrue(areaState.newMatches.any { it.profile.area == "Clement Town" } ||
            areaState.activeConversations.any { it.profile.area == "Clement Town" })
    }

    @Test
    fun addMatch_addsToMatchesWithoutDuplicates() {
        val initialCount = matchRepository.matches.value.size
        val aditya = MockDiscoverData.profiles.first { it.fullName == "Aditya" }

        val added = matchRepository.addMatch(aditya)
        assertEquals(initialCount + 1, matchRepository.matches.value.size)

        // Adding same profile again should not duplicate
        val duplicate = matchRepository.addMatch(aditya)
        assertEquals(added.id, duplicate.id)
        assertEquals(initialCount + 1, matchRepository.matches.value.size)
    }

    @Test
    fun chat_sendMessage_addsToConversationAndUpdatesLastMessage() = runBlocking {
        val aaravMatch = matchRepository.matches.value.first { it.profile.fullName == "Aarav" }
        val result = chatRepository.sendMessage(aaravMatch.id, "Hi Aarav! Loved your 2BHK in Clement Town.")

        assertTrue(result.isSuccess)
        val messages = chatRepository.getMessages(aaravMatch.id)
        assertEquals(1, messages.size)
        assertEquals("Hi Aarav! Loved your 2BHK in Clement Town.", messages.first().text)
        assertTrue(messages.first().isFromCurrentUser)

        val updatedMatch = matchRepository.getMatchById(aaravMatch.id)
        assertEquals("Hi Aarav! Loved your 2BHK in Clement Town.", updatedMatch?.lastMessage)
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
        val siddharthMatch = matchRepository.matches.value.first { it.profile.fullName == "Siddharth" }
        matchRepository.blockAndRemove(siddharthMatch.profile.id)

        assertFalse(matchRepository.matches.value.any { it.profile.id == siddharthMatch.profile.id })
        val discoverProfiles = discoverRepository.getProfiles(DiscoverFilters()).getOrThrow()
        assertFalse(discoverProfiles.any { it.id == siddharthMatch.profile.id })
    }
}
