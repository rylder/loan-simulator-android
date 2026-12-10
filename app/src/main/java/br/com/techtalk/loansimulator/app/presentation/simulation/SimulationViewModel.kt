package br.com.techtalk.loansimulator.app.presentation.simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.techtalk.loansimulator.app.R
import br.com.techtalk.loansimulator.app.domain.exception.LoanSimulatorException
import br.com.techtalk.loansimulator.app.domain.model.LoanConditions
import br.com.techtalk.loansimulator.app.domain.model.SimulationInput
import br.com.techtalk.loansimulator.app.domain.usecase.GetLatestSimulationsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.GetLoanConditionsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.SimulateLoanUseCase
import br.com.techtalk.loansimulator.app.presentation.common.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.math.BigDecimal

class SimulationViewModel(
    private val getLoanConditionsUseCase: GetLoanConditionsUseCase,
    private val getLatestSimulationsUseCase: GetLatestSimulationsUseCase,
    private val simulateLoanUseCase: SimulateLoanUseCase,
    private val simulationUiConverter: SimulationUiConverter,
    private val feedRefreshIntervalMillis: Long? = DEFAULT_FEED_REFRESH_INTERVAL_MILLIS,
) : ViewModel() {

    private val _state = MutableStateFlow<SimulationState>(SimulationState.Loading)
    val state: StateFlow<SimulationState> = _state.asStateFlow()

    private val _effect = Channel<SimulationEffect>(Channel.BUFFERED)
    val effect: Flow<SimulationEffect> = _effect.receiveAsFlow()

    private var loanConditions: LoanConditions? = null
    private var feedRefreshJob: Job? = null

    fun onIntent(intent: SimulationIntent) {
        when (intent) {
            SimulationIntent.Load -> if (_state.value !is SimulationState.Success) load()
            SimulationIntent.Retry -> load()
            is SimulationIntent.NicknameChanged -> updateUiModel { it.copy(nickname = it.nickname.copy(value = intent.value, errorRes = null)) }
            is SimulationIntent.AmountChanged -> updateUiModel { it.copy(amount = it.amount.copy(value = intent.value, errorRes = null)) }
            is SimulationIntent.TermChanged -> updateUiModel { it.copy(term = it.term.copy(value = intent.value, errorRes = null)) }
            SimulationIntent.Submit -> submit()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = SimulationState.Loading
            try {
                val conditions = getLoanConditionsUseCase()
                val latestSimulations = getLatestSimulationsUseCase()
                loanConditions = conditions
                _state.value = SimulationState.Success(
                    SimulationUiModel(
                        conditions = simulationUiConverter.convertToConditionsUiModel(conditions),
                        latestSimulations = latestSimulations.map(simulationUiConverter::convertToItemUiModel),
                    ),
                )
                startFeedRefresh()
            } catch (exception: LoanSimulatorException) {
                _state.value = SimulationState.Error(messageOf(exception))
            }
        }
    }

    private fun submit() {
        val uiModel = currentUiModel() ?: return
        val conditions = loanConditions ?: return
        if (uiModel.isSubmitting) return

        val validatedUiModel = validate(uiModel, conditions)
        if (!validatedUiModel.isFormValid) {
            updateUiModel { validatedUiModel }
            return
        }

        val input = SimulationInput(
            nickname = uiModel.nickname.value.trim().ifBlank { null },
            requestedAmount = requireNotNull(parseAmount(uiModel.amount.value)),
            termMonths = uiModel.term.value.toInt(),
        )
        updateUiModel { validatedUiModel.copy(isSubmitting = true) }

        viewModelScope.launch {
            try {
                val simulation = simulationUiConverter.convertToItemUiModel(simulateLoanUseCase(input))
                updateUiModel { current ->
                    current.copy(
                        isSubmitting = false,
                        lastResult = simulation,
                        latestSimulations = (listOf(simulation) + current.latestSimulations.filterNot { it.id == simulation.id })
                            .take(MAX_FEED_ITEMS),
                    )
                }
            } catch (exception: LoanSimulatorException) {
                updateUiModel { it.copy(isSubmitting = false) }
                _effect.send(SimulationEffect.ShowMessage(messageOf(exception)))
            }
        }
    }

    private fun startFeedRefresh() {
        val intervalMillis = feedRefreshIntervalMillis ?: return
        if (feedRefreshJob?.isActive == true) return

        feedRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(intervalMillis)
                refreshFeed()
            }
        }
    }

    private suspend fun refreshFeed() {
        val (conditions, latestSimulations) = try {
            getLoanConditionsUseCase() to getLatestSimulationsUseCase()
        } catch (exception: LoanSimulatorException) {
            return
        }

        loanConditions = conditions
        updateUiModel {
            it.copy(
                conditions = simulationUiConverter.convertToConditionsUiModel(conditions),
                latestSimulations = latestSimulations.map(simulationUiConverter::convertToItemUiModel),
            )
        }
    }

    private fun validate(uiModel: SimulationUiModel, conditions: LoanConditions): SimulationUiModel {
        val amount = parseAmount(uiModel.amount.value)
        val amountError = when {
            amount == null -> R.string.error_amount_required
            amount < MIN_AMOUNT -> R.string.error_amount_min
            amount > conditions.maxAmount -> R.string.error_amount_max
            else -> null
        }

        val term = uiModel.term.value.toIntOrNull()
        val termError = when {
            term == null -> R.string.error_term_required
            term !in MIN_TERM_MONTHS..MAX_TERM_MONTHS -> R.string.error_term_range
            else -> null
        }

        val nicknameError = if (uiModel.nickname.value.trim().length > MAX_NICKNAME_LENGTH) {
            R.string.error_nickname_length
        } else {
            null
        }

        return uiModel.copy(
            nickname = uiModel.nickname.copy(errorRes = nicknameError),
            amount = uiModel.amount.copy(errorRes = amountError),
            term = uiModel.term.copy(errorRes = termError),
        )
    }

    private fun parseAmount(value: String): BigDecimal? =
        value.trim().replace(",", ".").toBigDecimalOrNull()

    private fun messageOf(exception: LoanSimulatorException): UiText =
        when (exception) {
            is LoanSimulatorException.AmountAboveLimit -> UiText.Resource(R.string.error_amount_max)
            is LoanSimulatorException.InvalidInput -> UiText.Resource(R.string.error_invalid_data)
            is LoanSimulatorException.Business -> UiText.Resource(R.string.error_generic)
            is LoanSimulatorException.Network -> UiText.Resource(R.string.error_network)
            is LoanSimulatorException.Unexpected -> UiText.Resource(R.string.error_generic)
        }

    private fun currentUiModel(): SimulationUiModel? =
        (_state.value as? SimulationState.Success)?.uiModel

    private fun updateUiModel(transform: (SimulationUiModel) -> SimulationUiModel) {
        _state.update { state ->
            if (state is SimulationState.Success) state.copy(uiModel = transform(state.uiModel)) else state
        }
    }

    companion object {
        const val DEFAULT_FEED_REFRESH_INTERVAL_MILLIS = 3_000L
        private const val MAX_FEED_ITEMS = 10
        private const val MIN_TERM_MONTHS = 6
        private const val MAX_TERM_MONTHS = 60
        private const val MAX_NICKNAME_LENGTH = 30
        private val MIN_AMOUNT = BigDecimal("500.00")
    }
}
