package com.example.ui.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.domain.MainDestination
import kotlinx.serialization.Serializable

sealed interface AppRoute

@Serializable
data object HomeRoute : AppRoute

@Serializable
data object NewBillRoute : AppRoute

@Serializable
data object DashboardRoute : AppRoute

@Serializable
data object DuesRoute : AppRoute

@Serializable
data object SettingsRoute : AppRoute

@Serializable
data class OperationsRoute(val initialTab: String = "COMPANIES") : AppRoute

@Serializable
data object EcoDesignSystemRoute : AppRoute

fun MainDestination.toAppRoute(): AppRoute = when (this) {
    MainDestination.HOME -> HomeRoute
    MainDestination.BILL -> NewBillRoute
    MainDestination.DASHBOARD -> DashboardRoute
    MainDestination.DUES -> DuesRoute
    MainDestination.SETTINGS -> SettingsRoute
}

fun NavDestination?.toMainDestination(): MainDestination? = when {
    this == null -> null
    hasRoute<HomeRoute>() -> MainDestination.HOME
    hasRoute<NewBillRoute>() -> MainDestination.BILL
    hasRoute<DashboardRoute>() -> MainDestination.DASHBOARD
    hasRoute<DuesRoute>() -> MainDestination.DUES
    hasRoute<SettingsRoute>() -> MainDestination.SETTINGS
    else -> null
}

fun NavDestination?.isSubRoute(): Boolean = when {
    this == null -> false
    hasRoute<OperationsRoute>() || hasRoute<EcoDesignSystemRoute>() -> true
    else -> false
}

fun NavDestination?.highlightedMainTab(): MainDestination? = when {
    this == null -> null
    hasRoute<OperationsRoute>() -> MainDestination.DASHBOARD
    hasRoute<EcoDesignSystemRoute>() -> MainDestination.SETTINGS
    else -> toMainDestination()
}

fun NavHostController.navigateToTab(destination: MainDestination) {
    val startDestinationId = runCatching { graph.findStartDestination().id }.getOrNull()
    navigate(destination.toAppRoute()) {
        if (startDestinationId != null) {
            popUpTo(startDestinationId) {
                saveState = true
            }
        }
        launchSingleTop = true
        restoreState = true
    }
}

