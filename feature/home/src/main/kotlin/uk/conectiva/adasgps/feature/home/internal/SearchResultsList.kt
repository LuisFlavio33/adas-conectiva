package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.search.SearchSuggestion
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.home.R

@Composable
internal fun SearchResultsList(
    suggestions: List<SearchSuggestion>,
    isLoading: Boolean,
    error: String?,
    onSelect: (SearchSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp
    ) {
        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            error != null -> Text(
                error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
            suggestions.isEmpty() -> Text(
                stringResource(R.string.home_search_hint),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            else -> LazyColumn {
                items(suggestions, key = { it.id }) { s ->
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Place, contentDescription = null) },
                        headlineContent = { Text(s.primaryText) },
                        supportingContent = s.secondaryText?.let { txt -> { Text(txt) } },
                        trailingContent = s.distanceMeters?.let { d ->
                            { Text("%.1f km".format(d / 1000)) }
                        },
                        modifier = Modifier.clickable { onSelect(s) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
