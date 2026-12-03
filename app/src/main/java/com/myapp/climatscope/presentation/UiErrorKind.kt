package com.myapp.climatscope.presentation

import androidx.annotation.StringRes
import com.myapp.climatscope.R
import com.myapp.climatscope.data.remote.HttpApiException
import com.myapp.climatscope.data.remote.MissingApiKeyException
import java.io.IOException

/**
 * Cause d'une erreur, affichée avec un message traduit.
 * Les ViewModels n'ont pas accès aux ressources : ils transmettent ce type, l'écran traduit.
 */
enum class UiErrorKind(@StringRes val messageRes: Int) {
    Network(R.string.error_network),
    MissingApiKey(R.string.error_missing_api_key),
    NotFound(R.string.error_not_found),
    Storage(R.string.error_storage),
    Unknown(R.string.error_unknown);

    companion object {
        fun from(throwable: Throwable?): UiErrorKind = when (throwable) {
            null -> Unknown
            is MissingApiKeyException -> MissingApiKey
            is HttpApiException -> when (throwable.code) {
                401 -> MissingApiKey
                404 -> NotFound
                else -> Unknown
            }
            is IOException -> Network
            else -> Unknown
        }
    }
}
