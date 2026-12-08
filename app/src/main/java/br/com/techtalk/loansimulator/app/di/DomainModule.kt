package br.com.techtalk.loansimulator.app.di

import br.com.techtalk.loansimulator.app.domain.usecase.GetLatestSimulationsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.GetLoanConditionsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.SimulateLoanUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::GetLoanConditionsUseCase)
    factoryOf(::GetLatestSimulationsUseCase)
    factoryOf(::SimulateLoanUseCase)
}
