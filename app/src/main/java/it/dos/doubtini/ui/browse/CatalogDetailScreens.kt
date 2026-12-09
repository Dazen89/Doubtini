package it.dos.doubtini.ui.browse

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.dos.doubtini.ui.components.*
import it.dos.doubtini.R
import it.dos.doubtini.domain.*

@Composable
fun ProductDetailScreen(source: BrowseState, photos: BrowseViewModel, management: CatalogManagementViewModel,
    registerBack: ((() -> Unit) -> (() -> Unit)), onBack: () -> Unit,
    onHistory: (HistoryScope) -> Unit, onNew: () -> Unit) {
    val state by management.state.collectAsStateWithLifecycle()
    CatalogDetailEffects(management, state, registerBack, onBack) {}
    val row = source.index.products.firstOrNull { it.product.id == management.id }
    BrowseList("product_detail") {
        if (row == null) item { Text(stringResource(R.string.catalog_not_found)) }
        else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DrinkThumbnail(source.productPhotos[row.product.id], row.product.category, photos,
                        if (source.productPhotos[row.product.id] == null) Modifier.size(64.dp)
                        else Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Fit)
                    ProductInformation(row.product)
                    FormSection(stringResource(R.string.product_statistics_title)) {
                        RatingSummary(row.statistics, "product_statistics")
                    }
                    AmberButton(onClick = onNew, enabled = !state.working, modifier = Modifier.fillMaxWidth().testTag("new_with_product")) {
                        Text(stringResource(R.string.new_at_product))
                    }
                    QuietButton(onClick = { onHistory(HistoryScope(productId = row.product.id)) },
                        modifier = Modifier.fillMaxWidth().testTag("product_history")) { Text(stringResource(R.string.all_history)) }
                    QuietButton(onClick = { management.requestRename(row.product.name, row.product.updatedAt) },
                        enabled = !state.working, modifier = Modifier.fillMaxWidth().testTag("rename_product")) {
                        Text(stringResource(R.string.rename_product))
                    }
                    if (!state.renaming && state.deletion == null) CatalogStatus(state)
                }
            }
            item { SectionHeading(stringResource(R.string.compare_venues)) }
            val contexts = BrowseRules.contexts(source.index, row.product.id)
            if (contexts.isEmpty()) item { Text(stringResource(R.string.no_experiences)) }
            items(contexts, key = { it.venueId ?: "none" }) { context ->
                OutlinedCard(onClick = { onHistory(HistoryScope(row.product.id, context.venueId, context.venueId == null)) },
                    modifier = Modifier.fillMaxWidth().testTag("context_${context.venueId ?: "none"}")) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(context.venueId?.let { source.index.venuesById[it]?.name }
                            ?: stringResource(R.string.no_venue), style = MaterialTheme.typography.titleMedium)
                        RatingSummary(context.toRatings(), "context_${context.venueId ?: "none"}_statistics", context = true)
                        Text(stringResource(R.string.context_history))
                    }
                }
            }
        }
    }
    CatalogDialogs(state, management)
}

