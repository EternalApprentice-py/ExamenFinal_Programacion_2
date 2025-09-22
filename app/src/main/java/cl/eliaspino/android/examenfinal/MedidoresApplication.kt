package cl.eliaspino.android.examenfinal

import android.app.Application
import cl.eliaspino.android.examenfinal.data.database.AppDatabase
import cl.eliaspino.android.examenfinal.data.repository.RegistroMedidorRepository

class MedidoresApplication : Application() {

    /**
     * Base de datos principal de la App
     * Se inicializa lazy para crear la instancia solo cuando se necesita
     */
    val database by lazy {
        AppDatabase.obtenerBaseDatos(this)
    }

    /**
     * Repository principal para acceso a datos
     */
    val repository by lazy {
        RegistroMedidorRepository(database.registroMedidorDao())
    }

    override fun onCreate() {
        super.onCreate()

        // Log de inicialización
        android.util.Log.d("MedidoresApp", "Aplicación iniciada correctamente")
    }
}
