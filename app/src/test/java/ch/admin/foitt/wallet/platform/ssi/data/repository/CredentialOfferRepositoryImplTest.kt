package ch.admin.foitt.wallet.platform.ssi.data.repository

import android.webkit.URLUtil
import ch.admin.foitt.openid4vc.domain.model.TokenType
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.wallet.platform.database.data.dao.BundleItemEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialActivityEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialAuthenticationDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialClaimClusterDisplayEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialClaimClusterEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialClaimDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialClaimDisplayDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialDao
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialKeyBindingEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.data.dao.DeferredCredentialDao
import ch.admin.foitt.wallet.platform.database.data.dao.DpopBindingDao
import ch.admin.foitt.wallet.platform.database.data.dao.RawCredentialDataDao
import ch.admin.foitt.wallet.platform.database.data.dao.VerifiableCredentialDao
import ch.admin.foitt.wallet.platform.database.domain.model.RawCredentialData
import ch.admin.foitt.wallet.platform.database.domain.usecase.RunInTransaction
import ch.admin.foitt.wallet.platform.keybindingMatching.domain.usecase.MatchKeyBindingToPayloadCnf
import ch.admin.foitt.wallet.platform.utils.compress
import ch.admin.foitt.wallet.util.assertOk
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.URL

class CredentialOfferRepositoryImplTest {

    private companion object {
        private const val CREDENTIAL_ID = 100L
        private const val SELECTED_CONFIG_ID = "config_id"
        private val ISSUER_URL = URL("https://example.com")
        private val RAW_METADATA = "rawMetadata".toByteArray().compress()
    }

    @MockK(relaxed = true)
    private lateinit var mockDaoProvider: DaoProvider

    @MockK
    private lateinit var mockCredentialDao: CredentialDao

    @MockK
    private lateinit var mockVerifiableCredentialDao: VerifiableCredentialDao

    @MockK
    private lateinit var mockRawCredentialDataDao: RawCredentialDataDao

    @MockK
    private lateinit var mockDeferredCredentialDao: DeferredCredentialDao

    @MockK
    private lateinit var mockCredentialAuthenticationDao: CredentialAuthenticationDao

    @MockK
    private lateinit var mockDpopBindingDao: DpopBindingDao

    @MockK
    private lateinit var mockBundleItemEntityDao: BundleItemEntityDao

    @MockK
    private lateinit var mockCredentialKeyBindingDao: CredentialKeyBindingEntityDao

    @MockK
    private lateinit var mockCredentialClaimDao: CredentialClaimDao

    @MockK
    private lateinit var mockCredentialClaimDisplayDao: CredentialClaimDisplayDao

    @MockK
    private lateinit var mockCredentialClaimClusterEntityDao: CredentialClaimClusterEntityDao

    @MockK
    private lateinit var mockCredentialClaimClusterDisplayEntityDao: CredentialClaimClusterDisplayEntityDao

    @MockK
    private lateinit var mockCredentialActivityDao: CredentialActivityEntityDao

    @MockK(relaxed = true)
    private lateinit var mockMatchKeyBindingToPayloadCnf: MatchKeyBindingToPayloadCnf

    private val runInTransaction = object : RunInTransaction {
        override suspend fun <V> invoke(block: suspend () -> V): V? = block()
    }

    private lateinit var repository: CredentialOfferRepositoryImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        // The metadata decode validates URLs via URLUtil, which is a stub on the JVM
        mockkStatic(URLUtil::class)
        every { URLUtil.isHttpsUrl(any()) } returns true

        every { mockDaoProvider.credentialDaoFlow } returns MutableStateFlow(mockCredentialDao)
        every { mockDaoProvider.verifiableCredentialDaoFlow } returns MutableStateFlow(mockVerifiableCredentialDao)
        every { mockDaoProvider.rawCredentialDataDao } returns MutableStateFlow(mockRawCredentialDataDao)
        every { mockDaoProvider.deferredCredentialDao } returns MutableStateFlow(mockDeferredCredentialDao)
        every { mockDaoProvider.credentialAuthenticationDaoFlow } returns MutableStateFlow(mockCredentialAuthenticationDao)
        every { mockDaoProvider.dpopBindingDaoFlow } returns MutableStateFlow(mockDpopBindingDao)
        every { mockDaoProvider.bundleItemEntityDaoFlow } returns MutableStateFlow(mockBundleItemEntityDao)
        every { mockDaoProvider.credentialKeyBindingEntityDaoFlow } returns MutableStateFlow(mockCredentialKeyBindingDao)
        every { mockDaoProvider.credentialClaimDaoFlow } returns MutableStateFlow(mockCredentialClaimDao)
        every { mockDaoProvider.credentialClaimDisplayDaoFlow } returns MutableStateFlow(mockCredentialClaimDisplayDao)
        every { mockDaoProvider.credentialClaimClusterEntityDao } returns MutableStateFlow(mockCredentialClaimClusterEntityDao)
        every {
            mockDaoProvider.credentialClaimClusterDisplayEntityDao
        } returns MutableStateFlow(mockCredentialClaimClusterDisplayEntityDao)
        every { mockDaoProvider.credentialActivityEntityDao } returns MutableStateFlow(mockCredentialActivityDao)

