package cl.eliaspino.android.examenfinal.presentation.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.eliaspino.android.examenfinal.data.database.RegistroMedidor
import cl.eliaspino.android.examenfinal.data.repository.RegistroMedidorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel que gestiona el estado y lógica de negocio para las pantallas de registro de medidores
 */
class RegistroMedidorViewModel(
    private val repository: RegistroMedidorRepository
) : ViewModel() {

    // Estados para la lista de registros
    private val _registros = MutableStateFlow<List<RegistroMedidor>>(emptyList())
    val registros: StateFlow<List<RegistroMedidor>> = _registros.asStateFlow()

    // Estados para el formulario
    private val _tipoGastoSeleccionado = mutableStateOf("")
    val tipoGastoSeleccionado: State<String> = _tipoGastoSeleccionado

    private val _valorMedidor = mutableStateOf("")
    val valorMedidor: State<String> = _valorMedidor

    private val _fechaSeleccionada = mutableStateOf(Date())
    val fechaSeleccionada: State<Date> = _fechaSeleccionada

    private val _unidadMedida = mutableStateOf("")
    val unidadMedida: State<String> = _unidadMedida

    // Estados de UI
    private val _estaGuardando = mutableStateOf(false)
    val estaGuardando: State<Boolean> = _estaGuardando

    private val _mostrarDialogoFecha = mutableStateOf(false)
    val mostrarDialogoFecha: State<Boolean> = _mostrarDialogoFecha

    private val _mensajeError = mutableStateOf<String?>(null)
    val mensajeError: State<String?> = _mensajeError

    private val _mensajeExito = mutableStateOf<String?>(null)
    val mensajeExito: State<String?> = _mensajeExito

    // Estado de carga
    private val _estaCargando = mutableStateOf(true)
    val estaCargando: State<Boolean> = _estaCargando

    // Registro en edición (null = modo crear nuevo)
    private val _registroEnEdicion = mutableStateOf<RegistroMedidor?>(null)
    val registroEnEdicion: State<RegistroMedidor?> = _registroEnEdicion

    init {
        cargarRegistros()
    }

    /**
     * Carga todos los registros desde el repository
     */
    private fun cargarRegistros() {
        viewModelScope.launch {
            try {
                _estaCargando.value = true
                repository.obtenerTodosLosRegistros()
                    .collect { listaRegistros ->
                        _registros.value    = listaRegistros
                        _estaCargando.value = false
                    }
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar los registros: ${e.message}"
                _estaCargando.value = false
            }
        }
    }

    /**
     * Actualiza el tipo de gasto seleccionado y sugiere la unidad de medida
     */
    fun actualizarTipoGasto(tipo: String) {
        _tipoGastoSeleccionado.value = tipo
        // Sugerir unidad de medida según el tipo
        _unidadMedida.value = repository.obtenerUnidadSugerida(tipo)
    }

    /**
     * Actualiza el valor del medidor
     */
    fun actualizarValorMedidor(valor: String) {
        _valorMedidor.value = valor
    }

    /**
     * Actualiza la fecha seleccionada
     */
    fun actualizarFecha(fecha: Date) {
        _fechaSeleccionada.value   = fecha
        _mostrarDialogoFecha.value = false
    }

    /**
     * Actualiza la unidad de medida
     */
    fun actualizarUnidadMedida(unidad: String) {
        _unidadMedida.value = unidad
    }

    /**
     * Muestra u oculta el diálogo de selección de fecha
     */
    fun mostrarDialogoFecha(mostrar: Boolean) {
        _mostrarDialogoFecha.value = mostrar
    }

    /**
     * Guarda un nuevo registro o actualiza uno existente
     */
    fun guardarRegistro() {
        viewModelScope.launch {
            try {
                _estaGuardando.value = true
                _mensajeError.value  = null

                // Validar campos
                val erroresValidacion = validarCampos()
                if (erroresValidacion.isNotEmpty()) {
                    _mensajeError.value  = erroresValidacion.first()
                    _estaGuardando.value = false
                    return@launch
                }

                // Convertir valor a Double
                val valorNumerico = _valorMedidor.value.toDoubleOrNull() ?: 0.0

                // Crear o actualizar registro
                val registro     = _registroEnEdicion.value?.copy(
                    tipoGasto    = _tipoGastoSeleccionado.value.lowercase(),
                    valorMedidor = valorNumerico,
                    fechaLectura = _fechaSeleccionada.value.time,
                    unidadMedida = _unidadMedida.value
                ) ?: RegistroMedidor(
                    tipoGasto    = _tipoGastoSeleccionado.value.lowercase(),
                    valorMedidor = valorNumerico,
                    fechaLectura = _fechaSeleccionada.value.time,
                    unidadMedida = _unidadMedida.value
                )

                // Guardar en repository
                val resultado = if (_registroEnEdicion.value != null) {
                    repository.actualizarRegistro(registro)
                } else {
                    repository.guardarRegistro(registro)
                }

                resultado.fold(
                    onSuccess = {
                        _mensajeExito.value = if (_registroEnEdicion.value != null) {
                            "Registro actualizado exitosamente"
                        } else {
                            "Registro guardado exitosamente"
                        }
                        limpiarFormulario()
                    },
                    onFailure = { error ->
                        _mensajeError.value = "Error al guardar: ${error.message}"
                    }
                )

            } catch (e: Exception) {
                _mensajeError.value  = "Error inesperado: ${e.message}"
            } finally {
                _estaGuardando.value = false
            }
        }
    }

    /**
     * Valida los campos del formulario
     */
    private fun validarCampos(): List<String> {
        val errores = mutableListOf<String>()

        if (_tipoGastoSeleccionado.value.isBlank()) {
            errores.add("Seleccione un tipo de servicio")
        }

        if (_valorMedidor.value.isBlank()) {
            errores.add("Ingrese la lectura del medidor")
        } else {
            val valor = _valorMedidor.value.toDoubleOrNull()
            if (valor == null || valor < 0) {
                errores.add("El valor debe ser un número mayor o igual a cero")
            }
        }

        // Validar que la fecha no sea futura (por si las moscas)
        if (_fechaSeleccionada.value.after(Date())) {
            errores.add("La fecha no puede ser futura")
        }

        return errores
    }

    /**
     * Prepara el formulario para editar un registro existente
     */
    fun editarRegistro(registro: RegistroMedidor) {
        _registroEnEdicion.value     = registro
        _tipoGastoSeleccionado.value = registro.tipoGasto
        _valorMedidor.value          = registro.valorMedidor.toString()
        _fechaSeleccionada.value     = Date(registro.fechaLectura)
        _unidadMedida.value          = registro.unidadMedida
    }

    /**
     * Elimina un registro
     */
    fun eliminarRegistro(registro: RegistroMedidor) {
        viewModelScope.launch {
            try {
                val resultado = repository.eliminarRegistro(registro)
                resultado.fold(
                    onSuccess = {
                        _mensajeExito.value = "Registro eliminado"
                    },
                    onFailure = { error ->
                        _mensajeError.value = "Error al eliminar: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _mensajeError.value = "Error inesperado: ${e.message}"
            }
        }
    }

    /**
     * Limpia todos los campos del formulario
     */
    fun limpiarFormulario() {
        _registroEnEdicion.value = null
        _tipoGastoSeleccionado.value = ""
        _valorMedidor.value = ""
        _fechaSeleccionada.value = Date()
        _unidadMedida.value = ""
    }

    /**
     * Limpia los mensajes de error y éxito
     */
    fun limpiarMensajes() {
        _mensajeError.value = null
        _mensajeExito.value = null
    }

    /**
     * Obtiene el último registro de un tipo específico para mostrar información contextual
     */
    suspend fun obtenerUltimoRegistroPorTipo(tipo: String): RegistroMedidor? {
        return try {
            repository.obtenerUltimoRegistroPorTipo(tipo)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Filtra los registros por tipo de servicio
     */
    fun filtrarRegistrosPorTipo(tipo: String?) {
        viewModelScope.launch {
            try {
                if (tipo.isNullOrBlank()) {
                    cargarRegistros()
                } else {
                    repository.obtenerRegistrosPorTipo(tipo.lowercase())
                        .collect { registrosFiltrados ->
                            _registros.value = registrosFiltrados
                        }
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al filtrar registros: ${e.message}"
            }
        }
    }

    /**
     * Obtiene el número total de registros
     */
    fun obtenerTotalRegistros(): Int = _registros.value.size

    /**
     * Verifica si el formulario tiene cambios sin guardar
     */
    fun tieneFormularioCompleto(): Boolean {
        return _tipoGastoSeleccionado.value.isNotBlank() &&
                _valorMedidor.value.isNotBlank() &&
                _valorMedidor.value.toDoubleOrNull() != null
    }
}