package ch.admin.foitt.wallet.platform.credentialRefresh

import android.annotation.SuppressLint
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.VcSdJwtCredentialConfiguration
import ch.admin.foitt.openid4vc.domain.usecase.FetchRawAndParsedIssuerCredentialInfo
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetCredentialConfig
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation.FetchCredentialRefreshDisabledImpl
import ch.admin.foitt.wallet.platform.database.domain.model.Credential
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialRepo
import ch.admin.foitt.wallet.util.assertOk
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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.net.URL

class FetchCredentialRefreshDisabledImplTest {

    @MockK
    private lateinit var mockCredentialRepo: CredentialRepo

    @MockK
    private lateinit var mockFetchRawAndParsedIssuerCredentialInfo: FetchRawAndParsedIssuerCredentialInfo

    @MockK
    private lateinit var mockGetCredentialConfig: GetCredentialConfig

    private lateinit var useCase: FetchCredentialRefreshDisabledImpl

    private val issuerUrl = URL("https://issuer.admin.ch")
    private val configurationId = "configurationId"
    private val credentialId = 1L

    private val credential = Credential(
        id = credentialId,
        format = CredentialFormat.DC_SD_JWT,
        issuerUrl = issuerUrl,
        selectedConfigurationId = configurationId,
    )

    private val credentialConfiguration = VcSdJwtCredentialConfiguration(
        identifier = configurationId,
        credentialSigningAlgValuesSupported = emptyList(),
        vct = "vct",
        vctIntegrity = null,
        vctMetadataUri = null,
        vctMetadataUriIntegrity = null,
    )

    private val issuerCredentialInfo = mockk<IssuerCredentialInfo> {
        every { credentialConfigurations } returns listOf(credentialConfiguration)
    }

    private val rawAndParsedIssuerCredentialInfo = mockk<RawAndParsedIssuerCredentialInfo> {
        every { this@mockk.issuerCredentialInfo } returns this@FetchCredentialRefreshDisabledImplTest.issuerCredentialInfo
    }

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = FetchCredentialRefreshDisabledImpl(
            credentialRepo = mockCredentialRepo,
            fetchRawAndParsedIssuerCredentialInfo = mockFetchRawAndParsedIssuerCredentialInfo,
            getCredentialConfig = mockGetCredentialConfig,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @SuppressLint("CheckResult")
    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun `The credential_refresh_disabled attribute of the current metadata is returned`(refreshDisabled: Boolean) = runTest {
        coEvery {
            mockGetCredentialConfig(any(), any())
        } returns Ok(credentialConfiguration.copy(credentialRefreshDisabled = refreshDisabled))

        assertEquals(refreshDisabled, useCase(credentialId).assertOk())

        coVerify(exactly = 1) {
            mockFetchRawAndParsedIssuerCredentialInfo(issuerEndpoint = issuerUrl, forceRefresh = true)
            mockGetCredentialConfig(
                credentials = listOf(configurationId),
                credentialConfigurations = listOf(credentialConfiguration),
            )
        }
    }

    @Test
    fun `A credential without a selected configuration id looks up no configuration`() = runTest {
        coEvery { mockCredentialRepo.getById(credentialId) } returns Ok(credential.copy(selectedConfigurationId = null))

        useCase(credentialId).assertOk()

        coVerify(exactly = 1) {
            mockGetCredentialConfig(credentials = emptyList(), credentialConfigurations = any())
        }
    }

    private fun setupDefaultMocks() {
        coEvery { mockCredentialRepo.getById(credentialId) } returns Ok(credential)
        coEvery {
            mockFetchRawAndParsedIssuerCredentialInfo(any(), any())
        } returns Ok(rawAndParsedIssuerCredentialInfo)
        coEvery { mockGetCredentialConfig(any(), any()) } returns Ok(credentialConfiguration)
    }
}
