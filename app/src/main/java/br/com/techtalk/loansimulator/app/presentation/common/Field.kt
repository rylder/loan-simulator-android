package br.com.techtalk.loansimulator.app.presentation.common

import androidx.annotation.StringRes

data class Field(
    val value: String = "",
    @StringRes val errorRes: Int? = null,
) {
    val isValid: Boolean
        get() = errorRes == null
}
