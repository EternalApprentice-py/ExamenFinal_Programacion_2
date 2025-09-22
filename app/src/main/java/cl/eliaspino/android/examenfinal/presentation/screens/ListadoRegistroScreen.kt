package cl.eliaspino.android.examenfinal.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.eliaspino.android.examenfinal.R
import cl.eliaspino.android.examenfinal.data.database.RegistroMedidor
import cl.eliaspino.android.examenfinal.presentation.viewmodels.RegistroMedidorViewModel
import cl.eliaspino.android.examenfinal.presentation.components.ItemRegistroMedidor

/**
 * Puntos importantes de este archivo:
 *
 * Pantalla principal que muestra el listado de registros de medidores
 * Implementa LazyColumn para mostrar los datos de manera eficiente
 * Incluye FAB para agregar nuevos registros según especificaciones de la pauta de la eva.
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListadoRegistrosScreen(
    viewModel: RegistroMedidorViewModel,
    onNavegarAFormulario: () -> Unit,
    onEditarRegistro: (Int) -> Unit
) {
    // Estados observables del ViewModel
    val registros by viewModel.registros.collectAsState()
    val estaCargando by viewModel.estaCargando
    val mensajeError by viewModel.mensajeError
    val mensajeExito by viewModel.mensajeExito

    // Estado local para diálogos de confirmación
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }
    var registroParaEliminar by remember { mutableStateOf<RegistroMedidor?>(null) }

    // Limpiar mensajes después de mostrarlos
    LaunchedEffect(mensajeError, mensajeExito) {
        if (mensajeError != null || mensajeExito != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.limpiarMensajes()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.titulo_listado),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = onNavegarAFormulario,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.descripcion_btn_agregar)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Mostrar mensajes de error o éxito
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

            // Contenido principal
            when {
                estaCargando -> {
                    Box(
                        modifier         = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text  = "Cargando registros...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                registros.isEmpty() -> {
                    // Estado vacío
                    Box(
                        modifier         = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier            = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                painter            = painterResource(R.drawable.ic_agua),
                                contentDescription = null,
                                modifier           = Modifier.size(64.dp),
                                tint               = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text      = stringResource(R.string.texto_sin_registros),
                                style     = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center,
                                color     = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text      = stringResource(R.string.subtexto_sin_registros),
                                style     = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                else -> {
                    // Lista de registros con LazyColumn
                    LazyColumn(
                        modifier            = Modifier.fillMaxSize(),
                        contentPadding      = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Encabezado con información de la lista
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors   = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text       = "Total de registros: ${registros.size}",
                                        style      = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )

                                    // Indicador de tipos de servicio presentes
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val tiposPresentes = registros.groupBy { it.tipoGasto }.keys
                                        tiposPresentes.forEach { tipo ->
                                            val (icono, color) = when (tipo.lowercase()) {
                                                "agua" -> R.drawable.ic_agua to Color(0xFF2196F3)
                                                "luz" -> R.drawable.ic_luz to Color(0xFFFFC107)
                                                "gas" -> R.drawable.ic_gas to Color(0xFFFF5722)
                                                else -> R.drawable.ic_agua to MaterialTheme.colorScheme.primary
                                            }
                                            Icon(
                                                painter            = painterResource(icono),
                                                contentDescription = tipo,
                                                modifier           = Modifier.size(20.dp),
                                                tint               = color
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Items de la lista
                        items(
                            items = registros,
                            key   = { registro -> registro.id }
                        ) { registro ->
                            ItemRegistroMedidor(
                                registro   = registro,
                                onEditar   = { onEditarRegistro(registro.id) },
                                onEliminar = {
                                    registroParaEliminar = registro
                                    mostrarDialogoEliminar = true
                                }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }

        // Diálogo de confirmación para eliminar
        if (mostrarDialogoEliminar && registroParaEliminar != null) {
            AlertDialog(
                onDismissRequest = {
                    mostrarDialogoEliminar = false
                    registroParaEliminar   = null
                },
                title = {
                    Text(stringResource(R.string.titulo_confirmar_eliminacion))
                },
                text = {
                    Text(stringResource(R.string.mensaje_confirmar_eliminacion))
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            registroParaEliminar?.let { registro ->
                                viewModel.eliminarRegistro(registro)
                            }
                            mostrarDialogoEliminar = false
                            registroParaEliminar   = null
                        }
                    ) {
                        Text(
                            stringResource(R.string.btn_confirmar),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarDialogoEliminar = false
                            registroParaEliminar   = null
                        }
                    ) {
                        Text(stringResource(R.string.btn_cancelar_dialogo))
                    }
                }
            )
        }
    }
}