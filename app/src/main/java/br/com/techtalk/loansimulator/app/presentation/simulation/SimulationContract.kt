package br.com.techtalk.loansimulator.app.presentation.simulation

import br.com.techtalk.loansimulator.app.presentation.common.UiText

sealed interface SimulationState {

    data object Loading : SimulationState

    data class Success(val uiModel: SimulationUiModel) : SimulationState

    data class Error(val message: UiText) : SimulationState
}

sealed interface SimulationIntent {

    data object Load : SimulationIntent

    data object Retry : SimulationIntent

    data class NicknameChanged(val value: String) : SimulationIntent

    data class AmountChanged(val value: String) : SimulationIntent

    data class TermChanged(val value: String) : SimulationIntent

    data object Submit : SimulationIntent
}

sealed interface SimulationEffect {

    data class ShowMessage(val message: UiText) : SimulationEffect
}
