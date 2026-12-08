package br.com.techtalk.loansimulator.app.data.converter

import br.com.techtalk.loansimulator.app.data.remote.dto.SimulationRequestDto
import br.com.techtalk.loansimulator.app.data.remote.dto.SimulationResponseDto
import br.com.techtalk.loansimulator.app.domain.model.Simulation
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput
import java.time.Instant

class SimulationConverter {

    fun convertToRequestDto(input: SimulationInput): SimulationRequestDto =
        SimulationRequestDto(
            nickname = input.nickname,
            requestedAmount = input.requestedAmount,
            termMonths = input.termMonths,
        )

    fun convertToDomain(dto: SimulationResponseDto): Simulation =
        Simulation(
            id = dto.id,
            nickname = dto.nickname,
            requestedAmount = dto.requestedAmount,
            termMonths = dto.termMonths,
            monthlyRate = dto.monthlyRate,
            installment = dto.installment,
            totalAmount = dto.totalAmount,
            createdAt = Instant.parse(dto.createdAt),
        )
}
