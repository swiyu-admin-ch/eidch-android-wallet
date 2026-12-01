package ch.admin.foitt.wallet.feature.credentialDetail.presentation.model

import androidx.annotation.StringRes
import kotlin.time.Duration.Companion.milliseconds

sealed interface RefreshToastEvent {
    data object None : RefreshToastEvent
    data class Success(@param:StringRes val message: Int) : RefreshToastEvent
    data class Failure(@param:StringRes val message: Int) : RefreshToastEvent

    companion object {
        val delay = 4000.milliseconds
    }
}
