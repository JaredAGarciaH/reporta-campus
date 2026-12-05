package com.reportacampus.app.ui.newreport

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.reportacampus.app.ReportaCampusApp
import com.reportacampus.app.data.local.PhotoUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewReportScreen(
    onBack: () -> Unit,
    onCreated: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as ReportaCampusApp
    val vm: NewReportViewModel = viewModel { NewReportViewModel(app.reportRepository, app) }
    val state = vm.state

    // a donde la camara va a guardar la foto (se recuerda aunque se gire la pantalla)
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) vm.onPhotoSelected(pendingCameraUri)
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.onPhotoSelected(uri)
    }

    LaunchedEffect(state.created) {
        if (state.created) onCreated()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo reporte") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = vm::onTitleChange,
                label = { Text("Título") },
                singleLine = true,
                isError = state.fieldErrors["title"] != null,
                supportingText = state.fieldErrors["title"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = vm::onDescriptionChange,
                label = { Text("Descripción") },
                minLines = 3,
                isError = state.fieldErrors["description"] != null,
                supportingText = state.fieldErrors["description"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.location,
                onValueChange = vm::onLocationChange,
                label = { Text("Ubicación (opcional)") },
                placeholder = { Text("Ej. Edificio A, segundo piso") },
                singleLine = true,
                isError = state.fieldErrors["location"] != null,
                supportingText = state.fieldErrors["location"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            CategoryPicker(state, vm)

            Spacer(Modifier.height(16.dp))
            Text("Foto (opcional)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    cameraError = null
                    val uri = PhotoUtils.newCameraUri(context)
                    pendingCameraUri = uri
                    try {
                        takePicture.launch(uri)
                    } catch (e: ActivityNotFoundException) {
                        cameraError = "Este dispositivo no tiene app de cámara, elige una foto de la galería."
                    }
                }) { Text("Tomar foto") }
                OutlinedButton(onClick = {
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galería") }
                if (state.photoUri != null) {
                    TextButton(onClick = { vm.onPhotoSelected(null) }) { Text("Quitar") }
                }
            }

            val photoError = cameraError ?: state.fieldErrors["photo"]
            if (photoError != null) {
                Text(photoError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            }

            if (state.photoUri != null) {
                Spacer(Modifier.height(12.dp))
                AsyncImage(
                    model = state.photoUri,
                    contentDescription = "Vista previa de la foto",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }

            if (state.error != null) {
                Text(state.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
            }

            Button(
                onClick = vm::send,
                enabled = !state.sending,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(48.dp),
            ) {
                if (state.sending) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.size(8.dp))
                        Text("Enviando...")
                    }
                } else {
                    Text("Enviar reporte")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPicker(state: NewReportUiState, vm: NewReportViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val error = state.fieldErrors["category_id"]

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = state.category?.name ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría") },
            placeholder = { Text(if (state.loadingCategories) "Cargando..." else "Elige una categoría") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        vm.onCategoryChange(category)
                        expanded = false
                    },
                )
            }
        }
    }
    if (!state.loadingCategories && state.categories.isEmpty()) {
        Box(Modifier.fillMaxWidth()) {
            TextButton(onClick = vm::loadCategories) { Text("No se cargaron las categorías. Reintentar") }
        }
    }
}
