package com.reportacampus.app.data.remote

import com.google.gson.Gson
import com.reportacampus.app.data.model.ApiErrorBody
import retrofit2.HttpException
import java.io.IOException

// Error de la API ya convertido a algo facil de mostrar en pantalla
class ApiException(
    override val message: String,
    val code: Int = 0,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception(message)

// Ejecuta una llamada a la API y convierte cualquier error en ApiException
suspend fun <T> apiCall(block: suspend () -> T): T {
    try {
        return block()
    } catch (e: HttpException) {
        throw e.toApiException()
    } catch (e: IOException) {
        throw ApiException("No se pudo conectar con el servidor. Revisa que la API este encendida.")
    }
}

fun HttpException.toApiException(): ApiException {
    val body = try {
        response()?.errorBody()?.string()?.let { Gson().fromJson(it, ApiErrorBody::class.java) }
    } catch (e: Exception) {
        null
    }

    // de cada campo solo se muestra el primer error
    val fields = body?.errors?.mapValues { it.value.firstOrNull().orEmpty() } ?: emptyMap()

    val message = when {
        fields.isNotEmpty() -> fields.values.first()
        !body?.message.isNullOrBlank() -> body.message.orEmpty()
        else -> "Ocurrio un error (codigo ${code()})"
    }

    return ApiException(message, code(), fields)
}