        repository = CredentialOfferRepositoryImpl(
            daoProvider = mockDaoProvider,
            ioDispatcher = Dispatchers.Unconfined,
            runInTransaction = runInTransaction,
            matchKeyBindingToPayloadCnf = mockMatchKeyBindingToPayloadCnf,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `updateDeferredCredentialMetaData updates raw metadata in database`() = runTest {
        every {
            mockRawCredentialDataDao.updateMetadataByCredentialId(CREDENTIAL_ID, RAW_METADATA)
        } returns 1

        val result = repository.updateDeferredCredentialMetaData(CREDENTIAL_ID, RAW_METADATA).assertOk()

        assertEquals(Unit, result)
        verify(exactly = 1) {
            mockRawCredentialDataDao.updateMetadataByCredentialId(CREDENTIAL_ID, RAW_METADATA)
        }
    }

    @Test
    fun `saveCredentialOffer inserts new credential, raw data and verifiable credential`() = runTest {
        every { mockCredentialDao.insert(any()) } returns CREDENTIAL_ID
        every { mockRawCredentialDataDao.deleteByCredentialId(any()) } returns 1
        every { mockRawCredentialDataDao.insert(any()) } returns 1L
        every { mockVerifiableCredentialDao.getByIdOrNull(CREDENTIAL_ID) } returns null
        every { mockVerifiableCredentialDao.upsert(any()) } returns 1L
        every { mockBundleItemEntityDao.getAllByCredentialId(CREDENTIAL_ID) } returns emptyList()
        every { mockBundleItemEntityDao.insert(any()) } returns 10L
        every { mockVerifiableCredentialDao.updateNextBundleIdByCredentialId(any(), any()) } returns 1
        every { mockCredentialActivityDao.deleteByCredentialId(CREDENTIAL_ID) } returns 0
        every { mockCredentialClaimClusterEntityDao.deleteByCredentialId(CREDENTIAL_ID) } returns 0

        val rawCredentialData = RawCredentialData(
            credentialId = CREDENTIAL_ID,
            rawOcaBundle = null,
            rawOIDMetadata = RAW_METADATA,
        )

        val result = repository.saveCredentialOffer(
            credentialId = 0L,
            keyBindings = null,
            payloads = listOf("payload1"),
            format = CredentialFormat.VC_SD_JWT,
            selectedConfigurationId = SELECTED_CONFIG_ID,
            validFrom = null,
            validUntil = null,
            issuer = "issuer",
            clusters = emptyList(),
            rawCredentialData = rawCredentialData,
            issuerUrl = ISSUER_URL,
        ).assertOk()

        assertEquals(CREDENTIAL_ID, result)
        verify(exactly = 1) {
            mockCredentialDao.insert(any())
            mockRawCredentialDataDao.insert(any())
            mockVerifiableCredentialDao.upsert(any())
        }
    }

    @Test
    fun `saveDeferredCredentialOffer inserts credential, raw data and deferred credential entity`() = runTest {
        every { mockCredentialDao.insert(any()) } returns CREDENTIAL_ID
        every { mockRawCredentialDataDao.deleteByCredentialId(any()) } returns 1
        every { mockRawCredentialDataDao.insert(any()) } returns 1L
        coEvery { mockDeferredCredentialDao.insert(any()) } returns 1L
        every { mockCredentialAuthenticationDao.insert(any()) } returns 1L

        val rawCredentialData = RawCredentialData(
            credentialId = CREDENTIAL_ID,
            rawOcaBundle = null,
            rawOIDMetadata = RAW_METADATA,
        )

        val result = repository.saveDeferredCredentialOffer(
            transactionId = "trx_1",
            accessToken = "token",
            tokenType = TokenType.BEARER,
            refreshToken = null,
            endpoint = URL("https://example.com/deferred"),
            pollInterval = 5,
            keyBindings = null,
            dpopKeyBinding = null,
            format = CredentialFormat.VC_SD_JWT,
            issuerUrl = ISSUER_URL,
            selectedConfigurationId = SELECTED_CONFIG_ID,
            rawCredentialData = rawCredentialData,
        ).assertOk()

        assertEquals(CREDENTIAL_ID, result)
        verify(exactly = 1) {
            mockCredentialDao.insert(any())
            mockRawCredentialDataDao.insert(any())
            mockCredentialAuthenticationDao.insert(any())
        }
        coVerify(exactly = 1) {
            mockDeferredCredentialDao.insert(any())
        }
    }

    @Test
    fun `saveCredentialFromDeferred deletes deferred credential and upserts verifiable credential`() = runTest {
        every { mockRawCredentialDataDao.deleteByCredentialId(CREDENTIAL_ID) } returns 1
        every { mockRawCredentialDataDao.insert(any()) } returns 1L
        coEvery { mockDeferredCredentialDao.deleteById(CREDENTIAL_ID) } returns 1
        every { mockCredentialKeyBindingDao.getByCredentialId(CREDENTIAL_ID) } returns emptyList()
        every { mockVerifiableCredentialDao.upsert(any()) } returns 1L
        every { mockBundleItemEntityDao.insert(any()) } returns 10L
        every { mockVerifiableCredentialDao.updateNextBundleIdByCredentialId(any(), any()) } returns 1

        val rawCredentialData = RawCredentialData(
            credentialId = CREDENTIAL_ID,
            rawOcaBundle = null,
            rawOIDMetadata = RAW_METADATA,
        )

        val result = repository.saveCredentialFromDeferred(
            credentialId = CREDENTIAL_ID,
            payloads = listOf("payload1"),
            validFrom = null,
            validUntil = null,
            issuer = "issuer",
            clusters = emptyList(),
            rawCredentialData = rawCredentialData,
        ).assertOk()

        assertEquals(CREDENTIAL_ID, result)
        verify(exactly = 1) {
            mockVerifiableCredentialDao.upsert(any())
        }
        coVerify(exactly = 1) {
            mockDeferredCredentialDao.deleteById(CREDENTIAL_ID)
        }
    }
}
