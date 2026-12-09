package it.dos.doubtini.ui.experience

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

data class ExperienceDetailState(
    val loading: Boolean = true,
    val experience: Experience? = null,
    val product: Product? = null,
    val venue: Venue? = null,
    val preview: Bitmap? = null,
    val photoError: Boolean = false,
    val issue: EditorIssue? = null,
    val confirmingDelete: Boolean = false,
    val deleting: Boolean = false,
    val deleted: Boolean = false,
    val cleanupPending: Boolean = false,
)

class ExperienceDetailViewModel(
    private val repository: DiaryRepository,
    private val photos: PrivatePhotoStorage,
    private val id: String,
) : ViewModel() {
    private val _state = MutableStateFlow(ExperienceDetailState())
    val state: StateFlow<ExperienceDetailState> = _state.asStateFlow()
    private var observation: Job? = null
    private val deleteGate = AtomicBoolean(false)
    private var confirmedVersion: Long? = null

    init { retry() }

    fun retry() {
        observation?.cancel()
        observation = viewModelScope.launch {
            _state.update { it.copy(loading = true, issue = null) }
            try {
                combine(repository.observeExperience(id), repository.observeProducts(), repository.observeVenues()) {
                    experience, products, venues -> Triple(experience, products, venues)
                }.collectLatest { (experience, products, venues) ->
                    if (experience == null) {
                        if (!_state.value.deleting && !_state.value.deleted) {
                            _state.update { it.copy(loading = false, experience = null, product = null,
                                venue = null, preview = null, photoError = false, confirmingDelete = false,
                                issue = EditorIssue.NOT_FOUND) }
                        }
                    } else {
                        val product = products.firstOrNull { it.id == experience.productId } ?: return@collectLatest
                        val venue = experience.venueId?.let { venueId -> venues.firstOrNull { it.id == venueId } }
                        if (experience.venueId != null && venue == null) return@collectLatest
                        _state.update { it.copy(loading = false, experience = experience, product = product,
                            venue = venue, preview = null, photoError = false, issue = null) }
                        experience.photoPath?.let { name ->
                            val preview = try { Result.success(photos.previewSaved(name)) }
                                catch (error: CancellationException) { throw error }
                                catch (error: Exception) { Result.failure(error) }
                            _state.update { it.copy(preview = preview.getOrNull(), photoError = preview.isFailure) }
                        }
                    }
                }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { _state.update { it.copy(loading = false, issue = EditorIssue.LOAD) } }
        }
    }

    fun requestDelete() {
        if (_state.value.deleting) return
        confirmedVersion = _state.value.experience?.updatedAt
        _state.update { it.copy(confirmingDelete = confirmedVersion != null) }
    }
    fun cancelDelete() { _state.update { it.copy(confirmingDelete = false) } }

    fun confirmDelete() {
        val version = confirmedVersion ?: return
        if (!deleteGate.compareAndSet(false, true)) return
        _state.update { it.copy(deleting = true, confirmingDelete = false, issue = null) }
        viewModelScope.launch {
            try {
                val result = repository.deleteExperience(id, version)
                _state.update { it.copy(deleted = true, cleanupPending = result.cleanupPending) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                _state.update { it.copy(issue = if (error is ExperienceConflictException)
                    EditorIssue.CONFLICT else EditorIssue.SAVE) }
            } finally {
                _state.update { it.copy(deleting = false) }
                if (!_state.value.deleted) deleteGate.set(false)
            }
        }
    }
}
