<div align="center">

# 📱 Loan Simulator — Android

**Jetpack Compose + MVI client for the [loan-simulator](https://github.com/rylder/loan-simulator) Spring Boot backend.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVI-FF7A59)
![Koin](https://img.shields.io/badge/DI-Koin-F7A3BC)
![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)

[Running](#-running) · [Architecture](#-architecture) · [MVI contract](#-mvi-contract) · [Backend](https://github.com/rylder/loan-simulator)

</div>

---

## ✨ What it does

The app is the *other side of the contract* from the Chapter talk: the backend was built live, and this app consumes it the way we do every day at work.

- 💰 Shows the **current monthly rate** and the amount limit
- 🧾 Simulates a loan with **local validation** before calling the API
- 📡 Shows a **live feed** of everyone's simulations (refreshes every 3 s)
- 🏷️ Shows a **Promo** badge on its own when the backend runs with the `promo` profile
- 🇧🇷 UI in Brazilian Portuguese; backend errors are mapped to local strings

## 🚀 Running

1. Start the backend:

   ```bash
   git clone https://github.com/rylder/loan-simulator
   cd loan-simulator && docker compose up --build
   ```

2. Open this project in Android Studio and run `app` on an **emulator**.
   It calls `http://10.0.2.2:8080/`, the emulator's alias for your machine's `localhost`.

### Physical device or tunnel

```bash
./gradlew installDebug -PloanSimulatorBaseUrl=https://your-tunnel.trycloudflare.com/
```

Or set `loanSimulatorBaseUrl=https://…/` in `~/.gradle/gradle.properties`. The URL must end with `/`.

## 🧱 Architecture

```mermaid
flowchart LR
    UI["SimulationScreen<br/>(Compose)"] -- "Intent" --> VM["SimulationViewModel"]
    VM -- "State (StateFlow)" --> UI
    VM -- "Effect (Channel)" --> UI
    VM --> UC["Use cases"]
    UC --> Repo["SimulationRepository"]
    Repo --> Api["LoanSimulatorApi<br/>(Retrofit)"]
    Api -- "HTTP + JSON" --> BE[("Spring Boot<br/>backend")]
```

```
br.com.techtalk.loansimulator.app
├── data
│   ├── converter      SimulationConverter, LoanConditionsConverter, ApiErrorConverter
│   ├── remote         LoanSimulatorApi (Retrofit) + dto/*Dto + BigDecimalSerializer
│   └── repository     SimulationRepositoryImpl
├── domain
│   ├── exception      LoanSimulatorException
│   ├── model          Simulation, SimulationInput, LoanConditions
│   ├── repository     SimulationRepository
│   └── usecase        GetLoanConditions, GetLatestSimulations, SimulateLoan
├── presentation
│   ├── common         Field, UiText
│   ├── simulation     Contract, ViewModel, UiModel, UiConverter, Screen
│   └── theme          LoanSimulatorTheme
└── di                 network, data, domain and presentation Koin modules
```

## 🔁 MVI contract

| Piece | Type | Role |
|---|---|---|
| `SimulationState` | `Loading` · `Success(uiModel)` · `Error(message)` | What the screen renders |
| `SimulationIntent` | `Load` · `Retry` · `NicknameChanged` · `AmountChanged` · `TermChanged` · `Submit` | Everything the user can do |
| `SimulationEffect` | `ShowMessage` | One-off events (snackbar) |

The DTOs use exactly the same names as the backend (`SimulationRequestDto`, `SimulationResponseDto`, `LoanConditionsDto`), and money travels as `BigDecimal`, never `Double`.

## 🔌 Endpoints used

| Method | Path | Where in the UI |
|---|---|---|
| `GET` | `/simulations/conditions` | Rate and limit card |
| `GET` | `/simulations` | Live feed |
| `POST` | `/simulations` | Simulation form |

## 🧪 Tests

```bash
./gradlew testDebugUnitTest
```

## 🛠️ Stack

Kotlin 2.3 · Jetpack Compose (Material 3) · Coroutines / StateFlow · Koin · Retrofit · kotlinx.serialization · OkHttp
