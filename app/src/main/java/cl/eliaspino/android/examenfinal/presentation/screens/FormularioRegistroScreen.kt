package cl.eliaspino.android.examenfinal.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.eliaspino.android.examenfinal.R
import cl.eliaspino.android.examenfinal.data.database.RegistroMedidor
import cl.eliaspino.android.examenfinal.presentation.viewmodels.RegistroMedidorViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Puntos importantes de este archivo:
 *
 * Pantalla de formulario para crear y editar registros de medidores
 * Implementa validaciones, gestión de eventos y recursos multiidioma según la pauta
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioRegistroScreen(
    viewModel: RegistroMedidorViewModel,
    esEdicion: Boolean = false,
    registroId: Int = -1,
    onNavegarAtras: () -> Unit,
    onRegistroGuardado: () -> Unit
) {
    // Estados del ViewModel
    val tipoGastoSeleccionado by viewModel.tipoGastoSeleccionado
    val valorMedidor by viewModel.valorMedidor
    val fechaSeleccionada by viewModel.fechaSeleccionada
    val unidadMedida by viewModel.unidadMedida
    val estaGuardando by viewModel.estaGuardando
    val mostrarDialogoFecha by viewModel.mostrarDialogoFecha
    val mensajeError by viewModel.mensajeError
    val mensajeExito by viewModel.mensajeExito

    // Contexto y formato de fecha
    val context = LocalContext.current
    val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val scope = rememberCoroutineScope()

    // Cargar registro para edición si es necesario
    LaunchedEffect(esEdicion, registroId) {
        if (esEdicion && registroId != -1) {
            // Buscar el registro en la lista actual del ViewModel
            viewModel.registros.value.find { it.id == registroId }?.let { registro ->
                viewModel.editarRegistro(registro)
            }
        }
    }

    // Manejar éxito en guardado
    LaunchedEffect(mensajeExito) {
        if (mensajeExito != null) {
            kotlinx.coroutines.delay(1500)
            onRegistroGuardado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) {
                            stringResource(R.string.titulo_editar_registro)
                        } else {
                            stringResource(R.string.titulo_formulario)
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(
                            imageVector        = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.btn_volver)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = MaterialTheme.colorScheme.primary,
                    titleContentColor          = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Mostrar mensajes de error
            mensajeError?.let { mensaje ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text     = mensaje,
                        modifier = Modifier.padding(16.dp),
                        color    = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Mostrar mensajes de éxito
            mensajeExito?.let { mensaje ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                    )
                ) {
                    Text(
                        text     = mensaje,
                        modifier = Modifier.padding(16.dp),
                        color    = Color(0xFF2E7D32)
                    )
                }
            }

            // Formulario principal
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Título de la sección
                    Text(
                        text       = stringResource(R.string.etiqueta_tipo_gasto),
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )

                    // Selector de tipo de servicio con iconos
                    TipoServicioSelector(
                        tipoSeleccionado   = tipoGastoSeleccionado,
                        onTipoSeleccionado = { tipo ->
                            viewModel.actualizarTipoGasto(tipo)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Campo de valor del medidor
                    OutlinedTextField(
                        value           = valorMedidor,
                        onValueChange   = { viewModel.actualizarValorMedidor(it) },
                        label           = { Text(stringResource(R.string.etiqueta_valor_medidor)) },
                        placeholder     = { Text(stringResource(R.string.placeholder_valor_medidor)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier        = Modifier.fillMaxWidth(),
                        singleLine      = true,
                        trailingIcon = {
                            if (unidadMedida.isNotBlank()) {
                                Text(
                                    text     = unidadMedida,
                                    style    = MaterialTheme.typography.bodySmall,
                                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                            }
                        }
                    )

                    // Campo de unidad de medida
                    OutlinedTextField(
                        value         = unidadMedida,
                        onValueChange = { viewModel.actualizarUnidadMedida(it) },
                        label         = { Text(stringResource(R.string.etiqueta_unidad_medida)) },
                        placeholder   = { Text(stringResource(R.string.placeholder_unidad_medida)) },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true
                    )

                    // Selector de fecha
                    OutlinedTextField(
                        value         = formatoFecha.format(fechaSeleccionada),
                        onValueChange = { }, // Solo lectura
                        label         = { Text(stringResource(R.string.etiqueta_fecha_lectura)) },
                        modifier      = Modifier.fillMaxWidth(),
                        readOnly      = true,
                        trailingIcon = {
                            IconButton(
                                onClick = { viewModel.mostrarDialogoFecha(true) }
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.DateRange,
                                    contentDescription = stringResource(R.string.btn_seleccionar_fecha)
                                )
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Botones de acción
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Botón cancelar
                        OutlinedButton(
                            onClick  = onNavegarAtras,
                            modifier = Modifier.weight(1f),
                            enabled  = !estaGuardando
                        ) {
                            Text(stringResource(R.string.btn_cancelar))
                        }

                        // Botón guardar
                        Button(
                            onClick  = { viewModel.guardarRegistro() },
                            modifier = Modifier.weight(1f),
                            enabled  = !estaGuardando && viewModel.tieneFormularioCompleto()
                        ) {
                            if (estaGuardando) {
                                CircularProgressIndicator(
                                    modifier    = Modifier.size(16.dp),
                                    color       = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (estaGuardando) {
                                    stringResource(R.string.mensaje_guardando)
                                } else {
                                    stringResource(R.string.btn_guardar)
                                }
                            )
                        }
                    }
                }
            }

            // Información adicional para el usuario
            if (tipoGastoSeleccionado.isNotBlank()) {
                InformacionAdicional(
                    tipoServicio = tipoGastoSeleccionado,
                    viewModel    = viewModel
                )
            }
        }
    }

    // Diálogo selector de fecha
    if (mostrarDialogoFecha) {
        DatePickerDialog(
            fechaActual         = fechaSeleccionada,
            onFechaSeleccionada = { fecha ->
                viewModel.actualizarFecha(fecha)
            },
            onDismiss = { viewModel.mostrarDialogoFecha(false) }
        )
    }
}

/**
 * Composable para seleccionar el tipo de servicio con iconos
 */
@Composable
private fun TipoServicioSelector(
    tipoSeleccionado: String,
    onTipoSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val opciones = listOf(
        Triple("agua", R.drawable.ic_agua, Color(0xFF2196F3)),
        Triple("luz", R.drawable.ic_luz, Color(0xFFFFC107)),
        Triple("gas", R.drawable.ic_gas, Color(0xFFFF5722))
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        opciones.forEach { (tipo, icono, color) ->
            val estaSeleccionado = tipoSeleccionado.lowercase() == tipo

            Card(
                modifier = Modifier
                    .weight(1f)
                    .selectable(
                        selected = estaSeleccionado,
                        onClick  = { onTipoSeleccionado(tipo) }
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (estaSeleccionado) {
                        color.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = if (estaSeleccionado) {
                    CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(color),
                        width = 2.dp
                    )
                } else {
                    CardDefaults.outlinedCardBorder()
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter            = painterResource(icono),
                        contentDescription = tipo,
                        modifier           = Modifier.size(32.dp),
                        tint               = if (estaSeleccionado) color else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when (tipo) {
                            "agua" -> stringResource(R.string.tipo_agua)
                            "luz" -> stringResource(R.string.tipo_luz)
                            "gas" -> stringResource(R.string.tipo_gas)
                            else -> tipo.replaceFirstChar { it.uppercase() }
                        },
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (estaSeleccionado) FontWeight.Bold else FontWeight.Normal,
                        color      = if (estaSeleccionado) color else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * Composable que muestra información adicional según el tipo de servicio
 *
 */
@Composable
private fun InformacionAdicional(
    tipoServicio: String,
    viewModel: RegistroMedidorViewModel
) {
    var ultimoRegistro by remember { mutableStateOf<RegistroMedidor?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(tipoServicio) {
        scope.launch {
            ultimoRegistro = viewModel.obtenerUltimoRegistroPorTipo(tipoServicio)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text       = "Información del servicio",
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            ultimoRegistro?.let { ultimo ->
                Text(
                    text  = "${stringResource(R.string.lectura_anterior)} ${ultimo.valorMedidor} ${ultimo.unidadMedida}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } ?: Text(
                text  = stringResource(R.string.sin_lectura_anterior),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text  = "Unidad sugerida: ${viewModel.obtenerTotalRegistros()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Diálogo simple para selección de fecha
 * Por defecto no estará disponible la opcion de fecha...
 */
@Composable
private fun DatePickerDialog(
    fechaActual: Date,
    onFechaSeleccionada: (Date) -> Unit,
    onDismiss: () -> Unit
) {
    // Para simplicidad, usamos un diálogo básico
    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Seleccionar Fecha") },
        text             = {
            Text("Funcionalidad de calendario será implementada en versión completa.\nPor ahora usa la fecha actual.")
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onFechaSeleccionada(Date()) // Fecha actual por ahora solo por fines relacionados al examen
                }
            ) {
                Text("Usar Fecha Actual")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancelar))
            }
        }
    )
}

