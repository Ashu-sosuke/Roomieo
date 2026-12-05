package com.roomieo.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoNavDestination
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoDarkText
import com.roomieo.app.core.designsystem.theme.RoomieoLightBackground
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTest {

    @Test
    fun brandColors_matchDesignTokens() {
        assertEquals("Primary Purple must match brand token #5B21B6", Color(0xFF5B21B6), RoomieoPurplePrimary)
        assertEquals("Accent Coral must match brand token #FF7A59", Color(0xFFFF7A59), RoomieoCoralAccent)
        assertEquals("Light Background must match brand token #F8F7FF", Color(0xFFF8F7FF), RoomieoLightBackground)
        assertEquals("Dark Text must match brand token #1F1B3A", Color(0xFF1F1B3A), RoomieoDarkText)
    }

    @Test
    fun spacing_adheresToTouchTargetsAndShapes() {
        val spacing = RoomieoSpacing()
        assertTrue("Minimum touch target must be at least 48dp", spacing.minTouchTarget >= 48.dp)
        assertTrue("Button height must be at least 48dp", spacing.buttonHeight >= 48.dp)
        assertEquals("Card corner radius must be approximately 24dp", 24.dp, spacing.cardCornerRadius)
        assertEquals("Bottom sheet top radius must be 28dp", 28.dp, spacing.bottomSheetTopRadius)
        assertEquals("Input corner radius must be 18dp", 18.dp, spacing.inputCornerRadius)
    }

    @Test
    fun navigationDestinations_hasFourCoreTabs() {
        val destinations = RoomieoNavDestination.entries
        assertEquals("Main app navigation must have exactly 4 tabs", 4, destinations.size)
        assertEquals("Tab 1 must be Discover", RoomieoNavDestination.Discover, destinations[0])
        assertEquals("Tab 2 must be Matches", RoomieoNavDestination.Matches, destinations[1])
        assertEquals("Tab 3 must be Chats", RoomieoNavDestination.Chats, destinations[2])
        assertEquals("Tab 4 must be Profile", RoomieoNavDestination.Profile, destinations[3])
    }

    @Test
    fun verifiedBadgeSizes_followHierarchy() {
        assertTrue("Small badge icon must be smaller than Medium", VerifiedBadgeSize.Small.iconSize < VerifiedBadgeSize.Medium.iconSize)
        assertTrue("Medium badge icon must be smaller than Large", VerifiedBadgeSize.Medium.iconSize < VerifiedBadgeSize.Large.iconSize)
    }
}
