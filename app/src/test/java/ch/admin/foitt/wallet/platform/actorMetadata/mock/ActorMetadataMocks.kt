package ch.admin.foitt.wallet.platform.actorMetadata.mock

import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorField
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorType
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ActorComplianceState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceData
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceReasonDisplay
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus

object ActorMetadataMocks {
    val actorComplianceState = ActorComplianceState.REPORTED
    val nonComplianceReasons = listOf(
        ActorField(locale = "en", value = "reason")
    )

    val nonComplianceData = NonComplianceData(
        state = ActorComplianceState.REPORTED,
        reasonDisplays = listOf(
            NonComplianceReasonDisplay(
                locale = "en",
                reason = "reason"
            )
        )
    )

    val mockActorDisplayData01 = ActorDisplayData(
        name = listOf(
            ActorField(
                value = "test_name",
                locale = "de"
            )
        ),
        imageData = listOf(
            ActorField(
                value = "test_image".toByteArray(),
                locale = "de"
            )
        ),
        preferredLanguage = "test_de",
        trustStatus = TrustStatus.TRUSTED,
        actorType = ActorType.ISSUER,
        actorComplianceState = ActorComplianceState.NOT_REPORTED,
        nonComplianceReason = null,
    )
}
