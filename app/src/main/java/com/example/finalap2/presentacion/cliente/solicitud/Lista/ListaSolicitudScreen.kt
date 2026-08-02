package com.example.finalap2.presentacion.cliente.solicitud.Lista

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finalap2.domain.model.Categoria
import com.example.finalap2.domain.model.CategoriaGeneral
import com.example.finalap2.domain.model.FranjaHoraria

// colores hasta que se aplique type
private val BgDark = Color(0xFF0D1B2A)
private val SurfaceDark = Color(0xFF15263A)
private val SurfaceDarkVariant = Color(0xFF1C3247)
private val CyanAccent = Color(0xFF26D9C4)
private val TextSecondary = Color(0xFF8FA3B3)

@Composable
fun CrearSolicitudScreen(
    onBack: () -> Unit,
    onPublicado: () -> Unit,
    viewModel: CrearSolicitudViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) onPublicado()
    }

    if (state.showCategoriaPicker) {
        CategoriaPickerSheet(
            onDismiss = { viewModel.onEvent(CrearSolicitudUiEvent.ToggleCategoriaPicker) },
            onSelect = { viewModel.onEvent(CrearSolicitudUiEvent.SelectCategoria(it)) }
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = BgDark) {
        when (state.step) {
            1 -> Step1Body(state, viewModel::onEvent, onBack)
            else -> Step2Body(state, viewModel::onEvent)
        }
    }
}

// ---------- PASO 1: Categoría, fotos y descripción ----------
@Composable
private fun Step1Body(
    state: CrearSolicitudUiState,
    onEvent: (CrearSolicitudUiEvent) -> Unit,
    onBack: () -> Unit
) {
    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris -> onEvent(CrearSolicitudUiEvent.AddFotos(uris.map { it.toString() })) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "Nueva solicitud",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(24.dp))

        // Chip de categoría
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDarkVariant)
                .clickable { onEvent(CrearSolicitudUiEvent.ToggleCategoriaPicker) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyanAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    state.categoria?.general?.icon ?: Icons.Default.Build,
                    contentDescription = null,
                    tint = CyanAccent
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CATEGORÍA", color = CyanAccent, style = MaterialTheme.typography.labelSmall)
                Text(
                    state.categoria?.label ?: "Selecciona una categoría",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        state.categoriaError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(24.dp))

        Text("FOTOS DEL ARTÍCULO", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(BorderStroke(1.dp, TextSecondary.copy(alpha = 0.4f)), RoundedCornerShape(16.dp))
                .clickable {
                    photoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceDarkVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = CyanAccent)
                }
                Spacer(Modifier.height(8.dp))
                Text("Toca para agregar fotos", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    "JPG o PNG · hasta 5 imágenes (${state.fotos.size}/5)",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("DESCRIBE EL PROBLEMA", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.descripcion,
            onValueChange = { onEvent(CrearSolicitudUiEvent.DescripcionChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 6,
            isError = state.descripcionError != null,
            supportingText = state.descripcionError?.let { { Text(it) } },
            colors = darkFieldColors()
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onEvent(CrearSolicitudUiEvent.NextStep) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = BgDark)
        ) {
            Text("Siguiente", fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- PASO 2: Horario y ubicación ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step2Body(
    state: CrearSolicitudUiState,
    onEvent: (CrearSolicitudUiEvent) -> Unit
) {
    var expandedFranja by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Paso 2 de 2", color = CyanAccent, style = MaterialTheme.typography.labelMedium)
        Text(
            "Horario y ubicación",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        SectionCard {
            Text("Fecha preferida", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.fecha,
                onValueChange = { onEvent(CrearSolicitudUiEvent.FechaChanged(it)) },
                placeholder = { Text("mm/dd/yyyy") },
                isError = state.fechaError != null,
                supportingText = state.fechaError?.let { { Text(it) } },
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                colors = darkFieldColors()
            )
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expandedFranja,
                onExpandedChange = { expandedFranja = it }
            ) {
                OutlinedTextField(
                    value = state.franjaHoraria.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Franja horaria") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFranja) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = darkFieldColors()
                )
                ExposedDropdownMenu(expanded = expandedFranja, onDismissRequest = { expandedFranja = false }) {
                    FranjaHoraria.entries.forEach { franja ->
                        DropdownMenuItem(
                            text = { Text(franja.label) },
                            onClick = {
                                onEvent(CrearSolicitudUiEvent.FranjaHorariaChanged(franja))
                                expandedFranja = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        SectionCard {
            Text("Dirección del servicio", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.direccion,
                onValueChange = { onEvent(CrearSolicitudUiEvent.DireccionChanged(it)) },
                placeholder = { Text("Calle, número") },
                isError = state.direccionError != null,
                supportingText = state.direccionError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                colors = darkFieldColors()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.ciudad,
                    onValueChange = { onEvent(CrearSolicitudUiEvent.CiudadChanged(it)) },
                    label = { Text("Ciudad") },
                    isError = state.ciudadError != null,
                    supportingText = state.ciudadError?.let { { Text(it) } },
                    modifier = Modifier.weight(1f),
                    colors = darkFieldColors()
                )
                OutlinedTextField(
                    value = state.codigoPostal,
                    onValueChange = { onEvent(CrearSolicitudUiEvent.CodigoPostalChanged(it)) },
                    label = { Text("Código postal") },
                    isError = state.codigoPostalError != null,
                    supportingText = state.codigoPostalError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = darkFieldColors()
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.unidad,
                onValueChange = { onEvent(CrearSolicitudUiEvent.UnidadChanged(it)) },
                label = { Text("Unidad / Piso (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                colors = darkFieldColors()
            )
        }

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { onEvent(CrearSolicitudUiEvent.PreviousStep) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Anterior") }

            Button(
                onClick = { onEvent(CrearSolicitudUiEvent.Publicar) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = BgDark)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = BgDark)
                } else {
                    Text("Publicar solicitud", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = SurfaceDarkVariant,
    focusedContainerColor = SurfaceDarkVariant,
    unfocusedTextColor = Color.White,
    focusedTextColor = Color.White,
    focusedBorderColor = CyanAccent
)

// ---------- Selector de categoría (2 niveles: general -> específica) ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriaPickerSheet(
    onDismiss: () -> Unit,
    onSelect: (Categoria) -> Unit
) {
    var generalSeleccionada by remember { mutableStateOf<CategoriaGeneral?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceDark) {
        Column(modifier = Modifier.heightIn(max = 520.dp)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (generalSeleccionada != null) {
                    IconButton(onClick = { generalSeleccionada = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                }
                Text(
                    text = generalSeleccionada?.label ?: "¿Qué tipo de servicio necesitas?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = if (generalSeleccionada != null) 0.dp else 16.dp)
                )
            }

            if (generalSeleccionada == null) {
                // Nivel 1: categorías generales, grid 2 columnas
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CategoriaGeneral.entries) { general ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceDarkVariant)
                                .clickable { generalSeleccionada = general }
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyanAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(general.icon, contentDescription = null, tint = CyanAccent)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                general.label,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // Nivel 2: subcategorías de la categoría general elegida
                LazyColumn {
                    items(Categoria.deGeneral(generalSeleccionada!!)) { categoria ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(categoria) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text(categoria.label, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}