package ch.admin.foitt.wallet.platform.activityList.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.activityList.domain.model.ActivityDetail
import ch.admin.foitt.wallet.platform.activityList.domain.model.ActivityWithDetailsRepositoryError
import ch.admin.foitt.wallet.platform.activityList.domain.model.GetActivityDetailFlowError
import ch.admin.foitt.wallet.platform.activityList.domain.model.toGetActivityDetailFlowError
import ch.admin.foitt.wallet.platform.activityList.domain.repository.ActivityWithDetailsRepository
import ch.admin.foitt.wallet.platform.activityList.domain.usecase.GetActivityDetailFlow
import ch.admin.foitt.wallet.platform.activityList.domain.usecase.MapToActivityDetailDisplayData
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.MapToCredentialDisplayData
import ch.admin.foitt.wallet.platform.credentialCluster.domain.usercase.MapToCredentialClaimCluster
import ch.admin.foitt.wallet.platform.database.domain.model.ActivityClaimEntity
import ch.admin.foitt.wallet.platform.database.domain.model.ClusterWithDisplaysAndClaims
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithDisplaysAndClustersRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetActivityDetailFlowImpl @Inject constructor(
    private val verifiableCredentialWithClustersRepository: VerifiableCredentialWithDisplaysAndClustersRepository,
    private val activityWithDetailsRepository: ActivityWithDetailsRepository,
    private val mapToActivityDetailDisplayData: MapToActivityDetailDisplayData,
    private val mapToCredentialDisplayData: MapToCredentialDisplayData,
    private val mapToCredentialClaimCluster: MapToCredentialClaimCluster,
    private val getCredentialDisplay: GetCredentialDisplay,
) : GetActivityDetailFlow {
    override fun invoke(
        credentialId: Long,
        activityId: Long,
    ): Flow<Result<ActivityDetail?, GetActivityDetailFlowError>> {
        val activityDetailFlow = combine(
            getCredentialDisplay(credentialId),
            verifiableCredentialWithClustersRepository.getVerifiableCredentialWithClustersFlowById(credentialId),
            activityWithDetailsRepository.getNullableByIdFlow(activityId),
        ) { credentialDisplayResult, verifiableCredentialResult, activityWithDisplaysResult ->
            coroutineBinding {
                val credentialDisplays = credentialDisplayResult
                    .mapError(GetCredentialDisplayError::toGetActivityDetailFlowError)
                    .bind()

                val credentialWithDisplaysAndClusters = verifiableCredentialResult
                    .mapError(CredentialWithDisplaysRepositoryError::toGetActivityDetailFlowError)
                    .bind()

                val activityWithDisplays = activityWithDisplaysResult
                    .mapError(ActivityWithDetailsRepositoryError::toGetActivityDetailFlowError)
                    .bind()

                activityWithDisplays?.let { activityWithDetails ->
                    val activityDetailDisplayData = mapToActivityDetailDisplayData(activityWithDetails)
                    val credentialDisplayData = mapToCredentialDisplayData(
                        verifiableCredential = credentialWithDisplaysAndClusters.verifiableCredential,
                        credentialDisplays = credentialDisplays,
                        claims = credentialWithDisplaysAndClusters.clusters.flatMap { it.claimsWithDisplays },
                        credentialFormat = credentialWithDisplaysAndClusters.credential.format,
                        status = credentialWithDisplaysAndClusters.nextPresentableStatus,
                    ).mapError(MapToCredentialDisplayDataError::toGetActivityDetailFlowError).bind()

                    val claims = mapToCredentialClaimCluster(
                        credentialWithDisplaysAndClusters.clusters.filterFor(activityWithDetails.claims)
                    )

                    ActivityDetail(
                        activity = activityDetailDisplayData,
                        credential = credentialDisplayData,
                        claims = claims,
                    )
                }
            }
        }
        return activityDetailFlow
    }

    private fun List<ClusterWithDisplaysAndClaims>.filterFor(
        activityClaims: List<ActivityClaimEntity>,
    ): List<ClusterWithDisplaysAndClaims> = this.map { cluster ->
        val filteredClaimsWithDisplays = cluster.claimsWithDisplays.filter { (claim, _) ->
            activityClaims.any { activityClaim ->
                activityClaim.claimId == claim.id
            }
        }

        cluster.copy(
            claimsWithDisplays = filteredClaimsWithDisplays
        )
    }
}
