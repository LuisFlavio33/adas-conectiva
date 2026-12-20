package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.core.designsystem.component.label
import uk.conectiva.adasgps.feature.onboarding.R

@Composable
internal fun WelcomeScreen(
    currentLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    onNext: () -> Unit
) {
    OnboardingStepScaffold(
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.WELCOME),
        title = stringResource(R.string.onboarding_welcome_title),
        primaryAction = stringResource(DsR.string.ds_action_continue),
        onPrimary = onNext
    ) {
        Icon(
            imageVector = Icons.Default.Place,
            contentDescription = null,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.CenterHorizontally),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(stringResource(R.string.onboarding_welcome_choose_language), style = MaterialTheme.typography.bodyLarge)
        Column(modifier = Modifier.fillMaxWidth()) {
            Language.entries.forEach { lang ->
                LanguageRow(
                    language = lang,
                    selected = lang == currentLanguage,
                    onSelect = { onLanguageSelected(lang) }
                )
            }
        }
    }
}

@Composable
private fun LanguageRow(language: Language, selected: Boolean, onSelect: () -> Unit) {
    val label = language.label()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}
