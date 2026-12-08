package br.com.techtalk.loansimulator.app.data.converter

import br.com.techtalk.loansimulator.app.data.remote.dto.ErrorResponseDto
import br.com.techtalk.loansimulator.app.domain.exception.LoanSimulatorException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class ApiErrorConverter(
    private val json: Json,
) {

    fun convertToDomain(throwable: Throwable): LoanSimulatorException =
        when (throwable) {
            is LoanSimulatorException -> throwable
            is HttpException -> convertHttpException(throwable)
            is IOException -> LoanSimulatorException.Network(throwable)
            else -> LoanSimulatorException.Unexpected(throwable)
        }

    private fun convertHttpException(exception: HttpException): LoanSimulatorException {
        val errorBody = exception.response()?.errorBody()?.string().orEmpty()
        val errorResponse = runCatching { json.decodeFromString<ErrorResponseDto>(errorBody) }.getOrNull()
        val fieldErrors = errorResponse?.fields.orEmpty()
            .mapNotNull { (field, message) -> message?.let { field to it } }
            .toMap()
        return LoanSimulatorException.Business(
            message = errorResponse?.detail,
            fieldErrors = fieldErrors,
        )
    }
}
