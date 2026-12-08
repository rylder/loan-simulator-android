package br.com.techtalk.loansimulator.app.presentation.simulation

import br.com.techtalk.loansimulator.app.presentation.common.Field
import java.math.BigDecimal

data class SimulationUiModel(
    val conditions: ConditionsUiModel,
    val nickname: Field = Field(),
    val amount: Field = Field(),
    val term: Field = Field(),
    val isSubmitting: Boolean = false,
    val lastResult: SimulationItemUiModel? = null,
    val latestSimulations: List<SimulationItemUiModel> = emptyList(),
) {
    val isFormValid: Boolean
        get() = nickname.isValid && amount.isValid && term.isValid
}

data class ConditionsUiModel(
    val monthlyRateLabel: String,
    val maxAmountLabel: String,
    val maxAmount: BigDecimal,
    val isPromo: Boolean,
)

data class SimulationItemUiModel(
    val id: Long,
    val nickname: String?,
    val installmentLabel: String,
    val requestedAmountLabel: String,
    val monthlyRateLabel: String,
    val totalAmountLabel: String,
)
