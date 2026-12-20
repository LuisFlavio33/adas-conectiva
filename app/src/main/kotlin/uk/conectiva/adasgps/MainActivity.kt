package uk.conectiva.adasgps

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import uk.conectiva.adasgps.core.common.AppLocales
import uk.conectiva.adasgps.core.designsystem.theme.AdasGpsTheme
import uk.conectiva.adasgps.domain.display.KeepScreenOnState
import uk.conectiva.adasgps.domain.preferences.applicationLocaleTags
import uk.conectiva.adasgps.domain.preferences.usecase.ObserveUserPreferencesUseCase
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import uk.conectiva.adasgps.navigation.AdasGpsNavHost
import uk.conectiva.adasgps.navigation.Routes
import uk.conectiva.adasgps.ui.SplashContent
import javax.inject.Inject

// AppCompatActivity (e não ComponentActivity): em API < 33 o per-app locale só é aplicado
// a Activities AppCompat.
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var observeUserPreferences: ObserveUserPreferencesUseCase
    @Inject lateinit var keepScreenOnState: KeepScreenOnState

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        applyStoredLocale()
        applyKeepScreenOn()
        setContent {
            AdasGpsTheme {
                val startDestination by produceState<String?>(initialValue = null) {
                    observeUserPreferences()
                        .map { if (it.onboardingCompleted) Routes.HOME else OnboardingRoutes.GRAPH }
                        .distinctUntilChanged()
                        .collect { value = it }
                }
                val dest = startDestination
                if (dest == null) {
                    SplashContent()
                } else {
                    val navController = rememberNavController()
                    AdasGpsNavHost(navController = navController, startDestination = dest)
                }
            }
        }
    }

    /**
     * Liga/desliga FLAG_KEEP_SCREEN_ON na janela conforme o estado compartilhado (AR ou navegação).
     * Fica na Activity, e não na HomeScreen, para a flag sobreviver a abrir Ajustes.
     */
    private fun applyKeepScreenOn() {
        lifecycleScope.launch {
            keepScreenOnState.enabled.collect { keepOn ->
                if (keepOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
    }

    private fun applyStoredLocale() {
        val language = runBlocking { observeUserPreferences().first().language }
        AppLocales.apply(language.applicationLocaleTags)
    }
}
