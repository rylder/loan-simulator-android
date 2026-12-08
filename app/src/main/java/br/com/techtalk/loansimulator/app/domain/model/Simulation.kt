package br.com.techtalk.loansimulator.app.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Simulation(
    val id: Long,
    val nickname: String?,
    val requestedAmount: BigDecimal,
    val termMonths: Int,
    val monthlyRate: BigDecimal,
    val installment: BigDecimal,
    val totalAmount: BigDecimal,
    val createdAt: Instant,
)
