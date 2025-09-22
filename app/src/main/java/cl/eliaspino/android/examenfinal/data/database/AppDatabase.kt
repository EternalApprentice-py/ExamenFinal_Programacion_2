package cl.eliaspino.android.examenfinal.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context

/**
 * Resumen de este archivo:
 *
 * Clase principal de la base de datos SQLite usando Room
 * Configura la base de datos, versiones y proporciona acceso a los DAOs
 */
@Database(
    entities     = [RegistroMedidor::class], // Lista de todas las entidades/tablas
    version      = 1,                        // Versión de la base de datos para migraciones
    exportSchema = false                     // No exportar esquema para simplicidad en desarrollo
)
@TypeConverters(Convertidores::class) // Convertidores para tipos de datos personalizados
abstract class AppDatabase : RoomDatabase() {

    /**
     * Proporciona acceso al DAO de registros de medidores
     * Room implementará automáticamente todos los métodos del DAO
     */
    abstract fun registroMedidorDao(): RegistroMedidorDao

    companion object {
        /**
         * Instancia única de la base de datos
         */
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        /**
         * Nombre del archivo de base de datos SQLite
         */
        private const val NOMBRE_BASE_DATOS = "medidores_database"

        /**
         * Obtiene la instancia única de la base de datos
         * Implementa patrón Singleton thread-safe usando double-check locking
         * (en palabras simples, se crea una sola instancia)
         */
        fun obtenerBaseDatos(contexto: Context): AppDatabase {
            // Si la instancia ya existe, la retorna inmediatamente
            val instanciaActual = INSTANCIA
            if (instanciaActual != null) {
                return instanciaActual
            }

            // Si no existe, crea una nueva instancia de forma thread-safe
            synchronized(this) {
                val instanciaSincronizada = INSTANCIA
                if (instanciaSincronizada != null) {
                    return instanciaSincronizada
                }

                // Construye la base de datos
                val nuevaInstancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BASE_DATOS
                )
                    .fallbackToDestructiveMigration() // En desarrollo, recrea la BD si cambia el esquema
                    .build()

                INSTANCIA = nuevaInstancia
                return nuevaInstancia
            }
        }

        /**
         * Método para limpiar la instancia
         */
        fun limpiarInstancia() {
            INSTANCIA = null
        }
    }
}

/**
 * Clase para convertidores de tipos personalizados
 */
class Convertidores {

    /**
     * Convierte un timestamp Long a Date para Room
     * Se ejecuta automáticamente al leer de la base de datos
     */
    @androidx.room.TypeConverter
    fun fromTimestamp(value: Long?): java.util.Date? {
        return value?.let { java.util.Date(it) }
    }

    /**
     * Convierte un Date a timestamp Long para Room
     * Se ejecuta automáticamente al escribir a la base de datos
     */
    @androidx.room.TypeConverter
    fun dateToTimestamp(date: java.util.Date?): Long? {
        return date?.time
    }
}
