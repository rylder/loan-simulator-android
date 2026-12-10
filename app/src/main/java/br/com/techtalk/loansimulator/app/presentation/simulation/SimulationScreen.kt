package br.com.techtalk.loansimulator.app.presentation.simulation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.techtalk.loansimulator.app.R
import br.com.techtalk.loansimulator.app.presentation.common.Field
import br.com.techtalk.loansimulator.app.presentation.theme.LoanSimulatorTheme
import org.koin.compose.viewmodel.koinViewModel
import java.math.BigDecimal

@Composable
fun SimulationRoute(
    viewModel: SimulationViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.onIntent(SimulationIntent.Load)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SimulationEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(context))
            }
        }
    }

    SimulationScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulationScreen(
    state: SimulationState,
    snackbarHostState: SnackbarHostState,
    onIntent: (SimulationIntent) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                SimulationState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is SimulationState.Error -> ErrorContent(
                    message = state.message.asString(LocalContext.current),
                    onRetry = { onIntent(SimulationIntent.Retry) },
                    modifier = Modifier.align(Alignment.Center),
                )
                is SimulationState.Success -> SimulationContent(
                    uiModel = state.uiModel,
                    onIntent = onIntent,
                )
            }
        }
    }
}

@Composable
private fun SimulationContent(
    uiModel: SimulationUiModel,
    onIntent: (SimulationIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ConditionsCard(conditions = uiModel.conditions) }
        item { SimulationForm(uiModel = uiModel, onIntent = onIntent) }
        uiModel.lastResult?.let { result ->
            item { ResultCard(simulation = result) }
        }
        item {
            Text(
                text = stringResource(R.string.latest_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (uiModel.latestSimulations.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.latest_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(items = uiModel.latestSimulations, key = { it.id }) { simulation ->
                SimulationItem(simulation = simulation)
            }
        }
    }
}

@Composable
private fun ConditionsCard(conditions: ConditionsUiModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.conditions_current_rate, conditions.monthlyRateLabel),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.conditions_max_amount, conditions.maxAmountLabel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (conditions.isPromo) {
                AssistChip(
                    onClick = {},
                    label = { Text(stringResource(R.string.conditions_promo_badge)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        labelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SimulationForm(
    uiModel: SimulationUiModel,
    onIntent: (SimulationIntent) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.form_title),
                style = MaterialTheme.typography.titleMedium,
            )
            FormTextField(
                field = uiModel.nickname,
                label = stringResource(R.string.form_nickname_label),
                keyboardType = KeyboardType.Text,
                onValueChange = { onIntent(SimulationIntent.NicknameChanged(it)) },
            )
            FormTextField(
                field = uiModel.amount,
                label = stringResource(R.string.form_amount_label),
                keyboardType = KeyboardType.Decimal,
                onValueChange = { onIntent(SimulationIntent.AmountChanged(it)) },
            )
            FormTextField(
                field = uiModel.term,
                label = stringResource(R.string.form_term_label),
                keyboardType = KeyboardType.Number,
                onValueChange = { onIntent(SimulationIntent.TermChanged(it)) },
            )
            Button(
                onClick = { onIntent(SimulationIntent.Submit) },
                enabled = !uiModel.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiModel.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(stringResource(R.string.form_submit_button))
                }
            }
        }
    }
}

@Composable
private fun FormTextField(
    field: Field,
    label: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = field.value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = !field.isValid,
        supportingText = field.errorRes?.let { errorRes -> { Text(stringResource(errorRes)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ResultCard(simulation: SimulationItemUiModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.result_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = simulation.installmentLabel,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            SimulationDetail(simulation = simulation)
        }
    }
}

@Composable
private fun SimulationItem(simulation: SimulationItemUiModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = simulation.nickname ?: stringResource(R.string.simulation_anonymous),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = simulation.installmentLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            SimulationDetail(simulation = simulation)
        }
    }
}

@Composable
private fun SimulationDetail(simulation: SimulationItemUiModel) {
    Text(
        text = stringResource(
            R.string.simulation_detail,
            simulation.requestedAmountLabel,
            simulation.monthlyRateLabel,
            simulation.totalAmountLabel,
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry_button))
        }
    }
}

@Preview
@Composable
private fun SimulationScreenPreview() {
    val simulation = SimulationItemUiModel(
        id = 1,
        nickname = "Dev do Compose",
        installmentLabel = "24x R$ 522,15",
        requestedAmountLabel = "R$ 10.000,00",
        monthlyRateLabel = "1,89% a.m.",
        totalAmountLabel = "R$ 12.531,60",
    )
    LoanSimulatorTheme {
        SimulationScreen(
            state = SimulationState.Success(
                SimulationUiModel(
                    conditions = ConditionsUiModel(
                        monthlyRateLabel = "1,89% a.m.",
                        maxAmountLabel = "R$ 50.000,00",
                        maxAmount = BigDecimal("50000"),
                        isPromo = false,
                    ),
                    amount = Field("10000"),
                    term = Field("24"),
                    lastResult = simulation,
                    latestSimulations = listOf(simulation),
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
