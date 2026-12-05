package com.reportacampus.app

import android.app.Application
import com.reportacampus.app.data.local.TokenStore
import com.reportacampus.app.data.remote.ApiClient
import com.reportacampus.app.data.repository.AuthRepository
import com.reportacampus.app.data.repository.ReportRepository

// Se crea una sola vez cuando abre la app y guarda las piezas que comparten las pantallas
class ReportaCampusApp : Application() {

    lateinit var tokenStore: TokenStore
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var reportRepository: ReportRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
        val api = ApiClient.create(tokenStore)
        authRepository = AuthRepository(api, tokenStore)
        reportRepository = ReportRepository(api)
    }
}
