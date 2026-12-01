package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.VerifiableCredentialParams
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.usecase.FetchRawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.usecase.GetSignedMetadataDid
import ch.admin.foitt.openid4vc.domain.usecase.GetVerifiableCredentialParams
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.EvaluateBatchSize
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetCredentialConfig
import ch.admin.foitt.wallet.platform.credential.domain.usecase.PrepareCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ValidateIssuerCredentialInfo
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.CREDENTIAL_ISSUER
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.credentialConfig
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.mockIdentityJwt
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.oneConfigCredentialInformation
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.oneIdentifierCredentialOffer
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.verifiableCredentialParamsHardwareBinding
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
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
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class PrepareCredentialIssuanceImplTest {

    @MockK
    private lateinit var mockFetchRawAndParsedCredentialInfo: FetchRawAndParsedIssuerCredentialInfo

    @MockK
    private lateinit var mockGetSignedMetadataDid: GetSignedMetadataDid

    @MockK
    private lateinit var mockValidateIdentityTrustStatement: ValidateIdentityTrustStatement

    @MockK
    private lateinit var mockValidateIssuerCredentialInfo: ValidateIssuerCredentialInfo

    @MockK
    private lateinit var mockGetVerifiableCredentialParams: GetVerifiableCredentialParams

    @MockK
    private lateinit var mockGetCredentialConfig: GetCredentialConfig

    @MockK
    private lateinit var mockEvaluateBatchSize: EvaluateBatchSize

    @MockK
    private lateinit var mockEnvironmentSetupRepository: EnvironmentSetupRepository

    @MockK
    private lateinit var mockIdentityTrustStatement: IdentityV2TrustStatement

    @MockK
    private lateinit var mockIssuerCredentialInfoJwt: Jwt

    private lateinit var useCase: PrepareCredentialIssuance

    private val rawAndParsedCredentialInfo by lazy {
        RawAndParsedIssuerCredentialInfo(
            issuerCredentialInfo = oneConfigCredentialInformation,
            rawIssuerCredentialInfo = mockIssuerCredentialInfoJwt,
        )
    }

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = PrepareCredentialIssuanceImpl(
            fetchRawAndParsedIssuerCredentialInfo = mockFetchRawAndParsedCredentialInfo,
            getSignedMetadataDid = mockGetSignedMetadataDid,
            validateIdentityTrustStatement = mockValidateIdentityTrustStatement,
            validateIssuerCredentialInfo = mockValidateIssuerCredentialInfo,
            getVerifiableCredentialParams = mockGetVerifiableCredentialParams,
            getCredentialConfig = mockGetCredentialConfig,
            evaluateBatchSize = mockEvaluateBatchSize,
            environmentSetupRepository = mockEnvironmentSetupRepository,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Preparing an issuance returns all data needed for the issuance`() = runTest {
        val result = useCase(oneIdentifierCredentialOffer).assertOk()

        val expected = PreparedIssuance(
            credentialOffer = oneIdentifierCredentialOffer,
            rawAndParsedCredentialInfo = rawAndParsedCredentialInfo,
            actorDid = ISSUER_DID,
            identityTrustStatement = mockIdentityTrustStatement,
            credentialConfig = credentialConfig,
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            batchSize = 1,
        )
        assertEquals(expected, result)
    }

    @Test
    fun `Preparing a non batch issuance does not evaluate the batch size`() = runTest {
        useCase(oneIdentifierCredentialOffer).assertOk()

        coVerify(exactly = 0) { mockEvaluateBatchSize(any()) }
    }

    @Test
    fun `Preparing a batch issuance with batch issuance disabled uses a batch size of one`() = runTest {
        coEvery { mockEnvironmentSetupRepository.batchIssuanceEnabled } returns false
        setupVerifiableCredentialParams(batchParams)

        val result = useCase(oneIdentifierCredentialOffer).assertOk()

        assertEquals(1, result.batchSize)
        coVerify(exactly = 0) { mockEvaluateBatchSize(any()) }
    }

    @Test
    fun `Preparing a batch issuance with batch issuance enabled uses the evaluated batch size`() = runTest {
        coEvery { mockEnvironmentSetupRepository.batchIssuanceEnabled } returns true
        setupVerifiableCredentialParams(batchParams)

        val result = useCase(oneIdentifierCredentialOffer).assertOk()

        assertEquals(BATCH_SIZE, result.batchSize)
    }

    @Test
    fun `Preparing an issuance maps errors from fetching the issuer credential info`() = runTest {
        val exception = IllegalStateException()
        coEvery {
            mockFetchRawAndParsedCredentialInfo(any(), any())
        } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(oneIdentifierCredentialOffer).assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Preparing an issuance maps errors from getting the signed metadata did`() = runTest {
        val exception = IllegalStateException()
        coEvery { mockGetSignedMetadataDid(any()) } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(oneIdentifierCredentialOffer).assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Preparing an issuance maps errors from processing the identity trust statement to an unverified issuer`() = runTest {
        coEvery {
            mockValidateIdentityTrustStatement(any(), any())
        } returns Err(TrustRegistryError.createGeneralError(IllegalStateException()))

        useCase(oneIdentifierCredentialOffer).assertErrorType(CredentialError.UnverifiedIssuer::class)
    }

    @Test
    fun `Preparing an issuance maps errors from validating the issuer credential info`() = runTest {
        every { mockValidateIssuerCredentialInfo(any()) } returns Err(CredentialError.createInvalidIssuerCredentialInfoError())

        useCase(oneIdentifierCredentialOffer).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Preparing an issuance maps errors from getting the verifiable credential params`() = runTest {
        coEvery {
            mockGetVerifiableCredentialParams(any(), any(), any())
        } returns Err(CredentialOfferError.createUnsupportedProofTypeError())

        useCase(oneIdentifierCredentialOffer).assertErrorType(CredentialError.UnsupportedProofType::class)
    }

    private val batchParams = mockk<VerifiableCredentialParams> {
        every { isBatch } returns true
    }

    private fun setupVerifiableCredentialParams(params: VerifiableCredentialParams) {
        coEvery {
            mockGetVerifiableCredentialParams(oneConfigCredentialInformation, credentialConfig, oneIdentifierCredentialOffer)
        } returns Ok(params)
    }

    private fun setupDefaultMocks() {
        coEvery {
            mockFetchRawAndParsedCredentialInfo(issuerEndpoint = CREDENTIAL_ISSUER, forceRefresh = true)
        } returns Ok(rawAndParsedCredentialInfo)
        coEvery { mockGetSignedMetadataDid(mockIssuerCredentialInfoJwt) } returns Ok(ISSUER_DID)
        coEvery {
            mockValidateIdentityTrustStatement(trustStatement = mockIdentityJwt, actorDid = ISSUER_DID)
        } returns Ok(mockIdentityTrustStatement)
        every { mockValidateIssuerCredentialInfo(oneConfigCredentialInformation) } returns Ok(Unit)
        coEvery {
            mockGetCredentialConfig(
                credentials = oneIdentifierCredentialOffer.credentialConfigurationIds,
                credentialConfigurations = oneConfigCredentialInformation.credentialConfigurations,
            )
        } returns Ok(credentialConfig)
        setupVerifiableCredentialParams(verifiableCredentialParamsHardwareBinding)
        every { mockEnvironmentSetupRepository.batchIssuanceEnabled } returns false
        every { mockEvaluateBatchSize(oneConfigCredentialInformation) } returns Ok(BATCH_SIZE)
    }

    private companion object {
        const val ISSUER_DID = "issuer did"
        const val BATCH_SIZE = 20
    }
}
