package br.com.techtalk.loansimulator.app.domain.repository

import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput

interface SimulationRepository {

    suspend fun getConditions(): LoanConditions

    suspend fun getLatestSimulations(): List<Simulation>

    suspend fun simulate(input: SimulationInput): Simulation
}
