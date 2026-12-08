package br.com.techtalk.loansimulator.app.testutil

import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput
import br.com.techtalk.loansimulator.app.domain.repository.SimulationRepository
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

class FakeSimulationRepository : SimulationRepository {

    var conditions = LoanConditions(monthlyRate = BigDecimal("0.0189"), maxAmount = BigDecimal("50000"))
    var simulateError: Exception? = null
    val simulatedInputs = mutableListOf<SimulationInput>()
    private val simulations = mutableListOf<Simulation>()

    override suspend fun getConditions(): LoanConditions = conditions

    override suspend fun getLatestSimulations(): List<Simulation> = simulations.toList()

    override suspend fun simulate(input: SimulationInput): Simulation {
        simulateError?.let { throw it }
        simulatedInputs += input
        val installment = input.requestedAmount.divide(input.termMonths.toBigDecimal(), 2, RoundingMode.HALF_EVEN)
        val simulation = Simulation(
            id = simulatedInputs.size.toLong(),
            nickname = input.nickname,
            requestedAmount = input.requestedAmount,
            termMonths = input.termMonths,
            monthlyRate = conditions.monthlyRate,
            installment = installment,
            totalAmount = installment * input.termMonths.toBigDecimal(),
            createdAt = Instant.parse("2026-12-08T17:00:00Z"),
        )
        simulations.add(0, simulation)
        return simulation
    }
}
