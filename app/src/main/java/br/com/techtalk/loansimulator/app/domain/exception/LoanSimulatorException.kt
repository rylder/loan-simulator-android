package br.com.techtalk.loansimulator.app.domain.exception

sealed class LoanSimulatorException(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    class Business(
        message: String?,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : LoanSimulatorException(message)

    class Network(cause: Throwable) : LoanSimulatorException(cause = cause)

    class Unexpected(cause: Throwable) : LoanSimulatorException(cause = cause)
}
