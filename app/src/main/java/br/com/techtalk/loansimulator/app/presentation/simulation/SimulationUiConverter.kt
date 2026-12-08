package br.com.techtalk.loansimulator.app.presentation.simulation

import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.model.Simulation
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class SimulationUiConverter {

    private val locale = Locale.forLanguageTag("pt-BR")
    private val currencyFormat = NumberFormat.getCurrencyInstance(locale)
    private val percentFormat = NumberFormat.getPercentInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun convertToConditionsUiModel(conditions: LoanConditions): ConditionsUiModel =
        ConditionsUiModel(
            monthlyRateLabel = formatMonthlyRate(conditions.monthlyRate),
            maxAmountLabel = formatCurrency(conditions.maxAmount),
            maxAmount = conditions.maxAmount,
            isPromo = conditions.monthlyRate < PROMO_RATE_THRESHOLD,
        )

    fun convertToItemUiModel(simulation: Simulation): SimulationItemUiModel =
        SimulationItemUiModel(
            id = simulation.id,
            nickname = simulation.nickname,
            installmentLabel = "${simulation.termMonths}x ${formatCurrency(simulation.installment)}",
            requestedAmountLabel = formatCurrency(simulation.requestedAmount),
            monthlyRateLabel = formatMonthlyRate(simulation.monthlyRate),
            totalAmountLabel = formatCurrency(simulation.totalAmount),
        )

    private fun formatCurrency(value: BigDecimal): String = currencyFormat.format(value)

    private fun formatMonthlyRate(value: BigDecimal): String = "${percentFormat.format(value)}/month"

    private companion object {
        val PROMO_RATE_THRESHOLD = BigDecimal("0.01")
    }
}
