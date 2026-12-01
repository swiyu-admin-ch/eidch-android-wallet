package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ch.admin.foitt.wallet.R

internal sealed interface OnSiteProcessUiState {
    @get:DrawableRes
    val iconRes: Int

    @get:StringRes
    val titleRes: Int

    @get:StringRes
    val bodyRes: Int

    data object ResidentPermit : OnSiteProcessUiState {
        override val iconRes: Int = R.drawable.wallet_ic_supervisor_account
        override val titleRes: Int = R.string.eidRequest_onSiteProcess_residentPermit_title
        override val bodyRes: Int = R.string.eidRequest_onSiteProcess_residentPermit_body
    }

    data object SwissIdCard : OnSiteProcessUiState {
        override val iconRes: Int = R.drawable.wallet_ic_eid_colored
        override val titleRes: Int = R.string.eidRequest_onSiteProcess_swissId_title
        override val bodyRes: Int = R.string.eidRequest_onSiteProcess_swissId_body
    }
}
