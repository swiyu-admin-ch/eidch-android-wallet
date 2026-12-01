package ch.admin.foitt.wallet.platform.messageEvents.data.repository

import ch.admin.foitt.wallet.platform.messageEvents.domain.model.PassphraseFailedEvent
import ch.admin.foitt.wallet.platform.messageEvents.domain.repository.PassphraseFailedEventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class PassphraseFailedEventRepositoryImpl @Inject constructor() : PassphraseFailedEventRepository {
    private val _event = MutableStateFlow(PassphraseFailedEvent.NONE)
    override val event = _event.asStateFlow()

    override fun setEvent(event: PassphraseFailedEvent) {
        _event.value = event
    }

    override fun resetEvent() {
        _event.value = PassphraseFailedEvent.NONE
    }
}
