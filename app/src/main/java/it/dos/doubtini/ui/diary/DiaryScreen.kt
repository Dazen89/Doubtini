package it.dos.doubtini.ui.diary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent
import it.dos.doubtini.ui.experience.formatConsumption
import it.dos.doubtini.ui.experience.formatRating

@Composable
fun DiaryScreen(state: DiaryUiState, onOpen: (String) -> Unit) {
    if (state.entries.isNotEmpty()) {
        LazyColumn(Modifier.fillMaxSize().testTag("diary_list"),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text(stringResource(R.string.diary_saved_hint)) }
            items(state.entries, key = { it.experience.id }) { entry ->
                OutlinedCard(onClick = { onOpen(entry.experience.id) },
                    modifier = Modifier.fillMaxWidth().testTag("diary_entry_${entry.experience.id}")) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(entry.product.name, style = MaterialTheme.typography.titleMedium)
                        Text(entry.venue?.name ?: stringResource(R.string.no_venue))
                        Text(formatConsumption(entry.experience.consumedAt))
                        Text(stringResource(R.string.rating_display, formatRating(entry.experience.rating)),
                            color = MaterialTheme.colorScheme.tertiary)
                        if (entry.experience.photoPath != null) Text(stringResource(R.string.entry_with_photo))
                    }
                }
            }
        }
        return
    }
    ScreenContent {
        Text(stringResource(R.string.diary_description),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EmptyState(R.drawable.ic_diary, stringResource(R.string.diary_empty_title),
            stringResource(R.string.diary_empty_description))
    }
}
