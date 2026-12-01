package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.PrepareCredentialIssuance
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestCaseRepositoryError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.PairCurrentWalletError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.PairWalletError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.PairWalletResponse
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.toPairCurrentWalletError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.repository.EIdRequestCaseRepository
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.PairCurrentWallet
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.PairWallet
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationResult
import ch.admin.foitt.wallet.platform.invitation.domain.model.toProcessInvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.ProcessInvitation
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class PairCurrentWalletImpl @Inject constructor(
    private val pairWallet: PairWallet,
    private val processInvitation: ProcessInvitation,
    private val prepareCredentialIssuance: PrepareCredentialIssuance,
    private val executeCredentialIssuance: ExecuteCredentialIssuance,
    private val eIdRequestCaseRepository: EIdRequestCaseRepository,
) : PairCurrentWallet {
    override suspend operator fun invoke(
        caseId: String,
    ): Result<PairWalletResponse, PairCurrentWalletError> = coroutineBinding {
        val pairingResult = pairWallet(caseId = caseId)
            .mapError(PairWalletError::toPairCurrentWalletError).bind()
        val processInvitationResult = processInvitation(pairingResult.credentialOfferLink)
            .mapError(ProcessInvitationError::toPairCurrentWalletError).bind()

        val credentialOffer = when (processInvitationResult) {
            is ProcessInvitationResult.CredentialOfferReceived -> processInvitationResult.credentialOffer
            is ProcessInvitationResult.PresentationRequest,
            is ProcessInvitationResult.PresentationRequestReview,
            is ProcessInvitationResult.PresentationRequestCredentialList -> {
                Err(EIdRequestError.InvalidDeferredCredentialOffer).bind()
            }
        }

        val fetchCredentialResult = prepareCredentialIssuance(credentialOffer)
            .andThen { preparedIssuance -> executeCredentialIssuance(preparedIssuance, txCode = null) }
            .mapError { error -> error.toProcessInvitationError().toPairCurrentWalletError() }
            .bind()

        when (fetchCredentialResult) {
            is FetchCredentialResult.DeferredCredential -> {
                eIdRequestCaseRepository.setEIdRequestCaseCredentialId(
                    caseId = caseId,
                    credentialId = fetchCredentialResult.credentialId,
                ).mapError(EIdRequestCaseRepositoryError::toPairCurrentWalletError).bind()
            }
            is FetchCredentialResult.Credential -> Err(EIdRequestError.InvalidDeferredCredentialOffer).bind()
        }

        pairingResult
    }
}
