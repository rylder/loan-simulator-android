package br.com.techtalk.loansimulator.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val status: Int? = null,
    val detail: String? = null,
    val fields: Map<String, String?>? = null,
)
