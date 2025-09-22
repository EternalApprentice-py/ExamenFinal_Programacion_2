package cl.eliaspino.android.examenfinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import cl.eliaspino.android.examenfinal.navigation.AppNavGraph
import cl.eliaspino.android.examenfinal.presentation.viewmodels.RegistroMedidorViewModel
import cl.eliaspino.android.examenfinal.presentation.viewmodels.RegistroMedidorViewModelFactory
import cl.eliaspino.android.examenfinal.ui.theme.ExamenFinalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExamenFinalTheme {
                Surface(
                    modifier =   Modifier.fillMaxSize(),
                    color    =   MaterialTheme.colorScheme.background
                ) {
                    medidoresApp()
                }
            }
        }
    }
}

@Composable
fun medidoresApp() {
    val navController =   rememberNavController()
    val context       =   LocalContext.current
    val application   =   context.applicationContext as MedidoresApplication
    val repository    =   application.repository
    val viewModelFactory = RegistroMedidorViewModelFactory(repository)
    val viewModel: RegistroMedidorViewModel = viewModel(factory = viewModelFactory)

    AppNavGraph(
        navController = navController,
        viewModel     = viewModel
    )
}
