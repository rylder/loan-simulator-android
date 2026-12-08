package br.com.techtalk.loansimulator.app.data.remote.dto

import br.com.techtalk.loansimulator.app.data.remote.serializer.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class SimulationRequestDto(
    val nickname: String?,
    @Serializable(with = BigDecimalSerializer::class)
    val requestedAmount: BigDecimal,
    val termMonths: Int,
)
