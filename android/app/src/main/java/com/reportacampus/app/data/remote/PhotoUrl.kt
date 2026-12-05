package com.reportacampus.app.data.remote

import com.reportacampus.app.BuildConfig

// La API arma las URLs de las fotos con su APP_URL (http://localhost:8000/...).
// Desde el emulador "localhost" es el propio emulador, asi que se cambia por BASE_URL.
private val localhostRegex = Regex("^https?://(localhost|127\\.0\\.0\\.1)(:\\d+)?/")

fun fixPhotoUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null
    return url.replace(localhostRegex, BuildConfig.BASE_URL)
}
