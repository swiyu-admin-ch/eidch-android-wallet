package ch.admin.foitt.wallet.platform.announcement.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ch.admin.foitt.wallet.platform.utils.AppVersion

data class Announcement(
    val id: String,
    val sinceVersion: AppVersion,
    @param:StringRes val title: Int,
    @param:StringRes val body: Int,
    @param:StringRes val detailTitle: Int,
    @param:StringRes val detailBody: Int,
    @param:DrawableRes val detailImage: Int,
    /**
     * Whether the announcement is shown when no announcement state has been stored for it.
     * Default is true, so that announcements meant for everybody do not need a db migration.
     */
    val showIfNoEntry: Boolean = true,
)
