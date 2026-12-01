package ch.admin.foitt.wallet.platform.actorMetadata

import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorField
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorType
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.CacheIssuerDisplayData
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.InitializeActorForScope
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.implementation.CacheIssuerDisplayDataImpl
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.actorComplianceState
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.nonComplianceData
import ch.admin.foitt.wallet.platform.actorMetadata.mock.ActorMetadataMocks.nonComplianceReasons
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyIssuerDisplay
import ch.admin.foitt.wallet.platform.navigation.domain.model.ComponentScope
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustCheckResult
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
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

class CacheIssuerDisplayDataImplTest {

    @MockK
    private lateinit var mockInitializeActorForScope: InitializeActorForScope

    @MockK
    private lateinit var mockIdentityTrustStatement: IdentityV2TrustStatement

    private lateinit var useCase: CacheIssuerDisplayData

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        useCase = CacheIssuerDisplayDataImpl(
            initializeActorForScope = mockInitializeActorForScope,
        )

        coEvery { mockIdentityTrustStatement.entityName } returns mockTrustedNames

        coEvery {
            mockInitializeActorForScope.invoke(any(), componentScope = ComponentScope.CredentialIssuer)
        } just runs
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Caching the issuer display data for existing trust statement creates the correct data`(): Unit = runTest {
        val trustCheckResult = TrustCheckResult(
            identityTrustStatement = mockIdentityTrustStatement,
            nonComplianceData = nonComplianceData,
        )

        useCase(trustCheckResult, credentialIssuerDisplays, nonComplianceData)

        val expectedActorDisplayData = ActorDisplayData(
            name = mockMetadataNameDisplays,
            imageData = mockMetadataLogoImageData,
            trustStatus = TrustStatus.TRUSTED,
            preferredLanguage = null,
            actorType = ActorType.ISSUER,
            actorComplianceState = actorComplianceState,
            nonComplianceReason = nonComplianceReasons,
        )

        coVerify {
            mockInitializeActorForScope.invoke(expectedActorDisplayData, componentScope = ComponentScope.CredentialIssuer)
        }
    }

    @Test
    fun `A valid trust statement will display as trusted`(): Unit = runTest {
        val trustCheckResult = TrustCheckResult(
            identityTrustStatement = mockIdentityTrustStatement,
            nonComplianceData = nonComplianceData,
        )

        useCase(trustCheckResult, credentialIssuerDisplays, nonComplianceData)

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerify {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), any())
        }

        assertEquals(TrustStatus.TRUSTED, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `An null trust check result will display is external`(): Unit = runTest {
        useCase(null, credentialIssuerDisplays, nonComplianceData)

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerify {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), any())
        }

        assertEquals(TrustStatus.EXTERNAL, capturedDisplayData.captured.trustStatus)
    }

    @Test
    fun `An invalid trust statement will display as not trusted`(): Unit = runTest {
        val trustCheckResult = TrustCheckResult(
            identityTrustStatement = null,
            nonComplianceData = nonComplianceData,
        )

        useCase(trustCheckResult, credentialIssuerDisplays, nonComplianceData)

        val capturedDisplayData = slot<ActorDisplayData>()
        coVerify {
            mockInitializeActorForScope.invoke(actorDisplayData = capture(capturedDisplayData), any())
        }

        assertEquals(TrustStatus.NOT_TRUSTED, capturedDisplayData.captured.trustStatus)
    }

    //region mock data
    private val mockTrustedNames = mapOf(
        "de-de" to "name DeDe",
        "en-gb" to "name EnGb"
    )

    private val credentialIssuerDisplay01 = AnyIssuerDisplay(
        locale = "en-us",
        name = "credentialIssuer01",
        image = "imageData01".toByteArray(),
        imageAltText = null,
    )

    private val credentialIssuerDisplay02 = credentialIssuerDisplay01.copy(
        locale = "de-de",
        name = "credentialIssuer02",
        image = "imageData02".toByteArray(),
        imageAltText = null,
    )

    private val credentialIssuerDisplays = listOf(
        credentialIssuerDisplay01,
        credentialIssuerDisplay02,
    )

    private val mockMetadataNameDisplays = credentialIssuerDisplays.map { entry ->
        ActorField(
            value = entry.name,
            locale = entry.locale,
        )
    }

    private val mockMetadataLogoImageData = credentialIssuerDisplays.mapNotNull { entry ->
        entry.image?.let {
            ActorField(
                value = it,
                locale = entry.locale,
            )
        }
    }
    //endregion
}
