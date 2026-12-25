package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.firewall.FirewallState
import com.example.ui.theme.netGuardian

/**
 * Quiet premium top bar: large screen title, protection state as a small
 * status pill (dot + words, never colour alone). Same state on every screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, state: FirewallState, modifier: Modifier = Modifier) {
    val status = stringResource(when (state) {
        FirewallState.RUNNING -> R.string.protection_running
        FirewallState.STARTING -> R.string.protection_starting
        FirewallState.PAUSED -> R.string.protection_paused
        FirewallState.ERROR -> R.string.protection_error
        FirewallState.VPN_PERMISSION_REQUIRED -> R.string.protection_setup
        FirewallState.STOPPED -> R.string.protection_stopped
    })
    val colors = MaterialTheme.netGuardian
    val (dotColor, pillColor, pillText) = when (state) {
        FirewallState.RUNNING -> Triple(colors.success, colors.successContainer, colors.onSuccessContainer)
        FirewallState.ERROR -> Triple(colors.blocked, colors.blockedContainer, colors.onBlockedContainer)
        FirewallState.PAUSED, FirewallState.VPN_PERMISSION_REQUIRED ->
            Triple(colors.warning, colors.warningContainer, colors.onWarningContainer)
        else -> Triple(colors.textMuted, colors.neutralContainer, colors.onNeutralContainer)
    }
    TopAppBar(
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.size(4.dp))
                StatusPill(
                    text = status,
                    containerColor = pillColor,
                    contentColor = pillText,
                    dotColor = dotColor,
                    liveRegion = true
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = modifier
    )
}
