package br.com.techtalk.loansimulator.app.data.repository

import br.com.techtalk.loansimulator.app.data.converter.ApiErrorConverter
import br.com.techtalk.loansimulator.app.data.converter.LoanConditionsConverter
import br.com.techtalk.loansimulator.app.data.converter.SimulationConverter
import br.com.techtalk.loansimulator.app.data.remote.LoanSimulatorApi
import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository
import kotlin.coroutines.cancellation.CancellationException

class SimulationRepositoryImpl(
    private val loanSimulatorApi: LoanSimulatorApi,
    private val simulationConverter: SimulationConverter,
    private val loanConditionsConverter: LoanConditionsConverter,
    private val apiErrorConverter: ApiErrorConverter,
) : SimulationRepository {

    override suspend fun getConditions(): LoanConditions = request {
        loanConditionsConverter.convertToDomain(loanSimulatorApi.getConditions())
    }

    override suspend fun getLatestSimulations(): List<Simulation> = request {
        loanSimulatorApi.getLatestSimulations().map(simulationConverter::convertToDomain)
    }

    override suspend fun simulate(input: SimulationInput): Simulation = request {
        val response = loanSimulatorApi.simulate(simulationConverter.convertToRequestDto(input))
        simulationConverter.convertToDomain(response)
    }

    private suspend fun <T> request(block: suspend () -> T): T =
        try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            throw apiErrorConverter.convertToDomain(exception)
        }
}
