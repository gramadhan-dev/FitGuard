package com.fitguard.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.navigation.ActivityLogRoute
import com.fitguard.app.navigation.AddMedicationRoute
import com.fitguard.app.navigation.AuthEntryRoute
import com.fitguard.app.navigation.FitGuardDestination
import com.fitguard.app.navigation.GlucoseBpLogRoute
import com.fitguard.app.navigation.HomeRoute
import com.fitguard.app.navigation.LogRoute
import com.fitguard.app.navigation.MealLogRoute
import com.fitguard.app.navigation.MedicationDoseLogRoute
import com.fitguard.app.navigation.MedicationRoute
import com.fitguard.app.navigation.PredictionRoute
import com.fitguard.app.navigation.ProfileRoute
import com.fitguard.app.navigation.ProfileSectionRoute
import com.fitguard.app.navigation.ProfileSetupAboutRoute
import com.fitguard.app.navigation.ProfileSetupDiabetesRoute
import com.fitguard.app.navigation.ProfileSetupPreferencesRoute
import com.fitguard.app.navigation.WaterLogRoute
import com.fitguard.app.navigation.WelcomeRoute
import com.fitguard.app.ui.components.FitGuardMotionDurationMs
import com.fitguard.app.ui.screens.ActivityLogScreen
import com.fitguard.app.ui.screens.AddMedicationScreen
import com.fitguard.app.ui.screens.AuthEntryScreen
import com.fitguard.app.ui.screens.GlucoseBpLogScreen
import com.fitguard.app.ui.screens.HomeScreen
import com.fitguard.app.ui.screens.LogScreen
import com.fitguard.app.ui.screens.LogTile
import com.fitguard.app.ui.screens.MealLogScreen
import com.fitguard.app.ui.screens.MedicationDoseLogScreen
import com.fitguard.app.ui.screens.MedicationScreen
import com.fitguard.app.ui.screens.PredictionScreen
import com.fitguard.app.ui.screens.ProfileScreen
import com.fitguard.app.ui.screens.ProfileSectionScreen
import com.fitguard.app.ui.screens.ProfileSetupAboutScreen
import com.fitguard.app.ui.screens.ProfileSetupDiabetesScreen
import com.fitguard.app.ui.screens.ProfileSetupPreferencesScreen
import com.fitguard.app.ui.screens.WaterLogScreen
import com.fitguard.app.ui.screens.WelcomeScreen

/**
 * Four-tab navigation shell (DESIGN_SYSTEM.md §1.2, §5). The bottom bar keeps
 * the four destinations reachable with one hand on every screen, including
 * single-purpose log and profile sub-screens; the Log tab shows only its five
 * large tiles, and the prediction entry is gated inside Profile.
 *
 * [diabetesStatus] is hoisted so the PRD §6.5 gate can be exercised and later
 * supplied by the profile repository; until then the shell defaults to
 * "prefer not to say" (entry hidden).
 *
 * [startOnboarding] opens the welcome → auth → profile setup flow instead of
 * Home. The onboarding routes hide the bottom bar; finishing setup lands on
 * Home with the four-tab shell. Prompt 04-01 decides the real start
 * destination from Firebase Auth state.
 */
