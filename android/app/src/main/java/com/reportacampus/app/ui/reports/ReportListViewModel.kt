package com.reportacampus.app.ui.reports

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.remote.ApiException
import com.reportacampus.app.data.repository.AuthRepository
import com.reportacampus.app.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class ReportListUiState(
    val reports: List<Report> = emptyList(),
    val status: String? = null,      // null = todos
    val mine: Boolean = false,       // switch "Mis reportes"
    val page: Int = 1,
    val lastPage: Int = 1,
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

class ReportListViewModel(
    private val reports: ReportRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    var state by mutableStateOf(ReportListUiState())
        private set

    private var job: Job? = null

    init {
        load()
    }

    // carga la primera pagina con los filtros actuales
    fun load() {
        job?.cancel()
        state = state.copy(loading = true, error = null)
        job = viewModelScope.launch {
            state = try {
                val result = reports.reports(state.status, state.mine, page = 1)
                state.copy(
                    reports = result.data,
                    page = result.meta.currentPage,
                    lastPage = result.meta.lastPage,
                    loading = false,
                )
            } catch (e: ApiException) {
                state.copy(loading = false, error = e.message)
            }
        }
    }

    // la API regresa de 15 en 15, este boton trae la siguiente pagina
    fun loadMore() {
        if (state.loadingMore || state.page >= state.lastPage) return
        state = state.copy(loadingMore = true)
        viewModelScope.launch {
            state = try {
                val result = reports.reports(state.status, state.mine, page = state.page + 1)
                state.copy(
                    reports = state.reports + result.data,
                    page = result.meta.currentPage,
                    lastPage = result.meta.lastPage,
                    loadingMore = false,
                )
            } catch (e: ApiException) {
                state.copy(loadingMore = false, error = e.message)
            }
        }
    }

    fun setStatus(status: String?) {
        if (status == state.status) return
        state = state.copy(status = status)
        load()
    }

    fun setMine(mine: Boolean) {
        state = state.copy(mine = mine)
        load()
    }

    fun logout() {
        viewModelScope.launch { auth.logout() }
    }
}
