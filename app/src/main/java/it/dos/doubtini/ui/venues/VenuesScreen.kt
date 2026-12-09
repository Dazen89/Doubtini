package it.dos.doubtini.ui.venues

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.ui.browse.*
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.*

@Composable
fun VenuesScreen(state: BrowseState, model: BrowseViewModel, onOpen: (String) -> Unit,
    nearby: Set<String> = emptySet()) {
    BrowseList("venues_list") {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.venues_description), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SearchField(state.criteria.venueQuery,
                    onValueChange = { value -> model.change { it.copy(venueQuery = value) } },
                    label = stringResource(R.string.search_venues),
                    modifier = Modifier.fillMaxWidth().testTag("venue_search"))
            }
        }
        if (state.index.venues.isEmpty()) item {
            EmptyState(R.drawable.ic_venues, stringResource(R.string.venues_empty_title), stringResource(R.string.venues_empty_description))
        } else if (state.venues.isEmpty()) item {
            NoResults { model.change { it.copy(venueQuery = "") } }
        } else items(state.venues, key = { it.venue.id }) { row -> VenueCard(row, nearby = row.venue.id in nearby) { onOpen(row.venue.id) } }
    }
}
