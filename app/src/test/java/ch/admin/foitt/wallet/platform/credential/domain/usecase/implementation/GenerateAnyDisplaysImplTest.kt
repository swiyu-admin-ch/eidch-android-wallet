package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyCredential
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.VcSdJwtCredentialConfiguration
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GenerateAnyDisplays
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GenerateMetadataDisplays
import ch.admin.foitt.wallet.platform.database.domain.model.Cluster
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaBundle
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaError
import ch.admin.foitt.wallet.platform.oca.domain.usecase.GenerateOcaDisplays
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
import kotlinx.serialization.json.JsonObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GenerateAnyDisplaysImplTest {
    @MockK
    private lateinit var mockGenerateOcaDisplays: GenerateOcaDisplays

    @MockK
    private lateinit var mockGenerateMetadataDisplays: GenerateMetadataDisplays

    @MockK
    private lateinit var mockAnyCredential: AnyCredential

    @MockK
    private lateinit var mockCredentialConfiguration: VcSdJwtCredentialConfiguration

    @MockK
    private lateinit var mockOcaBundle: OcaBundle

    private lateinit var useCase: GenerateAnyDisplays

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)

        useCase = GenerateAnyDisplaysImpl(
            generateOcaDisplays = mockGenerateOcaDisplays,
            generateMetadataDisplays = mockGenerateMetadataDisplays,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Generating valid credential displays returns success`() = runTest {
        val result = useCase(mockAnyCredential, mockCredentialConfiguration, mockOcaBundle).assertOk()
        assertEquals(ocaClusters, result)
    }

    @Test
    fun `Generating credential displays maps errors from getting the credential claims`() = runTest {
        every { mockAnyCredential.getClaimsToSave() } throws IllegalStateException()

        useCase(mockAnyCredential, mockCredentialConfiguration, mockOcaBundle)
            .assertErrorType(CredentialError.General::class)
    }

    @Test
    fun `Generating credential displays gets the oca displays if oca bundle is provided`() = runTest {
        val result = useCase(mockAnyCredential, mockCredentialConfiguration, mockOcaBundle).assertOk()

        assertEquals(ocaClusters, result)
        coVerify(exactly = 1) {
            mockGenerateOcaDisplays(any(), any(), any())
        }
        coVerify(exactly = 0) {
            mockGenerateMetadataDisplays(any(), any())
        }
    }

    @Test
    fun `Generating credential displays gets the metadata displays if the oca bundle is not provided`() = runTest {
        val result = useCase(mockAnyCredential, mockCredentialConfiguration, null).assertOk()

        assertEquals(metadataClusters, result)
        coVerify(exactly = 1) {
            mockGenerateMetadataDisplays(any(), any())
        }
        coVerify(exactly = 0) {
            mockGenerateOcaDisplays(any(), any(), any())
        }
    }

    @Test
    fun `Generating credential displays maps errors from generating the oca displays`() = runTest {
        val exception = IllegalStateException()
        coEvery { mockGenerateOcaDisplays(any(), any(), any()) } returns Err(OcaError.createGeneralError(exception))

        useCase(
            mockAnyCredential,
            mockCredentialConfiguration,
            mockOcaBundle
        ).assertErrorType(CredentialError.General::class)
    }

    @Test
    fun `Generating credential displays maps errors from generating the metadata displays`() = runTest {
        val exception = IllegalStateException()
        coEvery {
            mockGenerateMetadataDisplays(any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        useCase(
            mockAnyCredential,
            mockCredentialConfiguration,
            null
        ).assertErrorType(CredentialError.General::class)
    }

    private fun setupDefaultMocks() {
        every { mockAnyCredential.format } returns CREDENTIAL_FORMAT
        every { mockAnyCredential.getClaimsToSave() } returns mockJsonObject

        every { mockCredentialConfiguration.format } returns CREDENTIAL_FORMAT

        coEvery { mockGenerateOcaDisplays(mockJsonObject, CREDENTIAL_FORMAT.format, mockOcaBundle) } returns Ok(ocaClusters)
        coEvery { mockGenerateMetadataDisplays(mockJsonObject, mockCredentialConfiguration) } returns Ok(metadataClusters)
    }

    private companion object {
        val CREDENTIAL_FORMAT = CredentialFormat.VC_SD_JWT

        val mockJsonObject = mockk<JsonObject>()

        val metadataClusters = mockk<List<Cluster>>()
        val ocaClusters = mockk<List<Cluster>>()
    }
}
