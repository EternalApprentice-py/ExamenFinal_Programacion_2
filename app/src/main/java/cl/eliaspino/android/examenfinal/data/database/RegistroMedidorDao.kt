package cl.eliaspino.android.examenfinal.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Resumen de este archivo:
 *
 * (DAO) para la entidad RegistroMedidor
 * Define las operaciones de base de datos que se pueden realizar
 * con los registros de medidores de servicios básicos.
 */
@Dao
interface RegistroMedidorDao {

    // ------------------------------
    // CONSULTAS
    // ------------------------------
    /**
     * Obtiene todos los registros de medidores ordenados por fecha
     */
    @Query("SELECT * FROM registros_medidores " +
                    "ORDER BY fechaLectura DESC")
    fun obtenerTodosLosRegistros(): Flow<List<RegistroMedidor>>

    /**
     * Obtiene registros filtrados por tipo de gasto (agua, luz, gas)
     *
     */
    @Query("SELECT * FROM registros_medidores " +
                    "WHERE tipoGasto = :tipoGasto " +
                    "ORDER BY fechaLectura DESC")
    fun obtenerRegistrosPorTipo(tipoGasto: String): Flow<List<RegistroMedidor>>

    /**
     * Obtiene un registro específico por su ID
     */
    @Query("SELECT * FROM registros_medidores " +
                    "WHERE id = :id")
    suspend fun obtenerRegistroPorId(id: Int): RegistroMedidor?

    /**
     * Obtiene el conteo total de registros
     */
    @Query("SELECT COUNT(*) FROM registros_medidores")
    suspend fun contarRegistros(): Int

    /**
     * Obtiene el último registro de un tipo específico
     * Útil para mostrar la lectura anterior al usuario
     */
    @Query("SELECT * FROM registros_medidores " +
            "WHERE tipoGasto = :tipoGasto " +
            "ORDER BY fechaLectura DESC LIMIT 1")
    suspend fun obtenerUltimoRegistroPorTipo(tipoGasto: String): RegistroMedidor?

    // ------------------------
    // INSERCIÓN
    // ------------------------
    /**
     * Inserta un nuevo registro de medidor
     * Si ya existe un registro con el mismo ID, lo reemplaza
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistro(registro: RegistroMedidor): Long

    /**
     * Inserta múltiples registros de una vez
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMultiplesRegistros(registros: List<RegistroMedidor>)

    // ------------------------
    // ACTUALIZACIÓN
    // ------------------------
    /**
     * Actualiza un registro existente
     */
    @Update
    suspend fun actualizarRegistro(registro: RegistroMedidor): Int

    // -----------------------
    // ELIMINACIÓN
    // -----------------------
    /**
     * Elimina un registro específico
     */
    @Delete
    suspend fun eliminarRegistro(registro: RegistroMedidor): Int

    /**
     * Elimina un registro por su ID
     */
    @Query("DELETE FROM registros_medidores " +
                    "WHERE id = :id")
    suspend fun eliminarRegistroPorId(id: Int): Int

    /**
     * Elimina todos los registros de la tabla
     * Útil para limpiar la base de datos durante testing
     */
    @Query("DELETE FROM registros_medidores")
    suspend fun eliminarTodosLosRegistros()
}
