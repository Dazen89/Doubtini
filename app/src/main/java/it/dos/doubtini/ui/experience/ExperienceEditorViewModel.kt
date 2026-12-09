package it.dos.doubtini.ui.experience

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

data class EditorUiState(
    val draft: ExperienceDraft,
    val products: List<Product> = emptyList(),
    val venues: List<Venue> = emptyList(),
    val originalPhoto: String? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val photoBusy: Boolean = false,
    val awaitingCamera: Boolean = false,
    val cameraUri: Uri? = null,
    val preview: Bitmap? = null,
    val photoError: Boolean = false,
    val errors: Set<EditorIssue> = emptySet(),
    val issue: EditorIssue? = null,
    val fatalLoadError: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val savedId: String? = null,
    val discarded: Boolean = false,
    val cleanupPending: Boolean = false,
)

class ExperienceEditorViewModel(
    private val repository: DiaryRepository,
    private val photos: PrivatePhotoStorage,
    private val savedState: SavedStateHandle,
    val editingId: String? = null,
    private val initialProductId: String? = null,
    private val initialVenueId: String? = null,
    private val initialVenueSuggested: Boolean = false,
) : ViewModel() {
    private val restored = savedState.get<Bundle>("draft")?.let(::draftFromBundle)
    private val initial = restored ?: ExperienceDraft().let {
        if (editingId != null) it.copy(experienceId = editingId) else it
    }
    private val _state = MutableStateFlow(EditorUiState(
        draft = initial,
        photoBusy = savedState.get<String>("captureName") != null,
        awaitingCamera = savedState.get<String>("captureName") != null,
    ))
    val state: StateFlow<EditorUiState> = _state.asStateFlow()
    private var original: Experience? = null
    private var loadJob: Job? = null
    private val saveGate = AtomicBoolean(false)

    init {
        photos.retainDraft(initial.ownerId)
        checkpoint(initial)
        load()
    }

    fun retryLoad() { load() }

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, fatalLoadError = false, issue = null) }
        loadJob = viewModelScope.launch {
            try {
                val committedId = savedState.get<String>("committedId")
                if (committedId != null ||
                    (editingId == null && repository.getExperience(initial.experienceId) != null)) {
                    finishSaved(committedId ?: initial.experienceId, false)
                    return@launch
                }
                if (editingId != null) {
                    val loaded = repository.getExperience(editingId)
                        ?: throw NoSuchElementException()
                    val expected = savedState.get<Long>("expectedUpdatedAt")
                    if (expected != null && expected != loaded.updatedAt) throw ExperienceConflictException()
                    original = loaded
                    savedState["expectedUpdatedAt"] = loaded.updatedAt
                    if (savedState.get<Boolean>("initialized") != true) {
                        val product = repository.getProduct(loaded.productId) ?: throw NoSuchElementException()
                        val venue = loaded.venueId?.let { repository.getVenue(it) }
                        replaceDraft(_state.value.draft.copy(
                            productQuery = product.name, selectedProductId = product.id,
                            category = product.category, venueQuery = venue?.name.orEmpty(),
                            selectedVenueId = venue?.id, rating = loaded.rating, consumedAt = loaded.consumedAt,
                            price = ExperienceFormRules.formatPrice(loaded.priceCents),
                            notes = loaded.notes.orEmpty(), dirty = false,
                        ))
                    }
                    _state.update { it.copy(originalPhoto = loaded.photoPath) }
                }
                if (editingId == null && savedState.get<Boolean>("initialized") != true) {
                    val product = initialProductId?.let { repository.getProduct(it) ?: throw NoSuchElementException() }
                    val venue = initialVenueId?.let { repository.getVenue(it) ?: throw NoSuchElementException() }
                    replaceDraft(_state.value.draft.copy(selectedProductId = product?.id,
                        productQuery = product?.name.orEmpty(), category = product?.category,
                        selectedVenueId = venue?.id, venueQuery = venue?.name.orEmpty(),
                        suggestedVenue = venue != null && initialVenueSuggested))
                }
                savedState["initialized"] = true
                restoreCapture()
                loadPreview()
                combine(repository.observeProducts(), repository.observeVenues()) { products, venues ->
                    products to venues
                }.collect { (products, venues) ->
                    val current = _state.value.draft
                    val refreshed = current.copy(
                        productQuery = products.firstOrNull { it.id == current.selectedProductId }?.name ?: current.productQuery,
                        venueQuery = venues.firstOrNull { it.id == current.selectedVenueId }?.name ?: current.venueQuery,
                    )
                    if (refreshed != current) replaceDraft(refreshed)
                    _state.update { it.copy(products = products, venues = venues, loading = false) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(loading = false, fatalLoadError = true, issue = when (error) {
                    is ExperienceConflictException -> EditorIssue.CONFLICT
                    is NoSuchElementException -> EditorIssue.NOT_FOUND
                    else -> EditorIssue.LOAD
                }) }
            }
        }
    }

    private suspend fun restoreCapture() {
        val name = savedState.get<String>("captureName") ?: return
        if (savedState.get<Boolean>("captureLaunched") != true) {
            try {
                val uri = photos.captureUri(initial.ownerId, name)
                _state.update { it.copy(cameraUri = uri, awaitingCamera = true, photoBusy = true) }
            } catch (_: Exception) {
                clearCapture()
                _state.update { it.copy(photoBusy = false, awaitingCamera = false, photoError = true) }
            }
        }
    }

    fun change(field: DraftField, value: String) = edit { current ->
        when (field) {
            DraftField.PRODUCT_QUERY -> current.copy(productQuery = value)
            DraftField.VENUE_QUERY -> current.copy(venueQuery = value)
            DraftField.PRODUCER -> current.copy(producer = value)
            DraftField.INGREDIENTS -> current.copy(ingredients = value)
            DraftField.VINTAGE -> current.copy(vintage = value)
            DraftField.SUBTYPE -> current.copy(subtype = value)
            DraftField.STYLE -> current.copy(style = value)
            DraftField.AGING -> current.copy(aging = value)
            DraftField.PRODUCT_NOTES -> current.copy(productNotes = value)
            DraftField.PRICE -> current.copy(price = value)
            DraftField.NOTES -> current.copy(notes = value)
        }
    }

    fun chooseProduct(product: Product) = edit {
        it.copy(selectedProductId = product.id, productQuery = product.name, createProduct = false,
            category = product.category)
    }
    fun createProduct() = edit { it.copy(selectedProductId = null, createProduct = true, category = null) }
    fun changeProduct() = edit {
        it.copy(selectedProductId = null, createProduct = false, productQuery = "", category = null)
    }
    fun chooseCategory(category: ProductCategory) = edit { it.copy(category = category) }
    fun chooseVenue(venue: Venue) = edit {
        it.copy(selectedVenueId = venue.id, venueQuery = venue.name, createVenue = false,
            venueLatitude = null, venueLongitude = null, suggestedVenue = false)
    }
    fun createVenue() = edit { it.copy(selectedVenueId = null, createVenue = true,
        venueLatitude = null, venueLongitude = null, suggestedVenue = false) }
    fun clearVenue() = edit { it.copy(selectedVenueId = null, createVenue = false, venueQuery = "",
        venueLatitude = null, venueLongitude = null, suggestedVenue = false) }
    fun setVenueCoordinates(latitude: Double, longitude: Double) {
        val state = _state.value
        if (!state.draft.createVenue || state.draft.selectedVenueId != null || state.saving || state.savedId != null) return
        require(LocationRules.validCoordinates(latitude, longitude))
        replaceDraft(state.draft.copy(venueLatitude = latitude, venueLongitude = longitude, dirty = true))
        _state.update { it.copy(errors = emptySet(), issue = null) }
    }
    fun removeVenueCoordinates() = edit { it.copy(venueLatitude = null, venueLongitude = null) }
    fun chooseRating(rating: Int) = edit { it.copy(rating = rating) }
    fun chooseConsumedAt(value: Long) = edit { it.copy(consumedAt = value) }
    fun toggleExtra() { replaceDraft(_state.value.draft.let { it.copy(extraExpanded = !it.extraExpanded) }) }

    private fun edit(transform: (ExperienceDraft) -> ExperienceDraft) {
        if (_state.value.saving || _state.value.photoBusy || _state.value.savedId != null) return
        replaceDraft(transform(_state.value.draft).copy(dirty = true))
        _state.update { it.copy(errors = emptySet(), issue = null) }
    }

    private fun replaceDraft(draft: ExperienceDraft) {
        checkpoint(draft)
        _state.update { it.copy(draft = draft) }
    }
    private fun checkpoint(draft: ExperienceDraft) { savedState["draft"] = draft.toBundle() }

    fun save() {
        val current = _state.value
        if (current.loading || current.fatalLoadError || current.photoBusy ||
            current.savedId != null || !saveGate.compareAndSet(false, true)) return
        val validation = ExperienceFormRules.validate(current.draft, current.products, current.venues, original)
        val command = validation.command
        if (command == null) {
            _state.update { it.copy(errors = validation.errors) }
            saveGate.set(false)
            return
        }
        _state.update { it.copy(saving = true, errors = emptySet(), issue = null) }
        viewModelScope.launch {
            try {
                val result = if (original == null) repository.addExperience(
                    command.experience, command.newProduct, command.newVenue, command.photoChange,
                ) else repository.updateExperience(
                    command.experience, savedState.get<Long>("expectedUpdatedAt")!!,
                    command.newProduct, command.newVenue, command.photoChange,
                )
                finishSaved(command.experience.id, result.cleanupPending)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                // A stable draft UUID also recovers a response lost after a successful insert.
                val committed = if (original == null) runCatching {
                    repository.getExperience(command.experience.id)
                }.getOrNull() else null
                if (committed != null) finishSaved(committed.id, false)
                else _state.update { it.copy(issue = if (error is ExperienceConflictException)
                    EditorIssue.CONFLICT else EditorIssue.SAVE) }
            } finally {
                _state.update { it.copy(saving = false) }
                if (_state.value.savedId == null) saveGate.set(false)
            }
        }
    }

    private suspend fun finishSaved(id: String, pending: Boolean) {
        savedState["committedId"] = id
        val discarded = runCatching { photos.discardOwner(initial.ownerId) }.getOrDefault(false)
        _state.update { it.copy(savedId = id, loading = false, cleanupPending = pending || !discarded) }
    }

    fun selectGalleryPhoto(uri: Uri?) {
        if (uri == null || _state.value.saving || _state.value.photoBusy) return
        _state.update { it.copy(photoBusy = true, photoError = false) }
        viewModelScope.launch {
            try { acceptPhoto(photos.stage(initial.ownerId, uri)) }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { _state.update { it.copy(photoError = true) } }
            finally { _state.update { it.copy(photoBusy = false) } }
        }
    }

    fun prepareCamera() {
        if (_state.value.saving || _state.value.photoBusy) return
        _state.update { it.copy(photoBusy = true, photoError = false) }
        viewModelScope.launch {
            try {
                val capture = photos.createCapture(initial.ownerId)
                savedState["captureName"] = capture.name
                savedState["captureLaunched"] = false
                _state.update { it.copy(cameraUri = capture.uri, awaitingCamera = true) }
            } catch (_: Exception) {
                _state.update { it.copy(photoBusy = false, photoError = true) }
            }
        }
    }

    fun markCameraLaunched() {
        savedState["captureLaunched"] = true
        _state.update { it.copy(cameraUri = null) }
    }

    fun cameraFinished(success: Boolean, launchFailed: Boolean = false) {
        val name = savedState.get<String>("captureName") ?: return
        _state.update { it.copy(photoBusy = true, awaitingCamera = false, cameraUri = null) }
        viewModelScope.launch {
            try {
                if (success) acceptPhoto(photos.importCapture(initial.ownerId, name))
                else photos.cancelCapture(initial.ownerId, name)
                if (launchFailed) _state.update { it.copy(photoError = true) }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { _state.update { it.copy(photoError = true) } }
            finally {
                clearCapture()
                _state.update { it.copy(photoBusy = false, awaitingCamera = false) }
            }
        }
    }

    private fun clearCapture() {
        savedState.remove<String>("captureName")
        savedState.remove<Boolean>("captureLaunched")
    }

    fun photoLaunchFailed() { _state.update { it.copy(photoError = true) } }

    private suspend fun acceptPhoto(photo: StagedPhoto) {
        val preview = try { photos.previewDraft(photo) } catch (error: Exception) {
            runCatching { photos.discard(photo) }; throw error
        }
        val old = _state.value.draft.stagedPhotoName
        replaceDraft(_state.value.draft.copy(photoAction = DraftPhotoAction.REPLACE,
            stagedPhotoName = photo.name, dirty = true))
        _state.update { it.copy(preview = preview, photoError = false) }
        if (old != null) runCatching { photos.discard(StagedPhoto(initial.ownerId, old)) }
    }

    fun removePhoto() {
        if (_state.value.photoBusy || _state.value.saving) return
        val old = _state.value.draft.stagedPhotoName
        replaceDraft(_state.value.draft.copy(photoAction = DraftPhotoAction.REMOVE,
            stagedPhotoName = null, dirty = true))
        _state.update { it.copy(preview = null, photoError = false) }
        if (old != null) viewModelScope.launch {
            runCatching { photos.discard(StagedPhoto(initial.ownerId, old)) }
        }
    }

    private suspend fun loadPreview() {
        val draft = _state.value.draft
        val result = runCatching {
            when (draft.photoAction) {
                DraftPhotoAction.REPLACE -> photos.previewDraft(StagedPhoto(draft.ownerId, draft.stagedPhotoName!!))
                DraftPhotoAction.KEEP -> original?.photoPath?.let { photos.previewSaved(it) }
                DraftPhotoAction.REMOVE -> null
            }
        }
        _state.update {
            if (it.draft.photoAction != draft.photoAction || it.draft.stagedPhotoName != draft.stagedPhotoName) it
            else it.copy(preview = result.getOrNull(), photoError = result.isFailure)
        }
    }

    fun requestBack() {
        if (_state.value.saving || _state.value.photoBusy) return
        if (_state.value.draft.dirty) _state.update { it.copy(showDiscardDialog = true) }
        else discardDraft()
    }
    fun continueEditing() { _state.update { it.copy(showDiscardDialog = false) } }
    fun discardDraft() {
        if (_state.value.saving) return
        _state.update { it.copy(showDiscardDialog = false, saving = true) }
        viewModelScope.launch {
            val success = runCatching { photos.discardOwner(initial.ownerId) }.getOrDefault(false)
            _state.update { it.copy(discarded = true, saving = false, cleanupPending = !success) }
        }
    }

    override fun onCleared() {
        photos.releaseDraft(initial.ownerId)
        super.onCleared()
    }
}
