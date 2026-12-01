package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.repository

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import kotlinx.coroutines.flow.StateFlow

interface EidApplicationProcessRepository {
    val hasLegalGuardian: StateFlow<Boolean>
    fun setHasLegalGuardian(hasLegalGuardian: Boolean)

    val documentSelection: StateFlow<EIdDocumentSelection>
    fun setDocumentSelection(eIdDocumentSelection: EIdDocumentSelection)
}
