package it.dos.doubtini.ui.venues

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun VenuesScreen(hasVenues: Boolean = false, onOpenDiary: () -> Unit = {}) {
    ScreenContent {
        Text(stringResource(R.string.venues_description),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EmptyState(R.drawable.ic_venues,
            stringResource(if (hasVenues) R.string.venue_archive_title else R.string.venues_empty_title),
            stringResource(if (hasVenues) R.string.venue_archive_description else R.string.venues_empty_description))
        if (hasVenues) OutlinedButton(onClick = onOpenDiary) { Text(stringResource(R.string.diary_open)) }
    }
}
