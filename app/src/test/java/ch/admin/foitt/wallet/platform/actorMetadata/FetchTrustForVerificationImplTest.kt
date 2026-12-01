package ch.admin.foitt.wallet.platform.actorMetadata

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientIdentifier
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.VerifierInfo
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorMetaDataError
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.FetchTrustForVerification
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.implementation.FetchTrustForVerificationImpl
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.nonComplianceData
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.CheckActorCompliance
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FetchTrustForVerificationImplTest {
    @MockK
    private lateinit var mockValidateIdentityTrustStatement: ValidateIdentityTrustStatement

    @MockK
    private lateinit var mockCheckActorCompliance: CheckActorCompliance

    @MockK
    private lateinit var mockAuthorizationRequest: AuthorizationRequest

    @MockK
    private lateinit var mockClientIdentifier: ClientIdentifier

    @MockK
    private lateinit var mockIdentityV2Jwt: Jwt

    @MockK
    private lateinit var mockVqPsJwt: Jwt

    @MockK
    private lateinit var mockIdentityV2TrustStatement: IdentityV2TrustStatement

    private lateinit var useCase: FetchTrustForVerification

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        useCase = FetchTrustForVerificationImpl(
            validateIdentityTrustStatement = mockValidateIdentityTrustStatement,
            checkActorCompliance = mockCheckActorCompliance,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    private fun setupDefaultMocks() {
        every { mockIdentityV2Jwt.type } returns IdentityV2TrustStatement.TYPE
        every { mockVqPsJwt.type } returns VerificationQueryPublicStatement.TYPE
        every { mockClientIdentifier.clientId } returns CLIENT_ID
        every { mockIdentityV2TrustStatement.sub } returns CLIENT_ID
        every { mockAuthorizationRequest.clientIdentifier } returns mockClientIdentifier
        every { mockAuthorizationRequest.responseUri } returns RESPONSE_URI
        every { mockAuthorizationRequest.state } returns STATE
        every { mockAuthorizationRequest.verifierInfo } returns listOf(
            VerifierInfo(format = "jwt", data = mockIdentityV2Jwt),
        )

        coEvery {
            mockValidateIdentityTrustStatement(any(), any())
        } returns Ok(mockIdentityV2TrustStatement)
        coEvery { mockCheckActorCompliance(any()) } returns nonComplianceData
    }

    @Test
    fun `Successful fetch with Identity V2 returns TRUSTED`() = runTest {
        val result = useCase(mockAuthorizationRequest).assertOk()

        assertEquals(mockIdentityV2TrustStatement, result.identityTrustStatement)
        assertEquals(nonComplianceData, result.nonComplianceData)
        coVerify(exactly = 1) {
            mockCheckActorCompliance(actorDid = CLIENT_ID)
        }
    }

    @Test
    fun `Fetch without Identity V2 returns null statement`() = runTest {
        every { mockAuthorizationRequest.verifierInfo } returns null

        val result = useCase(mockAuthorizationRequest).assertOk()

        assertNull(result.identityTrustStatement)
    }

    @Test
    fun `Identity v2 error is mapped to unverified verifier`() = runTest {
        val exception = IllegalStateException("trust error")
        coEvery {
            mockValidateIdentityTrustStatement(any(), any())
        } returns Err(TrustRegistryError.createGeneralError(exception))

        useCase(mockAuthorizationRequest).assertErrorType(ActorMetaDataError.UnverifiedVerifier::class)
    }

    private companion object {
        const val CLIENT_ID = "did:tdw:example.com"
        const val RESPONSE_URI = "response uri"
        const val STATE = "state"
    }
}
