package ch.admin.foitt.wallet.platform.invitation.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.proximity.ProximityPresentationRequest
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CompatibleCredential
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CredentialPresentationError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.PresentationRequestWithRaw
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ProcessPresentationRequestResult
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ProximityEngagementError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.ProcessPresentationRequest
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationResult
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.ProcessInvitation
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.ValidateInvitation
import ch.admin.foitt.wallet.platform.proximity.domain.model.ProximityEngagementEvent
import ch.admin.foitt.wallet.platform.proximity.domain.usecase.ProximityEngagement
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import ch.admin.foitt.wallet.util.assertSuccessType
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ProcessInvitationImplTest {

    @MockK
    private lateinit var mockValidateInvitation: ValidateInvitation

    @MockK
    private lateinit var mockProcessPresentationRequest: ProcessPresentationRequest

    @MockK
    private lateinit var mockProximityEngagement: ProximityEngagement

    @MockK
    private lateinit var mockPresentationRequestWithRaw: PresentationRequestWithRaw

    @MockK
    private lateinit var mockCredentialOffer: CredentialOffer

    private lateinit var useCase: ProcessInvitation

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        setupDefaultMocks()

        useCase = ProcessInvitationImpl(
            validateInvitation = mockValidateInvitation,
            processPresentationRequest = mockProcessPresentationRequest,
            proximityEngagement = mockProximityEngagement,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Processing a valid credential offer returns the offer without fetching the credential`() = runTest {
        val result = useCase(INVITATION_URI)

        val expected = ProcessInvitationResult.CredentialOfferReceived(mockCredentialOffer)
        assertEquals(expected, result.assertOk())
    }

    @Test
    fun `Processing a valid presentation request matching one credential returns the credential and request`() = runTest {
        val request = mockk<PresentationRequestWithRaw>()
        val credential = mockk<CompatibleCredential>()
        val requestResult = ProcessPresentationRequestResult.Credential(credential, request)
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(mockPresentationRequestWithRaw)
        coEvery { mockProcessPresentationRequest(mockPresentationRequestWithRaw) } returns Ok(requestResult)

        val result = useCase(INVITATION_URI)

        val processInvitationResult = result.assertSuccessType(ProcessInvitationResult.PresentationRequest::class)
        val expected = ProcessInvitationResult.PresentationRequest(credential, request)
        assertEquals(expected, processInvitationResult)
    }

    @Test
    fun `Processing a valid presentation request matching multiple credential returns the credentials and request`() = runTest {
        val request = mockk<PresentationRequestWithRaw>()
        val credentials = setOf(mockk<CompatibleCredential>())
        val requestResult = ProcessPresentationRequestResult.CredentialList(credentials, request)
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(mockPresentationRequestWithRaw)
        coEvery { mockProcessPresentationRequest(mockPresentationRequestWithRaw) } returns Ok(requestResult)

        val result = useCase(INVITATION_URI)

        val processInvitationResult = result.assertSuccessType(ProcessInvitationResult.PresentationRequestCredentialList::class)
        val expected = ProcessInvitationResult.PresentationRequestCredentialList(credentials, request)
        assertEquals(expected, processInvitationResult)
    }

    @Test
    fun `Processing a valid presentation request maps errors from processing presentation request`() = runTest {
        val exception = IllegalStateException()
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(mockPresentationRequestWithRaw)
        coEvery {
            mockProcessPresentationRequest(mockPresentationRequestWithRaw)
        } returns Err(CredentialPresentationError.createGeneralError(throwable = exception))

        useCase(INVITATION_URI).assertErrorType(InvitationError.General::class)

        coVerify(exactly = 1) {
            mockProcessPresentationRequest(any())
        }
    }

    @Test
    fun `Processing an invalid invitation maps errors from validating invitation`() = runTest {
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Err(InvitationError.createGeneralError())

        useCase(INVITATION_URI).assertErrorType(InvitationError.General::class)
    }

    @Test
    fun `Processing an unsupported invitation type returns an error`() = runTest {
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(mockk())

        useCase(INVITATION_URI).assertErrorType(InvitationError.General::class)
    }

    @Test
    fun `Processing a valid proximity invitation with one credential returns the credential and request`() = runTest {
        val invitation = ProximityPresentationRequest(PROXIMITY_QR)
        val request = mockk<PresentationRequestWithRaw>()
        val credential = mockk<CompatibleCredential>()
        val event = ProximityEngagementEvent.Request(ProcessPresentationRequestResult.Credential(credential, request))
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(invitation)
        coEvery { mockProximityEngagement(PROXIMITY_QR) } returns flowOf(Ok(event))

        val result = useCase(INVITATION_URI)

        val processInvitationResult = result.assertSuccessType(ProcessInvitationResult.PresentationRequest::class)
        assertEquals(ProcessInvitationResult.PresentationRequest(credential, request), processInvitationResult)
        coVerify(exactly = 1) { mockProximityEngagement(PROXIMITY_QR) }
    }

    @Test
    fun `Processing a proximity invitation with qr code event returns an error`() = runTest {
        val invitation = ProximityPresentationRequest(PROXIMITY_QR)
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(invitation)
        coEvery {
            mockProximityEngagement(PROXIMITY_QR)
        } returns flowOf(Ok(ProximityEngagementEvent.QrCode(PROXIMITY_QR)))

        useCase(INVITATION_URI).assertErrorType(InvitationError.General::class)
    }

    @Test
    fun `Processing a proximity invitation maps errors from proximity engagement`() = runTest {
        val invitation = ProximityPresentationRequest(PROXIMITY_QR)
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(invitation)
        coEvery {
            mockProximityEngagement(PROXIMITY_QR)
        } returns flowOf(
            Err(
                ProximityEngagementError.Disconnected(
                    ErrorOccurrence(errorCode = ErrorCodes.OIDDid.networkError(), logLevel = LogLevel.DYNATRACE)
                )
            )
        )

        val result = useCase(INVITATION_URI)

        result.assertErrorType(InvitationError.NetworkError::class)
    }

    private fun setupDefaultMocks() {
        coEvery { mockValidateInvitation(INVITATION_URI) } returns Ok(mockCredentialOffer)
    }

    private companion object {
        const val INVITATION_URI = "invitationUri"
        const val PROXIMITY_QR = "proximityQrData"
    }
}
