package br.com.techtalk.loansimulator.app.di

import br.com.techtalk.loansimulator.app.data.converter.ApiErrorConverter
import br.com.techtalk.loansimulator.app.data.converter.LoanConditionsConverter
import br.com.techtalk.loansimulator.app.data.converter.SimulationConverter
import br.com.techtalk.loansimulator.app.data.repository.SimulationRepositoryImpl
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {
    factoryOf(::SimulationConverter)
    factoryOf(::LoanConditionsConverter)
    factoryOf(::ApiErrorConverter)
    singleOf(::SimulationRepositoryImpl) { bind<SimulationRepository>() }
}
