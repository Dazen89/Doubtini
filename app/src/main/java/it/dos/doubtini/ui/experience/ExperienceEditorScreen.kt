package it.dos.doubtini.ui.experience

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.dos.doubtini.ui.components.*
import it.dos.doubtini.R
import it.dos.doubtini.domain.ProductCategory
import it.dos.doubtini.ui.components.ScreenContent
import it.dos.doubtini.ui.location.*
import it.dos.doubtini.domain.LocationPermission
import java.util.Calendar
import java.util.TimeZone

/** Grant only the single controlled capture URI; no camera or general media permission. */
class PrivateTakePicture : ActivityResultContracts.TakePicture() {
    override fun createIntent(context: Context, input: Uri): Intent =
        super.createIntent(context, input).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            clipData = ClipData.newRawUri("Doubtini", input)
        }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExperienceEditorScreen(
    model: ExperienceEditorViewModel,
    registerBack: ((() -> Unit) -> (() -> Unit)),
    onSaved: (String, Boolean) -> Unit,
    onDiscarded: (Boolean) -> Unit,
    geolocation: GeolocationViewModel? = null,
) {
    val state by model.state.collectAsStateWithLifecycle()
    val draft = state.draft
    val enabled = !state.loading && !state.saving && !state.photoBusy && !state.fatalLoadError
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        model.selectGalleryPhoto(it)
    }
    val camera = rememberLauncherForActivityResult(PrivateTakePicture()) { model.cameraFinished(it) }
    BackHandler { model.requestBack() }
    DisposableEffect(model) {
        val unregister = registerBack { model.requestBack() }
        onDispose { unregister() }
    }
    LaunchedEffect(state.savedId, state.discarded) {
        state.savedId?.let { onSaved(it, state.cleanupPending) }
        if (state.discarded) onDiscarded(state.cleanupPending)
    }
    LaunchedEffect(state.cameraUri) {
        state.cameraUri?.let {
            model.markCameraLaunched()
            try { camera.launch(it) } catch (_: Exception) { model.cameraFinished(false, launchFailed = true) }
        }
    }
    Column(Modifier.fillMaxSize().imePadding().testTag("experience_editor")) {
        Box(Modifier.weight(1f)) {
            ScreenContent() {
                if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.issue?.let { issue ->
                    Text(stringResource(issue.messageResource()), color = MaterialTheme.colorScheme.error)
                    if (issue == EditorIssue.LOAD) TextButton(onClick = model::retryLoad) {
                        Text(stringResource(R.string.retry_action))
                    }
                }
                FormSection(stringResource(R.string.editor_product_section)) { ProductFields(state, model, enabled) }
                FormSection(stringResource(R.string.rating_label)) {
                    RatingStars(draft.rating?.div(2.0), starSize = 32.dp)
                    Text(draft.rating?.let { stringResource(R.string.rating_display, formatRating(it)) }
                        ?: stringResource(R.string.rating_unselected), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (2..10).forEach { value ->
                            val description = stringResource(R.string.rating_choice, formatRating(value))
                            AmberChip(
                                selected = draft.rating == value,
                                onClick = { model.chooseRating(value) },
                                enabled = enabled,
                                label = { Text(formatRating(value)) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("rating_$value").semantics { contentDescription = description },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                ),
                            )
                        }
                    }
                    InlineIssue(EditorIssue.RATING, state.errors)
                }
                FormSection(stringResource(R.string.editor_context_section)) { VenueField(state, model, enabled, geolocation) }
                FormSection(stringResource(R.string.consumption_label)) {
                    QuietButton(onClick = { showDate = true }, enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("consumption_date")) {
                        Text(stringResource(R.string.consumption_date, formatDate(draft.consumedAt)))
                    }
                    QuietButton(onClick = { showTime = true }, enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("consumption_time")) {
                        Text(stringResource(R.string.consumption_time, formatTime(draft.consumedAt)))
                    }
                }
                OutlinedTextField(
                    value = draft.price, onValueChange = { model.change(DraftField.PRICE, it) },
                    label = { Text(stringResource(R.string.price_label)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), enabled = enabled,
                    isError = EditorIssue.PRICE in state.errors,
                    supportingText = { InlineIssue(EditorIssue.PRICE, state.errors) },
                    modifier = Modifier.fillMaxWidth().testTag("price_input"),
                )
                OutlinedTextField(
                    value = draft.notes, onValueChange = { model.change(DraftField.NOTES, it) },
                    label = { Text(stringResource(R.string.notes_label)) }, minLines = 2,
                    enabled = enabled, modifier = Modifier.fillMaxWidth().testTag("notes_input"),
                )
                FormSection(stringResource(R.string.photo_label)) {
                    if (state.preview == null && !state.photoBusy) Text(stringResource(R.string.photo_empty_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    state.preview?.let {
                        Image(it.asImageBitmap(), stringResource(R.string.photo_preview),
                            Modifier.fillMaxWidth().heightIn(max = 300.dp).testTag("photo_preview"),
                            contentScale = ContentScale.Fit)
                    }
                    if (state.photoBusy) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(stringResource(R.string.photo_processing))
                    }
                    if (state.awaitingCamera) {
                        TextButton(onClick = { model.cameraFinished(false) }) {
                            Text(stringResource(R.string.photo_cancel_camera))
                        }
                    }
                    if (state.photoError) Text(stringResource(R.string.photo_load_failed),
                        color = MaterialTheme.colorScheme.error)
                    InlineIssue(EditorIssue.PHOTO, state.errors)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuietButton(
                            enabled = enabled,
                            onClick = {
                                try { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                                catch (_: Exception) { model.photoLaunchFailed() }
                            },
                            modifier = Modifier.testTag("photo_gallery"),
                        ) { Text(stringResource(R.string.photo_gallery)) }
                        QuietButton(onClick = model::prepareCamera, enabled = enabled,
                            modifier = Modifier.testTag("photo_camera")) {
                            Text(stringResource(R.string.photo_camera))
                        }
                    }
                    val hasPhoto = draft.photoAction == DraftPhotoAction.REPLACE ||
                        (draft.photoAction == DraftPhotoAction.KEEP && state.originalPhoto != null)
                    if (hasPhoto) TextButton(onClick = model::removePhoto, enabled = enabled,
                        modifier = Modifier.testTag("photo_remove")) {
                        Text(stringResource(R.string.photo_remove))
                    }
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp)) {
                if (state.errors.isNotEmpty()) Text(stringResource(R.string.error_validation_summary),
                    color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("validation_summary"))
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = model::requestBack, enabled = !state.saving && !state.photoBusy,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("cancel_form")) {
                        Text(stringResource(R.string.cancel_form))
                    }
                    AmberButton(onClick = model::save, enabled = enabled,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_experience")) {
                        Text(stringResource(if (state.saving) R.string.saving_experience
                            else if (model.editingId == null) R.string.save_experience else R.string.save_changes))
                    }
                }
                }
            }
        }
    }
    if (state.showDiscardDialog) AlertDialog(
        onDismissRequest = model::continueEditing,
        title = { Text(stringResource(R.string.discard_title)) },
        text = { Text(stringResource(R.string.discard_message)) },
        confirmButton = { TextButton(onClick = model::discardDraft, modifier = Modifier.testTag("confirm_discard")) {
            Text(stringResource(R.string.discard_confirm))
        } },
        dismissButton = { TextButton(onClick = model::continueEditing) { Text(stringResource(R.string.keep_editing)) } },
    )
    if (showDate) {
        val originalDate = Calendar.getInstance().apply { timeInMillis = draft.consumedAt }
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(originalDate.get(Calendar.YEAR), originalDate.get(Calendar.MONTH), originalDate.get(Calendar.DAY_OF_MONTH))
        }
        val date = rememberDatePickerState(initialSelectedDateMillis = utc.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = { TextButton(onClick = {
                date.selectedDateMillis?.let { value ->
                    val selected = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = value }
                    originalDate.set(selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH))
                    model.chooseConsumedAt(originalDate.timeInMillis)
                }
                showDate = false
            }) { Text(stringResource(R.string.confirm_action)) } },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text(stringResource(R.string.cancel_form)) } },
        ) { DatePicker(state = date) }
    }
    if (showTime) {
        val originalTime = Calendar.getInstance().apply { timeInMillis = draft.consumedAt }
        val time = rememberTimePickerState(originalTime.get(Calendar.HOUR_OF_DAY), originalTime.get(Calendar.MINUTE), true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text(stringResource(R.string.consumption_label)) },
            text = { TimeInput(state = time) },
            confirmButton = { TextButton(onClick = {
                originalTime.set(Calendar.HOUR_OF_DAY, time.hour)
                originalTime.set(Calendar.MINUTE, time.minute)
                originalTime.set(Calendar.SECOND, 0)
                originalTime.set(Calendar.MILLISECOND, 0)
                model.chooseConsumedAt(originalTime.timeInMillis)
                showTime = false
            }) { Text(stringResource(R.string.confirm_action)) } },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text(stringResource(R.string.cancel_form)) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductFields(state: EditorUiState, model: ExperienceEditorViewModel, enabled: Boolean) {
    val draft = state.draft
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = draft.productQuery, onValueChange = { model.change(DraftField.PRODUCT_QUERY, it) },
            label = { Text(stringResource(R.string.product_label)) },
            placeholder = { Text(stringResource(R.string.product_hint)) },
            readOnly = draft.selectedProductId != null, singleLine = true, enabled = enabled,
            isError = EditorIssue.PRODUCT in state.errors,
            modifier = Modifier.fillMaxWidth().testTag("product_query"),
            supportingText = { InlineIssue(EditorIssue.PRODUCT, state.errors) },
        )
        val selected = state.products.firstOrNull { it.id == draft.selectedProductId }
        if (selected != null) {
            Text(listOfNotNull(stringResource(selected.category.labelResource()), selected.producer).joinToString(" · "),
                modifier = Modifier.testTag("selected_product"))
            TextButton(onClick = model::changeProduct, enabled = enabled) {
                Text(stringResource(R.string.change_product_action))
            }
        } else if (draft.createProduct) {
            Text(stringResource(R.string.new_product_selected))
            Text(stringResource(R.string.category_label), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductCategory.entries.forEach { category ->
                    AmberChip(
                        selected = draft.category == category, onClick = { model.chooseCategory(category) },
                        enabled = enabled, label = { Text(stringResource(category.labelResource())) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("category_${category.name}"),
                    )
                }
            }
            InlineIssue(EditorIssue.CATEGORY, state.errors)
            TextButton(onClick = model::changeProduct, enabled = enabled) {
                Text(stringResource(R.string.change_product_action))
            }
            if (draft.category != null) {
                TextButton(onClick = model::toggleExtra, enabled = enabled, modifier = Modifier.testTag("product_extra")) {
                    Text(stringResource(R.string.product_information))
                }
                if (draft.extraExpanded) {
                    val category = draft.category
                    if (category in setOf(ProductCategory.WINE, ProductCategory.BEER, ProductCategory.SPIRIT,
                            ProductCategory.NON_ALCOHOLIC)) {
                        ExtraField(draft.producer, DraftField.PRODUCER, if (category == ProductCategory.BEER)
                            R.string.brewery_label else R.string.producer_label, model, enabled)
                    }
                    when (category) {
                        ProductCategory.COCKTAIL -> ExtraField(draft.ingredients, DraftField.INGREDIENTS, R.string.ingredients_label, model, enabled)
                        ProductCategory.WINE -> {
                            ExtraField(draft.vintage, DraftField.VINTAGE, R.string.vintage_label, model, enabled)
                            ExtraField(draft.subtype, DraftField.SUBTYPE, R.string.subtype_label, model, enabled)
                        }
                        ProductCategory.BEER -> ExtraField(draft.style, DraftField.STYLE, R.string.style_label, model, enabled)
                        ProductCategory.SPIRIT -> ExtraField(draft.aging, DraftField.AGING, R.string.aging_label, model, enabled)
                        ProductCategory.NON_ALCOHOLIC -> ExtraField(draft.subtype, DraftField.SUBTYPE, R.string.subtype_label, model, enabled)
                        ProductCategory.OTHER -> ExtraField(draft.productNotes, DraftField.PRODUCT_NOTES, R.string.product_notes_label, model, enabled)
                    }
                }
            }
        } else if (draft.productQuery.isNotBlank()) {
            val matches = ExperienceFormRules.productSuggestions(draft.productQuery, state.products)
            matches.take(8).forEach { product ->
                QuietButton(onClick = { model.chooseProduct(product) }, enabled = enabled,
                    modifier = Modifier.fillMaxWidth().testTag("product_suggestion_${product.id}")) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(product.name)
                        Text(listOfNotNull(stringResource(product.category.labelResource()), product.producer).joinToString(" · "))
                    }
                }
            }
            if (matches.size > 8) Text(stringResource(R.string.show_more_matches))
            TextButton(onClick = model::createProduct, enabled = enabled, modifier = Modifier.testTag("new_product_action")) {
                Text(stringResource(R.string.create_product_action, draft.productQuery.trim()))
            }
        }
    }
}

