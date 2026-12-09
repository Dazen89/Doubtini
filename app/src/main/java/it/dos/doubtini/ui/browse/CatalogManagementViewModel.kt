package it.dos.doubtini.ui.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

enum class CatalogIssue { EMPTY_NAME, WRITE, CONFLICT }
data class VenueDeletion(val version: Long, val experienceCount: Long)
data class CatalogManagementState(
    val renaming: Boolean = false, val name: String = "", val renameVersion: Long? = null,
    val deletion: VenueDeletion? = null, val working: Boolean = false,
    val issue: CatalogIssue? = null, val deleted: Boolean = false, val cleanupPending: Boolean = false,
)

class CatalogManagementViewModel(
    private val repository: DiaryRepository, val id: String, val isProduct: Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogManagementState())
    val state: StateFlow<CatalogManagementState> = _state.asStateFlow()
    private val gate = AtomicBoolean(false)

    fun requestRename(name: String, version: Long) {
        if (!_state.value.working) _state.value = CatalogManagementState(renaming = true, name = name, renameVersion = version)
    }
    fun changeName(value: String) { if (!_state.value.working) _state.update { it.copy(name = value, issue = null) } }
    fun dismiss() { if (!_state.value.working) _state.value = CatalogManagementState() }

    fun rename() {
        val current = _state.value
        val version = current.renameVersion ?: return
        if (current.name.isBlank()) { _state.update { it.copy(issue = CatalogIssue.EMPTY_NAME) }; return }
        if (!gate.compareAndSet(false, true)) return
        _state.update { it.copy(working = true, issue = null) }
        viewModelScope.launch {
            try {
                if (isProduct) repository.renameProduct(id, current.name, version)
                else repository.renameVenue(id, current.name, version)
                _state.value = CatalogManagementState()
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) { _state.update {
                if (error is CatalogConflictException) it.copy(renaming = false, renameVersion = null, issue = CatalogIssue.CONFLICT)
                else it.copy(issue = CatalogIssue.WRITE)
            } }
            finally { _state.update { it.copy(working = false) }; gate.set(false) }
        }
    }

    fun requestDelete(version: Long, count: Long) {
        check(!isProduct) { "Product deletion is forbidden" }
        if (!_state.value.working) _state.value = CatalogManagementState(deletion = VenueDeletion(version, count))
    }
    fun deleteVenue() {
        check(!isProduct) { "Product deletion is forbidden" }
        val confirmed = _state.value.deletion ?: return
        if (!gate.compareAndSet(false, true)) return
        _state.update { it.copy(working = true, issue = null) }
        viewModelScope.launch {
            try {
                val outcome = repository.deleteVenue(id, confirmed.version, confirmed.experienceCount)
                _state.update { it.copy(deleted = true, cleanupPending = outcome.cleanupPending) }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                _state.update { it.copy(deletion = null, issue =
                    if (error is CatalogConflictException) CatalogIssue.CONFLICT else CatalogIssue.WRITE) }
            } finally { _state.update { it.copy(working = false) }; if (!_state.value.deleted) gate.set(false) }
        }
    }
}
