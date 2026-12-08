package br.com.techtalk.loansimulator.app.data.remote.dto

import br.com.techtalk.loansimulator.app.data.remote.serializer.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class LoanConditionsDto(
    @Serializable(with = BigDecimalSerializer::class)
    val monthlyRate: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val maxAmount: BigDecimal,
)
