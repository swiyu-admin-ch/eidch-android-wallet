package ch.admin.foitt.wallet.feature.credentialOffer.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.credentialOffer.domain.model.CredentialOffer
import ch.admin.foitt.wallet.feature.credentialOffer.domain.model.GetCredentialOfferFlowError
import ch.admin.foitt.wallet.feature.credentialOffer.domain.model.toGetCredentialOfferFlowError
import ch.admin.foitt.wallet.feature.credentialOffer.domain.usecase.GetCredentialOfferFlow
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.MapToCredentialDisplayData
import ch.admin.foitt.wallet.platform.credentialCluster.domain.usercase.MapToCredentialClaimCluster
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithDisplaysAndClustersRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetCredentialOfferFlowImpl @Inject constructor(
    private val verifiableCredentialWithDisplaysAndClustersRepository: VerifiableCredentialWithDisplaysAndClustersRepository,
    private val mapToCredentialDisplayData: MapToCredentialDisplayData,
    private val mapToCredentialClaimCluster: MapToCredentialClaimCluster,
    private val getCredentialDisplay: GetCredentialDisplay,
) : GetCredentialOfferFlow {
    override fun invoke(credentialId: Long): Flow<Result<CredentialOffer?, GetCredentialOfferFlowError>> {
        val verifiableCredentialWithClusterFlow = verifiableCredentialWithDisplaysAndClustersRepository
            .getNullableVerifiableCredentialWithClustersFlowById(credentialId)
        val credentialDisplaysFlow = getCredentialDisplay(credentialId)

        val offerFlow: Flow<Result<CredentialOffer?, GetCredentialOfferFlowError>> = combine(
            credentialDisplaysFlow,
            verifiableCredentialWithClusterFlow,
        ) { credentialDisplaysResult, verifiableCredentialWithClusterResult ->
            coroutineBinding {
                val verifiableCredentialWithCluster = verifiableCredentialWithClusterResult
                    .mapError(CredentialWithDisplaysRepositoryError::toGetCredentialOfferFlowError)
                    .bind() ?: return@coroutineBinding null

                val credentialDisplays = credentialDisplaysResult.get() ?: return@coroutineBinding null

                val credentialDisplayData = mapToCredentialDisplayData(
                    verifiableCredential = verifiableCredentialWithCluster.verifiableCredential,
                    credentialDisplays = credentialDisplays,
                    claims = verifiableCredentialWithCluster.clusters.flatMap { it.claimsWithDisplays },
                    credentialFormat = verifiableCredentialWithCluster.credential.format,
                    status = verifiableCredentialWithCluster.nextPresentableStatus,
                ).mapError(MapToCredentialDisplayDataError::toGetCredentialOfferFlowError)
                    .bind()

                CredentialOffer(
                    credential = credentialDisplayData,
                    claims = mapToCredentialClaimCluster(verifiableCredentialWithCluster.clusters),
                )
            }
        }

        return offerFlow
    }
}
