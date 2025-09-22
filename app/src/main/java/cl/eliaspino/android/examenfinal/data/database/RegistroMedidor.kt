package cl.eliaspino.android.examenfinal.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Resumen del contenido de este archivo:
 *
 * Entidad que representa un registro de medidor de servicios básicos (agua, luz, gas)
 * Almacena la información de lecturas de medidores en la base de datos
 * Optando por SQLite.
 *
 */
@Entity(tableName = "registros_medidores")
data class RegistroMedidor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /**
     * Tipo de servicio básico
     * Valores posibles: "agua", "luz", "gas"
     */
    val tipoGasto: String,

    /**
     * Valor leído en el medidor
     * Puede ser kWh para luz, m³ para agua/gas, etc.
     */
    val valorMedidor: Double,

    /**
     * Fecha de la lectura del medidor
     * Se almacena como timestamp (Long) para mejor compatibilidad con SQLite
     */
    val fechaLectura: Long,

    /**
     * Unidad de medida opcional para mayor claridad
     * Ejemplos: "kWh", "m³", "litros"
     */
    val unidadMedida: String = ""
) {
    /**
     * Función auxiliar para convertir el timestamp a Date
     */
    fun obtenerFechaComoDate(): Date = Date(fechaLectura)

    /**
     * Función auxiliar para obtener un texto descriptivo del tipo de gasto
     */
    fun obtenerDescripcionTipo(): String {
        return when (tipoGasto.lowercase()) {
            "agua" -> "Agua"
            "luz" -> "Electricidad"
            "gas" -> "Gas"
            else -> tipoGasto.replaceFirstChar { it.uppercase() }
        }
    }
}
