package com.reportacampus.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Estados de un reporte, con su texto y su color
enum class ReportStatus(val value: String, val label: String, val color: Color) {
    PENDIENTE("pendiente", "Pendiente", Color(0xFFF9A825)),
    EN_PROCESO("en_proceso", "En proceso", Color(0xFF1E88E5)),
    RESUELTO("resuelto", "Resuelto", Color(0xFF43A047));

    companion object {
        fun from(value: String) = entries.firstOrNull { it.value == value } ?: PENDIENTE
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val s = ReportStatus.from(status)
    Text(
        text = s.label,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(s.color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

// Mensaje centrado para errores o listas vacias, con boton opcional
@Composable
fun CenterMessage(text: String, buttonText: String? = null, onClick: () -> Unit = {}) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
            if (buttonText != null) {
                Button(onClick = onClick, modifier = Modifier.padding(top = 12.dp)) { Text(buttonText) }
            }
        }
    }
}

// "2026-11-29T11:51:58.000000Z" -> "29/11/2026 05:51" (en la hora del telefono)
fun formatDate(iso: String?): String {
    if (iso.isNullOrBlank() || iso.length < 19) return ""
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(iso.substring(0, 19)) ?: return ""
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(date)
    } catch (e: Exception) {
        ""
    }
}
