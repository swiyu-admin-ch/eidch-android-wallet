package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import android.annotation.SuppressLint
import ch.admin.foitt.openid4vc.domain.model.DeferredCredential
import ch.admin.foitt.openid4vc.domain.model.SigningAlgorithm
import ch.admin.foitt.openid4vc.domain.model.TokenType
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBinding
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingType
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleDeferredCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.credentialConfig
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.oneConfigCredentialInformation
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaError
import ch.admin.foitt.wallet.platform.oca.domain.model.RawOcaBundle
import ch.admin.foitt.wallet.platform.oca.domain.model.VcMetadata
import ch.admin.foitt.wallet.platform.oca.domain.usecase.FetchDeferredVcMetadataByFormat
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialOfferRepository
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertSuccessType
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.URL

class HandleDeferredCredentialResultImplTest {
    @MockK
    private lateinit var mockFetchDeferredVcMetadataByFormat: FetchDeferredVcMetadataByFormat

    @MockK
    private lateinit var mockCredentialOfferRepository: CredentialOfferRepository

    @MockK
    private lateinit var mockIssuerCredentialInfoJwt: Jwt

    private lateinit var useCase: HandleDeferredCredentialResult

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = HandleDeferredCredentialResultImpl(
            fetchDeferredVcMetadataByFormat = mockFetchDeferredVcMetadataByFormat,
            credentialOfferRepository = mockCredentialOfferRepository,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @SuppressLint("CheckResult")
    @Test
    fun `Saving a deferred credential runs specific steps`() = runTest {
        val result = useCase(
            issuerUrl = ISSUER_URL,
            deferredCredential = deferredCredential,
            rawAndParsedCredentialInfo = RawAndParsedIssuerCredentialInfo(
                issuerCredentialInfo = oneConfigCredentialInformation,
                rawIssuerCredentialInfo = mockIssuerCredentialInfoJwt
            ),
            credentialConfig = credentialConfig,
        )

        val deferredResult = result.assertSuccessType(FetchCredentialResult.DeferredCredential::class)
        assertEquals(DEFERRED_CREDENTIAL_ID, deferredResult.credentialId)

        coVerifyOrder {
            mockFetchDeferredVcMetadataByFormat(credentialConfig)
            mockCredentialOfferRepository.saveDeferredCredentialOffer(
                transactionId = deferredCredential.transactionId,
                accessToken = deferredCredential.accessToken,
                tokenType = deferredCredential.tokenType,
                refreshToken = deferredCredential.refreshToken,
                endpoint = deferredCredential.endpoint,
                pollInterval = deferredCredential.pollInterval,
                keyBindings = deferredCredential.keyBindings,
                dpopKeyBinding = deferredCredential.dpopKeyBinding,
                format = deferredCredential.format,
                rawCredentialData = any(),
                selectedConfigurationId = any(),
                issuerUrl = ISSUER_URL,
            )
        }
    }

    @Test
    fun `Saving a deferred credential maps errors from fetching the vc metadata`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockFetchDeferredVcMetadataByFormat(any())
        } returns Err(OcaError.createGeneralError(exception))

        val error = useCase(
            issuerUrl = ISSUER_URL,
            deferredCredential = deferredCredential,
            rawAndParsedCredentialInfo = RawAndParsedIssuerCredentialInfo(
                issuerCredentialInfo = oneConfigCredentialInformation,
                rawIssuerCredentialInfo = mockIssuerCredentialInfoJwt
            ),
            credentialConfig = credentialConfig,
        ).assertErrorType(CredentialError.General::class)
        assertEquals(exception.message, error.errorOccurrence.throwable?.message)
    }

    @Test
    fun `Errors from the saveDeferredCredentialOffer() call are mapped`() = runTest {
        val exception = Exception("my exception")
        coEvery {
            mockCredentialOfferRepository.saveDeferredCredentialOffer(
                transactionId = any(),
                accessToken = any(),
                tokenType = any(),
                refreshToken = any(),
                endpoint = any(),
                pollInterval = any(),
                keyBindings = any(),
                dpopKeyBinding = any(),
                format = any(),
                rawCredentialData = any(),
                selectedConfigurationId = any(),
                issuerUrl = any(),
            )
        } returns Err(SsiError.createGeneralError(exception))

        val error = useCase(
            issuerUrl = ISSUER_URL,
            deferredCredential = deferredCredential,
            rawAndParsedCredentialInfo = RawAndParsedIssuerCredentialInfo(
                issuerCredentialInfo = oneConfigCredentialInformation,
                rawIssuerCredentialInfo = mockIssuerCredentialInfoJwt
            ),
            credentialConfig = credentialConfig,
        ).assertErrorType(CredentialError.General::class)
        assertEquals(exception.message, error.errorOccurrence.throwable?.message)
    }

    private fun setupDefaultMocks() {
        every { mockIssuerCredentialInfoJwt.payloadString } returns ""

        coEvery { mockFetchDeferredVcMetadataByFormat(any()) } returns Ok(vcMetadata)

        coEvery {
            mockCredentialOfferRepository.saveDeferredCredentialOffer(
                transactionId = any(),
                accessToken = any(),
                tokenType = any(),
                refreshToken = any(),
                endpoint = any(),
                pollInterval = any(),
                keyBindings = any(),
                dpopKeyBinding = any(),
                format = any(),
                rawCredentialData = any(),
                selectedConfigurationId = any(),
                issuerUrl = any(),
            )
        } returns Ok(DEFERRED_CREDENTIAL_ID)
    }

    private companion object Companion {
        const val DEFERRED_CREDENTIAL_ID = 222L
        const val VC_SCHEMA = "schema"
        const val RAW_OCA_BUNDLE = "oca bundle"
        val ISSUER_URL = URL("https://issuer.example.com")

        val vcMetadata = VcMetadata(vcSchema = null, rawOcaBundle = RawOcaBundle(RAW_OCA_BUNDLE))

        val keyBinding = KeyBinding(
            identifier = "keyId",
            algorithm = SigningAlgorithm.ES512,
            bindingType = KeyBindingType.SOFTWARE,
        )

        val deferredCredential = DeferredCredential(
            transactionId = "transactionId",
            accessToken = "accessToken",
            tokenType = TokenType.BEARER,
            refreshToken = "refreshToken",
            endpoint = URL("https://example.com"),
            pollInterval = 1,
            keyBindings = listOf(keyBinding),
            dpopKeyBinding = keyBinding,
            format = CredentialFormat.VC_SD_JWT,
        )
    }
}
