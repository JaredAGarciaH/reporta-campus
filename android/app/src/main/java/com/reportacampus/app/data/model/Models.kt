package com.reportacampus.app.data.model

import com.google.gson.annotations.SerializedName

// Modelos que coinciden con el JSON que regresa la API de Laravel

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
)

data class AuthResponse(
    val user: User,
    val token: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)

data class Category(
    val id: Int,
    val name: String,
)

data class SimpleUser(
    val id: Int,
    val name: String,
)

data class Comment(
    val id: Int,
    val body: String,
    val user: SimpleUser,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("can_delete") val canDelete: Boolean,
)

data class Report(
    val id: Int,
    val title: String,
    val description: String,
    val location: String?,
    val status: String,
    val category: Category,
    val user: SimpleUser,
    @SerializedName("photo_url") val photoUrl: String?,
    @SerializedName("comments_count") val commentsCount: Int,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("can_delete") val canDelete: Boolean,
    val comments: List<Comment>?,
)

// Respuesta con un solo objeto o lista: { "data": ... }
data class DataResponse<T>(
    val data: T,
)

data class PageMeta(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    val total: Int,
)

// Respuesta paginada: { "data": [...], "meta": {...} }
data class PagedResponse<T>(
    val data: List<T>,
    val meta: PageMeta,
)

data class MessageResponse(
    val message: String?,
)

// Lo que manda Laravel cuando hay error: { "message": "...", "errors": { "campo": ["..."] } }
data class ApiErrorBody(
    val message: String?,
    val errors: Map<String, List<String>>?,
)

// cuerpo para PATCH /api/reports/{id}/status (solo admin)
data class StatusRequest(val status: String)
