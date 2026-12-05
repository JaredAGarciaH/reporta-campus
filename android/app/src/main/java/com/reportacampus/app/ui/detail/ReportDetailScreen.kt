package com.reportacampus.app.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.reportacampus.app.ReportaCampusApp
import com.reportacampus.app.data.model.Comment
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.remote.fixPhotoUrl
import com.reportacampus.app.ui.components.CenterMessage
import com.reportacampus.app.ui.components.ReportStatus
import com.reportacampus.app.ui.components.StatusBadge
import com.reportacampus.app.ui.components.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportId: Int,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onStatusChanged: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as ReportaCampusApp
    val vm: ReportDetailViewModel = viewModel { ReportDetailViewModel(reportId, app.reportRepository) }
    val state = vm.state
    var confirmDelete by remember { mutableStateOf(false) }
    // el selector de estado solo se muestra si el usuario guardado es admin
    val isAdmin = app.tokenStore.session.collectAsState(initial = null).value?.isAdmin == true

    LaunchedEffect(state.deleted) {
        if (state.deleted) onDeleted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del reporte") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    // el boton de borrar solo sale si la API dice que se puede
                    if (state.report?.canDelete == true) {
                        IconButton(onClick = { confirmDelete = true }, enabled = !state.deleting) {
                            Icon(Icons.Default.Delete, contentDescription = "Borrar reporte")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> CenterMessage(state.error, "Reintentar", vm::load)
                state.report != null -> DetailContent(
                    report = state.report,
                    deleteError = state.deleteError,
                    isAdmin = isAdmin,
                    savingStatus = state.savingStatus,
                    statusError = state.statusError,
                    onChangeStatus = { vm.changeStatus(it, onStatusChanged) },
                )
            }
            if (state.deleting) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Borrar reporte?") },
            text = { Text("Se borrará el reporte, su foto y sus comentarios. No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete()
                }) { Text("Borrar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun DetailContent(
    report: Report,
    deleteError: String?,
    isAdmin: Boolean,
    savingStatus: Boolean,
    statusError: String?,
    onChangeStatus: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        val photo = fixPhotoUrl(report.photoUrl)
        if (photo != null) {
            AsyncImage(
                model = photo,
                contentDescription = "Foto del reporte",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.height(16.dp))
        }

        if (deleteError != null) {
            Text(deleteError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
        }

        Text(report.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        StatusBadge(report.status)
        Spacer(Modifier.height(16.dp))

        if (isAdmin) {
            StatusSelector(report.status, savingStatus, statusError, onChangeStatus)
            Spacer(Modifier.height(16.dp))
        }

        Text(report.description, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))

        InfoRow("Categoría", report.category.name)
        InfoRow("Ubicación", report.location?.takeIf { it.isNotBlank() } ?: "Sin ubicación")
        InfoRow("Reportado por", report.user.name)
        InfoRow("Fecha", formatDate(report.createdAt))

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))

        val comments = report.comments.orEmpty()
        Text(
            "Comentarios (${comments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        if (comments.isEmpty()) {
            Text("Todavía no hay comentarios.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                comments.forEach { CommentItem(it) }
            }
        }
    }
}

// Botones para que el admin cambie el estado (PATCH /api/reports/{id}/status)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusSelector(
    current: String,
    saving: Boolean,
    error: String?,
    onChange: (String) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Cambiar estado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        }
        Spacer(Modifier.height(8.dp))
        val options = ReportStatus.entries
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, s ->
                SegmentedButton(
                    selected = current == s.value,
                    onClick = { onChange(s.value) },
                    enabled = !saving,
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                ) { Text(s.label) }
            }
        }
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text("$label: ", fontWeight = FontWeight.SemiBold)
        Text(value)
    }
}

@Composable
private fun CommentItem(comment: Comment) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(comment.user.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(
                    formatDate(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(comment.body)
        }
    }
}
