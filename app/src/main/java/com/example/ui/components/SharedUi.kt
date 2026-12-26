package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The one icon-disc shape used across the app (P1-3): a 16dp squircle.
 * My design decision (not in M3): 16dp is the plan's pick; it is also the
 * M3 "large" corner step, so discs sit comfortably inside large cards.
 * Interactive round buttons, status dots, app icons and the dashboard hero
 * emblem are not icon discs and keep their own shapes.
 */
val IconDiscShape = RoundedCornerShape(16.dp)

/** Soft squircle disc behind a single icon. Decorative by default. */
@Composable
fun IconDisc(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    discSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null
) {
    Surface(
        shape = IconDiscShape,
        color = containerColor,
        modifier = modifier.size(discSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** [IconDisc] for drawable-backed icons (e.g. Quick Settings tile icons). */
@Composable
fun IconDisc(
    painter: Painter,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    discSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null
) {
    Surface(
        shape = IconDiscShape,
        color = containerColor,
        modifier = modifier.size(discSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painter,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * The one status pill (P1-3): dot + words, never colour alone.
 * [compact] is the same pill at list-row scale (badges inside rows);
 * the default size is the top-bar protection pill.
 */
@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    compact: Boolean = false,
    liveRegion: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(containerColor)
            .padding(
                horizontal = if (compact) 6.dp else 10.dp,
                vertical = if (compact) 2.dp else 4.dp
            )
            .then(
                if (liveRegion) {
                    Modifier.semantics { this.liveRegion = LiveRegionMode.Polite }
                } else {
                    Modifier
                }
            )
    ) {
        if (dotColor != null) {
            Box(
                Modifier
                    .size(if (compact) 6.dp else 8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        }
        Text(
            text = text,
            style = if (compact) {
                MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.labelMedium
            },
            color = contentColor
        )
    }
}

/** The one section header style: small, bold, letterspaced, muted. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
