package br.com.techtalk.loansimulator.app.domain.usecase

import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository

class GetLoanConditionsUseCase(
    private val simulationRepository: SimulationRepository,
) {

    suspend operator fun invoke(): LoanConditions = simulationRepository.getConditions()
}
