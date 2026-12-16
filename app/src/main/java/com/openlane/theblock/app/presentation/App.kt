package com.openlane.theblock.app.presentation

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.openlane.theblock.R
import com.openlane.theblock.app.bids.presentation.BidsScreen
import com.openlane.theblock.app.data.Route
import com.openlane.theblock.app.detail.presentation.DetailScreen
import com.openlane.theblock.app.find.presentation.FindScreen
import com.openlane.theblock.app.login.presentation.LoginScreen
import com.openlane.theblock.app.profile.domain.ThemeMode
import com.openlane.theblock.app.profile.presentation.ProfileScreen
import com.openlane.theblock.app.track.presentation.TrackScreen
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.AppSnackbarHost
import com.openlane.theblock.core.presentation.LocalSnackbarHostState
import com.openlane.theblock.core.presentation.dropUnlessResumed
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun App(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.System, null -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view, darkTheme) {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            onDispose {}
        }
    }

    TheBlockAppTheme(darkTheme = darkTheme) {
        Crossfade(targetState = authState, label = "auth") { state ->
            when (state) {
                AppAuthState.Initializing -> Box(modifier.fillMaxSize().background(colorScheme.background))
                AppAuthState.NotAuthenticated -> LoginScreen(modifier)
                AppAuthState.Authenticated -> MainNavHost(modifier)
            }
        }
    }
}

private const val TabFadeMillis = 200
private const val SlideMillis = 300

// The screen under Detail moves a quarter of the way, so the push reads as a layer sliding over it.
private const val ParallaxFraction = 4

private enum class Tab(val route: Route, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Find(Route.Find, R.string.nav_find, R.drawable.ic_nav_find),
    Bids(Route.Bids, R.string.nav_bid, R.drawable.ic_nav_bid),
    Track(Route.Track, R.string.nav_track, R.drawable.ic_nav_track),
    Profile(Route.Profile, R.string.nav_you, R.drawable.ic_nav_you),
}

@Composable
private fun MainNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentTab = Tab.entries.firstOrNull { tab ->
        destination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }
    val itemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = colorScheme.secondary,
            selectedTextColor = colorScheme.secondary,
            indicatorColor = colorScheme.primaryContainer,
            unselectedIconColor = colorScheme.onSurfaceVariant,
            unselectedTextColor = colorScheme.onSurfaceVariant,
        ),
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = colorScheme.secondary,
            selectedTextColor = colorScheme.secondary,
            indicatorColor = colorScheme.primaryContainer,
            unselectedIconColor = colorScheme.onSurfaceVariant,
            unselectedTextColor = colorScheme.onSurfaceVariant,
        ),
    )

    val snackbarHostState = remember { SnackbarHostState() }

    val navigateToTab: (Tab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Tab.entries.forEach { tab ->
                item(
                    selected = tab == currentTab,
                    onClick = { navigateToTab(tab) },
                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                    colors = itemColors,
                )
            }
        },
        layoutType = if (currentTab != null) {
            NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
        } else {
            NavigationSuiteType.None
        },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = colorScheme.surface,
            navigationRailContainerColor = colorScheme.surface,
        ),
        containerColor = colorScheme.background,
        modifier = modifier,
    ) {
        CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
            Box {
                NavHost(
                    navController = navController,
                    startDestination = Route.Find,
                    enterTransition = { fadeIn(tween(TabFadeMillis)) },
                    exitTransition = {
                        if (targetState.destination.hasRoute(Route.Detail::class)) {
                            slideOutOfContainer(SlideDirection.Start, tween(SlideMillis)) { it / ParallaxFraction }
                        } else {
                            fadeOut(tween(TabFadeMillis))
                        }
                    },
                    // Set custom slide transitions for enter and exit to avoid the default of shrinking
                    popEnterTransition = { popEnter() },
                    popExitTransition = { popExit() },
                    predictivePopEnterTransition = { popEnter() },
                    predictivePopExitTransition = { popExit() },
                ) {
                    composable<Route.Find> {
                        FindScreen(onVehicleClick = dropUnlessResumed { id: VehicleId -> navController.navigate(Route.Detail(id.value)) })
                    }
                    composable<Route.Bids> {
                        BidsScreen(
                            onVehicleClick = dropUnlessResumed { id: VehicleId -> navController.navigate(Route.Detail(id.value)) },
                            onFindCars = dropUnlessResumed { navigateToTab(Tab.Find) },
                        )
                    }
                    composable<Route.Track> {
                        TrackScreen(
                            onVehicleClick = dropUnlessResumed { id: VehicleId -> navController.navigate(Route.Detail(id.value)) },
                            onFindCars = dropUnlessResumed { navigateToTab(Tab.Find) },
                        )
                    }
                    composable<Route.Profile> {
                        ProfileScreen(
                            onVehicleClick = dropUnlessResumed { id: VehicleId -> navController.navigate(Route.Detail(id.value)) },
                            onSeeAllBids = dropUnlessResumed { navigateToTab(Tab.Bids) },
                        )
                    }
                    composable<Route.Detail>(
                        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(SlideMillis)) },
                    ) {
                        DetailScreen(onBack = dropUnlessResumed { navController.popBackStack() })
                    }
                }
                AppSnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popEnter(): EnterTransition =
    if (initialState.destination.hasRoute(Route.Detail::class)) {
        slideIntoContainer(SlideDirection.End, tween(SlideMillis)) { it / ParallaxFraction }
    } else {
        fadeIn(tween(TabFadeMillis))
    }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popExit(): ExitTransition =
    if (initialState.destination.hasRoute(Route.Detail::class)) {
        slideOutOfContainer(SlideDirection.End, tween(SlideMillis))
    } else {
        fadeOut(tween(TabFadeMillis))
    }
