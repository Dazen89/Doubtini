package it.dos.doubtini.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.ui.browse.*
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.*
import it.dos.doubtini.ui.location.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(state: BrowseState, model: BrowseViewModel,
    onOpenProducts: () -> Unit, onOpenVenues: () -> Unit, onOpenDiary: () -> Unit,
    onProduct: (String) -> Unit, onVenue: (String) -> Unit, onExperience: (String) -> Unit,
    geolocation: GeolocationViewModel, onPermission: () -> Unit, onSettings: () -> Unit,
    onNewAtVenue: (String) -> Unit) {
    val geo by geolocation.state.collectAsStateWithLifecycle()
    val searching = state.criteria.homeQuery.isNotBlank()
    BrowseList("home_list") {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!searching && geo.selectedVenueId == null) {
                    Text(stringResource(R.string.home_headline), style = MaterialTheme.typography.headlineMedium)
                    Text(stringResource(R.string.home_description), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SearchField(state.criteria.homeQuery,
                    onValueChange = { value -> model.change { it.copy(homeQuery = value) } },
                    label = stringResource(R.string.search_general),
                    modifier = Modifier.fillMaxWidth().testTag("global_search"))
                if (searching) TextButton(onClick = { model.change { it.copy(homeQuery = "") } }) {
                    Text(stringResource(R.string.clear_search))
                }
            }
        }
        if (!searching && geo.enabled == true) contextualHome(state, model, geo, geolocation, onPermission, onSettings, onVenue, onExperience, onNewAtVenue)
        if (searching) {
            if (state.homeProducts.isEmpty() && state.homeVenues.isEmpty()) item {
                NoResults { model.change { it.copy(homeQuery = "") } }
            }
            if (state.homeProducts.isNotEmpty()) {
                item { SectionHeading(stringResource(R.string.global_products)) }
                items(state.homeProducts, key = { "product_${it.product.id}" }) { row -> ProductCard(row, state.productPhotos[row.product.id], model) { onProduct(row.product.id) } }
            }
            if (state.homeVenues.isNotEmpty()) {
                item { SectionHeading(stringResource(R.string.global_venues)) }
                items(state.homeVenues, key = { "venue_${it.venue.id}" }) { row -> VenueCard(row) { onVenue(row.venue.id) } }
            }
        } else if (state.index.entries.isEmpty()) item {
            EmptyState(R.drawable.ic_diary, stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_description))
        } else {
            item { SectionHeading(stringResource(R.string.recent_experiences)) }
            items(state.index.entries.take(5), key = { it.experience.id }) { row ->
                ExperienceCard(row, model) { onExperience(row.experience.id) }
            }
            item { QuietButton(onClick = onOpenDiary, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.diary_open)) } }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeading(stringResource(R.string.home_explore))
                QuietButton(onClick = onOpenProducts, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.explore_products)) }
                QuietButton(onClick = onOpenVenues, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.explore_venues)) }
            }
        }
        if (!searching && geo.enabled != true) contextualHome(state, model, geo, geolocation, onPermission, onSettings, onVenue, onExperience, onNewAtVenue)
    }
}
