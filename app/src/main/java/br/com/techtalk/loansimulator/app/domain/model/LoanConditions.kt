package br.com.techtalk.loansimulator.app.domain.model

import java.math.BigDecimal

data class LoanConditions(
    val monthlyRate: BigDecimal,
    val maxAmount: BigDecimal,
)
