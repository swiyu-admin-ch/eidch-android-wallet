package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.TokenType
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchDeferredCredentialError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.IssuerNonce
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TokenResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialRequestEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialResponseEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerConfiguration
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.PayloadEncryption
import ch.admin.foitt.openid4vc.domain.usecase.CreateCredentialRequest
import ch.admin.foitt.openid4vc.domain.usecase.CreateDPoPProofJwt
import ch.admin.foitt.openid4vc.domain.usecase.FetchIssuerConfiguration
import ch.admin.foitt.openid4vc.domain.usecase.FetchRawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.usecase.GetSignedMetadataDid
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.FetchAndUpdateDeferredCredential
import ch.admin.foitt.wallet.platform.credential.domain.usecase.SaveCredentialFromDeferred
import ch.admin.foitt.wallet.platform.credential.domain.usecase.UpdateDeferredCredential
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.GetBindingKeyPair
import ch.admin.foitt.wallet.platform.database.domain.model.Credential
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialAuthenticationEntity
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialAuthenticationWithDpopBinding
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialWithAuthenticationAndKeyBinding
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredProgressionState
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.model.PayloadEncryptionError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.usecase.GetPayloadEncryption
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import ch.admin.foitt.wallet.util.assertErr
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.net.URL
import java.time.Instant
import java.util.stream.Stream
import ch.admin.foitt.openid4vc.domain.repository.CredentialOfferRepository as OidCredentialOfferRepository

class FetchAndUpdateDeferredCredentialImplTest {

    @MockK
    private lateinit var mockDeferredCredentialRepository: DeferredCredentialRepository

    @MockK
    private lateinit var mockFetchRawAndParsedIssuerCredentialInfo: FetchRawAndParsedIssuerCredentialInfo

    @MockK
    private lateinit var mockGetPayloadEncryption: GetPayloadEncryption

    @MockK
    private lateinit var mockCreateCredentialRequest: CreateCredentialRequest

    @MockK
    private lateinit var mockGetSignedMetadataDid: GetSignedMetadataDid

    @MockK
    private lateinit var mockValidateIdentityTrustStatement: ValidateIdentityTrustStatement

    @MockK
    private lateinit var mockCreateDPoPProofJwt: CreateDPoPProofJwt

    @MockK
    private lateinit var mockGetBindingKeyPair: GetBindingKeyPair

    @MockK
    private lateinit var mockOidCredentialOfferRepository: OidCredentialOfferRepository

    @MockK
    private lateinit var mockSaveCredentialFromDeferred: SaveCredentialFromDeferred

    @MockK
    private lateinit var mockUpdateDeferredCredential: UpdateDeferredCredential

    @MockK
    private lateinit var mockFetchIssuerConfiguration: FetchIssuerConfiguration

    @MockK
    private lateinit var mockRawAndParsedIssuerCredentialInfo: RawAndParsedIssuerCredentialInfo

    @MockK
    private lateinit var mockIssuerCredentialInfo: IssuerCredentialInfo

    @MockK
    private lateinit var mockCredentialRequestEncryption: CredentialRequestEncryption

    @MockK
    private lateinit var mockCredentialResponseEncryption: CredentialResponseEncryption

    @MockK
    private lateinit var mockPayloadEncryption: PayloadEncryption

    @MockK
    private lateinit var mockCredentialIssuerInfoJwt: Jwt

    @MockK
    private lateinit var mockIdentityJwt: Jwt

    @MockK
    private lateinit var mockIdentityTrustStatement: IdentityV2TrustStatement

    private lateinit var useCase: FetchAndUpdateDeferredCredential

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
        mockkStatic(Instant::class)
        coEvery { Instant.now().epochSecond } returns currentTime

