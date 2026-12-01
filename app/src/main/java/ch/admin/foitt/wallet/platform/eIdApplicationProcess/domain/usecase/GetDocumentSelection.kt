package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import kotlinx.coroutines.flow.StateFlow

fun interface GetDocumentSelection {
    operator fun invoke(): StateFlow<EIdDocumentSelection>
}
