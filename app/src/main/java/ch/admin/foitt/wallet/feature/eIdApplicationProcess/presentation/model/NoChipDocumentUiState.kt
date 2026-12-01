package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ch.admin.foitt.wallet.R

internal sealed interface NoChipDocumentUiState {
    @get:DrawableRes
    val iconRes: Int

    @get:StringRes
    val titleRes: Int

    @get:StringRes
    val bodyRes: Int

    data object SwissIdCard : NoChipDocumentUiState {
        override val iconRes = R.drawable.wallet_ic_no_chip
        override val titleRes = R.string.eidRequest_noChipDocument_title
        override val bodyRes = R.string.eidRequest_noChipDocument_swissId_body
    }

    data object ResidentPermit : NoChipDocumentUiState {
        override val iconRes = R.drawable.wallet_ic_no_chip
        override val titleRes = R.string.eidRequest_noChipDocument_title
        override val bodyRes = R.string.eidRequest_noChipDocument_residentPermit_body
    }
}
