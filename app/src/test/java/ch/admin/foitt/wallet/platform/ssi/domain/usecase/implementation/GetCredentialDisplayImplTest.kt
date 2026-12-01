package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerMetadataDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidCredentialDisplay
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.database.domain.model.Credential
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.database.domain.model.RawCredentialData
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaBundle
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaCredentialData
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaError
import ch.admin.foitt.wallet.platform.oca.domain.usecase.OcaBundler
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialRepo
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.utils.compress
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetCredentialDisplayImplTest {

    @MockK
    private lateinit var mockRawCredentialDataRepository: RawCredentialDataRepository

    @MockK
    private lateinit var mockParseCredentialIssuerMetadata: ParseCredentialIssuerMetadata

    @MockK
    private lateinit var mockCredentialRepo: CredentialRepo

    @MockK
    private lateinit var mockOcaBundler: OcaBundler

    @MockK
    private lateinit var mockCredential: Credential

    @MockK
    private lateinit var mockRawCredentialData: RawCredentialData

    @MockK
    private lateinit var mockOcaBundle: OcaBundle

    private lateinit var useCase: GetCredentialDisplay

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetCredentialDisplayImpl(
            rawCredentialDataRepository = mockRawCredentialDataRepository,
            parseCredentialIssuerMetadata = mockParseCredentialIssuerMetadata,
            credentialRepo = mockCredentialRepo,
            ocaBundler = mockOcaBundler,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Retrieving credential displays with valid OCA bundle returns OCA credential displays`() = runTest {
        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = ocaCredentialData1.locale,
                name = ocaCredentialData1.name,
                description = ocaCredentialData1.description,
                logo = ocaCredentialData1.logoData,
                backgroundColor = ocaCredentialData1.backgroundColor,
                theme = ocaCredentialData1.theme,
            ),
        )

        assertEquals(expected, result)
        coVerify {
            mockParseCredentialIssuerMetadata(
                rawData = RAW_OID_METADATA,
                selectedConfigurationId = SELECTED_CONFIG_ID,
            )
        }
    }

    @Test
    fun `Retrieving credential displays without OCA bundle returns metadata credential displays with fallback`() = runTest {
        every { mockRawCredentialData.rawOcaBundle } returns null

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = oidCredentialDisplay1.locale,
                name = oidCredentialDisplay1.name,
                description = oidCredentialDisplay1.description,
            ),
            AnyCredentialDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = SELECTED_CONFIG_ID,
            )
        )

        assertEquals(expected, result)
    }

    @Test
    fun `Retrieving credential displays when metadata credential displays is null returns only fallback display`() = runTest {
        every { mockRawCredentialData.rawOcaBundle } returns null
        coEvery {
            mockParseCredentialIssuerMetadata(
                rawData = RAW_OID_METADATA,
                selectedConfigurationId = SELECTED_CONFIG_ID,
            )
        } returns Ok(
            IssuerMetadataDisplay(
                issuerDisplays = null,
                credentialDisplays = null,
                identityTrustStatement = null,
            )
        )

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = SELECTED_CONFIG_ID,
            )
        )

        assertEquals(expected, result)
    }

    @Test
    fun `Retrieving credential displays when metadata credential displays is empty returns only fallback display`() = runTest {
        every { mockRawCredentialData.rawOcaBundle } returns null
        coEvery {
            mockParseCredentialIssuerMetadata(
                rawData = RAW_OID_METADATA,
                selectedConfigurationId = SELECTED_CONFIG_ID,
            )
        } returns Ok(
            IssuerMetadataDisplay(
                issuerDisplays = null,
                credentialDisplays = emptyList(),
                identityTrustStatement = null,
            )
        )

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = SELECTED_CONFIG_ID,
            )
        )

        assertEquals(expected, result)
    }

    @Test
    fun `Retrieving credential displays when metadata display has null fields still returns display and fallback`() = runTest {
        every { mockRawCredentialData.rawOcaBundle } returns null
        val partialDisplay = OidCredentialDisplay(
            name = null,
            locale = null,
            description = "Only description",
        )
        coEvery {
            mockParseCredentialIssuerMetadata(
                rawData = RAW_OID_METADATA,
                selectedConfigurationId = SELECTED_CONFIG_ID,
            )
        } returns Ok(
            IssuerMetadataDisplay(
                issuerDisplays = null,
                credentialDisplays = listOf(partialDisplay),
                identityTrustStatement = null,
            )
        )

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = null,
                name = null,
                description = "Only description",
            ),
            AnyCredentialDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = SELECTED_CONFIG_ID,
            ),
        )

        assertEquals(expected, result)
    }

    @Test
    fun `OcaBundler error triggers a fallback to metadata credential displays`() = runTest {
        coEvery {
            mockOcaBundler(any())
        } returns Err(OcaError.createInvalidJsonObjectError())

        val result = useCase(CREDENTIAL_ID).first().assertOk()

        val expected = listOf(
            AnyCredentialDisplay(
                locale = oidCredentialDisplay1.locale,
                name = oidCredentialDisplay1.name,
                description = oidCredentialDisplay1.description,
            ),
            AnyCredentialDisplay(
                locale = DisplayLanguage.FALLBACK,
                name = SELECTED_CONFIG_ID,
            )
        )

        assertEquals(expected, result)
    }

    @Test
    fun `Missing selected configuration ID returns unexpected error`() = runTest {
        every { mockCredential.selectedConfigurationId } returns null

        val error = useCase(CREDENTIAL_ID).first().assertErrorType(SsiError.General::class)
        assertNotNull(error.errorOccurrence.throwable)
    }

    @Test
    fun `Raw credential data repository error is mapped`() = runTest {
        val exception = IllegalStateException("db error")
        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(Err(SsiError.createGeneralError(exception)))

        val error = useCase(CREDENTIAL_ID).first().assertErrorType(SsiError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Credential repo error is mapped`() = runTest {
        val exception = IllegalStateException("repo error")
        coEvery {
            mockCredentialRepo.getById(CREDENTIAL_ID)
        } returns Err(SsiError.createGeneralError(exception))

        val error = useCase(CREDENTIAL_ID).first().assertErrorType(SsiError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `ParseCredentialIssuerMetadata error is mapped`() = runTest {
        val exception = IllegalStateException("parse error")
        coEvery {
            mockParseCredentialIssuerMetadata(any(), any())
        } returns Err(CredentialOfferError.createGeneralError(throwable = exception))

        val error = useCase(CREDENTIAL_ID).first().assertErrorType(SsiError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Transition between Ok and Err emissions is emitted`() = runTest {
        val exception = IllegalStateException("db error")
        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(
            Ok(mockRawCredentialData),
            Err(SsiError.createGeneralError(exception)),
        )

        val emissions = useCase(CREDENTIAL_ID).toList()

        assertEquals(2, emissions.size)
        emissions[0].assertOk()
        emissions[1].assertErrorType(GetCredentialDisplayError::class)
    }

    private fun setupDefaultMocks() {
        coEvery {
            mockCredentialRepo.getById(CREDENTIAL_ID)
        } returns Ok(mockCredential)

        every { mockCredential.selectedConfigurationId } returns SELECTED_CONFIG_ID

        coEvery {
            mockRawCredentialDataRepository.getByCredentialIdFlow(CREDENTIAL_ID)
        } returns flowOf(Ok(mockRawCredentialData))

        every { mockRawCredentialData.rawOIDMetadata } returns RAW_OID_METADATA
        every { mockRawCredentialData.rawOcaBundle } returns RAW_OCA_BUNDLE

        coEvery {
            mockParseCredentialIssuerMetadata(
                rawData = RAW_OID_METADATA,
                selectedConfigurationId = SELECTED_CONFIG_ID,
            )
        } returns Ok(
            IssuerMetadataDisplay(
                issuerDisplays = null,
                credentialDisplays = listOf(oidCredentialDisplay1),
                identityTrustStatement = null,
            )
        )

        coEvery {
            mockOcaBundler(any())
        } returns Ok(mockOcaBundle)

        every { mockOcaBundle.ocaCredentialData } returns listOf(ocaCredentialData1)
    }

    private companion object {
        const val CREDENTIAL_ID = 100L
        const val SELECTED_CONFIG_ID = "config_id"
        val RAW_OID_METADATA = "rawMetadata".toByteArray().compress()
        val RAW_OCA_BUNDLE = "rawOcaBundle".toByteArray().compress()

        val ocaCredentialData1 = OcaCredentialData(
            captureBaseDigest = "digest",
            locale = "de-CH",
            theme = "OCA theme",
            name = "OCA Credential Name",
            description = "OCA Description",
            logoData = "logoData",
            backgroundColor = "#ffffff",
        )

        val oidCredentialDisplay1 = OidCredentialDisplay(
            locale = "de-DE",
            name = "Metadata Credential Name",
            description = "Metadata Description",
        )
    }
}
