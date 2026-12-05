package com.reportacampus.app.data.remote

import com.reportacampus.app.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Agrega a cada peticion los headers que pide la API.
// Si la API responde 401 (token vencido o borrado) se borra la sesion
// y la app regresa sola a la pantalla de login.
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.token() }

        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer $token") }
            .build()

        val response = chain.proceed(request)

        if (response.code == 401 && token != null) {
            runBlocking { tokenStore.clear() }
        }

        return response
    }
}
