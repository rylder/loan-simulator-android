package br.com.techtalk.loansimulator.app.data.remote.dto

import br.com.techtalk.loansimulator.app.data.remote.serializer.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class SimulationResponseDto(
    val id: Long,
    val nickname: String? = null,
    @Serializable(with = BigDecimalSerializer::class)
    val requestedAmount: BigDecimal,
    val termMonths: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val monthlyRate: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val installment: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val totalAmount: BigDecimal,
    val createdAt: String,
)
