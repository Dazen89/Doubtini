package it.dos.doubtini.ui.browse

import android.graphics.Bitmap
import android.util.LruCache
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class BrowseCriteria(
    val productQuery: String = "", val category: ProductCategory? = null, val sort: ProductSort = ProductSort.NAME,
    val venueQuery: String = "", val homeQuery: String = "", val diary: DiaryFilter = DiaryFilter(),
)
data class BrowseState(
    val loading: Boolean = true, val error: Boolean = false,
    val index: CatalogIndex = CatalogIndex(), val criteria: BrowseCriteria = BrowseCriteria(),
    val products: List<ProductOverview> = emptyList(), val venues: List<VenueOverview> = emptyList(),
    val homeProducts: List<ProductOverview> = emptyList(), val homeVenues: List<VenueOverview> = emptyList(),
    val diary: DiaryResults = DiaryResults(emptyList(), emptyList()),
    val productPhotos: Map<String, String> = emptyMap(),
)

class BrowseViewModel(private val repository: DiaryRepository, private val photos: PrivatePhotoStorage) : ViewModel() {
    private val criteria = MutableStateFlow(BrowseCriteria())
    private val _state = MutableStateFlow(BrowseState())
    val state: StateFlow<BrowseState> = _state.asStateFlow()
    private var observation: Job? = null
    private val thumbnailLock = Mutex()
    private val thumbnails = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
        // Evicted bitmaps may still be displayed by Compose; let GC release them.
    }
    init { retry() }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun retry() {
        observation?.cancel()
        _state.update { it.copy(loading = true, error = false) }
        observation = viewModelScope.launch {
            try {
                val indexes = repository.observeCatalog().mapLatest { snapshot -> withContext(Dispatchers.Default) {
                    val index = BrowseRules.index(snapshot)
                    // First photo in the existing consumption order; one pass per catalog emission.
                    val photosByProduct = buildMap<String, String> {
                        index.entries.forEach { entry -> entry.experience.photoPath?.let { path ->
                            if (!containsKey(entry.product.id)) put(entry.product.id, path)
                        } }
                    }
                    index to photosByProduct
                } }
                combine(indexes, criteria) { indexed, filter -> Triple(indexed.first, indexed.second, filter) }
                    .mapLatest { (index, photosByProduct, filter) ->
                    withContext(Dispatchers.Default) {
                        BrowseState(loading = false, index = index, criteria = filter, productPhotos = photosByProduct,
                            products = BrowseRules.products(index.products, filter.productQuery, filter.category, filter.sort),
                            venues = BrowseRules.venues(index.venues, filter.venueQuery),
                            homeProducts = if (filter.homeQuery.isBlank()) emptyList() else
                                BrowseRules.products(index.products, filter.homeQuery, null, ProductSort.NAME),
                            homeVenues = if (filter.homeQuery.isBlank()) emptyList() else BrowseRules.venues(index.venues, filter.homeQuery),
                            diary = BrowseRules.diary(index.entries, filter.diary))
                    }
                }.collect { result -> if (result.criteria == criteria.value) _state.value = result }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { _state.update { it.copy(loading = false, error = true) } }
        }
    }

    fun change(transform: (BrowseCriteria) -> BrowseCriteria) {
        val next = transform(criteria.value)
        criteria.value = next
        _state.update { it.copy(criteria = next) } // Text input is immediate; results are computed off the UI thread.
    }
    fun changeDiary(transform: (DiaryFilter) -> DiaryFilter) = change { it.copy(diary = transform(it.diary)) }

    suspend fun thumbnail(name: String): Bitmap? = withContext(Dispatchers.IO) {
        thumbnailLock.withLock {
            thumbnails.get(name) ?: try { photos.thumbnailSaved(name).also { thumbnails.put(name, it) } }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { null }
        }
    }
}

data class HistoryState(val filter: DiaryFilter = DiaryFilter(), val results: DiaryResults = DiaryResults(emptyList(), emptyList()))

class HistoryViewModel(catalog: StateFlow<BrowseState>, val scope: HistoryScope) : ViewModel() {
    private val filter = MutableStateFlow(DiaryFilter())
    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()
    init {
        viewModelScope.launch {
            combine(catalog, filter) { source, criteria -> source.index.entries to criteria }.collectLatest { (entries, criteria) ->
                val results = withContext(Dispatchers.Default) { BrowseRules.diary(entries, criteria, scope) }
                if (criteria == filter.value) _state.value = HistoryState(criteria, results)
            }
        }
    }
    fun change(transform: (DiaryFilter) -> DiaryFilter) {
        val next = transform(filter.value); filter.value = next; _state.update { it.copy(filter = next) }
    }
}
