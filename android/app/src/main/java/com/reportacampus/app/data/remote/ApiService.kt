package com.reportacampus.app.data.remote

import com.reportacampus.app.data.model.AuthResponse
import com.reportacampus.app.data.model.Category
import com.reportacampus.app.data.model.DataResponse
import com.reportacampus.app.data.model.LoginRequest
import com.reportacampus.app.data.model.MessageResponse
import com.reportacampus.app.data.model.PagedResponse
import com.reportacampus.app.data.model.RegisterRequest
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.model.StatusRequest
import com.reportacampus.app.data.model.User
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Todas las rutas de la API que usa la app
interface ApiService {

    @POST("api/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/logout")
    suspend fun logout(): MessageResponse

    @GET("api/me")
    suspend fun me(): User

    @GET("api/categories")
    suspend fun categories(): DataResponse<List<Category>>

    @GET("api/reports")
    suspend fun reports(
        @Query("status") status: String? = null,
        @Query("mine") mine: Int? = null,
        @Query("page") page: Int = 1,
    ): PagedResponse<Report>

    @GET("api/reports/{id}")
    suspend fun report(@Path("id") id: Int): DataResponse<Report>

    @Multipart
    @POST("api/reports")
    suspend fun createReport(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("location") location: RequestBody?,
        @Part photo: MultipartBody.Part?,
    ): DataResponse<Report>

    @PATCH("api/reports/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: StatusRequest): DataResponse<Report>

    @DELETE("api/reports/{id}")
    suspend fun deleteReport(@Path("id") id: Int): Response<Unit>
}
