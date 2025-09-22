package cl.eliaspino.android.examenfinal.navigation

/**
 * En resumen:
 *
 * Este archivo contiene las definiciones de las rutas de navegación de la aplicación.
 */
object RutasNavegacion {
    /**
     * Ruta de la pantalla principal que muestra el listado de registros
     */
    const val LISTADO_REGISTROS = "listado_registros"

    /**
     * Ruta del formulario para crear un nuevo registro
     */
    const val FORMULARIO_NUEVO = "formulario_nuevo"

    /**
     * Ruta del formulario para editar un registro existente
     */
    const val FORMULARIO_EDITAR = "formulario_editar/{registroId}"

    /**
     * Función helper para crear la ruta de edición con el ID específico
     */
    fun crearRutaEditar(registroId: Int): String {
        return "formulario_editar/$registroId"
    }
}

/**
 * Sealed class que representa los destinos de navegación de forma type-safe
 */
sealed class DestinosNavegacion(val ruta: String) {
    /**
     * Destino para el listado de registros
     */
    object ListadoRegistros : DestinosNavegacion(RutasNavegacion.LISTADO_REGISTROS)

    /**
     * Destino para crear un nuevo registro
     */
    object FormularioNuevo : DestinosNavegacion(RutasNavegacion.FORMULARIO_NUEVO)

    /**
     * Destino para editar un registro existente
     */
    object FormularioEditar : DestinosNavegacion(RutasNavegacion.FORMULARIO_EDITAR)
}