@Composable
fun FitGuardApp(
    modifier: Modifier = Modifier,
    diabetesStatus: DiabetesStatus = DiabetesStatus.UNKNOWN,
    startOnboarding: Boolean = false,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = if (currentDestination == null) {
        !startOnboarding
    } else {
        FitGuardDestination.entries.any { currentDestination.belongsTo(it) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                FitGuardBottomBar(navController = navController)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (startOnboarding) WelcomeRoute else HomeRoute,
            modifier = Modifier.padding(innerPadding),
            // DESIGN_SYSTEM.md §6: short, calm 200ms fades (no long default).
            enterTransition = { fadeIn(tween(FitGuardMotionDurationMs)) },
            exitTransition = { fadeOut(tween(FitGuardMotionDurationMs)) },
            popEnterTransition = { fadeIn(tween(FitGuardMotionDurationMs)) },
            popExitTransition = { fadeOut(tween(FitGuardMotionDurationMs)) },
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onLogNow = { navController.switchTab(FitGuardDestination.LOG) },
                )
            }
            composable<LogRoute> {
                LogScreen(
                    onOpenLog = { tile -> navController.navigate(tile.route()) },
                )
            }
            composable<MedicationRoute> {
                MedicationScreen(
                    onAddMedication = { navController.navigate(AddMedicationRoute) },
                )
            }
            composable<ProfileRoute> {
                ProfileScreen(
                    diabetesStatus = diabetesStatus,
                    onOpenPrediction = { navController.navigate(PredictionRoute) },
                    onOpenSection = { section ->
                        navController.navigate(ProfileSectionRoute(section))
                    },
                    // Firebase Auth sign-out is wired in prompt 04-01; the shell
                    // only owns the confirmation dialog.
                    onSignOut = {},
                )
            }
            composable<GlucoseBpLogRoute> {
                GlucoseBpLogScreen(onBack = { navController.navigateUp() })
            }
            composable<MealLogRoute> {
                MealLogScreen(onBack = { navController.navigateUp() })
            }
            composable<WaterLogRoute> {
                WaterLogScreen(onBack = { navController.navigateUp() })
            }
            composable<ActivityLogRoute> {
                ActivityLogScreen(onBack = { navController.navigateUp() })
            }
            composable<MedicationDoseLogRoute> {
                MedicationDoseLogScreen(onBack = { navController.navigateUp() })
            }
            composable<AddMedicationRoute> {
                AddMedicationScreen(onBack = { navController.navigateUp() })
            }
            composable<PredictionRoute> {
                PredictionScreen(onBack = { navController.navigateUp() })
            }
            composable<ProfileSectionRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<ProfileSectionRoute>()
                ProfileSectionScreen(
                    section = route.section,
                    onBack = { navController.navigateUp() },
                )
            }

            // Onboarding flow (PRD.md §6.1, prompt 02-04). UI-only until
            // Firebase Auth (04-01) and profile persistence (04-02) wire in.
            composable<WelcomeRoute> {
                WelcomeScreen(
                    onStart = { navController.navigate(AuthEntryRoute) },
                )
            }
            composable<AuthEntryRoute> {
                AuthEntryScreen(
                    onBack = { navController.navigateUp() },
                    onContinue = { navController.navigate(ProfileSetupAboutRoute) },
                )
            }
            composable<ProfileSetupAboutRoute> {
                ProfileSetupAboutScreen(
                    onBack = { navController.navigateUp() },
                    onContinue = { navController.navigate(ProfileSetupDiabetesRoute) },
                )
            }
            composable<ProfileSetupDiabetesRoute> {
                ProfileSetupDiabetesScreen(
                    onBack = { navController.navigateUp() },
                    onContinue = { navController.navigate(ProfileSetupPreferencesRoute) },
                )
            }
            composable<ProfileSetupPreferencesRoute> {
                ProfileSetupPreferencesScreen(
                    onBack = { navController.navigateUp() },
                    onFinish = {
                        navController.navigate(HomeRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
    }
}

private fun LogTile.route(): Any = when (this) {
    LogTile.GLUCOSE_BP -> GlucoseBpLogRoute
    LogTile.MEAL -> MealLogRoute
    LogTile.WATER -> WaterLogRoute
    LogTile.ACTIVITY -> ActivityLogRoute
    LogTile.MEDICATION_DOSE -> MedicationDoseLogRoute
}

@Composable
private fun FitGuardBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar(
        modifier = Modifier.testTag("bottom_navigation"),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        FitGuardDestination.entries.forEach { destination ->
            val selected = currentDestination.belongsTo(destination)
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!currentDestination.isAtTabRoot(destination)) {
                        navController.switchTab(destination)
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(destination.iconRes),
                        contentDescription = null,
                    )
                },
                label = { Text(text = stringResource(destination.labelRes)) },
                modifier = Modifier.testTag("nav_item_${destination.name.lowercase()}"),
                // DESIGN_SYSTEM.md §2: primary is the active-nav colour.
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

private fun NavDestination?.belongsTo(destination: FitGuardDestination): Boolean =
    when (destination) {
        FitGuardDestination.HOME -> this?.hasRoute<HomeRoute>() == true
        FitGuardDestination.LOG ->
            this?.hasRoute<LogRoute>() == true ||
                this?.hasRoute<GlucoseBpLogRoute>() == true ||
                this?.hasRoute<MealLogRoute>() == true ||
                this?.hasRoute<WaterLogRoute>() == true ||
                this?.hasRoute<ActivityLogRoute>() == true ||
                this?.hasRoute<MedicationDoseLogRoute>() == true

        FitGuardDestination.MEDICATION ->
            this?.hasRoute<MedicationRoute>() == true ||
                this?.hasRoute<AddMedicationRoute>() == true

        FitGuardDestination.PROFILE ->
            this?.hasRoute<ProfileRoute>() == true ||
                this?.hasRoute<PredictionRoute>() == true ||
                this?.hasRoute<ProfileSectionRoute>() == true
    }

private fun NavDestination?.isAtTabRoot(destination: FitGuardDestination): Boolean =
    when (destination) {
        FitGuardDestination.HOME -> this?.hasRoute<HomeRoute>() == true
        FitGuardDestination.LOG -> this?.hasRoute<LogRoute>() == true
        FitGuardDestination.MEDICATION -> this?.hasRoute<MedicationRoute>() == true
        FitGuardDestination.PROFILE -> this?.hasRoute<ProfileRoute>() == true
    }

private fun NavHostController.switchTab(destination: FitGuardDestination) {
    val route: Any = when (destination) {
        FitGuardDestination.HOME -> HomeRoute
        FitGuardDestination.LOG -> LogRoute
        FitGuardDestination.MEDICATION -> MedicationRoute
        FitGuardDestination.PROFILE -> ProfileRoute
    }
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { inclusive = false }
        launchSingleTop = true
    }
}
