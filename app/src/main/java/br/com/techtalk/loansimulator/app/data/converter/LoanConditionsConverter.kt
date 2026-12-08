package br.com.techtalk.loansimulator.app.data.converter

import br.com.techtalk.loansimulator.app.data.remote.dto.LoanConditionsDto
import br.com.techtalk.loansimulator.app.domain.model.LoanConditions

class LoanConditionsConverter {

    fun convertToDomain(dto: LoanConditionsDto): LoanConditions =
        LoanConditions(
            monthlyRate = dto.monthlyRate,
            maxAmount = dto.maxAmount,
        )
}
