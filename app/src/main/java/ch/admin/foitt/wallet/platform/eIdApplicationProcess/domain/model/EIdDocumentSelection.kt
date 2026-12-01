package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model

enum class EIdDocumentSelection(
    val documentType: EIdUiDocumentType,
    val nfcCapability: IdDocumentNfcCapability,
) {
    PASSPORT(EIdUiDocumentType.PASSPORT, IdDocumentNfcCapability.ALWAYS),
    IDENTITY_CARD(EIdUiDocumentType.IDENTITY_CARD, IdDocumentNfcCapability.MAYBE),
    EU_EFTA_RESIDENT_PERMIT(EIdUiDocumentType.RESIDENT_PERMIT, IdDocumentNfcCapability.NEVER),
    NON_EU_EFTA_RESIDENT_PERMIT(EIdUiDocumentType.RESIDENT_PERMIT, IdDocumentNfcCapability.MAYBE),
    LEGITIMATION_CARD(EIdUiDocumentType.RESIDENT_PERMIT, IdDocumentNfcCapability.NEVER)
}

enum class IdDocumentNfcCapability {
    ALWAYS,
    MAYBE,
    NEVER,
}
