package cl.eliaspino.android.examenfinal.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.eliaspino.android.examenfinal.data.repository.RegistroMedidorRepository

/**
 * El resumen:
 *
 * Factory para crear instancias de RegistroMedidorViewModel con dependencias
 * Implementa el patrón Factory para la inyección de dependencias manual
 *
 */
class RegistroMedidorViewModelFactory(
    private val repository: RegistroMedidorRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegistroMedidorViewModel::class.java)) {
            return RegistroMedidorViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel class desconocida: ${modelClass.name}")
    }
}
