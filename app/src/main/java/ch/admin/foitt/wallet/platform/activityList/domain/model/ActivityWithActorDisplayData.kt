package ch.admin.foitt.wallet.platform.activityList.domain.model

import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus

data class ActivityWithActorDisplayData(
    val activityId: Long,
    val activityType: ActivityType,
    val localizedActorName: String,
    val date: String,
    val actorTrust: TrustStatus,
)
