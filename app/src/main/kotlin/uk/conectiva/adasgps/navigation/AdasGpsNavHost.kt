package uk.conectiva.adasgps.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import uk.conectiva.adasgps.BuildConfig
import uk.conectiva.adasgps.feature.home.HomeScreen
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import uk.conectiva.adasgps.feature.onboarding.onboardingNavGraph
import uk.conectiva.adasgps.feature.settings.SettingsScreen

@Composable
fun AdasGpsNavHost(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination) {
        onboardingNavGraph(
            navController = navController,
            onFinished = {
                navController.navigate(Routes.HOME) {
                    popUpTo(OnboardingRoutes.GRAPH) { inclusive = true }
                }
            }
        )

        composable(Routes.HOME) {
            HomeScreen(onOpenSettings = { navController.navigate(Routes.SETTINGS) })
        }

        composable(Routes.SETTINGS) {
            val context = LocalContext.current
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onResetOnboarding = { (context as? Activity)?.recreate() },
                isDebugBuild = BuildConfig.DEBUG,
                versionName = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                buildLabel = "${BuildConfig.BUILD_TYPE} · ${BuildConfig.FLAVOR}",
                applicationId = BuildConfig.APPLICATION_ID
            )
        }
    }
}
