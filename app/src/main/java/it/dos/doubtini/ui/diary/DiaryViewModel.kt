package it.dos.doubtini.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.domain.DiaryRepository
import it.dos.doubtini.domain.Experience
import it.dos.doubtini.domain.Product
import it.dos.doubtini.domain.Venue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DiaryEntry(val experience: Experience, val product: Product, val venue: Venue?)
data class DiaryUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val entries: List<DiaryEntry> = emptyList(),
    val products: List<Product> = emptyList(),
    val venues: List<Venue> = emptyList(),
)

class DiaryViewModel(private val repository: DiaryRepository) : ViewModel() {
    private val _state = MutableStateFlow(DiaryUiState())
    val state: StateFlow<DiaryUiState> = _state.asStateFlow()
    private var job: Job? = null
    init { retry() }

    fun retry() {
        job?.cancel()
        job = viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = false)
            try {
                combine(repository.observeExperiences(), repository.observeProducts(), repository.observeVenues()) {
                    experiences, products, venues ->
                    val productById = products.associateBy { it.id }
                    val venueById = venues.associateBy { it.id }
                    DiaryUiState(loading = false, products = products, venues = venues,
                        entries = experiences.mapNotNull { experience ->
                            productById[experience.productId]?.let {
                                DiaryEntry(experience, it, venueById[experience.venueId])
                            }
                        })
                }.collect { _state.value = it }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { _state.value = _state.value.copy(loading = false, error = true) }
        }
    }
}
