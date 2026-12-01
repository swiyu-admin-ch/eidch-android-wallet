package ch.admin.foitt.wallet.platform.actorMetadata

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientIdentifier
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientMetaData
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientName
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.LogoUri
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorField
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorMetaDataError
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorType
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.FetchAndCacheVerifierDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.FetchTrustForVerification
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.InitializeActorForScope
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.implementation.FetchAndCacheVerifierDisplayDataImpl
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.actorComplianceState
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.nonComplianceData
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.nonComplianceReasons
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.VerificationProcessType
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.navigation.domain.model.ComponentScope
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ActorComplianceState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustCheckResult
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FetchAndCacheVerifierDisplayDataImplTest {
    @MockK
    private lateinit var mockGetActorEnvironment: GetActorEnvironment

    @MockK
    private lateinit var mockInitializeActorForScope: InitializeActorForScope

    @MockK
    private lateinit var mockAuthorizationRequest: AuthorizationRequest

    @MockK
    private lateinit var mockClientIdentifier: ClientIdentifier

    @MockK
    private lateinit var mockIdentityTrustStatement: IdentityV2TrustStatement

    @MockK
    private lateinit var mockFetchTrustForVerification: FetchTrustForVerification

    @MockK
    private lateinit var mockGetImageDataFromUri: GetImageDataFromUri

    private lateinit var useCase: FetchAndCacheVerifierDisplayData

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        useCase = FetchAndCacheVerifierDisplayDataImpl(
            getActorEnvironment = mockGetActorEnvironment,
            initializeActorForScope = mockInitializeActorForScope,
            fetchTrustForVerification = mockFetchTrustForVerification,
            getImageDataFromUri = mockGetImageDataFromUri,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Fetching and caching the verifier display data is following specific steps`(): Unit = runTest {
        coEvery { mockFetchTrustForVerification(any()) } returns Ok(
            TrustCheckResult(
                identityTrustStatement = mockIdentityTrustStatement,
                nonComplianceData = nonComplianceData,
            )
        )

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val expectedActorDisplayData = ActorDisplayData(
            name = mockTrustedNamesDisplay,
            imageData = mockMetadataLogoDisplays,
            trustStatus = TrustStatus.TRUSTED,
            preferredLanguage = null,
            actorType = ActorType.VERIFIER,
            actorComplianceState = actorComplianceState,
            nonComplianceReason = nonComplianceReasons,
        )

        coVerifyOrder {
            mockGetActorEnvironment(clientId)
            mockFetchTrustForVerification(mockAuthorizationRequest)
            mockInitializeActorForScope(
                actorDisplayData = expectedActorDisplayData,
                componentScope = ComponentScope.Verifier
            )
        }
    }

    @Test
    fun `A valid trust statement from our prod ecosystem will display as trusted`(): Unit = runTest {
        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier
            )
        }

        assertEquals(TrustStatus.TRUSTED, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `An invalid trust statement from our prod ecosystem will display as not trusted`(): Unit = runTest {
        coEvery { mockFetchTrustForVerification(any()) } returns Ok(
            TrustCheckResult(
                identityTrustStatement = null,
                nonComplianceData = nonComplianceData,
            )
        )

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier
            )
        }

        assertEquals(TrustStatus.NOT_TRUSTED, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `A valid trust statement not from our ecosystem will display as external`(): Unit = runTest {
        coEvery { mockGetActorEnvironment(any()) } returns ActorEnvironment.EXTERNAL

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier
            )
        }

        assertEquals(TrustStatus.EXTERNAL, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `An invalid trust statement not from our ecosystem will display as external`(): Unit = runTest {
        coEvery { mockGetActorEnvironment(any()) } returns ActorEnvironment.EXTERNAL

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier
            )
        }

        assertEquals(TrustStatus.EXTERNAL, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `Valid trust statement data is shown first`(): Unit = runTest {
        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), ComponentScope.Verifier)
        }

        assertEquals(mockTrustedNamesDisplay, capturedDisplayData.captured.name)
        // logo of the trust statement is ignored for now -> metadata logo is used instead
        assertEquals(mockMetadataLogoDisplays, capturedDisplayData.captured.imageData)
    }

    @Test
    fun `In case of invalid trust statement, falls back to the presentation request metadata`(): Unit = runTest {
        coEvery { mockFetchTrustForVerification(any()) } returns Ok(
            TrustCheckResult(
                identityTrustStatement = null,
                nonComplianceData = nonComplianceData,
            )
        )

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), any())
        }

        assertEquals(mockMetadataNameDisplays, capturedDisplayData.captured.name)
        assertEquals(mockMetadataLogoDisplays, capturedDisplayData.captured.imageData)
    }

    @Test
    fun `Fetching and caching verifier display data fetches identity and verification trust independently`() = runTest {
        setupDefaultMocks()

        coEvery { mockFetchTrustForVerification(any()) } returns Ok(
            TrustCheckResult(
                identityTrustStatement = null,
                nonComplianceData = nonComplianceData,
            )
        )

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerifyOrder {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), any())
        }

        assertEquals(TrustStatus.NOT_TRUSTED, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `Proximity flow caches the verifier as TRUSTED_PROXIMITY_VERIFIER`(): Unit = runTest {
        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.PROXIMITY,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerify {
            mockInitializeActorForScope(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier,
            )
        }

        coVerify(exactly = 0) {
            mockGetActorEnvironment(any())
        }
        assertEquals(TrustStatus.TRUSTED_PROXIMITY_VERIFIER, capturedDisplayData.captured.trustStatus)
        assertEquals(ActorComplianceState.NOT_REPORTED, capturedDisplayData.captured.actorComplianceState)
        assertEquals(mockMetadataNameDisplays, capturedDisplayData.captured.name)
        assertEquals(mockMetadataLogoDisplays, capturedDisplayData.captured.imageData)
    }

    @Test
    fun `Proximity flow remaps verifier metadata fallback locale to the default locale`(): Unit = runTest {
        every { mockAuthorizationRequest.clientMetaData } returns ClientMetaData(
            clientNameList = listOf(ClientName("Reader", locale = DisplayLanguage.DEFAULT)),
            logoUriList = listOf(LogoUri("logoUri", locale = DisplayLanguage.DEFAULT)),
        )

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.PROXIMITY,
        ).assertOk()

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerify {
            mockInitializeActorForScope(
                actorDisplayData = capture(capturedDisplayData),
                componentScope = ComponentScope.Verifier,
            )
        }

        assertEquals(
            listOf(ActorField(value = "Reader", locale = DisplayLanguage.DEFAULT)),
            capturedDisplayData.captured.name,
        )
        assertEquals(
            listOf(ActorField(value = "logoUri".toByteArray(), locale = DisplayLanguage.DEFAULT)),
            capturedDisplayData.captured.imageData,
        )
    }

    @Test
    fun `A fetchTrustForVerification error is mapped`() = runTest {
        val exception = IllegalStateException("trust error")
        coEvery {
            mockFetchTrustForVerification(any())
        } returns Err(ActorMetaDataError.createGeneralError(exception))

        useCase(
            authorizationRequest = mockAuthorizationRequest,
            verificationProcessType = VerificationProcessType.NETWORK,
        ).assertErrorType(ActorMetaDataError.General::class)
    }

    private fun setupDefaultMocks() {
        every { mockAuthorizationRequest.clientIdentifier } returns mockClientIdentifier
        every { mockClientIdentifier.clientId } returns clientId
        every { mockAuthorizationRequest.clientMetaData } returns mockClientMetadata

        every { mockIdentityTrustStatement.entityName } returns mockTrustedNames

        coEvery { mockFetchTrustForVerification(mockAuthorizationRequest) } returns Ok(
            TrustCheckResult(
                identityTrustStatement = mockIdentityTrustStatement,
                nonComplianceData = nonComplianceData,
            )
        )

        coEvery { mockGetActorEnvironment(any()) } returns ActorEnvironment.PRODUCTION

        coEvery {
            mockInitializeActorForScope.invoke(any(), componentScope = ComponentScope.Verifier)
        } just runs

        coEvery {
            mockGetImageDataFromUri.invoke(uriString = any())
        } answers {
            firstArg<String>().toByteArray()
        }
    }

    //region mock data
    private val clientId = "clientId1"

    private val mockTrustedNames = mapOf(
        "de-de" to "name DeDe",
        "en-gb" to "name EnGb"
    )

    private val mockTrustedNamesDisplay = mockTrustedNames.entries.map { entry ->
        ActorField(value = entry.value, locale = entry.key)
    }

    private val mockClientMetadata = ClientMetaData(
        clientNameList = listOf(
            ClientName("clientName En", locale = "en-gb")
        ),
        logoUriList = listOf(
            LogoUri("logoUri De", locale = "de-de")
        ),
    )

    private val mockMetadataNameDisplays = mockClientMetadata.clientNameList.map { entry ->
        ActorField(
            value = entry.clientName,
            locale = entry.locale,
        )
    }
    private val mockMetadataLogoDisplays = mockClientMetadata.logoUriList.map { entry ->
        ActorField(
            value = entry.logoUri.toByteArray(),
            locale = entry.locale,
        )
    }
    //endregion
}
