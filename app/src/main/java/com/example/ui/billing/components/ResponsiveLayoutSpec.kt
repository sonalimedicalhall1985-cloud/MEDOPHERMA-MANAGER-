package com.example.ui.billing.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSonaliColors

enum class ScreenWidthBand {
    NARROW,   // < 360.dp (compact budget phones / split screen)
    COMPACT,  // 360.dp .. 599.dp (standard portrait phones)
    EXPANDED, // >= 600.dp (landscape phones, foldables, tablets)
}

fun widthBandFor(maxWidth: Dp): ScreenWidthBand = when {
    maxWidth < 360.dp -> ScreenWidthBand.NARROW
    maxWidth < 600.dp -> ScreenWidthBand.COMPACT
    else -> ScreenWidthBand.EXPANDED
}

@Composable
fun DarkModeToggleButton(
    isDarkTheme: Boolean,
    contentDescription: String,
    testTagName: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val containerColor by animateColorAsState(
        targetValue = if (isDarkTheme) {
            extendedColors.pillBackground
        } else {
            extendedColors.warningAccent.copy(alpha = 0.14f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "DarkModePillBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isDarkTheme) {
            extendedColors.warningAccent
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 180),
        label = "DarkModeIconTint",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(50))
            .semantics {
                this.contentDescription = contentDescription
                this.toggleableState = ToggleableState(isDarkTheme)
            }
            .clickable(
                role = Role.Switch,
                onClickLabel = contentDescription,
                onClick = onToggle,
            )
            .testTag(testTagName),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = containerColor,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
