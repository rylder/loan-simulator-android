package br.com.techtalk.loansimulator.app.presentation.common

import android.content.Context
import androidx.annotation.StringRes

sealed interface UiText {

    data class Dynamic(val value: String) : UiText

    data class Resource(@StringRes val resId: Int) : UiText

    fun asString(context: Context): String =
        when (this) {
            is Dynamic -> value
            is Resource -> context.getString(resId)
        }
}
