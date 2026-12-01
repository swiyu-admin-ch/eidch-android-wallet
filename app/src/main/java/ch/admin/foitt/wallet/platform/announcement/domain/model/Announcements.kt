package ch.admin.foitt.wallet.platform.announcement.domain.model

import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.utils.AppVersion

val announcements: List<Announcement> = listOf(
    Announcement(
        id = AnnouncementIds.REMOVE_NON_PROD_VCS,
        sinceVersion = AppVersion("2.0.0"),
        title = R.string.tk_home_announcement_testCredentialsRemoved_title,
        body = R.string.tk_home_announcement_testCredentialsRemoved_body,
        detailTitle = R.string.tk_home_announcement_testCredentialsRemoved_detailTitle,
        detailBody = R.string.tk_home_announcement_testCredentialsRemoved_detailBody,
        detailImage = R.drawable.wallet_ic_credential_removed_colored,
        // only shown if Migration36to37 deleted non-prod credentials
        showIfNoEntry = false,
    )
)

object AnnouncementIds {
    const val REMOVE_NON_PROD_VCS = "remove_nonProd_credentials"
}
