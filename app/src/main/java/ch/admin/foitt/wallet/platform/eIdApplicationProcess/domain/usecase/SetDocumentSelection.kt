package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection

fun interface SetDocumentSelection {
    operator fun invoke(
        eIdDocumentSelection: EIdDocumentSelection,
    )
}
