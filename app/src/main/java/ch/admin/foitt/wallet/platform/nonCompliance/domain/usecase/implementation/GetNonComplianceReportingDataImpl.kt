package ch.admin.foitt.wallet.platform.nonCompliance.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.activityList.domain.model.ActivityType
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorMetadataDisplayData
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedDisplay
import ch.admin.foitt.wallet.platform.nonCompliance.domain.model.GetNonComplianceReportingDataError
import ch.admin.foitt.wallet.platform.nonCompliance.domain.model.NonComplianceReportingData
import ch.admin.foitt.wallet.platform.nonCompliance.domain.model.toGetNonComplianceReportingDataError
import ch.admin.foitt.wallet.platform.nonCompliance.domain.usecase.GetNonComplianceReportingData
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.VerifiableCredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialRepository
import ch.admin.foitt.wallet.platform.utils.decompress
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class GetNonComplianceReportingDataImpl @Inject constructor(
    private val rawCredentialDataRepository: RawCredentialDataRepository,
    private val verifiableCredentialRepository: VerifiableCredentialRepository,
    private val getLocalizedDisplay: GetLocalizedDisplay,
) : GetNonComplianceReportingData {
    override suspend fun invoke(
        credentialId: Long,
        actorDisplayData: ActorDisplayData,
        activityType: ActivityType,
        activityId: Long?,
    ): Result<NonComplianceReportingData, GetNonComplianceReportingDataError> = coroutineBinding {
        val rawData = rawCredentialDataRepository.getByCredentialId(credentialId)
            .mapError(RawCredentialDataRepositoryError::toGetNonComplianceReportingDataError)
            .bind()
            .rawOIDMetadata?.decompress()?.decodeToString() ?: ""

        val issuerDid = verifiableCredentialRepository.getById(credentialId)
            .mapError(VerifiableCredentialRepositoryError::toGetNonComplianceReportingDataError)
            .bind()
            .issuer ?: ""

        val localizedName = getLocalizedDisplay(
            actorDisplayData.name ?: emptyList(),
            actorDisplayData.preferredLanguage
        )?.value ?: ""

        val iconBytes = getLocalizedDisplay(
            actorDisplayData.imageData ?: emptyList(),
            actorDisplayData.preferredLanguage
        )?.value

        NonComplianceReportingData(
            actorDisplayData = ActorMetadataDisplayData(
                activityId = activityId,
                localizedActorName = localizedName,
                actorImageData = iconBytes
            ),
            rawData = rawData,
            issuerDid = issuerDid,
            activityType = activityType,
            trustStatus = actorDisplayData.trustStatus
        )
    }
}
