package uk.conectiva.adasgps.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import uk.conectiva.adasgps.feature.onboarding.internal.CameraPermissionScreen
import uk.conectiva.adasgps.feature.onboarding.internal.LocationBgPermissionScreen
import uk.conectiva.adasgps.feature.onboarding.internal.LocationFgPermissionScreen
import uk.conectiva.adasgps.feature.onboarding.internal.NotificationsPermissionScreen
import uk.conectiva.adasgps.feature.onboarding.internal.ReadyScreen
import uk.conectiva.adasgps.feature.onboarding.internal.UnitsStepScreen
import uk.conectiva.adasgps.feature.onboarding.internal.VehicleProfileStepScreen
import uk.conectiva.adasgps.feature.onboarding.internal.WelcomeScreen

fun NavGraphBuilder.onboardingNavGraph(
    navController: NavController,
    onFinished: () -> Unit
) {
    navigation(
        route = OnboardingRoutes.GRAPH,
        startDestination = OnboardingRoutes.WELCOME
    ) {
        composable(OnboardingRoutes.WELCOME) { entry ->
            val vm = entry.sharedOnboardingViewModel(navController)
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            WelcomeScreen(
                currentLanguage = prefs.language,
                onLanguageSelected = vm::onLanguageSelected,
                onNext = { navController.navigate(OnboardingRoutes.LOCATION_FG) }
            )
        }
        composable(OnboardingRoutes.LOCATION_FG) {
            LocationFgPermissionScreen(onNext = {
                navController.navigate(OnboardingRoutes.LOCATION_BG)
            })
        }
        composable(OnboardingRoutes.LOCATION_BG) {
            LocationBgPermissionScreen(onNext = {
                navController.navigate(OnboardingRoutes.CAMERA)
            })
        }
        composable(OnboardingRoutes.CAMERA) {
            CameraPermissionScreen(onNext = {
                navController.navigate(OnboardingRoutes.NOTIFICATIONS)
            })
        }
        composable(OnboardingRoutes.NOTIFICATIONS) {
            NotificationsPermissionScreen(onNext = {
                navController.navigate(OnboardingRoutes.UNITS)
            })
        }
        composable(OnboardingRoutes.UNITS) { entry ->
            val vm = entry.sharedOnboardingViewModel(navController)
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            UnitsStepScreen(
                currentUnits = prefs.units,
                onUnitsSelected = vm::onUnitsSelected,
                onNext = { navController.navigate(OnboardingRoutes.VEHICLE) }
            )
        }
        composable(OnboardingRoutes.VEHICLE) { entry ->
            val vm = entry.sharedOnboardingViewModel(navController)
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            VehicleProfileStepScreen(
                currentProfile = prefs.vehicleProfile,
                onProfileSelected = vm::onVehicleProfileSelected,
                onNext = { navController.navigate(OnboardingRoutes.READY) }
            )
        }
        composable(OnboardingRoutes.READY) { entry ->
            val vm = entry.sharedOnboardingViewModel(navController)
            ReadyScreen(onFinish = {
                vm.onFinish()
                onFinished()
            })
        }
    }
}

@Composable
private fun NavBackStackEntry.sharedOnboardingViewModel(
    navController: NavController
): OnboardingViewModel {
    val parentEntry = remember(this) {
        navController.getBackStackEntry(OnboardingRoutes.GRAPH)
    }
    return hiltViewModel(parentEntry)
}
