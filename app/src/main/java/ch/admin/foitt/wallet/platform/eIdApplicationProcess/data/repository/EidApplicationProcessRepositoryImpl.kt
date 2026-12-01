package ch.admin.foitt.wallet.platform.eIdApplicationProcess.data.repository

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.repository.EidApplicationProcessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class EidApplicationProcessRepositoryImpl @Inject constructor() : EidApplicationProcessRepository {
    private val _hasLegalGuardian = MutableStateFlow(false)
    override val hasLegalGuardian = _hasLegalGuardian.asStateFlow()

    override fun setHasLegalGuardian(hasLegalGuardian: Boolean) {
        _hasLegalGuardian.value = hasLegalGuardian
    }

    private val _documentSelection = MutableStateFlow(EIdDocumentSelection.IDENTITY_CARD)
    override val documentSelection = _documentSelection.asStateFlow()

    override fun setDocumentSelection(eIdDocumentSelection: EIdDocumentSelection) {
        _documentSelection.value = eIdDocumentSelection
    }
}
