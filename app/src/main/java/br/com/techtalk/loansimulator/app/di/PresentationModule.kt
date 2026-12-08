package br.com.techtalk.loansimulator.app.di

import br.com.techtalk.loansimulator.app.presentation.simulation.SimulationUiConverter
import br.com.techtalk.loansimulator.app.presentation.simulation.SimulationViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    factoryOf(::SimulationUiConverter)
    viewModel {
        SimulationViewModel(
            getLoanConditionsUseCase = get(),
            getLatestSimulationsUseCase = get(),
            simulateLoanUseCase = get(),
            simulationUiConverter = get(),
        )
    }
}