        useCase = FetchAndUpdateDeferredCredentialImpl(
            deferredCredentialRepository = mockDeferredCredentialRepository,
            fetchRawAndParsedIssuerCredentialInfo = mockFetchRawAndParsedIssuerCredentialInfo,
            getPayloadEncryption = mockGetPayloadEncryption,
            createCredentialRequest = mockCreateCredentialRequest,
            getSignedMetadataDid = mockGetSignedMetadataDid,
            validateIdentityTrustStatement = mockValidateIdentityTrustStatement,
            createDPoPProofJwt = mockCreateDPoPProofJwt,
            getBindingKeyPair = mockGetBindingKeyPair,
            oidCredentialOfferRepository = mockOidCredentialOfferRepository,
            saveCredentialFromDeferred = mockSaveCredentialFromDeferred,
            updateDeferredCredential = mockUpdateDeferredCredential,
            fetchIssuerConfiguration = mockFetchIssuerConfiguration,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    private fun setupDefaultMocks() {
        coEvery {
            mockFetchRawAndParsedIssuerCredentialInfo(issuerEndpoint = issuerUrl, forceRefresh = true)
        } returns Ok(mockRawAndParsedIssuerCredentialInfo)

        coEvery { mockRawAndParsedIssuerCredentialInfo.issuerCredentialInfo } returns mockIssuerCredentialInfo
        every { mockRawAndParsedIssuerCredentialInfo.rawIssuerCredentialInfo } returns mockCredentialIssuerInfoJwt
        every { mockIssuerCredentialInfo.nonceEndpoint } returns NONCE_URL
        coEvery { mockIssuerCredentialInfo.credentialRequestEncryption } returns mockCredentialRequestEncryption
        coEvery { mockIssuerCredentialInfo.credentialResponseEncryption } returns mockCredentialResponseEncryption
        every { mockIssuerCredentialInfo.identityTrustStatement } returns mockIdentityJwt

        coEvery {
            mockGetPayloadEncryption(mockCredentialRequestEncryption, mockCredentialResponseEncryption)
        } returns Ok(mockPayloadEncryption)

        coEvery {
            mockCreateCredentialRequest(mockPayloadEncryption, any())
        } returns Ok(CREDENTIAL_REQUEST)

        coEvery { mockGetSignedMetadataDid(mockCredentialIssuerInfoJwt) } returns Ok(ISSUER_DID)

        coEvery {
            mockValidateIdentityTrustStatement(mockIdentityJwt, ISSUER_DID)
        } returns Ok(mockIdentityTrustStatement)

        coEvery {
            mockOidCredentialOfferRepository.fetchNonce(NONCE_URL)
        } returns Ok(mockIssuerNonce)

        coEvery {
            mockGetBindingKeyPair(any())
        } returns Ok(null)

        coEvery {
            mockOidCredentialOfferRepository.fetchDeferredCredential(any(), any(), any(), any(), any(), any())
        } returns Ok(deferredCredentialResponse01)

        coEvery {
            mockUpdateDeferredCredential(any(), any(), any())
        } returns Ok(Unit)

        coEvery {
            mockSaveCredentialFromDeferred(any(), any(), any(), any())
        } returns Ok(CREDENTIAL_ID_01)

        coEvery {
            mockDeferredCredentialRepository.updateStatus(any(), any(), any(), any())
        } returns Ok(1)

        coEvery {
            mockFetchIssuerConfiguration(any())
        } returns Ok(issuerConfig)

        coEvery {
            mockDeferredCredentialRepository.updateTokens(any(), any())
        } returns Ok(1)

        coEvery {
            mockOidCredentialOfferRepository.fetchAccessTokenByRefreshToken(any(), any(), any())
        } returns Ok(tokenResponse)
    }

    @Test
    fun `Error during fetching the issuer credential information is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockFetchRawAndParsedIssuerCredentialInfo(any(), any())
        } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(deferredCredentialWithBinding01).assertErrorType(CredentialError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Error during getting of payload encryption type is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockGetPayloadEncryption(any(), any())
        } returns Err(PayloadEncryptionError.createGeneralError(exception))

        val error = useCase(deferredCredentialWithBinding01).assertErrorType(CredentialError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Error during creating credential request is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockCreateCredentialRequest(any(), any())
        } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(deferredCredentialWithBinding01).assertErrorType(CredentialError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Error during getting the issuer credential info did is mapped`() = runTest {
        val exception = Exception("signed metadata error")
        coEvery {
            mockGetSignedMetadataDid(any())
        } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(deferredCredentialWithBinding01).assertErrorType(CredentialError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Error during identity trust statement processing is mapped to unverified issuer`() = runTest {
        val exception = Exception("trust error")
        coEvery {
            mockValidateIdentityTrustStatement(any(), any())
        } returns Err(TrustRegistryError.createGeneralError(exception))

        useCase(deferredCredentialWithBinding01).assertErrorType(CredentialError.UnverifiedIssuer::class)
    }

    @ParameterizedTest
    @MethodSource("invalidatingErrors")
    fun `Specific deferred credential issuer backend errors invalidate the credential`(error: FetchDeferredCredentialError) = runTest {
        coEvery {
            mockOidCredentialOfferRepository.fetchDeferredCredential(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
            )
        } returns Err(error)

        useCase(deferredCredentialEntity = deferredCredentialWithBinding01).assertErr()

        coVerify(exactly = 1) {
            mockDeferredCredentialRepository.updateStatus(
                credentialId = credentialEntity01.id,
                progressionState = DeferredProgressionState.INVALID,
                polledAt = currentTime,
                pollInterval = deferredCredentialEntity01.pollInterval,
            )
        }
    }

    @ParameterizedTest
    @MethodSource("unexpectedErrors")
    fun `Other deferred credential issuer backend errors do no invalidate the credential`(error: FetchDeferredCredentialError) = runTest {
        coEvery {
            mockOidCredentialOfferRepository.fetchDeferredCredential(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
            )
        } returns Err(error)

        useCase(deferredCredentialWithBinding01).assertErr()

        coVerify(exactly = 0) {
            mockDeferredCredentialRepository.updateStatus(
                credentialId = credentialEntity01.id,
                progressionState = DeferredProgressionState.INVALID,
                polledAt = currentTime,
                pollInterval = deferredCredentialEntity01.pollInterval,
            )
        }
    }

    @Test
    fun `A fetch deferred credential invalidToken trigger a token refresh and update the tokens`() = runTest {
        coEvery {
            mockOidCredentialOfferRepository.fetchDeferredCredential(
                any(),
                ACCESS_TOKEN_01,
                any(),
                any(),
                any(),
                any(),
            )
        } returns Err(CredentialOfferError.createInvalidTokenError())

        coEvery {
            mockOidCredentialOfferRepository.fetchDeferredCredential(
                any(),
                ACCESS_TOKEN_02,
                any(),
                any(),
                any(),
                any(),
            )
        } returns Ok(deferredCredentialResponse01)

        useCase(deferredCredentialWithBinding01).assertOk()

        coVerify(exactly = 2) {
            mockOidCredentialOfferRepository.fetchDeferredCredential(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
            )
        }

        coVerify(exactly = 1) {
            mockDeferredCredentialRepository.updateTokens(
                credentialId = credentialEntity01.id,
                tokenResponse = tokenResponse,
            )
        }
    }

    private companion object {
        @JvmStatic
        fun invalidatingErrors(): Stream<Arguments> = Stream.of(
            Arguments.of(
                CredentialOfferError.createInvalidCredentialOfferError(null),
                CredentialOfferError.createCredentialRequestDeniedError(),
                CredentialOfferError.createInvalidRequestBearerTokenError(),
                CredentialOfferError.createInvalidTransactionIdError(),
            )
        )

        @JvmStatic
        fun unexpectedErrors(): Stream<Arguments> = Stream.of(
            Arguments.of(
                CredentialOfferError.createInsufficientScopeError(),
                CredentialOfferError.createInvalidCredentialRequestError(),
                CredentialOfferError.createUnknownCredentialConfigurationError(),
                CredentialOfferError.createUnknownCredentialIdentifierError(),
                CredentialOfferError.createInvalidProofError(),
                CredentialOfferError.createInvalidNonceError(),
                CredentialOfferError.createInvalidEncryptionParametersError(),
                CredentialOfferError.createNetworkInfoError(),
            )
        )

        private const val TRANSACTION_ID_01 = "transactionId01"
        private const val ACCESS_TOKEN_01 = "accessToken01"
        private const val ACCESS_TOKEN_02 = "accessToken02"
        private const val REFRESH_TOKEN_01 = "refreshToken01"
        private const val ISSUER_URL_STRING = "https://example.com/issuer"
        private val issuerUrl = URL(ISSUER_URL_STRING)
        private val NONCE_URL = URL("https://example.com/nonce")
        private const val C_NONCE = "cNonce"
        private const val DPOP_NONCE = "dpopNonce"
        private const val ISSUER_DID = "issuer did"
        private const val CREDENTIAL_ID_01 = 1L
        private const val CREDENTIAL_REQUEST = "credentialRequest"
        private val currentTime = Instant.ofEpochSecond(15L).epochSecond

        private val issuerConfig = IssuerConfiguration(
            tokenEndpoint = URL("https://example.com/token"),
            issuer = issuerUrl,
        )

        private val deferredCredentialEntity01 = DeferredCredentialEntity(
            credentialId = CREDENTIAL_ID_01,
            progressionState = DeferredProgressionState.IN_PROGRESS,
            transactionId = TRANSACTION_ID_01,
            endpoint = ISSUER_URL_STRING,
            pollInterval = 10,
            createdAt = Instant.now().epochSecond,
            polledAt = Instant.now().epochSecond,
        )

        private val credentialEntity01 = Credential(
            id = CREDENTIAL_ID_01,
            format = CredentialFormat.VC_SD_JWT,
            createdAt = Instant.now().epochSecond,
            selectedConfigurationId = "configId",
            issuerUrl = issuerUrl
        )

        private val deferredCredentialWithBinding01 = DeferredCredentialWithAuthenticationAndKeyBinding(
            deferredCredential = deferredCredentialEntity01,
            credential = credentialEntity01,
            keyBindings = emptyList(),
            authentication = CredentialAuthenticationWithDpopBinding(
                credentialAuthentication = CredentialAuthenticationEntity(
                    credentialId = credentialEntity01.id,
                    tokenType = TokenType.BEARER,
                    accessToken = ACCESS_TOKEN_01,
                    refreshToken = REFRESH_TOKEN_01,
                ),
                dpopBinding = null,
            )
        )

        private val deferredCredentialResponse01 = CredentialResponse.DeferredCredential(
            transactionId = TRANSACTION_ID_01,
            interval = 10,
        )

        private val tokenResponse = TokenResponse(
            accessToken = ACCESS_TOKEN_02,
            refreshToken = REFRESH_TOKEN_01,
            tokenType = TokenType.BEARER,
        )

        private val mockIssuerNonce = IssuerNonce(
            cNonce = C_NONCE,
            dpopNonce = DPOP_NONCE,
        )
    }
}
