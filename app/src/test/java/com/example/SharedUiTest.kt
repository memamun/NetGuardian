package com.example

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.components.AppSearchField
import com.example.ui.components.IconDisc
import com.example.ui.components.InlineEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.DnsAddressField
import com.example.ui.components.isIpv4Address
import com.example.ui.theme.NetGuardianTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SharedUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun clearSearchUpdatesQuery() {
        val query = mutableStateOf("browser")
        compose.setContent { NetGuardianTheme {
            AppSearchField(query.value, { query.value = it }, "Search apps")
        } }
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.runOnIdle { assertEquals("", query.value) }
    }

    @Test fun invalidResolverIsNotSavedAndShowsInlineError() {
        var saved: String? = null
        compose.setContent { NetGuardianTheme {
            DnsAddressField("192.168.1.1", { saved = it })
        } }
        compose.onNodeWithTag("custom_dns_ip_field").performTextReplacement("999.1.1.1")
        compose.onNodeWithText("Save resolver").performClick()
        compose.onNodeWithText("Enter four numbers from 0 to 255, separated by dots.").assertExists()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithTag("custom_dns_ip_field").performTextReplacement("1.1.1.1")
        compose.onNodeWithText("Save resolver").performClick()
        compose.runOnIdle { assertEquals("1.1.1.1", saved) }
    }

    @Test fun ipv4ValidationRejectsPartialAndMalformedInput() {
        listOf("", "1.1.1", "1.1.1.256", "-1.2.3.4", "a.b.c.d", "1..2.3").forEach {
            assertFalse(it, isIpv4Address(it))
        }
        assertTrue(isIpv4Address("192.168.1.1"))
    }

    @Test fun sharedDiscPillHeaderAndEmptyStateRender() {
        compose.setContent { NetGuardianTheme {
            IconDisc(
                icon = Icons.Default.Security,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            StatusPill(
                text = "Protection is off",
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                dotColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SectionHeader("ADVANCED")
            InlineEmptyState(
                title = "No custom rules yet",
                description = "Add a domain above to block it for every app.",
                icon = Icons.Default.Security
            )
        } }
        compose.onNodeWithText("Protection is off").assertExists()
        compose.onNodeWithText("ADVANCED").assertExists()
        compose.onNodeWithText("No custom rules yet").assertExists()
    }
}
