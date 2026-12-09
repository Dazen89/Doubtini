package it.dos.doubtini.ui.location

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.browse.*
import it.dos.doubtini.ui.components.*

fun LazyListScope.contextualHome(source: BrowseState, photos: BrowseViewModel, state: GeolocationState,
    model: GeolocationViewModel, onPermission: () -> Unit, onSettings: () -> Unit, onVenue: (String) -> Unit,
    onExperience: (String) -> Unit, onNew: (String) -> Unit) {
    item(key = "location_status") {
        if (state.selectedVenueId != null && !state.preferenceError) {
            Row(Modifier.fillMaxWidth().testTag("home_location"), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.geo_title), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = model::refresh, modifier = Modifier.testTag("refresh_location")) {
                    Text(stringResource(R.string.geo_refresh))
                }
            }
        } else {
        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().testTag("home_location")) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.selectedVenueId == null) Text(stringResource(R.string.geo_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(if (state.preferenceError) R.string.geo_preference_error else state.status.messageResource()),
                style = MaterialTheme.typography.bodyMedium)
            when {
                state.preferenceError -> TextButton(onClick = model::retryPreferences) { Text(stringResource(R.string.retry_action)) }
                state.enabled != true -> TextButton(onClick = onSettings) { Text(stringResource(R.string.geo_configure)) }
                state.status in setOf(GeoStatus.PERMISSION_REQUIRED, GeoStatus.DENIED, GeoStatus.APPROXIMATE) -> {
                    Text(stringResource(R.string.geo_privacy))
                    TextButton(onClick = onPermission, modifier = Modifier.testTag("grant_location_permission")) {
                        Text(stringResource(R.string.geo_grant_permission))
                    }
                    AndroidPermissionSettings()
                }
                state.status == GeoStatus.CHECKING -> LinearProgressIndicator(Modifier.fillMaxWidth())
                else -> TextButton(onClick = model::refresh, modifier = Modifier.testTag("refresh_location")) {
                    Text(stringResource(R.string.geo_refresh))
                }
            }
        }
        }
        }
    }
    if (state.candidates.size > 1) items(state.candidates, key = { "candidate_${it.venueId}" }) { candidate ->
        source.index.venuesById[candidate.venueId]?.let { venue ->
            QuietButton(onClick = { model.selectCandidate(venue.id) },
                modifier = Modifier.fillMaxWidth().testTag("candidate_${venue.id}")) { Text(venue.name) }
        }
    }
    val row = source.index.venues.firstOrNull { it.venue.id == state.selectedVenueId } ?: return
    item(key = "context_venue") {
        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.fillMaxWidth().testTag("home_context_venue")) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.geo_nearby), style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(row.venue.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                IconButton(onClick = { onVenue(row.venue.id) }, modifier = Modifier.testTag("home_open_venue")) {
                    Icon(painterResource(R.drawable.ic_back), stringResource(R.string.geo_open_venue), Modifier.rotate(180f))
                }
            }
            TextButton(onClick = { onNew(row.venue.id) }, modifier = Modifier.testTag("home_new_at_venue")) {
                Text(stringResource(R.string.new_at_venue))
            }
        }
        }
    }
    row.statistics.latestExperienceId?.let(source.index.entriesById::get)?.let { latest ->
        item(key = "context_latest_title") { SectionHeading(stringResource(R.string.latest_experience)) }
        item(key = "context_latest") { Box(Modifier.testTag("home_latest_experience")) {
            ExperienceCard(latest, photos, hero = true) { onExperience(latest.experience.id) }
        } }
    }
    item(key = "context_products_title") { SectionHeading(stringResource(R.string.venue_products)) }
    val contexts = BrowseRules.productsAtVenue(source.index, row.venue.id)
    if (contexts.isEmpty()) item(key = "context_empty") { Text(stringResource(R.string.no_experiences)) }
    items(contexts, key = { "context_product_${it.productId}" }) { context ->
        OutlinedCard(onClick = { onVenue(row.venue.id) }, modifier = Modifier.fillMaxWidth().testTag("home_product_${context.productId}")) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(source.index.productsById[context.productId]?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                RatingSummary(context.toRatings(), "home_product_${context.productId}_statistics", context = true)
            }
        }
    }
}
