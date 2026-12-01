package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.PrepareCredentialIssuance
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.PairWalletResponse
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.repository.EIdRequestCaseRepository
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.PairCurrentWallet
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.PairWallet
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationResult
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.ProcessInvitation
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class PairCurrentWalletImplTest {

    @MockK
    private lateinit var mockPairWallet: PairWallet

    @MockK
    private lateinit var mockProcessInvitation: ProcessInvitation

    @MockK
    private lateinit var mockPrepareCredentialIssuance: PrepareCredentialIssuance

    @MockK
    private lateinit var mockExecuteCredentialIssuance: ExecuteCredentialIssuance

    @MockK
    private lateinit var mockEIdRequestCaseRepository: EIdRequestCaseRepository

    private val mockCredentialOffer = mockk<CredentialOffer>()
    private val mockPreparedIssuance = mockk<PreparedIssuance>()

    private lateinit var useCase: PairCurrentWallet

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = PairCurrentWalletImpl(
            pairWallet = mockPairWallet,
            processInvitation = mockProcessInvitation,
            prepareCredentialIssuance = mockPrepareCredentialIssuance,
            executeCredentialIssuance = mockExecuteCredentialIssuance,
            eIdRequestCaseRepository = mockEIdRequestCaseRepository,
        )

        coEvery { mockPairWallet(CASE_ID) } returns Ok(pairWalletResponse)
        coEvery {
            mockProcessInvitation(CREDENTIAL_OFFER_LINK)
        } returns Ok(ProcessInvitationResult.CredentialOfferReceived(mockCredentialOffer))
        coEvery { mockPrepareCredentialIssuance(mockCredentialOffer) } returns Ok(mockPreparedIssuance)
        coEvery {
            mockExecuteCredentialIssuance(mockPreparedIssuance, txCode = null)
        } returns Ok(FetchCredentialResult.DeferredCredential(CREDENTIAL_ID))
        coEvery { mockEIdRequestCaseRepository.setEIdRequestCaseCredentialId(CASE_ID, CREDENTIAL_ID) } returns Ok(Unit)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Pairing the wallet fetches the deferred credential and stores its id on the case`() = runTest {
        val result = useCase(CASE_ID).assertOk()

        assertEquals(pairWalletResponse, result)
        coVerify {
            mockExecuteCredentialIssuance(mockPreparedIssuance, txCode = null)
            mockEIdRequestCaseRepository.setEIdRequestCaseCredentialId(CASE_ID, CREDENTIAL_ID)
        }
    }

    @Test
    fun `Pairing the wallet with a non deferred credential returns an error`() = runTest {
        coEvery {
            mockExecuteCredentialIssuance(mockPreparedIssuance, txCode = null)
        } returns Ok(FetchCredentialResult.Credential(CREDENTIAL_ID))

        useCase(CASE_ID).assertErrorType(EIdRequestError.InvalidDeferredCredentialOffer::class)

        coVerify(exactly = 0) { mockEIdRequestCaseRepository.setEIdRequestCaseCredentialId(any(), any()) }
    }

    @Test
    fun `Pairing the wallet with a presentation request instead of an offer returns an error`() = runTest {
        coEvery {
            mockProcessInvitation(CREDENTIAL_OFFER_LINK)
        } returns Ok(ProcessInvitationResult.PresentationRequest(mockk(), mockk()))

        useCase(CASE_ID).assertErrorType(EIdRequestError.InvalidDeferredCredentialOffer::class)

        coVerify(exactly = 0) { mockPrepareCredentialIssuance(any()) }
    }

    @Test
    fun `Pairing the wallet maps errors from fetching the credential`() = runTest {
        coEvery { mockExecuteCredentialIssuance(mockPreparedIssuance, txCode = null) } returns Err(
            CredentialError.NetworkError(
                ErrorOccurrence(errorCode = ErrorCodes.Credential.generalError(), logLevel = LogLevel.DYNATRACE)
            )
        )

        useCase(CASE_ID).assertErrorType(EIdRequestError.NetworkError::class)
    }

    private companion object {
        const val CASE_ID = "caseId"
        const val CREDENTIAL_ID = 1L
        const val CREDENTIAL_OFFER_LINK = "openid-credential-offer://offer"
        val pairWalletResponse = PairWalletResponse(
            walletPairingId = "walletPairingId",
            credentialOfferLink = CREDENTIAL_OFFER_LINK,
        )
    }
}
