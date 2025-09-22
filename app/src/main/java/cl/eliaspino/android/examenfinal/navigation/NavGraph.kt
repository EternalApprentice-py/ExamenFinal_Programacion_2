package cl.eliaspino.android.examenfinal.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import cl.eliaspino.android.examenfinal.presentation.screens.FormularioRegistroScreen
import cl.eliaspino.android.examenfinal.presentation.screens.ListadoRegistrosScreen
import cl.eliaspino.android.examenfinal.presentation.viewmodels.RegistroMedidorViewModel

/**
 * Breve resumen del contenido de este archivo:
 *
 * Composable que define el grafo de navegación de la aplicación
 * Configura todas las pantallas y las transiciones entre ellas
 * en pocas palabras, gestiona las pantallas de la aplicación
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: RegistroMedidorViewModel
) {
    NavHost(
        navController = navController,
        startDestination = RutasNavegacion.LISTADO_REGISTROS
    ) {

        /**
         * Pantalla principal: Listado de registros de medidores
         * Muestra todos los registros en una lista dinámica (LazyColumn)
         */
        composable(
            route = RutasNavegacion.LISTADO_REGISTROS
        ) {
            ListadoRegistrosScreen(
                viewModel            = viewModel,
                onNavegarAFormulario = {
                    // Limpiar formulario antes de navegar
                    viewModel.limpiarFormulario()
                    navController.navigate(RutasNavegacion.FORMULARIO_NUEVO)
                },
                onEditarRegistro = { registroId ->
                    // Navegar al formulario en modo edición
                    navController.navigate(RutasNavegacion.crearRutaEditar(registroId))
                }
            )
        }

        /**
         * Pantalla de formulario: Crear nuevo registro
         * Permite ingresar datos para un nuevo registro de medidor
         */
        composable(
            route = RutasNavegacion.FORMULARIO_NUEVO
        ) {
            FormularioRegistroScreen(
                viewModel = viewModel,
                esEdicion = false,
                onNavegarAtras = {
                    // Volver al listado
                    navController.popBackStack()
                },
                onRegistroGuardado = {
                    // Después de guardar, volver al listado
                    navController.popBackStack()
                }
            )
        }

        /**
         * Pantalla de formulario: Editar registro existente
         * Permite modificar los datos de un registro previamente creado
         * Recibe el ID del registro como parámetro de navegación
         */
        composable(
            route     = RutasNavegacion.FORMULARIO_EDITAR,
            arguments = listOf(
                navArgument("registroId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            // Obtener el ID del registro desde los argumentos de navegación
            val registroId = backStackEntry.arguments?.getInt("registroId") ?: -1

            FormularioRegistroScreen(
                viewModel      = viewModel,
                esEdicion      = true,
                registroId     = registroId,
                onNavegarAtras = {
                    // Volver al listado sin guardar cambios
                    navController.popBackStack()
                },
                onRegistroGuardado = {
                    // Después de actualizar, volver al listado
                    navController.popBackStack()
                }
            )
        }
    }
}

/**
 * Extensión del NavHostController para navegación type-safe
 */
fun NavHostController.navegarAListado() {
    this.navigate(RutasNavegacion.LISTADO_REGISTROS) {
        // Limpiar el back stack para evitar navegación circular
        popUpTo(RutasNavegacion.LISTADO_REGISTROS) {
            inclusive = true
        }
        // Evitar múltiples instancias de la misma pantalla
        launchSingleTop = true
    }
}

/**
 * Navega al formulario de nuevo registro
 */
fun NavHostController.navegarAFormularioNuevo() {
    this.navigate(RutasNavegacion.FORMULARIO_NUEVO)
}

/**
 * Navega al formulario de edición con el ID específico
 */
fun NavHostController.navegarAFormularioEditar(registroId: Int) {
    this.navigate(RutasNavegacion.crearRutaEditar(registroId))
}

/**
 * Vuelve a la pantalla anterior de forma segura
 * Verifica si hay pantallas en el back stack antes de intentar retroceder
 */
fun NavHostController.navegarAtrasSeguro(): Boolean {
    return if (this.previousBackStackEntry != null) {
        this.popBackStack()
        true
    } else {
        false
    }
}
