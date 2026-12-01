package ch.admin.foitt.wallet.platform.actorMetadata

import android.webkit.URLUtil
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyCredential
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorMetaDataError
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.CacheIssuerDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.FetchAndCacheIssuerDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.implementation.FetchAndCacheIssuerDisplayDataImpl
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.FetchTrustForIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetAllAnyCredentialsByCredentialId
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockNonComplianceData
import ch.admin.foitt.wallet.platform.database.domain.model.Credential
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.database.domain.model.RawCredentialData
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialRepo
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustCheckResult
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import ch.admin.foitt.wallet.platform.utils.compress
import ch.admin.foitt.wallet.util.SafeJsonTestInstance
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class FetchAndCacheIssuerDisplayDataImplTest {

    @MockK
    private lateinit var mockGetAllAnyCredentialByCredentialId: GetAllAnyCredentialsByCredentialId

    @MockK
    private lateinit var mockRawCredentialDataRepository: RawCredentialDataRepository

    @MockK
    private lateinit var mockCredentialRepo: CredentialRepo

    @MockK
    private lateinit var mockValidateIdentityTrustStatement: ValidateIdentityTrustStatement

    @MockK
    private lateinit var mockFetchTrustForIssuance: FetchTrustForIssuance

    @MockK
    private lateinit var mockGetIssuerDisplay: GetIssuerDisplay

    @MockK
    private lateinit var mockCacheIssuerDisplayData: CacheIssuerDisplayData

    private val nonComplianceData = MockNonComplianceData.nonComplianceData

    @MockK
    private lateinit var mockTrustedTrustCheckResult: TrustCheckResult

    @MockK
    private lateinit var mockIdentityTrustStatement: IdentityV2TrustStatement

    @MockK
    private lateinit var mockAnyCredential: AnyCredential

    @MockK
    private lateinit var mockRawCredentialData: RawCredentialData

    @MockK
    private lateinit var mockCredential: Credential

    private val safeJson = SafeJsonTestInstance.safeJson

    private lateinit var useCase: FetchAndCacheIssuerDisplayData

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = FetchAndCacheIssuerDisplayDataImpl(
            getAllAnyCredentialsByCredentialId = mockGetAllAnyCredentialByCredentialId,
            rawCredentialDataRepository = mockRawCredentialDataRepository,
            safeJson = safeJson,
            credentialRepository = mockCredentialRepo,
            validateIdentityTrustStatement = mockValidateIdentityTrustStatement,
            fetchTrustForIssuance = mockFetchTrustForIssuance,
            getIssuerDisplay = mockGetIssuerDisplay,
            cacheIssuerDisplayData = mockCacheIssuerDisplayData,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `A successful execution follow specific steps`() = runTest {
        useCase(credentialId = CREDENTIAL_ID).assertOk()

        coVerifyOrder {
            mockGetAllAnyCredentialByCredentialId(credentialId = CREDENTIAL_ID)
            mockRawCredentialDataRepository.getByCredentialId(CREDENTIAL_ID)
            mockValidateIdentityTrustStatement(
                trustStatement = any(),
                actorDid = ISSUER_DID,
            )
            mockCredentialRepo.getById(CREDENTIAL_ID)
            mockFetchTrustForIssuance(
                identityTrustStatement = mockIdentityTrustStatement,
                protectedIssuanceAuthorizationTrustStatement = piaTSJwt,
                issuerDid = ISSUER_DID,
                vcSchemaId = VC_SCHEMA_ID,
            )
            mockGetIssuerDisplay(credentialId = CREDENTIAL_ID)
            mockCacheIssuerDisplayData(
                trustCheckResult = mockTrustedTrustCheckResult,
                issuerDisplays = any(),
                nonComplianceData = nonComplianceData,
            )
        }
    }

    @Test
    fun `The cached display uses entity name from the db`() = runTest {
        coEvery {
            mockGetIssuerDisplay(credentialId = any())
        } returns flowOf(Ok(listOf(issuerDisplayData1, issuerDisplayData2)))

        useCase(credentialId = CREDENTIAL_ID).assertOk()

        val expectedIssuerDisplays = listOf(
            AnyIssuerDisplay(
                locale = issuerDisplayData1.locale,
                name = issuerDisplayData1.name,
                image = issuerDisplayData1.image,
                imageAltText = issuerDisplayData1.imageAltText,
            ),
            AnyIssuerDisplay(
                locale = issuerDisplayData2.locale,
                name = issuerDisplayData2.name,
                image = issuerDisplayData2.image,
                imageAltText = issuerDisplayData2.imageAltText,
            ),
        )

        coVerify {
            mockCacheIssuerDisplayData(
                trustCheckResult = any(),
                issuerDisplays = expectedIssuerDisplays,
                nonComplianceData = any(),
            )
        }
    }

    @Test
    fun `A display with a cached image and the fallback display do not get a metadata logo`() = runTest {
        every { mockRawCredentialData.rawOIDMetadata } returns compressedIssuerCredentialInfoWithDisplay
        coEvery {
            mockGetIssuerDisplay(credentialId = any())
        } returns flowOf(Ok(listOf(issuerDisplayData1WithImage, fallbackIssuerDisplay)))

        useCase(credentialId = CREDENTIAL_ID).assertOk()

        val expectedIssuerDisplays = listOf(
            AnyIssuerDisplay(
                locale = DISPLAY_LOCALE1,
                name = "issuerName1",
                image = LOGO_IMAGE_DATA1,
                imageAltText = "issuerImageAltText1",
            ),
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = "issuerNameFallback",
                image = null,
                imageAltText = "issuerImageAltTextFallback",
            ),
        )

        coVerify {
            mockCacheIssuerDisplayData(
                trustCheckResult = any(),
                issuerDisplays = expectedIssuerDisplays,
                nonComplianceData = any(),
            )
        }
    }

    @Test
    fun `A GetAnyCredential error is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockGetAllAnyCredentialByCredentialId(any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        val error = useCase(
            credentialId = CREDENTIAL_ID,
        ).assertErrorType(ActorMetaDataError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `A RawCredentialData repo error is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery { mockRawCredentialDataRepository.getByCredentialId(any()) } returns Err(SsiError.createGeneralError(exception))

        val error = useCase(
            credentialId = CREDENTIAL_ID,
        ).assertErrorType(ActorMetaDataError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Missing raw metadata error is mapped`() = runTest {
        every { mockRawCredentialData.rawOIDMetadata } returns null

        useCase(CREDENTIAL_ID).assertErrorType(ActorMetaDataError.General::class)
    }

    @Test
    fun `A Credential repo error is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery { mockCredentialRepo.getById(any()) } returns Err(SsiError.createGeneralError(exception))

        val error = useCase(
            credentialId = CREDENTIAL_ID,
        ).assertErrorType(ActorMetaDataError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Not found credential configuration identifier returns error`() = runTest {
        every { mockCredential.selectedConfigurationId } returns "otherIdentifier"

        useCase(
            credentialId = CREDENTIAL_ID,
        ).assertErrorType(ActorMetaDataError.General::class)

        coVerify(exactly = 0) {
            mockFetchTrustForIssuance(any(), any(), any(), any())
        }
    }

    @Test
    fun `An empty trustCheckResult does not stop the execution`() = runTest {
        coEvery { mockTrustedTrustCheckResult.identityTrustStatement } returns null

        useCase(CREDENTIAL_ID).assertOk()
    }

    @Test
    fun `A processIdentityTrustStatement error is mapped to unverified issuer`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockValidateIdentityTrustStatement(any(), any())
        } returns Err(TrustRegistryError.createGeneralError(exception))

        useCase(CREDENTIAL_ID).assertErrorType(ActorMetaDataError.UnverifiedIssuer::class)
    }

    @Test
    fun `A fetchTrustForIssuance error is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockFetchTrustForIssuance(any(), any(), any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        val error = useCase(CREDENTIAL_ID).assertErrorType(ActorMetaDataError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `A credentialIssuer repository error is mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockGetIssuerDisplay(credentialId = any())
        } returns flowOf(Err(CredentialError.createGeneralError(exception)))

        val error = useCase(CREDENTIAL_ID).assertErrorType(ActorMetaDataError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `A caching exception is not caught`() = runTest {
        coEvery {
            mockCacheIssuerDisplayData(any(), any(), any())
        } throws IllegalStateException("my exception")

        assertThrows<IllegalStateException> {
            useCase(CREDENTIAL_ID)
        }
    }

    private fun setupDefaultMocks() {
        coEvery { mockGetAllAnyCredentialByCredentialId(credentialId = any()) } returns Ok(listOf(mockAnyCredential))
        coEvery { mockRawCredentialDataRepository.getByCredentialId(any()) } returns Ok(mockRawCredentialData)
        coEvery { mockCredentialRepo.getById(any()) } returns Ok(mockCredential)
        coEvery {
            mockValidateIdentityTrustStatement(any(), ISSUER_DID)
        } returns Ok(mockIdentityTrustStatement)
        coEvery {
            mockFetchTrustForIssuance(any(), any(), any(), any())
        } returns Ok(mockTrustedTrustCheckResult)
        coEvery {
            mockGetIssuerDisplay(credentialId = any())
        } returns flowOf(Ok(listOf(issuerDisplayData1)))
        coEvery {
            mockCacheIssuerDisplayData(any(), any(), any())
        } just Runs

        every { mockAnyCredential.id } returns CREDENTIAL_ID
        every { mockAnyCredential.issuer } returns ISSUER_DID
        every { mockAnyCredential.vcSchemaId } returns VC_SCHEMA_ID

        every { mockRawCredentialData.rawOIDMetadata } returns compressedIssuerCredentialInfo
        mockkStatic(URLUtil::class)
        every { URLUtil.isHttpsUrl(any()) } returns true

        every { mockCredential.selectedConfigurationId } returns CREDENTIAL_CONFIG_IDENTIFIER

        every { mockTrustedTrustCheckResult.identityTrustStatement } returns mockIdentityTrustStatement
        every { mockTrustedTrustCheckResult.nonComplianceData } returns nonComplianceData
        every { mockIdentityTrustStatement.entityName } returns TRUST_ISSUER_NAMES
    }

    private companion object {
        const val CREDENTIAL_ID = 1L
        const val ISSUER_DID = "issuer did"
        const val VC_SCHEMA_ID = "vcSchemaId"
        const val DISPLAY_LOCALE1 = "displayLocale1"
        const val DISPLAY_LOCALE2 = "displayLocale2"
        const val TRUST_ISSUER_NAME1 = "trustIssuerName1"
        const val TRUST_ISSUER_NAME2 = "trustIssuerName2"
        const val LOGO_URI1 = "https://example.com/logo1.png"
        val LOGO_IMAGE_DATA1 = byteArrayOf(1, 2, 3)
        const val CREDENTIAL_CONFIG_IDENTIFIER = "identifier"

        val TRUST_ISSUER_NAMES = mapOf(
            DISPLAY_LOCALE1 to TRUST_ISSUER_NAME1,
            DISPLAY_LOCALE2 to TRUST_ISSUER_NAME2,
        )

        val issuerDisplayData1 = AnyIssuerDisplay(
            name = "issuerName1",
            imageAltText = "issuerImageAltText1",
            locale = DISPLAY_LOCALE1,
        )

        val issuerDisplayData2 = AnyIssuerDisplay(
            name = "issuerName2",
            imageAltText = "issuerImageAltText2",
            locale = DISPLAY_LOCALE2,
        )

        const val IDENTITY_TRUST_STATEMENT_JWT_STRING =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lIjoiSm9obiBTbWl0aCdzIFNtaXRoZXJ5IiwiZW50aXR5X25hbWUjZGUiOiJKb2huIFNtaXRoJ3MgU2NobWlkZXJlaSIsImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJpc19zdGF0ZV9hY3RvciI6ZmFsc2UsInJlZ2lzdHJ5X2lkcyI6W3sidHlwZSI6IlVJRCIsInZhbHVlIjoiQ0hFLTAwMC4wMDAuMDAwIn0seyJ0eXBlIjoiTEVJIiwidmFsdWUiOiIwQTFCMkMzRDRFNUY2RzdIOEo5SSJ9XX0.hhfeCNqx9jaYS6ZQAmOIxO0dWDutxGvnyXsMzWkSOJf1FAfoDOyB4cVjZ0lPXPbfrdYHzLpEM_zlGPVSy3MbWg"

        const val PIATS_JWT_STRING =
            "eyJ0eXAiOiJzd2l5dS1wcm90ZWN0ZWQtaXNzdWFuY2UtYXV0aG9yaXphdGlvbi10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lIjoiSm9obiBTbWl0aCdzIFNtaXRoZXJ5IiwiZW50aXR5X25hbWUjZGUiOiJKb2huIFNtaXRoJ3MgU2NobWlkZXJlaSIsImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJpc19zdGF0ZV9hY3RvciI6ZmFsc2UsImNhbl9pc3N1ZSI6eyJ2Y3QiOiJ2Y3QiLCJ2Y3RfbmFtZSI6InZjdE5hbWUiLCJyZWFzb24iOiJyZWFzb24ifX0.VXJ2RMaeVaRpy3xfszuvJbeB-AhlXooal7cEeqx5JAGnmKkzN7nh6K4yCU-YX_lmcT39GiDNWZPhVlk68k6e6g"

        val piaTSJwt = Jwt(PIATS_JWT_STRING)

        val issuerCredentialInfo = """
            {
                "credential_issuer": "https://example.com",
                "credential_endpoint": "https://example.com/credential",
                "nonce_endpoint": "https://example.com/nonce",
                "credential_issuer_identity_trust_statement": "$IDENTITY_TRUST_STATEMENT_JWT_STRING",
                "credential_request_encryption":{
                    "enc_values_supported":[
                        "A256GCM"
                    ],
                    "zip_values_supported":[
                        "DEF"
                    ],
                    "encryption_required":false,
                    "jwks":{
                        "keys":[
                            {
                                "kty":"EC",
                                "crv":"P-256",
                                "kid":"7ff5adfd-811c-4ccc-ab8c-aaf0bbfd33d2",
                                "x":"Q-21f1nn5YsTSGvh0wrZFilUcDMNH1NHCsrDNrnep5I",
                                "y":"FSU_XURrqId0PVWckqTHeFS9ivSdpE5Zgn71uj5cb2w",
                                "alg":"ECDH-ES"
                            }
                        ]
                    }
                },
                "credential_response_encryption":{
                    "enc_values_supported":[
                        "A256GCM"
                    ],
                    "zip_values_supported":[
                        "DEF"
                    ],
                    "encryption_required":false,
                    "alg_values_supported":[
                        "ECDH-ES"
                    ]
                },
                "credential_configurations_supported": {
                    "$CREDENTIAL_CONFIG_IDENTIFIER": {
                        "format": "vc+sd-jwt",
                        "vct": "vct",
                        "protected_issuance_authorization_trust_statement": "$PIATS_JWT_STRING",
                        "credential_signing_alg_values_supported": [
                            "ES256"
                        ]
                    }
                }
            }
        """.trimIndent()
        val compressedIssuerCredentialInfo = issuerCredentialInfo.toByteArray().compress()

        val issuerDisplayData1WithImage = AnyIssuerDisplay(
            name = "issuerName1",
            imageAltText = "issuerImageAltText1",
            locale = DISPLAY_LOCALE1,
            image = LOGO_IMAGE_DATA1,
        )

        val fallbackIssuerDisplay = AnyIssuerDisplay(
            name = "issuerNameFallback",
            imageAltText = "issuerImageAltTextFallback",
            locale = DisplayLanguage.FALLBACK,
            image = null,
        )

        val displayJson =
            "\"display\": [" +
                "{\"locale\": \"$DISPLAY_LOCALE1\", \"name\": \"issuerName1\", \"logo\": {\"uri\": \"$LOGO_URI1\", \"alt_text\": \"issuerImageAltText1\"}}," +
                "{\"locale\": \"$DISPLAY_LOCALE2\", \"name\": \"issuerName2\"}" +
                "], "

        val issuerCredentialInfoWithDisplay = issuerCredentialInfo.replace(
            "\"credential_endpoint\":",
            "$displayJson\"credential_endpoint\":",
        )
        val compressedIssuerCredentialInfoWithDisplay = issuerCredentialInfoWithDisplay.toByteArray().compress()
    }
}
