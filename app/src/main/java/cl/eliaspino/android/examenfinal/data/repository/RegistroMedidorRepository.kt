package cl.eliaspino.android.examenfinal.data.repository

import cl.eliaspino.android.examenfinal.data.database.RegistroMedidor
import cl.eliaspino.android.examenfinal.data.database.RegistroMedidorDao
import kotlinx.coroutines.flow.Flow

/**
 * A grandes rasgos la función de este archivo es:
 *
 * Repository que actúa como intermediario entre el ViewModel y la base de datos
 * Implementa el patrón Repository para centralizar y abstraer el acceso a datos
 *
 * Responsabilidades:
 * - Encapsular la lógica de acceso a datos
 * - Proporcionar una API limpia para el ViewModel
 * - Manejar diferentes fuentes de datos (local, remoto) en un futuro
 * - Aplicar lógica de negocio relacionada con datos
 */
class RegistroMedidorRepository(
    private val registroMedidorDao: RegistroMedidorDao
) {

    /**
     * Obtiene todos los registros de medidores como Flow observable
     */
    fun obtenerTodosLosRegistros(): Flow<List<RegistroMedidor>> {
        return registroMedidorDao.obtenerTodosLosRegistros()
    }

    /**
     * Obtiene registros filtrados por tipo de servicio
     */
    fun obtenerRegistrosPorTipo(tipoGasto: String): Flow<List<RegistroMedidor>> {
        return registroMedidorDao.obtenerRegistrosPorTipo(tipoGasto)
    }

    /**
     * Obtiene un registro específico por ID
     */
    suspend fun obtenerRegistroPorId(id: Int): RegistroMedidor? {
        return registroMedidorDao.obtenerRegistroPorId(id)
    }

    /**
     * Guarda un nuevo registro de medidor
     * Aplica validaciones de negocio antes de guardar
     */
    suspend fun guardarRegistro(registro: RegistroMedidor): Result<Long> {
        return try {
            val registroValidado = validarRegistro(registro)  // Validaciones de negocio

            val id = registroMedidorDao.insertarRegistro(registroValidado)   // Guardar en base de datos
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza un registro existente
     *
     */
    suspend fun actualizarRegistro(registro: RegistroMedidor): Result<Int> {
        return try {
            val registroValidado = validarRegistro(registro)
            val filasAfectadas   = registroMedidorDao.actualizarRegistro(registroValidado)
            Result.success(filasAfectadas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina un registro
     */
    suspend fun eliminarRegistro(registro: RegistroMedidor): Result<Int> {
        return try {
            val filasAfectadas = registroMedidorDao.eliminarRegistro(registro)
            Result.success(filasAfectadas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina un registro por ID
     */
    suspend fun eliminarRegistroPorId(id: Int): Result<Int> {
        return try {
            val filasAfectadas = registroMedidorDao.eliminarRegistroPorId(id)
            Result.success(filasAfectadas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene el último registro de un tipo específico
     * Útil para mostrar la lectura anterior al usuario
     */
    suspend fun obtenerUltimoRegistroPorTipo(tipoGasto: String): RegistroMedidor? {
        return registroMedidorDao.obtenerUltimoRegistroPorTipo(tipoGasto)
    }

    /**
     * Obtiene estadísticas básicas de los registros
     */
    suspend fun contarRegistros(): Int {
        return registroMedidorDao.contarRegistros()
    }

    /**
     * Validaicones:
     *
     * Valida un registro antes de guardarlo o actualizarlo
     * Aplica reglas de negocio y validaciones de datos
     *
     */
    private fun validarRegistro(registro: RegistroMedidor): RegistroMedidor {
        // Validar tipo de gasto
        val tipoValido = registro.tipoGasto.lowercase().trim()
        if (tipoValido.isBlank()) {
            throw IllegalArgumentException("El tipo de gasto no puede estar vacío")
        }

        if (tipoValido !in listOf("agua", "luz", "gas")) {
            throw IllegalArgumentException("Tipo de gasto inválido. Debe ser: agua, luz o gas")
        }

        // Validar valor del medidor
        if (registro.valorMedidor < 0) {
            throw IllegalArgumentException("El valor del medidor no puede ser negativo")
        }

        // Validar fecha
        if (registro.fechaLectura <= 0) {
            throw IllegalArgumentException("La fecha de lectura no es válida")
        }

        // Retornar registro limpio
        return registro.copy(
            tipoGasto    = tipoValido,
            unidadMedida = registro.unidadMedida.trim()
        )
    }

    /**
     * Obtiene la unidad de medida sugerida según el tipo de gasto
     *
     */
    fun obtenerUnidadSugerida(tipoGasto: String): String {
        return when (tipoGasto.lowercase()) {
            "agua" -> "m³"
            "luz" -> "kWh"
            "gas" -> "m³"
            else -> ""
        }
    }
}