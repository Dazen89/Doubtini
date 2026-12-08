package it.dos.doubtini.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun HomeScreen(onOpenProducts: () -> Unit, onOpenVenues: () -> Unit,
    hasExperiences: Boolean = false, onOpenDiary: () -> Unit = {}) {
    ScreenContent {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.home_headline),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.home_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        EmptyState(
            R.drawable.ic_diary,
            stringResource(if (hasExperiences) R.string.home_saved_title else R.string.home_empty_title),
            stringResource(if (hasExperiences) R.string.home_saved_description else R.string.home_empty_description),
        )
        if (hasExperiences) OutlinedButton(onClick = onOpenDiary, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.diary_open))
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.home_explore),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            OutlinedButton(onClick = onOpenProducts, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.explore_products))
            }
            OutlinedButton(onClick = onOpenVenues, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.explore_venues))
            }
        }
    }
}