@Composable
fun VenueDetailScreen(source: BrowseState, photos: BrowseViewModel, management: CatalogManagementViewModel,
    registerBack: ((() -> Unit) -> (() -> Unit)), onBack: () -> Unit,
    onHistory: (HistoryScope) -> Unit, onNew: () -> Unit, onExperience: (String) -> Unit,
    onProduct: (String) -> Unit, onDeleted: (Boolean) -> Unit) {
    val state by management.state.collectAsStateWithLifecycle()
    CatalogDetailEffects(management, state, registerBack, onBack, onDeleted)
    val row = source.index.venues.firstOrNull { it.venue.id == management.id }
    BrowseList("venue_detail") {
        if (row == null) item { Text(stringResource(R.string.catalog_not_found)) }
        else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(row.venue.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.testTag("catalog_venue_name"))
                    Text(stringResource(R.string.experience_count, row.statistics.experienceCount), modifier = Modifier.testTag("venue_experience_count"))
                    Text(stringResource(R.string.venue_product_count, row.statistics.productCount))
                    AmberButton(onClick = onNew, enabled = !state.working, modifier = Modifier.fillMaxWidth().testTag("new_with_venue")) {
                        Text(stringResource(R.string.new_at_venue))
                    }
                    QuietButton(onClick = { onHistory(HistoryScope(venueId = row.venue.id)) },
                        modifier = Modifier.fillMaxWidth().testTag("venue_history")) { Text(stringResource(R.string.all_history)) }
                    QuietButton(onClick = { management.requestRename(row.venue.name, row.venue.updatedAt) },
                        enabled = !state.working, modifier = Modifier.fillMaxWidth().testTag("rename_venue")) {
                        Text(stringResource(R.string.rename_venue))
                    }
                    QuietButton(onClick = { management.requestDelete(row.venue.updatedAt, row.statistics.experienceCount) },
                        enabled = !state.working, modifier = Modifier.fillMaxWidth().testTag("delete_venue")) {
                        Text(stringResource(R.string.delete_venue))
                    }
                    if (!state.renaming && state.deletion == null) CatalogStatus(state)
                }
            }
            row.statistics.latestExperienceId?.let(source.index.entriesById::get)?.let { latest ->
                item { SectionHeading(stringResource(R.string.latest_experience)) }
                item { ExperienceCard(latest, photos, hero = true) { onExperience(latest.experience.id) } }
            }
            item { SectionHeading(stringResource(R.string.venue_products)) }
            val contexts = BrowseRules.productsAtVenue(source.index, row.venue.id)
            if (contexts.isEmpty()) item { Text(stringResource(R.string.no_experiences)) }
            items(contexts, key = { it.productId }) { context ->
                OutlinedCard(onClick = { onHistory(HistoryScope(context.productId, row.venue.id)) },
                    modifier = Modifier.fillMaxWidth().testTag("venue_product_${context.productId}")) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(source.index.productsById[context.productId]?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        RatingSummary(context.toRatings(), "venue_product_${context.productId}_statistics", context = true)
                        Text(stringResource(R.string.context_history))
                        TextButton(onClick = { onProduct(context.productId) }) { Text(stringResource(R.string.open_product)) }
                    }
                }
            }
        }
    }
    CatalogDialogs(state, management)
}

@Composable
private fun CatalogDetailEffects(model: CatalogManagementViewModel, state: CatalogManagementState,
    registerBack: ((() -> Unit) -> (() -> Unit)), onBack: () -> Unit, onDeleted: (Boolean) -> Unit) {
    BackHandler(enabled = state.working) { }
    DisposableEffect(model) {
        val unregister = registerBack { if (!model.state.value.working) onBack() }
        onDispose { unregister() }
    }
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted(state.cleanupPending) }
}

@Composable
private fun CatalogStatus(state: CatalogManagementState) {
    if (state.working) LinearProgressIndicator(Modifier.fillMaxWidth())
    state.issue?.let { issue ->
        Text(stringResource(when (issue) {
            CatalogIssue.EMPTY_NAME -> R.string.error_name
            CatalogIssue.CONFLICT -> R.string.error_catalog_conflict
            CatalogIssue.WRITE -> R.string.error_catalog_write
        }), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun CatalogDialogs(state: CatalogManagementState, model: CatalogManagementViewModel) {
    if (state.renaming) AlertDialog(onDismissRequest = model::dismiss,
        title = { Text(stringResource(R.string.rename_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(state.name, model::changeName, label = { Text(stringResource(R.string.name_label)) },
                    enabled = !state.working, singleLine = true, modifier = Modifier.testTag("rename_name"))
                CatalogStatus(state)
            }
        },
        confirmButton = { TextButton(onClick = model::rename, enabled = !state.working,
            modifier = Modifier.testTag("confirm_rename")) { Text(stringResource(R.string.rename_save)) } },
        dismissButton = { TextButton(onClick = model::dismiss, enabled = !state.working) { Text(stringResource(R.string.cancel_form)) } })
    state.deletion?.let { deletion ->
        AlertDialog(onDismissRequest = model::dismiss,
            title = { Text(stringResource(R.string.delete_venue_title)) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.delete_venue_message, deletion.experienceCount), modifier = Modifier.testTag("venue_delete_message"))
                CatalogStatus(state)
            } },
            confirmButton = { TextButton(onClick = model::deleteVenue, enabled = !state.working,
                modifier = Modifier.testTag("confirm_delete_venue")) { Text(stringResource(R.string.delete_confirm)) } },
            dismissButton = { TextButton(onClick = model::dismiss, enabled = !state.working,
                modifier = Modifier.testTag("cancel_delete_venue")) { Text(stringResource(R.string.cancel_form)) } })
    }
}
