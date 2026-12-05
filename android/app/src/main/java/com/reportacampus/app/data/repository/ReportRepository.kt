package com.reportacampus.app.data.repository

import com.reportacampus.app.data.model.Category
import com.reportacampus.app.data.model.PagedResponse
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.model.StatusRequest
import com.reportacampus.app.data.remote.ApiService
import com.reportacampus.app.data.remote.apiCall
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// Todo lo de reportes y categorias
class ReportRepository(private val api: ApiService) {

    suspend fun reports(status: String?, mine: Boolean, page: Int = 1): PagedResponse<Report> =
        apiCall { api.reports(status = status, mine = if (mine) 1 else null, page = page) }

    suspend fun report(id: Int): Report = apiCall { api.report(id).data }

    suspend fun categories(): List<Category> = apiCall { api.categories().data }

    suspend fun createReport(
        title: String,
        description: String,
        categoryId: Int,
        location: String?,
        photoJpeg: ByteArray?,
    ): Report {
        val text = "text/plain".toMediaType()

        val photoPart = photoJpeg?.let {
            MultipartBody.Part.createFormData(
                "photo",
                "foto.jpg",
                it.toRequestBody("image/jpeg".toMediaType()),
            )
        }

        return apiCall {
            api.createReport(
                title = title.trim().toRequestBody(text),
                description = description.trim().toRequestBody(text),
                categoryId = categoryId.toString().toRequestBody(text),
                location = location?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(text),
                photo = photoPart,
            ).data
        }
    }

    // solo el admin puede (la API responde 403 a los alumnos)
    suspend fun updateStatus(id: Int, status: String): Report =
        apiCall { api.updateStatus(id, StatusRequest(status)).data }

    suspend fun deleteReport(id: Int) {
        apiCall {
            val response = api.deleteReport(id)
            if (!response.isSuccessful) throw retrofit2.HttpException(response)
        }
    }
}
