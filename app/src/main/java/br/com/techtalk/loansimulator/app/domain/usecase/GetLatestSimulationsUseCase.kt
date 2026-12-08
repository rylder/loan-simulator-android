package br.com.techtalk.loansimulator.app.domain.usecase

import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository

class GetLatestSimulationsUseCase(
    private val simulationRepository: SimulationRepository,
) {

    suspend operator fun invoke(): List<Simulation> = simulationRepository.getLatestSimulations()
}
