package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.firewall.FirewallState
import com.example.ui.theme.M3Motion
import com.example.ui.theme.netGuardian

/**
 * Quiet premium top bar: large screen title, protection state as a small
 * status pill (dot + words, never colour alone). Same state on every screen.
 *
 * Deliberately not a Material3 TopAppBar: that container is fixed-height, so
 * the title + pill stack clipped at large font scales. This header grows
 * with the text instead. Pill colours cross-fade (effects spring) when the
 * protection state changes, matching the dashboard hero.
 */
@Composable
fun AppTopBar(title: String, state: FirewallState, modifier: Modifier = Modifier, showStatusPill: Boolean = true) {
    val status = stringResource(when (state) {
        FirewallState.RUNNING -> R.string.protection_running
        FirewallState.STARTING -> R.string.protection_starting
        FirewallState.PAUSED -> R.string.protection_paused
        FirewallState.ERROR -> R.string.protection_error
        FirewallState.VPN_PERMISSION_REQUIRED -> R.string.protection_setup
        FirewallState.STOPPED -> R.string.protection_stopped
    })
    val colors = MaterialTheme.netGuardian
    val (dotTarget, pillTarget, pillTextTarget) = when (state) {
        FirewallState.RUNNING -> Triple(colors.success, colors.successContainer, colors.onSuccessContainer)
        FirewallState.ERROR -> Triple(colors.blocked, colors.blockedContainer, colors.onBlockedContainer)
        FirewallState.PAUSED, FirewallState.VPN_PERMISSION_REQUIRED ->
            Triple(colors.warning, colors.warningContainer, colors.onWarningContainer)
        else -> Triple(colors.textMuted, colors.neutralContainer, colors.onNeutralContainer)
    }
    val dotColor by animateColorAsState(dotTarget, M3Motion.effectsMedium(), label = "statusDot")
    val pillColor by animateColorAsState(pillTarget, M3Motion.effectsMedium(), label = "statusPill")
    val pillText by animateColorAsState(pillTextTarget, M3Motion.effectsMedium(), label = "statusPillText")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        if (showStatusPill) {
            Spacer(Modifier.size(6.dp))
            StatusPill(
                text = status,
                containerColor = pillColor,
                contentColor = pillText,
                dotColor = dotColor,
                liveRegion = true
            )
        }
    }
}
