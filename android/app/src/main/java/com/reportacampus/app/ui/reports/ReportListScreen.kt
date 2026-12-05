package com.reportacampus.app.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.reportacampus.app.ReportaCampusApp
import com.reportacampus.app.data.model.Report
import com.reportacampus.app.data.remote.fixPhotoUrl
import com.reportacampus.app.ui.components.CenterMessage
import com.reportacampus.app.ui.components.ReportStatus
import com.reportacampus.app.ui.components.StatusBadge
import com.reportacampus.app.ui.components.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListScreen(
    refreshRequested: Boolean,
    onRefreshHandled: () -> Unit,
    onOpenReport: (Int) -> Unit,
    onNewReport: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as ReportaCampusApp
    val vm: ReportListViewModel = viewModel { ReportListViewModel(app.reportRepository, app.authRepository) }
    val state = vm.state
    var menuOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // si llega un reporte nuevo arriba (o cambian los filtros) se sube al inicio de la lista
    LaunchedEffect(state.reports.firstOrNull()?.id) {
        listState.scrollToItem(0)
    }

    // cuando otra pantalla crea o borra un reporte, se recarga la lista
    LaunchedEffect(refreshRequested) {
        if (refreshRequested) {
            vm.load()
            onRefreshHandled()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes") },
                actions = {
                    IconButton(onClick = vm::load) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menú")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                onClick = {
                                    menuOpen = false
                                    vm.logout()
                                },
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewReport) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo reporte")
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Filters(
                status = state.status,
                mine = state.mine,
                onStatus = vm::setStatus,
                onMine = vm::setMine,
            )

            PullToRefreshBox(
                isRefreshing = state.loading && state.reports.isNotEmpty(),
                onRefresh = vm::load,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.loading && state.reports.isEmpty() ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }

                    state.error != null && state.reports.isEmpty() ->
                        CenterMessage(state.error, "Reintentar", vm::load)

                    state.reports.isEmpty() ->
                        CenterMessage("No hay reportes con estos filtros.")

                    else -> LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(state.reports, key = { it.id }) { report ->
                            ReportCard(report, onClick = { onOpenReport(report.id) })
                        }
                        if (state.page < state.lastPage) {
                            item {
                                OutlinedButton(
                                    onClick = vm::loadMore,
                                    enabled = !state.loadingMore,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text(if (state.loadingMore) "Cargando..." else "Cargar más") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Filters(
    status: String?,
    mine: Boolean,
    onStatus: (String?) -> Unit,
    onMine: (Boolean) -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(selected = status == null, onClick = { onStatus(null) }, label = { Text("Todos") })
            ReportStatus.entries.forEach { s ->
                FilterChip(
                    selected = status == s.value,
                    onClick = { onStatus(s.value) },
                    label = { Text(s.label) },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Mis reportes", modifier = Modifier.weight(1f))
            Switch(checked = mine, onCheckedChange = onMine)
        }
    }
}

@Composable
private fun ReportCard(report: Report, onClick: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val photo = fixPhotoUrl(report.photoUrl)
            val thumbModifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp))
            if (photo != null) {
                AsyncImage(
                    model = photo,
                    contentDescription = "Foto del reporte",
                    contentScale = ContentScale.Crop,
                    modifier = thumbModifier,
                )
            } else {
                Box(
                    thumbModifier.background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Sin foto", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    report.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    report.category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(report.status)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatDate(report.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
