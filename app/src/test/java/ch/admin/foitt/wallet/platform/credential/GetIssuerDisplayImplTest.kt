package ch.admin.foitt.wallet.platform.credential

import android.webkit.URLUtil
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerMetadataDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.Logo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidIssuerDisplay
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.GetIssuerDisplayImpl
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.database.domain.model.RawCredentialData
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedCredentialInformationDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetIssuerDisplayImplTest {

    @MockK
    lateinit var mockRawCredentialDataRepository: RawCredentialDataRepository

    @MockK
    lateinit var mockGetLocalizedCredentialInformationDisplay: GetLocalizedCredentialInformationDisplay

    @MockK
    lateinit var mockGetImageDataFromUri: GetImageDataFromUri

    @MockK
    lateinit var mockParseCredentialIssuerMetadata: ParseCredentialIssuerMetadata

    private lateinit var issuerMetadataDisplay: IssuerMetadataDisplay
    private lateinit var rawCredentialData: RawCredentialData

    private lateinit var useCase: GetIssuerDisplay

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetIssuerDisplayImpl(
            rawCredentialDataRepository = mockRawCredentialDataRepository,
            getLocalizedCredentialInformationDisplay = mockGetLocalizedCredentialInformationDisplay,
            getImageDataFromUri = mockGetImageDataFromUri,
            parseCredentialIssuerMetadata = mockParseCredentialIssuerMetadata,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Retrieving issuer displays where trust statement contains entity names returns trusted issuer displays`() = runTest {
        setupMocks(idTS = IDTS_WITH_FALLBACK_LOCALE)

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expectedDisplays = listOf(
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = "John Smith's Smithery",
                image = imageData,
                imageAltText = ALT_TEXT_DE,
            ),
            AnyIssuerDisplay(
                locale = "de",
                name = "John Smith's Schmiderei",
                image = imageData,
                imageAltText = ALT_TEXT_DE,
            ),
            AnyIssuerDisplay(
                locale = "de-CH",
                name = "John Smith's Schmiderei",
                image = imageData,
                imageAltText = ALT_TEXT_DE,
            ),
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = null,
                image = null,
                imageAltText = null,
            ),
        )

        assertEquals(expectedDisplays, result)
        coVerify {
            mockParseCredentialIssuerMetadata(
                rawData = rawCredentialData.rawOIDMetadata,
                selectedConfigurationId = null,
            )
            mockGetLocalizedCredentialInformationDisplay(
                displays = any<List<OidIssuerDisplay>>(),
                preferredLocaleString = DisplayLanguage.FALLBACK,
            )
            mockGetLocalizedCredentialInformationDisplay(
                displays = any<List<OidIssuerDisplay>>(),
                preferredLocaleString = "de",
            )
            mockGetLocalizedCredentialInformationDisplay(
                displays = any<List<OidIssuerDisplay>>(),
                preferredLocaleString = "de-CH",
            )
        }
    }

    @Test
    fun `Retrieving issuer displays for metadata without trust statement returns metadata displays and fallback`() = runTest {
        val multipleMetadataDisplays = listOf(
            OidIssuerDisplay(
                locale = "de-CH",
                name = "Strassenverkehrsamt Appenzell Ausserrhoden",
                logo = Logo(uri = IMAGE_URI, altText = null),
            ),
            OidIssuerDisplay(
                locale = "en-US",
                name = "Road traffic office Appenzell Ausserrhoden",
                logo = Logo(uri = IMAGE_URI, altText = null),
            ),
        )
        setupMocks(idTS = null, displays = multipleMetadataDisplays)

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expectedDisplays = listOf(
            AnyIssuerDisplay(
                locale = "de-CH",
                name = "Strassenverkehrsamt Appenzell Ausserrhoden",
                image = imageData,
                imageAltText = null,
            ),
            AnyIssuerDisplay(
                locale = "en-US",
                name = "Road traffic office Appenzell Ausserrhoden",
                image = imageData,
                imageAltText = null,
            ),
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = null,
                image = null,
                imageAltText = null,
            ),
        )

        assertEquals(expectedDisplays, result)
    }

    @Test
    fun `Retrieving issuer displays when trust statement produces empty trusted entity names falls back to metadata displays`() = runTest {
        setupMocks(idTS = JWT_WITH_EMPTY_ENTITY_NAME, displays = metadataDisplays)

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expectedDisplays = listOf(
            AnyIssuerDisplay(
                locale = LOCALE_DE,
                name = NAME_DE,
                image = imageData,
                imageAltText = ALT_TEXT_DE,
            ),
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = null,
                image = null,
                imageAltText = null,
            ),
        )

        assertEquals(expectedDisplays, result)
    }

    @Test
    fun `Retrieving issuer displays when trust statement and metadata displays are null or empty returns one default display`() = runTest {
        setupMocks(idTS = null, displays = null)

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expectedDisplays = listOf(
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = null,
                image = null,
                imageAltText = null,
            ),
        )

        assertEquals(expectedDisplays, result)
    }

    @Test
    fun `Retrieving metadata issuer display with null locale maps to DisplayLanguage UNKNOWN`() = runTest {
        val displayWithoutLocale = listOf(
            OidIssuerDisplay(
                locale = null,
                name = "Issuer Without Locale",
                logo = null,
            )
        )
        setupMocks(idTS = null, displays = displayWithoutLocale)

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expectedDisplays = listOf(
            AnyIssuerDisplay(
                locale = DisplayLanguage.UNKNOWN,
                name = "Issuer Without Locale",
                image = null,
                imageAltText = null,
            ),
            AnyIssuerDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = null,
                image = null,
                imageAltText = null,
            ),
        )

        assertEquals(expectedDisplays, result)
    }

    @Test
    fun `Raw credential data repository error is mapped`() = runTest {
        setupMocks()

        val exception = Exception("Repository error")
        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(Err(SsiError.createGeneralError(exception)))

        val error = useCase(CREDENTIAL_ID).first().assertErrorType(CredentialError.General::class)

        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `ParseCredentialIssuerMetadata errors are mapped`() = runTest {
        setupMocks()

        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returns Err(CredentialOfferError.createGeneralError(throwable = Exception("invalid metadata")))

        useCase(CREDENTIAL_ID).first().assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Duplicate emissions with content-equal List of AnyIssuerDisplay are suppressed by distinctUntilChanged`() = runTest {
        setupMocks()

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        coEvery {
            mockGetImageDataFromUri(uriString = any())
        } answers {
            imageData.clone()
        }

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(1, emissions.size)
        val displays = emissions.first().assertOk()
        assertEquals(2, displays.size)
    }

    @Test
    fun `Emissions with different AnyIssuerDisplay locale are emitted`() = runTest {
        setupMocks()

        val updatedIssuerMetadataDisplay = IssuerMetadataDisplay(
            issuerDisplays = metadataDisplays,
            credentialDisplays = null,
            identityTrustStatement = Jwt(IDTS_WITH_UPDATED_LOCALES),
        )

        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returnsMany listOf(
            Ok(issuerMetadataDisplay),
            Ok(updatedIssuerMetadataDisplay),
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        val displays1 = emissions[0].assertOk()
        val displays2 = emissions[1].assertOk()

        assertEquals("de-CH", displays1[0].locale)
        assertEquals("de-DE", displays2[0].locale)
    }

    @Test
    fun `Emissions with different AnyIssuerDisplay name are emitted`() = runTest {
        setupMocks()

        val updatedIssuerMetadataDisplay = IssuerMetadataDisplay(
            issuerDisplays = metadataDisplays,
            credentialDisplays = null,
            identityTrustStatement = Jwt(IDTS_WITH_UPDATED_NAME),
        )

        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returnsMany listOf(
            Ok(issuerMetadataDisplay),
            Ok(updatedIssuerMetadataDisplay),
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        val displays1 = emissions[0].assertOk()
        val displays2 = emissions[1].assertOk()

        assertEquals("John Smith's Schmiderei", displays1[0].name)
        assertEquals("John Smith's Schmiderei updated", displays2[0].name)
    }

    @Test
    fun `Emissions with different AnyIssuerDisplay image bytes are emitted`() = runTest {
        setupMocks()

        val updatedImageData = "updatedImageData".toByteArray()
        coEvery {
            mockGetImageDataFromUri(uriString = any<String>())
        } returnsMany listOf(
            imageData,
            updatedImageData,
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        val displays1 = emissions[0].assertOk()
        val displays2 = emissions[1].assertOk()

        assertEquals(imageData, displays1[0].image)
        assertEquals(updatedImageData, displays2[0].image)
    }

    @Test
    fun `Emissions with different AnyIssuerDisplay imageAltText are emitted`() = runTest {
        setupMocks()

        val updatedDisplays =
            listOf(metadataDisplay1.copy(logo = metadataDisplay1.logo?.copy(altText = "alt text updated")))
        val updatedIssuerMetadataDisplay = IssuerMetadataDisplay(
            issuerDisplays = updatedDisplays,
            credentialDisplays = null,
            identityTrustStatement = Jwt(IDTS),
        )

        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returnsMany listOf(
            Ok(issuerMetadataDisplay),
            Ok(updatedIssuerMetadataDisplay),
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        coEvery {
            mockGetLocalizedCredentialInformationDisplay(
                displays = updatedDisplays,
                preferredLocaleString = any(),
            )
        } returns updatedDisplays.first()

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        val displays1 = emissions[0].assertOk()
        val displays2 = emissions[1].assertOk()

        assertEquals(ALT_TEXT_DE, displays1[0].imageAltText)
        assertEquals("alt text updated", displays2[0].imageAltText)
    }

    @Test
    fun `Emissions with different List size are emitted`() = runTest {
        setupMocks()

        val updatedIssuerMetadataDisplay = IssuerMetadataDisplay(
            issuerDisplays = metadataDisplays,
            credentialDisplays = null,
            identityTrustStatement = Jwt(IDTS_WITH_MORE_ENTITY_NAMES),
        )

        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returnsMany listOf(
            Ok(issuerMetadataDisplay),
            Ok(updatedIssuerMetadataDisplay),
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Ok(rawCredentialData),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        val displays1 = emissions[0].assertOk()
        val displays2 = emissions[1].assertOk()

        assertEquals(2, displays1.size)
        assertEquals(5, displays2.size)
    }

    @Test
    fun `Transition between Ok and Err emissions is emitted`() = runTest {
        setupMocks()

        val exception = Exception("Repository error")
        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(rawCredentialData),
            Err(SsiError.createGeneralError(exception)),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        emissions[0].assertOk()
        val error = emissions[1].assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    private fun setupMocks(
        idTS: String? = IDTS,
        displays: List<OidIssuerDisplay>? = metadataDisplays,
    ) {
        mockkStatic(URLUtil::class)
        every { URLUtil.isHttpsUrl(any()) } returns true

        val mockIssuerMetadataDisplay = IssuerMetadataDisplay(
            issuerDisplays = displays,
            credentialDisplays = null,
            identityTrustStatement = idTS?.let { Jwt(it) },
        )
        issuerMetadataDisplay = mockIssuerMetadataDisplay

        rawCredentialData = RawCredentialData(
            id = 5,
            credentialId = CREDENTIAL_ID,
            rawOcaBundle = "rawOcaBundle".toByteArray(),
            rawOIDMetadata = "rawOIDMetadata".toByteArray(),
        )

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(any())
        } returns flowOf(Ok(rawCredentialData))

        coEvery {
            mockParseCredentialIssuerMetadata(
                rawData = any(),
                selectedConfigurationId = null,
            )
        } returns Ok(mockIssuerMetadataDisplay)

        coEvery {
            mockGetLocalizedCredentialInformationDisplay(
                displays = any<List<OidIssuerDisplay>>(),
                preferredLocaleString = any(),
            )
        } answers {
            firstArg<List<OidIssuerDisplay>>().firstOrNull()
        }

        coEvery {
            mockGetImageDataFromUri(uriString = any())
        } returns imageData

        coEvery {
            mockGetImageDataFromUri(uriString = null)
        } returns null
    }

    private companion object {
        const val CREDENTIAL_ID = 17L
        const val LOCALE_DE = "de-CH"
        const val NAME_DE = "name de"
        const val IMAGE_URI = "imageUri"
        val imageData = "imageData".toByteArray()
        const val ALT_TEXT_DE = "alt text de"

        val metadataDisplay1 = OidIssuerDisplay(
            locale = LOCALE_DE,
            name = NAME_DE,
            logo = Logo(
                uri = IMAGE_URI,
                altText = ALT_TEXT_DE
            )
        )

        val metadataDisplays = listOf(metadataDisplay1)

        const val IDTS =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJpc19zdGF0ZV9hY3RvciI6ZmFsc2UsInJlZ2lzdHJ5X2lkcyI6W3sidHlwZSI6IlVJRCIsInZhbHVlIjoiQ0hFLTAwMC4wMDAuMDAwIn0seyJ0eXBlIjoiTEVJIiwidmFsdWUiOiIwQTFCMkMzRDRFNUY2RzdIOEo5SSJ9XX0.1PP7DbAWFdI1JpQV6xaPUhr2k30_H0DEX_3PxzbnDDC9U4NIprsnQbxb2_KYvFV4UbvYigHXNnGKtzKFpwGyAg"

        const val IDTS_WITH_FALLBACK_LOCALE =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lIjoiSm9obiBTbWl0aCdzIFNtaXRoZXJ5IiwiZW50aXR5X25hbWUjZGUiOiJKb2huIFNtaXRoJ3MgU2NobWlkZXJlaSIsImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJpc19zdGF0ZV9hY3RvciI6ZmFsc2UsInJlZ2lzdHJ5X2lkcyI6W3sidHlwZSI6IlVJRCIsInZhbHVlIjoiQ0hFLTAwMC4wMDAuMDAwIn0seyJ0eXBlIjoiTEVJIiwidmFsdWUiOiIwQTFCMkMzRDRFNUY2RzdIOEo5SSJ9XX0.hhfeCNqx9jaYS6ZQAmOIxO0dWDutxGvnyXsMzWkSOJf1FAfoDOyB4cVjZ0lPXPbfrdYHzLpEM_zlGPVSy3MbWg"

        const val IDTS_WITH_UPDATED_LOCALES =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lI2RlLURFIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJpc19zdGF0ZV9hY3RvciI6ZmFsc2UsInJlZ2lzdHJ5X2lkcyI6W3sidHlwZSI6IlVJRCIsInZhbHVlIjoiQ0hFLTAwMC4wMDAuMDAwIn0seyJ0eXBlIjoiTEVJIiwidmFsdWUiOiIwQTFCMkMzRDRFNUY2RzdIOEo5SSJ9XX0.eSRklxM85jKglPQp833IMsfGiJDNJhJmaJT918oCLMPQsgsWQDPAjComFGg4WVBdYUhzJmK6w3yUGhATPnBPBw"

        const val IDTS_WITH_UPDATED_NAME =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkgdXBkYXRlZCIsImlzX3N0YXRlX2FjdG9yIjpmYWxzZSwicmVnaXN0cnlfaWRzIjpbeyJ0eXBlIjoiVUlEIiwidmFsdWUiOiJDSEUtMDAwLjAwMC4wMDAifSx7InR5cGUiOiJMRUkiLCJ2YWx1ZSI6IjBBMUIyQzNENEU1RjZHN0g4SjlJIn1dfQ.s2oyfqyyiCkVgEccYmO8cP_Oda1JHFU9cXvq1ix-1ubyjMeG0RxFekMxlgRMKni9K6Mz8Qvg1YFe-0mEs5NReg"

        const val IDTS_WITH_MORE_ENTITY_NAMES =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTAxIiwicHJvZmlsZV92ZXJzaW9uIjoic3dpc3MtcHJvZmlsZS10cnVzdDoxLjAuMCJ9.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lIjoiSm9obiBTbWl0aCdzIFNtaXRoZXJ5IiwiZW50aXR5X25hbWUjZGUiOiJKb2huIFNtaXRoJ3MgU2NobWlkZXJlaSIsImVudGl0eV9uYW1lI2RlLUNIIjoiSm9obiBTbWl0aCdzIFNjaG1pZGVyZWkiLCJlbnRpdHlfbmFtZSNlbi1VUyI6IkpvaG4gU21pdGgncyBTbWl0aGVyeSIsImlzX3N0YXRlX2FjdG9yIjpmYWxzZSwicmVnaXN0cnlfaWRzIjpbeyJ0eXBlIjoiVUlEIiwidmFsdWUiOiJDSEUtMDAwLjAwMC4wMDAifSx7InR5cGUiOiJMRUkiLCJ2YWx1ZSI6IjBBMUIyQzNENEU1RjZHN0g4SjlJIn1dfQ.-lhBiG_ueKc5DdMnk0QpAXWre9qTOu0WfGcyQ5KWv4VRFY8Ga_9LirOs3dHFbJw1fy-OoF66v4RERGumzcVdaQ"

        const val JWT_WITH_EMPTY_ENTITY_NAME =
            "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYifQ.eyJqdGkiOiJqdGkiLCJpYXQiOjAsImV4cCI6MTg3NTA3MDAwOSwic3ViIjoiZGlkOmV4YW1wbGU6YWN0b3IiLCJlbnRpdHlfbmFtZSI6IiJ9.signature"
    }
}
