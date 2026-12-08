package br.com.techtalk.loansimulator.app.domain.usecase

import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository

class SimulateLoanUseCase(
    private val simulationRepository: SimulationRepository,
) {

    suspend operator fun invoke(input: SimulationInput): Simulation = simulationRepository.simulate(input)
}
