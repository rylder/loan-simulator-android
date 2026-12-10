package br.com.techtalk.loansimulator.app.presentation.simulation

import br.com.techtalk.loansimulator.app.R
import br.com.techtalk.loansimulator.app.domain.exception.LoanSimulatorException
import br.com.techtalk.loansimulator.app.domain.usecase.GetLatestSimulationsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.GetLoanConditionsUseCase
import br.com.techtalk.loansimulator.app.domain.usecase.SimulateLoanUseCase
import br.com.techtalk.loansimulator.app.presentation.common.UiText
import br.com.techtalk.loansimulator.app.testutil.FakeSimulationRepository
import br.com.techtalk.loansimulator.app.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class SimulationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSimulationRepository()

    private val viewModel = SimulationViewModel(
        getLoanConditionsUseCase = GetLoanConditionsUseCase(repository),
        getLatestSimulationsUseCase = GetLatestSimulationsUseCase(repository),
        simulateLoanUseCase = SimulateLoanUseCase(repository),
        simulationUiConverter = SimulationUiConverter(),
        feedRefreshIntervalMillis = null,
    )

    @Test
    fun `should show conditions when load succeeds`() = runTest {
        viewModel.onIntent(SimulationIntent.Load)

        val uiModel = successUiModel()
        assertEquals(BigDecimal("50000"), uiModel.conditions.maxAmount)
        assertFalse(uiModel.conditions.isPromo)
        assertTrue(uiModel.latestSimulations.isEmpty())
    }

    @Test
    fun `should flag amount below minimum without calling the backend`() = runTest {
        viewModel.onIntent(SimulationIntent.Load)
        viewModel.onIntent(SimulationIntent.AmountChanged("100"))
        viewModel.onIntent(SimulationIntent.TermChanged("24"))

        viewModel.onIntent(SimulationIntent.Submit)

        assertEquals(R.string.error_amount_min, successUiModel().amount.errorRes)
        assertTrue(repository.simulatedInputs.isEmpty())
    }

    @Test
    fun `should show result and add it to the feed when simulation succeeds`() = runTest {
        viewModel.onIntent(SimulationIntent.Load)
        viewModel.onIntent(SimulationIntent.NicknameChanged("Compose dev"))
        viewModel.onIntent(SimulationIntent.AmountChanged("12000"))
        viewModel.onIntent(SimulationIntent.TermChanged("24"))

        viewModel.onIntent(SimulationIntent.Submit)

        val uiModel = successUiModel()
        assertEquals("Compose dev", repository.simulatedInputs.single().nickname)
        assertEquals(uiModel.lastResult, uiModel.latestSimulations.first())
        assertTrue(requireNotNull(uiModel.lastResult).installmentLabel.startsWith("24x"))
        assertFalse(uiModel.isSubmitting)
    }

    @Test
    fun `should emit translated message when backend rejects the amount`() = runTest {
        repository.simulateError = LoanSimulatorException.AmountAboveLimit(message = "Amount above the R$ 50000 limit")
        viewModel.onIntent(SimulationIntent.Load)
        viewModel.onIntent(SimulationIntent.AmountChanged("1000"))
        viewModel.onIntent(SimulationIntent.TermChanged("12"))

        viewModel.onIntent(SimulationIntent.Submit)

        val effect = viewModel.effect.first()
        assertEquals(
            SimulationEffect.ShowMessage(UiText.Resource(R.string.error_amount_max)),
            effect,
        )
        assertFalse(successUiModel().isSubmitting)
    }

    private fun successUiModel(): SimulationUiModel =
        (viewModel.state.value as SimulationState.Success).uiModel
}
