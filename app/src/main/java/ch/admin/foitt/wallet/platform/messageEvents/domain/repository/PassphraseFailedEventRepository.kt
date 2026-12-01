package ch.admin.foitt.wallet.platform.messageEvents.domain.repository

import ch.admin.foitt.wallet.platform.messageEvents.domain.model.PassphraseFailedEvent
import kotlinx.coroutines.flow.StateFlow

interface PassphraseFailedEventRepository {
    val event: StateFlow<PassphraseFailedEvent>

    fun setEvent(event: PassphraseFailedEvent)
    fun resetEvent()
}
