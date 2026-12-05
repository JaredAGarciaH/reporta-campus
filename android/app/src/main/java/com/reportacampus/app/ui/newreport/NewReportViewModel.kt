package com.reportacampus.app.ui.newreport

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reportacampus.app.data.local.PhotoUtils
import com.reportacampus.app.data.model.Category
import com.reportacampus.app.data.remote.ApiException
import com.reportacampus.app.data.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class NewReportUiState(
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val categories: List<Category> = emptyList(),
    val category: Category? = null,
    val photoUri: Uri? = null,
    val loadingCategories: Boolean = true,
    val sending: Boolean = false,
    val created: Boolean = false,
    val error: String? = null,
    // errores por campo que manda la API (title, description, category_id, photo...)
    val fieldErrors: Map<String, String> = emptyMap(),
)

class NewReportViewModel(
    private val repository: ReportRepository,
    private val appContext: Context,
) : ViewModel() {

    var state by mutableStateOf(NewReportUiState())
        private set

    init {
        loadCategories()
    }

    fun loadCategories() {
        state = state.copy(loadingCategories = true, error = null)
        viewModelScope.launch {
            state = try {
                state.copy(categories = repository.categories(), loadingCategories = false)
            } catch (e: ApiException) {
                state.copy(loadingCategories = false, error = e.message)
            }
        }
    }

    fun onTitleChange(value: String) {
        state = state.copy(title = value, fieldErrors = state.fieldErrors - "title")
    }

    fun onDescriptionChange(value: String) {
        state = state.copy(description = value, fieldErrors = state.fieldErrors - "description")
    }

    fun onLocationChange(value: String) {
        state = state.copy(location = value, fieldErrors = state.fieldErrors - "location")
    }

    fun onCategoryChange(category: Category) {
        state = state.copy(category = category, fieldErrors = state.fieldErrors - "category_id")
    }

    fun onPhotoSelected(uri: Uri?) {
        state = state.copy(photoUri = uri, fieldErrors = state.fieldErrors - "photo")
    }

    fun send() {
        // revision rapida antes de mandar, la API vuelve a validar todo
        val errors = buildMap {
            if (state.title.isBlank()) put("title", "El titulo es obligatorio.")
            if (state.description.isBlank()) put("description", "La descripcion es obligatoria.")
            if (state.category == null) put("category_id", "Elige una categoria.")
        }
        if (errors.isNotEmpty()) {
            state = state.copy(fieldErrors = errors)
            return
        }

        state = state.copy(sending = true, error = null, fieldErrors = emptyMap())
        viewModelScope.launch {
            state = try {
                val photo = state.photoUri?.let { uri ->
                    withContext(Dispatchers.IO) { PhotoUtils.prepareForUpload(appContext, uri) }
                        ?: throw ApiException("No se pudo leer la foto, intenta con otra.")
                }
                repository.createReport(
                    title = state.title,
                    description = state.description,
                    categoryId = state.category!!.id,
                    location = state.location,
                    photoJpeg = photo,
                )
                state.copy(sending = false, created = true)
            } catch (e: ApiException) {
                state.copy(
                    sending = false,
                    fieldErrors = e.fieldErrors,
                    error = if (e.fieldErrors.isEmpty()) e.message else null,
                )
            }
        }
    }
}
