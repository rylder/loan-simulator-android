package br.com.techtalk.loansimulator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.techtalk.loansimulator.app.presentation.simulation.SimulationRoute
import br.com.techtalk.loansimulator.app.presentation.theme.LoanSimulatorTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanSimulatorTheme {
                SimulationRoute()
            }
        }
    }
}
