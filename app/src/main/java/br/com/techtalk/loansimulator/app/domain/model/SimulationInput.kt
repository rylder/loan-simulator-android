package br.com.techtalk.loansimulator.app.domain.model

import java.math.BigDecimal

data class SimulationInput(
    val nickname: String?,
    val requestedAmount: BigDecimal,
    val termMonths: Int,
)
