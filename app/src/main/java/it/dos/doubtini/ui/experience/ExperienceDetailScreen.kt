package it.dos.doubtini.ui.experience

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dos.doubtini.ui.theme.Interface
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.dos.doubtini.ui.components.*
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun ExperienceDetailScreen(
    model: ExperienceDetailViewModel,
    registerBack: ((() -> Unit) -> (() -> Unit)),
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: (Boolean) -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    DisposableEffect(model) {
        val unregister = registerBack { if (!model.state.value.deleting) onBack() }
        onDispose { unregister() }
    }
    BackHandler(enabled = state.deleting) { /* Finish the committed operation before leaving. */ }
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted(state.cleanupPending) }
    ScreenContent(modifier = Modifier.testTag("experience_detail")) {
        if (state.loading || state.deleting) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.issue?.let {
            Text(stringResource(it.messageResource()), color = MaterialTheme.colorScheme.error)
            if (it == EditorIssue.LOAD) TextButton(onClick = model::retry) {
                Text(stringResource(R.string.retry_action))
            }
        }
        state.experience?.let { experience ->
            state.preview?.let {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
                    Image(it.asImageBitmap(), stringResource(R.string.photo_preview),
                        Modifier.fillMaxWidth().heightIn(max = 360.dp).testTag("detail_photo"), contentScale = ContentScale.Fit)
                }
            }
            if (state.photoError) Text(stringResource(R.string.photo_unavailable), color = MaterialTheme.colorScheme.error)
            FormSection(stringResource(R.string.experience_detail_title)) {
            state.product?.let { product ->
                Text(product.name, style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.testTag("detail_product"))
                Text(stringResource(product.category.labelResource()), style = MaterialTheme.typography.titleMedium)
                // Only category-relevant identifying attributes were saved in the form.
                listOfNotNull(product.producer, product.ingredients, product.vintage, product.productSubtype,
                    product.style, product.aging, product.notes).filter { it.isNotBlank() }.forEach { Text(it) }
            }
            RatingStars(experience.rating / 2.0, starSize = 28.dp)
            Text(stringResource(R.string.rating_display, formatRating(experience.rating)),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 24.sp, lineHeight = 32.sp, fontFamily = Interface),
                modifier = Modifier.testTag("detail_rating"))
            Text(state.venue?.name ?: stringResource(R.string.no_venue), modifier = Modifier.testTag("detail_venue"))
            Text(formatConsumption(experience.consumedAt), modifier = Modifier.testTag("detail_consumption"))
            experience.priceCents?.let {
                Text(stringResource(R.string.price_display, ExperienceFormRules.formatPrice(it)))
            }
            experience.notes?.let { Text(it, modifier = Modifier.testTag("detail_notes")) }
            }
            AmberButton(onClick = onEdit, enabled = !state.deleting && state.issue != EditorIssue.NOT_FOUND,
                modifier = Modifier.fillMaxWidth().testTag("edit_experience")) {
                Text(stringResource(R.string.edit_experience_title))
            }
            QuietButton(onClick = model::requestDelete,
                enabled = !state.deleting && state.issue != EditorIssue.NOT_FOUND,
                modifier = Modifier.fillMaxWidth().testTag("delete_experience")) {
                Text(stringResource(R.string.delete_experience))
            }
        }
    }
    if (state.confirmingDelete) AlertDialog(
        onDismissRequest = model::cancelDelete,
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Text(stringResource(R.string.delete_message)) },
        confirmButton = { TextButton(onClick = model::confirmDelete, modifier = Modifier.testTag("confirm_delete")) {
            Text(stringResource(R.string.delete_confirm))
        } },
        dismissButton = { TextButton(onClick = model::cancelDelete, modifier = Modifier.testTag("cancel_delete")) {
            Text(stringResource(R.string.delete_cancel))
        } },
    )
}
