package cl.eliaspino.android.examenfinal.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.eliaspino.android.examenfinal.R
import cl.eliaspino.android.examenfinal.data.database.RegistroMedidor
import java.text.SimpleDateFormat
import java.util.*

/**
 * Resumen del contenido de este archivo:
 *
 * Componente reutilizable que muestra un item de registro de medidor
 * Incluye icono del tipo de servicio, información del registro y botones de acción
 */
@Composable
fun ItemRegistroMedidor(
    registro: RegistroMedidor,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Formatear fecha para mostrar
    val formatoFecha    = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val fechaFormateada = formatoFecha.format(Date(registro.fechaLectura))

    // Obtener icono y color según el tipo de gasto (+ dinámico)
    val (iconoRes, colorTipo, descripcionTipo) = when (registro.tipoGasto.lowercase()) {
        "agua" -> Triple(
            R.drawable.ic_agua,
            Color(0xFF2196F3),
            stringResource(R.string.tipo_agua)
        )
        "luz" -> Triple(
            R.drawable.ic_luz,
            Color(0xFFFFC107),
            stringResource(R.string.tipo_luz)
        )
        "gas" -> Triple(
            R.drawable.ic_gas,
            Color(0xFFFF5722),
            stringResource(R.string.tipo_gas)
        )
        else -> Triple(
            R.drawable.ic_agua,
            MaterialTheme.colorScheme.primary,
            registro.tipoGasto.replaceFirstChar { it.uppercase() }
        )
    }

    Card(
        modifier  = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Fila principal con icono, información y botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icono del tipo de servicio
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape    = MaterialTheme.shapes.medium,
                    color    = colorTipo.copy(alpha = 0.1f)
                ) {
                    Icon(
                        painter = painterResource(iconoRes),
                        contentDescription = when (registro.tipoGasto.lowercase()) {
                            "agua" -> stringResource(R.string.descripcion_icono_agua)
                            "luz" -> stringResource(R.string.descripcion_icono_luz)
                            "gas" -> stringResource(R.string.descripcion_icono_gas)
                            else -> descripcionTipo
                        },
                        modifier = Modifier
                            .size(24.dp)
                            .wrapContentSize(),
                        tint = colorTipo
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Información del registro
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Tipo de servicio
                    Text(
                        text       = descripcionTipo,
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Valor del medidor
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = "${registro.valorMedidor}",
                            style      = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color      = MaterialTheme.colorScheme.primary
                        )
                        if (registro.unidadMedida.isNotBlank()) {
                            Text(
                                text  = " ${registro.unidadMedida}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Fecha de la lectura
                    Text(
                        text  = fechaFormateada,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Botones de acción
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Botón editar
                    IconButton(
                        onClick  = onEditar,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.btn_editar),
                            tint               = MaterialTheme.colorScheme.primary,
                            modifier           = Modifier.size(20.dp)
                        )
                    }

                    // Botón eliminar
                    IconButton(
                        onClick  = onEliminar,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.descripcion_btn_eliminar),
                            tint               = MaterialTheme.colorScheme.error,
                            modifier           = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Información adicional si está disponible
            if (registro.unidadMedida.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color     = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "ID: ${registro.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )

                    // Chip con el tipo de servicio
                    AssistChip(
                        onClick = { },
                        label   = {
                            Text(
                                text  = descripcionTipo,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter            = painterResource(iconoRes),
                                contentDescription = null,
                                modifier           = Modifier.size(16.dp),
                                tint               = colorTipo
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor          = colorTipo.copy(alpha = 0.1f),
                            labelColor              = colorTipo,
                            leadingIconContentColor = colorTipo
                        )
                    )
                }
            }
        }
    }
}