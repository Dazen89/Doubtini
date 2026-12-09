package it.dos.doubtini.ui.diary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.browse.*
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.experience.formatDate
import it.dos.doubtini.ui.experience.formatRating

@Composable
fun DiaryScreen(index: CatalogIndex, filter: DiaryFilter, results: DiaryResults, model: BrowseViewModel,
    onChange: ((DiaryFilter) -> DiaryFilter) -> Unit, onOpen: (String) -> Unit,
    scope: HistoryScope = HistoryScope()) {
    val hasScope = scope != HistoryScope()
    BrowseList("diary_list", reserveActionSpace = !hasScope) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasScope) Text(stringResource(R.string.diary_description))
                scope.productId?.let { id ->
                    Text(stringResource(R.string.history_product, index.productsById[id]?.name ?: stringResource(R.string.catalog_not_found)))
                }
                if (scope.withoutVenue) Text(stringResource(R.string.no_venue))
                scope.venueId?.let { id ->
                    Text(stringResource(R.string.history_venue, index.venuesById[id]?.name ?: stringResource(R.string.selected_venue_missing)))
                }
                DiaryFilters(index, filter, scope, onChange)
                Text(stringResource(R.string.result_count, results.entries.size), modifier = Modifier.testTag("diary_result_count"))
            }
        }
        when {
            results.issue != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(if (results.issue == FilterIssue.PERIOD) R.string.error_filter_period else R.string.error_filter_rating),
                        color = MaterialTheme.colorScheme.error)
                    NoResults { onChange { DiaryFilter() } }
                }
            }
            results.entries.isEmpty() && filter == DiaryFilter() -> item {
                EmptyState(R.drawable.ic_diary, stringResource(if (hasScope) R.string.no_experiences else R.string.diary_empty_title),
                    stringResource(if (hasScope) R.string.context_empty_description else R.string.diary_empty_description))
            }
            results.entries.isEmpty() -> item { NoResults { onChange { DiaryFilter() } } }
            else -> results.months.forEach { month ->
                item(key = "month_${month.key}") { SectionHeading(month.label) }
                items(month.entries, key = { it.experience.id }) { row -> ExperienceCard(row, model) { onOpen(row.experience.id) } }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiaryFilters(index: CatalogIndex, filter: DiaryFilter, scope: HistoryScope,
    onChange: ((DiaryFilter) -> DiaryFilter) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var dateField by rememberSaveable { mutableStateOf<String?>(null) }
    OutlinedTextField(filter.query, onValueChange = { value -> onChange { it.copy(query = value) } },
        label = { Text(stringResource(R.string.search_diary)) }, singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("diary_search"))
    val active = listOf(filter.query.isNotBlank(), filter.category != null, filter.venueMode != VenueFilterMode.ALL,
        filter.startDay != null, filter.endDay != null, filter.minimumRating != null, filter.maximumRating != null).count { it }
    TextButton(onClick = { expanded = !expanded }, modifier = Modifier.testTag("diary_filters")) {
        Text(stringResource(if (active == 0) R.string.filter_options else R.string.filter_options_active, active))
    }
    if (active > 0) TextButton(onClick = { onChange { DiaryFilter() } }, modifier = Modifier.testTag("clear_diary_filters")) {
        Text(stringResource(R.string.reset_filters))
    }
    if (expanded) {
        if (scope.productId == null) CategoryMenu(filter.category) { value -> onChange { it.copy(category = value) } }
        if (scope.venueId == null && !scope.withoutVenue) {
            val choices = listOf(MenuChoice<Pair<VenueFilterMode, String?>>("ALL", stringResource(R.string.all_venues), VenueFilterMode.ALL to null),
                MenuChoice<Pair<VenueFilterMode, String?>>("NONE", stringResource(R.string.no_venue), VenueFilterMode.NONE to null)) +
                index.venues.map { MenuChoice<Pair<VenueFilterMode, String?>>(it.venue.id, it.venue.name, VenueFilterMode.SELECTED to it.venue.id) }
            val selected = when (filter.venueMode) {
                VenueFilterMode.ALL -> stringResource(R.string.all_venues)
                VenueFilterMode.NONE -> stringResource(R.string.no_venue)
                VenueFilterMode.SELECTED -> index.venuesById[filter.venueId]?.name ?: stringResource(R.string.selected_venue_missing)
            }
            ChoiceMenu(stringResource(R.string.filter_venue), selected, choices, "diary_venue") { (mode, id) ->
                onChange { it.copy(venueMode = mode, venueId = id) }
            }
        }
        OutlinedButton(onClick = { dateField = "start" }, modifier = Modifier.fillMaxWidth().testTag("period_start")) {
            Text(stringResource(R.string.period_start, filter.startDay?.let(::formatDate) ?: stringResource(R.string.any_date)))
        }
        OutlinedButton(onClick = { dateField = "end" }, modifier = Modifier.fillMaxWidth().testTag("period_end")) {
            Text(stringResource(R.string.period_end, filter.endDay?.let(::formatDate) ?: stringResource(R.string.any_date)))
        }
        if (filter.startDay != null || filter.endDay != null) TextButton(onClick = {
            onChange { it.copy(startDay = null, endDay = null) }
        }) { Text(stringResource(R.string.clear_period)) }
        val ratings = listOf(MenuChoice<Int?>("ALL", stringResource(R.string.any_rating), null)) +
            (2..10).map { MenuChoice<Int?>(it.toString(), formatRating(it), it) }
        ChoiceMenu(stringResource(R.string.rating_minimum), filter.minimumRating?.let(::formatRating) ?: stringResource(R.string.any_rating),
            ratings, "rating_minimum") { value -> onChange { it.copy(minimumRating = value) } }
        ChoiceMenu(stringResource(R.string.rating_maximum), filter.maximumRating?.let(::formatRating) ?: stringResource(R.string.any_rating),
            ratings, "rating_maximum") { value -> onChange { it.copy(maximumRating = value) } }
    }
    dateField?.let { field ->
        key(field) {
            val initial = if (field == "start") filter.startDay else filter.endDay
            val date = rememberDatePickerState(initialSelectedDateMillis = initial?.let { BrowseRules.localDayToPicker(it) })
            DatePickerDialog(onDismissRequest = { dateField = null },
                confirmButton = { TextButton(onClick = {
                    date.selectedDateMillis?.let { utc ->
                        val local = BrowseRules.pickerDayToLocal(utc)
                        onChange { if (field == "start") it.copy(startDay = local) else it.copy(endDay = local) }
                    }
                    dateField = null
                }) { Text(stringResource(R.string.confirm_action)) } },
                dismissButton = { TextButton(onClick = { dateField = null }) { Text(stringResource(R.string.cancel_form)) } }) {
                DatePicker(date)
            }
        }
    }
}
