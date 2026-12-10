# 📱 Loan Simulator — Android (Compose + MVI)

Android client for the [`loan-simulator`](../loan-simulator) Spring Boot backend, built for the Chapter **"You already know Spring Boot (you just didn't know it yet)"**.

The UI is in Brazilian Portuguese; backend error messages are mapped to local strings.

**Stack:** Kotlin 2.3 · Jetpack Compose (Material 3) · MVI · Koin · Retrofit + kotlinx.serialization · Coroutines/StateFlow

---

## 🚀 Running

1. Start the backend (from the `loan-simulator` folder):

   ```bash
   docker compose up --build
   ```

2. Open this project in Android Studio and run the `app` configuration on an **emulator**.
   By default the app calls `http://10.0.2.2:8080/`, which is the emulator's alias for your machine's `localhost`.

### Physical device or tunnel

Point the app to another URL (for example the `cloudflared` tunnel used in the live demo):

```bash
./gradlew installDebug -PloanSimulatorBaseUrl=https://your-tunnel.trycloudflare.com/
```

Or add `loanSimulatorBaseUrl=https://…/` to `~/.gradle/gradle.properties`. The URL must end with `/`.

---

## 🧱 Architecture

```
br.com.techtalk.loansimulator.app
├── data
│   ├── converter      SimulationConverter, LoanConditionsConverter, ApiErrorConverter
│   ├── remote         LoanSimulatorApi (Retrofit) + dto/*Dto + BigDecimalSerializer
│   └── repository     SimulationRepositoryImpl
├── domain
│   ├── exception      LoanSimulatorException (AmountAboveLimit / InvalidInput / Business / Network / Unexpected)
│   ├── model          Simulation, SimulationInput, LoanConditions
│   ├── repository     SimulationRepository
│   └── usecase        GetLoanConditionsUseCase, GetLatestSimulationsUseCase, SimulateLoanUseCase
├── presentation
│   ├── common         Field, UiText
│   ├── simulation     Contract (State / Intent / Effect), ViewModel, UiModel, UiConverter, Screen
│   └── theme          LoanSimulatorTheme
└── di                 networkModule, dataModule, domainModule, presentationModule
```

### MVI contract

| Piece | Type | Role |
|---|---|---|
| `SimulationState` | `Loading` · `Success(uiModel)` · `Error(message)` | What the screen renders (`StateFlow`) |
| `SimulationIntent` | `Load`, `Retry`, `NicknameChanged`, `AmountChanged`, `TermChanged`, `Submit` | Everything the user can do |
| `SimulationEffect` | `ShowMessage` | One-off events (snackbar), delivered through a `Channel` |

The ViewModel also refreshes the latest simulations and the current rate every 3 seconds. When the backend restarts with the `promo` profile, the app shows the new rate on its own.

## 🔌 Endpoints used

| Method | Path | Screen element |
|---|---|---|
| GET | `/simulations/conditions` | Current rate + limit |
| GET | `/simulations` | Live feed |
| POST | `/simulations` | Simulation form |

## 🧪 Tests

```bash
./gradlew testDebugUnitTest
```