@Composable
private fun ExtraField(value: String, field: DraftField, label: Int, model: ExperienceEditorViewModel, enabled: Boolean) {
    OutlinedTextField(value, onValueChange = { model.change(field, it) },
        label = { Text(stringResource(label)) }, enabled = enabled,
        modifier = Modifier.fillMaxWidth().testTag("extra_${field.name}"))
}

@Composable
private fun VenueField(state: EditorUiState, model: ExperienceEditorViewModel, enabled: Boolean,
    geolocation: GeolocationViewModel?) {
    val draft = state.draft
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (draft.suggestedVenue) Text(stringResource(R.string.geo_suggested_venue), modifier = Modifier.testTag("suggested_venue"))
        OutlinedTextField(value = draft.venueQuery, onValueChange = { model.change(DraftField.VENUE_QUERY, it) },
            label = { Text(stringResource(R.string.venue_label)) }, singleLine = true,
            readOnly = draft.selectedVenueId != null, enabled = enabled, isError = EditorIssue.VENUE in state.errors,
            supportingText = { InlineIssue(EditorIssue.VENUE, state.errors) },
            modifier = Modifier.fillMaxWidth().testTag("venue_query"))
        if (draft.selectedVenueId != null) {
            TextButton(onClick = model::clearVenue, enabled = enabled) { Text(stringResource(R.string.change_venue_action)) }
        } else if (draft.createVenue) Text(stringResource(R.string.new_venue_selected))
        else if (draft.venueQuery.isNotBlank()) {
            val matches = ExperienceFormRules.venueSuggestions(draft.venueQuery, state.venues)
            matches.take(8).forEach { venue ->
                QuietButton(onClick = { model.chooseVenue(venue) }, enabled = enabled,
                    modifier = Modifier.fillMaxWidth().testTag("venue_suggestion_${venue.id}")) { Text(venue.name) }
            }
            if (matches.size > 8) Text(stringResource(R.string.show_more_matches))
            TextButton(onClick = model::createVenue, enabled = enabled, modifier = Modifier.testTag("new_venue_action")) {
                Text(stringResource(R.string.create_venue_action, draft.venueQuery.trim()))
            }
        }
        if (draft.venueQuery.isNotEmpty()) TextButton(onClick = model::clearVenue, enabled = enabled,
            modifier = Modifier.testTag("no_venue_action")) { Text(stringResource(R.string.no_venue_action)) }
        if (draft.createVenue && geolocation != null) {
            val geo by geolocation.state.collectAsStateWithLifecycle()
            val capture = {
                geolocation.capture(draft.ownerId) { fix -> model.setVenueCoordinates(fix.latitude, fix.longitude) }
            }
            val requestPermission = rememberLocationPermissionRequest { capture() }
            DisposableEffect(geolocation, draft.ownerId) { onDispose { geolocation.cancelCapture(draft.ownerId) } }
            Text(stringResource(R.string.geo_capture_explanation))
            if (draft.venueLatitude != null) {
                Text(stringResource(R.string.geo_coordinates_attached), modifier = Modifier.testTag("venue_coordinates_attached"))
                TextButton(onClick = model::removeVenueCoordinates, enabled = enabled,
                    modifier = Modifier.testTag("remove_venue_coordinates")) { Text(stringResource(R.string.geo_remove_coordinates)) }
            } else {
                val busy = geo.captureOwner == draft.ownerId && geo.captureStatus == it.dos.doubtini.domain.GeoStatus.CHECKING
                QuietButton(onClick = {
                    if (geolocation.permission() == LocationPermission.NONE) requestPermission() else capture()
                }, enabled = enabled && !busy, modifier = Modifier.testTag("capture_venue_coordinates")) {
                    Text(stringResource(R.string.geo_capture_coordinates))
                }
                if (geo.captureOwner == draft.ownerId) geo.captureStatus?.let { Text(stringResource(it.messageResource())) }
                if (geo.captureOwner == draft.ownerId && geo.captureStatus in setOf(
                        it.dos.doubtini.domain.GeoStatus.DENIED, it.dos.doubtini.domain.GeoStatus.APPROXIMATE)) AndroidPermissionSettings()
            }
        }
    }
}

@Composable
private fun InlineIssue(issue: EditorIssue, errors: Set<EditorIssue>) {
    if (issue in errors) Text(stringResource(issue.messageResource()), color = MaterialTheme.colorScheme.error)
}
