package ch.admin.foitt.wallet.feature.presentationRequest

import ch.admin.foitt.openid4vc.domain.model.claimsPathPointer.ClaimsPathPointerComponent
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.wallet.feature.presentationRequest.domain.model.PresentationRequestError
import ch.admin.foitt.wallet.feature.presentationRequest.domain.usecase.implementation.GetPresentationRequestFlowImpl
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.MapToCredentialDisplayData
import ch.admin.foitt.wallet.platform.credentialCluster.domain.usercase.MapToCredentialClaimCluster
import ch.admin.foitt.wallet.platform.database.domain.model.ClusterWithDisplaysAndClaims
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialClaimClusterEntity
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialClusterWithDisplays
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialWithDisplaysAndClusters
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithDisplaysAndClustersRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation.mock.MockCredentialDetail
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation.mock.MockCredentialDetail.claims
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetPresentationRequestFlowImplTest {

    @MockK
    lateinit var mockCredentialWithDisplaysAndClustersRepository: VerifiableCredentialWithDisplaysAndClustersRepository

    @MockK
    lateinit var mockMapToCredentialDisplayData: MapToCredentialDisplayData

    @MockK
    lateinit var mockMapToCredentialClaimCluster: MapToCredentialClaimCluster

    @MockK
    lateinit var mockGetCredentialDisplay: GetCredentialDisplay

    @MockK
    lateinit var mockCredentialWithDisplaysAndClusters: VerifiableCredentialWithDisplaysAndClusters

    val mockRequestedPath = listOf(ClaimsPathPointerComponent.String("claimKey"))

    @MockK
    lateinit var mockClusterWithDisplays: CredentialClusterWithDisplays

    @MockK
    lateinit var mockCredentialClaimClusterEntity: CredentialClaimClusterEntity

    @MockK
    lateinit var mockVerifiableCredential: VerifiableCredentialEntity

    private lateinit var getPresentationRequestFlow: GetPresentationRequestFlowImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        getPresentationRequestFlow = GetPresentationRequestFlowImpl(
            mockCredentialWithDisplaysAndClustersRepository,
            mockMapToCredentialDisplayData,
            mockMapToCredentialClaimCluster,
            mockGetCredentialDisplay,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Getting the presentation request flow returns a flow with one presentation request ui`() = runTest {
        val result = getPresentationRequestFlow(
            id = CREDENTIAL_ID1,
            presentationPaths = listOf(mockRequestedPath),
        ).firstOrNull()

        assertNotNull(result)
        result?.assertOk()
    }

    @Test
    fun `Getting the presentation request flow maps errors from the repository`() = runTest {
        val exception = IllegalStateException("db error")
        coEvery {
            mockCredentialWithDisplaysAndClustersRepository.getVerifiableCredentialWithClustersFlowById(CREDENTIAL_ID1)
        } returns flowOf(Err(SsiError.createGeneralError(exception)))

        val result = getPresentationRequestFlow(
            id = CREDENTIAL_ID1,
            presentationPaths = listOf(mockRequestedPath),
        ).firstOrNull()

        assertNotNull(result)
        val error = result?.assertErrorType(PresentationRequestError.General::class)
        assertEquals(exception, error?.errorOccurrence?.throwable)
    }

    @Test
    fun `Getting the presentation request flow maps errors from the MapToCredentialDisplayData use case`() = runTest {
        val exception = IllegalStateException("map to credential claim display data error")
        coEvery {
            mockMapToCredentialDisplayData(any(), any(), any(), any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        val result = getPresentationRequestFlow(
            id = CREDENTIAL_ID1,
            presentationPaths = listOf(mockRequestedPath),
        ).firstOrNull()

        assertNotNull(result)
        result?.assertErrorType(PresentationRequestError.General::class)
    }

    private fun setupDefaultMocks() {
        coEvery {
            mockCredentialWithDisplaysAndClustersRepository.getVerifiableCredentialWithClustersFlowById(CREDENTIAL_ID1)
        } returns flowOf(Ok(mockCredentialWithDisplaysAndClusters))

        coEvery {
            mockGetCredentialDisplay(any())
        } returns flowOf(Ok(MockCredentialDetail.credentialDisplays))

        every {
            mockCredentialWithDisplaysAndClusters.verifiableCredential
        } returns mockVerifiableCredential
        every { mockCredentialWithDisplaysAndClusters.clusters } returns listOf(
            ClusterWithDisplaysAndClaims(
                clusterWithDisplays = mockClusterWithDisplays,
                claimsWithDisplays = claims,
            )
        )
        coEvery { mockCredentialWithDisplaysAndClusters.credential } returns MockCredentialDetail.credential
        every { mockCredentialWithDisplaysAndClusters.nextPresentableStatus } returns CredentialStatus.VALID
        every { mockClusterWithDisplays.cluster } returns mockCredentialClaimClusterEntity
        every { mockCredentialClaimClusterEntity.path } returns "[]"
        coEvery {
            mockCredentialWithDisplaysAndClustersRepository.getNullableVerifiableCredentialWithClustersFlowById(
                CREDENTIAL_ID1
            )
        } returns flowOf(Ok(mockCredentialWithDisplaysAndClusters))

        coEvery {
            mockMapToCredentialDisplayData(
                mockVerifiableCredential,
                MockCredentialDetail.credentialDisplays,
                claims,
                CredentialFormat.VC_SD_JWT,
                CredentialStatus.VALID,
            )
        } returns Ok(MockCredentialDetail.credentialDisplayData)

        coEvery {
            mockMapToCredentialClaimCluster(any())
        } returns MockCredentialDetail.listOfCredentialClaimCluster
    }

    private companion object {
        const val CREDENTIAL_ID1 = 1L
    }
}
