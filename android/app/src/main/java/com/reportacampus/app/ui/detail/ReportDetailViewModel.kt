package com.reportacampus.app.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.remote.ApiException
import com.reportacampus.app.data.repository.ReportRepository
import kotlinx.coroutines.launch

data class ReportDetailUiState(
    val report: Report? = null,
    val loading: Boolean = true,
    val error: String? = null,
    val deleting: Boolean = false,
    val deleted: Boolean = false,
    val deleteError: String? = null,
    val savingStatus: Boolean = false,
    val statusError: String? = null,
)

class ReportDetailViewModel(
    private val reportId: Int,
    private val repository: ReportRepository,
) : ViewModel() {

    var state by mutableStateOf(ReportDetailUiState())
        private set

    init {
        load()
    }

    fun load() {
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            state = try {
                state.copy(report = repository.report(reportId), loading = false)
            } catch (e: ApiException) {
                state.copy(loading = false, error = e.message)
            }
        }
    }

    // solo lo usa el admin; si sale bien se avisa para que la lista se recargue
    fun changeStatus(newStatus: String, onChanged: () -> Unit) {
        val current = state.report ?: return
        if (current.status == newStatus || state.savingStatus) return
        state = state.copy(savingStatus = true, statusError = null)
        viewModelScope.launch {
            state = try {
                val updated = repository.updateStatus(reportId, newStatus)
                onChanged()
                // la respuesta no trae los comentarios, por eso solo se cambia el estado
                state.copy(report = current.copy(status = updated.status), savingStatus = false)
            } catch (e: ApiException) {
                state.copy(savingStatus = false, statusError = e.message)
            }
        }
    }

    fun delete() {
        state = state.copy(deleting = true, deleteError = null)
        viewModelScope.launch {
            state = try {
                repository.deleteReport(reportId)
                state.copy(deleting = false, deleted = true)
            } catch (e: ApiException) {
                state.copy(deleting = false, deleteError = e.message)
            }
        }
    }
}
