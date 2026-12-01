package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model

import ch.admin.foitt.wallet.R

data class EIdNfcDocumentUiConfig(
    val animationRes: Int,
    val titleRes: Int,
    val firstBodyRes: Int,
)

fun EIdUiDocumentType.toNfcUiConfig(): EIdNfcDocumentUiConfig = when (this) {
    EIdUiDocumentType.PASSPORT -> EIdNfcDocumentUiConfig(
        animationRes = R.raw.nfc_pass,
        titleRes = R.string.eidRequest_nfcScan_passport_title,
        firstBodyRes = R.array.eidRequest_nfcScan_passport_body,
    )
    EIdUiDocumentType.IDENTITY_CARD -> EIdNfcDocumentUiConfig(
        animationRes = R.raw.nfc_pass,
        titleRes = R.string.eidRequest_nfcScan_swissId_title,
        firstBodyRes = R.array.eidRequest_nfcScan_swissId_body,
    )
    EIdUiDocumentType.RESIDENT_PERMIT -> EIdNfcDocumentUiConfig(
        animationRes = R.raw.nfc_pass,
        titleRes = R.string.eidRequest_nfcScan_residentPermit_title,
        firstBodyRes = R.array.eidRequest_nfcScan_residentPermit_body,
    )
}
