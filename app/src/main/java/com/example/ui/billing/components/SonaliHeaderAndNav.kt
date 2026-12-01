package com.example.ui.billing.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.MainDestination
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun SonaliBrandHeader(
    language: AppLanguage,
    isDarkTheme: Boolean,
    strings: LocalizedStrings,
    onToggleLanguage: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sonali_brand_header"),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        color = extendedColors.headerPrimaryBg,
        shadowElevation = 4.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            extendedColors.headerPrimaryBg,
                            extendedColors.headerSubtleSurface,
                        ),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extendedColors.brightAddBg,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPharmacy,
                                contentDescription = strings.storeTitle,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.storeTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                            ),
                            color = extendedColors.headerPrimaryContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.homeBrandSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.headerPrimaryContent.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HeaderLanguageTogglePill(
                        language = language,
                        onSelectLanguage = onToggleLanguage,
                        testTagName = "header_lang_toggle",
                    )
                    HeaderThemeTogglePill(
                        isDarkTheme = isDarkTheme,
                        contentDescription = strings.toggleThemeCd,
                        testTagName = "top_theme_toggle_btn",
                        onToggle = onToggleTheme,
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderLanguageTogglePill(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    testTagName: String = "header_lang_toggle",
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val cd = stringResource(R.string.cd_toggle_language)
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(50))
            .semantics { this.contentDescription = cd }
            .clickable(
                role = Role.Button,
                onClick = {
                    val next = if (language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                    onSelectLanguage(next)
                },
            )
            .testTag(testTagName),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            LanguageBadgeChip(
                text = "BN",
                selected = language == AppLanguage.BN,
                selectedBg = extendedColors.brightAddBg,
            )
            Text(
                text = "|",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
            )
            LanguageBadgeChip(
                text = "EN",
                selected = language == AppLanguage.EN,
                selectedBg = extendedColors.brightAddBg,
            )
        }
    }
}

@Composable
private fun LanguageBadgeChip(
    text: String,
    selected: Boolean,
    selectedBg: Color,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) selectedBg else Color.Transparent,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 11.sp,
            ),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun HeaderThemeTogglePill(
    isDarkTheme: Boolean,
    contentDescription: String,
    testTagName: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isDarkTheme) Color(0xFF334155) else Color.White.copy(alpha = 0.16f),
        animationSpec = tween(durationMillis = 180),
        label = "HeaderThemePillBg",
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(50))
            .semantics {
                this.contentDescription = contentDescription
                this.toggleableState = ToggleableState(isDarkTheme)
            }
            .clickable(role = Role.Switch, onClick = onToggle)
            .testTag(testTagName),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private data class NavTabItem(
    val destination: MainDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val badgeCount: Int = 0,
    val showDotBadge: Boolean = false,
    val badgeContainerColor: Color = Color.Unspecified,
    val badgeTestTag: String = "",
)

@Composable
private fun navTabItems(
    strings: LocalizedStrings,
    activeCartCount: Int,
    dueInvoicesCount: Int,
    hasPendingOnlineOrder: Boolean,
): List<NavTabItem> {
    val extendedColors = LocalSonaliColors.current
    return listOf(
        NavTabItem(
            destination = MainDestination.HOME,
            label = strings.navHome,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home",
            showDotBadge = hasPendingOnlineOrder,
            badgeContainerColor = extendedColors.brightAddBg,
            badgeTestTag = "nav_badge_home",
        ),
        NavTabItem(
            destination = MainDestination.BILL,
            label = strings.navNewBill,
            selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
            testTag = "nav_bill",
            badgeCount = activeCartCount,
            badgeContainerColor = extendedColors.brightAddBg,
            badgeTestTag = "nav_badge_bill",
        ),
        NavTabItem(
            destination = MainDestination.DASHBOARD,
            label = strings.navDashboard,
            selectedIcon = Icons.Filled.Dashboard,
            unselectedIcon = Icons.Outlined.Dashboard,
            testTag = "nav_dashboard",
        ),
        NavTabItem(
            destination = MainDestination.DUES,
            label = strings.navDues,
            selectedIcon = Icons.Filled.AccountBalanceWallet,
            unselectedIcon = Icons.Outlined.AccountBalanceWallet,
            testTag = "nav_dues",
            badgeCount = dueInvoicesCount,
            badgeContainerColor = extendedColors.badgeDueText,
            badgeTestTag = "nav_badge_dues",
        ),
        NavTabItem(
            destination = MainDestination.SETTINGS,
            label = strings.navSettings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_settings",
        ),
    )
}

@Composable
private fun NavTabBadgeIcon(
    item: NavTabItem,
    selected: Boolean,
    language: AppLanguage,
) {
    BadgedBox(
        badge = {
            when {
                item.badgeCount > 0 -> {
                    Badge(
                        containerColor = item.badgeContainerColor,
                        contentColor = Color.White,
                    ) {
                        Text(
                            text = formatLocalizedInt(item.badgeCount, language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                            modifier = Modifier.testTag(item.badgeTestTag),
                        )
                    }
                }
                item.showDotBadge -> {
                    Badge(
                        containerColor = item.badgeContainerColor,
                        modifier = Modifier.testTag(item.badgeTestTag),
                    )
                }
            }
        },
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
        )
    }
}

@Composable
fun SonaliBottomNavBar(
    currentDestination: MainDestination,
    language: AppLanguage,
    activeCartCount: Int,
    dueInvoicesCount: Int,
    hasPendingOnlineOrder: Boolean,
    strings: LocalizedStrings,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val items = navTabItems(
        strings = strings,
        activeCartCount = activeCartCount,
        dueInvoicesCount = dueInvoicesCount,
        hasPendingOnlineOrder = hasPendingOnlineOrder,
    )

    NavigationBar(
        modifier = modifier.testTag("bottom_nav_bar"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        items.forEach { item ->
            val selected = currentDestination == item.destination
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectDestination(item.destination) },
                icon = {
                    NavTabBadgeIcon(
                        item = item,
                        selected = selected,
                        language = language,
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 11.sp,
                        ),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = extendedColors.badgePositiveBg,
                    unselectedIconColor = extendedColors.mutedLabel,
                    unselectedTextColor = extendedColors.mutedLabel,
                ),
                modifier = Modifier.testTag(item.testTag),
            )
        }
    }
}

@Composable
fun SonaliNavRail(
    currentDestination: MainDestination,
    language: AppLanguage,
    activeCartCount: Int,
    dueInvoicesCount: Int,
    hasPendingOnlineOrder: Boolean,
    strings: LocalizedStrings,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val items = navTabItems(
        strings = strings,
        activeCartCount = activeCartCount,
        dueInvoicesCount = dueInvoicesCount,
        hasPendingOnlineOrder = hasPendingOnlineOrder,
    )

    NavigationRail(
        modifier = modifier.testTag("nav_rail"),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Spacer(modifier = Modifier.weight(0.2f))
        items.forEach { item ->
            val selected = currentDestination == item.destination
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectDestination(item.destination) },
                icon = {
                    NavTabBadgeIcon(
                        item = item,
                        selected = selected,
                        language = language,
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        ),
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = extendedColors.badgePositiveBg,
                    unselectedIconColor = extendedColors.mutedLabel,
                    unselectedTextColor = extendedColors.mutedLabel,
                ),
                modifier = Modifier.testTag(item.testTag),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}
