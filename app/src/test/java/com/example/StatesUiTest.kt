package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.firewall.FirewallSnapshot
import com.example.firewall.FirewallState
import com.example.firewall.NetworkType
import com.example.ui.components.AppTopBar
import com.example.ui.components.AppsLoadingSkeleton
import com.example.ui.home.HeroStatusCard
import com.example.ui.theme.NetGuardianTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** P2-2/P2-3: error, permission and loading states must say what to do next. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StatesUiTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun heroError_showsRealErrorMessage_andRetry() {
        var toggleCalled = false
        compose.setContent {
            NetGuardianTheme(darkTheme = true) {
                HeroStatusCard(
                    snapshot = FirewallSnapshot(
                        state = FirewallState.ERROR,
                        lastErrorMessage = "Another VPN is already active."
                    ),
                    networkType = NetworkType.WIFI,
                    appCount = 42,
                    onToggle = { toggleCalled = true }
                )
            }
        }
        compose.onNodeWithText("Protection needs attention").assertIsDisplayed()
        compose.onNodeWithText("Another VPN is already active.").assertIsDisplayed()
        compose.onNodeWithText("Try again").assertIsDisplayed()
        compose.onNodeWithTag("firewall_toggle_button").performClick()
        assertTrue(toggleCalled)
    }

    @Test
    fun heroPermissionRequired_asksForPermission() {
        compose.setContent {
            NetGuardianTheme(darkTheme = true) {
                HeroStatusCard(
                    snapshot = FirewallSnapshot(state = FirewallState.VPN_PERMISSION_REQUIRED),
                    networkType = NetworkType.WIFI,
                    appCount = 42,
                    onToggle = {}
                )
            }
        }
        compose.onNodeWithText("VPN permission needed").assertIsDisplayed()
        compose.onNodeWithText("Allow VPN permission").assertIsDisplayed()
    }

    @Test
    fun appsLoadingSkeleton_isDisplayedWithExplanation() {
        compose.setContent {
            NetGuardianTheme(darkTheme = true) {
                AppsLoadingSkeleton()
            }
        }
        compose.onNodeWithTag("apps_loading_skeleton").assertIsDisplayed()
        compose.onNodeWithText("Reading installed apps and their firewall rules.")
            .assertIsDisplayed()
    }

    @Test
    fun topBar_pausedState_isWordsNotColourAlone() {
        compose.setContent {
            NetGuardianTheme(darkTheme = true) {
                AppTopBar("Apps", FirewallState.PAUSED)
            }
        }
        compose.onNodeWithText("Apps").assertIsDisplayed()
        compose.onNodeWithText("Protection is paused").assertIsDisplayed()
    }
}
