package uk.conectiva.adasgps.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import uk.conectiva.adasgps.feature.home.internal.LocationDeniedOverlay
import uk.conectiva.adasgps.core.designsystem.R as DsR

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun locationDeniedOverlay_showsRequestButton() {
        // Os textos vêm dos recursos: o teste vale em qualquer idioma do aparelho.
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.setContent {
            LocationDeniedOverlay(
                onRequestPermission = {},
                onOpenSystemSettings = {}
            )
        }
        composeRule.onNodeWithText(context.getString(R.string.home_location_permission_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(DsR.string.ds_action_grant)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(DsR.string.ds_action_open_system_settings))
            .assertIsDisplayed()
    }
}
