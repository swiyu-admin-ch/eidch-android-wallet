package ch.admin.foitt.wallet.platform.credentialRefresh

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation.IsCredentialRevokedImpl
import ch.admin.foitt.wallet.platform.database.domain.model.BundleItemEntity
import ch.admin.foitt.wallet.platform.database.domain.model.BundleItemWithKeyBinding
import ch.admin.foitt.wallet.platform.database.domain.model.Credential
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialWithBundleItemsWithKeyBinding
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithBundleItemsWithKeyBindingRepository
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.net.URL

class IsCredentialRevokedImplTest {

    @MockK
    private lateinit var mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository:
        VerifiableCredentialWithBundleItemsWithKeyBindingRepository

    private lateinit var useCase: IsCredentialRevokedImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = IsCredentialRevokedImpl(
            verifiableCredentialWithBundleItemsWithKeyBindingRepository = mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository,
        )

        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(any())
        } returns Ok(createCredential())
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `A credential with a revoked next presentable bundle item is revoked`() = runTest {
        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(CREDENTIAL_ID)
        } returns Ok(createCredential(nextStatus = CredentialStatus.REVOKED))

        assertEquals(true, useCase(CREDENTIAL_ID))
    }

    @ParameterizedTest
    @EnumSource(value = CredentialStatus::class, names = ["REVOKED"], mode = EnumSource.Mode.EXCLUDE)
    fun `A credential with any other next presentable status is not revoked`(status: CredentialStatus) = runTest {
        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(CREDENTIAL_ID)
        } returns Ok(createCredential(nextStatus = status))

        assertEquals(false, useCase(CREDENTIAL_ID))
    }

    @Test
    fun `Only the status of the next presentable bundle item is considered`() = runTest {
        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(CREDENTIAL_ID)
        } returns Ok(
            createCredential(
                nextStatus = CredentialStatus.VALID,
                otherStatus = CredentialStatus.REVOKED,
            )
        )

        assertEquals(false, useCase(CREDENTIAL_ID))
    }

    @Test
    fun `A credential without a matching next presentable bundle item is not revoked`() = runTest {
        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(CREDENTIAL_ID)
        } returns Ok(createCredential(nextPresentableBundleItemId = -1))

        assertEquals(false, useCase(CREDENTIAL_ID))
    }

    @Test
    fun `A repository error is not reported as revoked`() = runTest {
        coEvery {
            mockVerifiableCredentialWithBundleItemsWithKeyBindingRepository.getByCredentialId(CREDENTIAL_ID)
        } returns Err(SsiError.createGeneralError(IllegalStateException("get credential error")))

        assertEquals(false, useCase(CREDENTIAL_ID))
    }

    private fun createCredential(
        nextStatus: CredentialStatus = CredentialStatus.VALID,
        otherStatus: CredentialStatus = CredentialStatus.VALID,
        nextPresentableBundleItemId: Long = NEXT_BUNDLE_ITEM_ID,
    ) = VerifiableCredentialWithBundleItemsWithKeyBinding(
        verifiableCredential = VerifiableCredentialEntity(
            credentialId = CREDENTIAL_ID,
            issuer = "issuer",
            validFrom = 0,
            validUntil = 17768026519L,
            nextPresentableBundleItemId = nextPresentableBundleItemId,
        ),
        credential = Credential(
            id = CREDENTIAL_ID,
            format = CredentialFormat.VC_SD_JWT,
            issuerUrl = URL("https://example.com/issuer"),
        ),
        bundleItemsWithKeyBinding = listOf(
            createBundleItem(id = OTHER_BUNDLE_ITEM_ID, status = otherStatus),
            createBundleItem(id = NEXT_BUNDLE_ITEM_ID, status = nextStatus),
        ),
    )

    private fun createBundleItem(id: Long, status: CredentialStatus) = BundleItemWithKeyBinding(
        bundleItem = BundleItemEntity(
            id = id,
            credentialId = CREDENTIAL_ID,
            status = status,
            payload = "payload",
        ),
        keyBinding = null,
    )

    private companion object {
        const val CREDENTIAL_ID = 1L
        const val OTHER_BUNDLE_ITEM_ID = 1L
        const val NEXT_BUNDLE_ITEM_ID = 2L
    }
}
