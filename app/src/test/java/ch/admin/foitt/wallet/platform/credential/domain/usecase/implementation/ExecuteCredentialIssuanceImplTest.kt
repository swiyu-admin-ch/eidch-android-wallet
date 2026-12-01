package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import android.annotation.SuppressLint
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.VerifiableCredentialParams
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyDeferredCredential
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyVerifiedCredential
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.keyBinding.BindingKeyPair
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingType
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.PayloadEncryption
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtCredential
import ch.admin.foitt.openid4vc.domain.usecase.FetchCredentialByConfig
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleBatchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleDeferredCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.CREDENTIAL_ISSUER
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.credentialConfig
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.oneConfigCredentialInformation
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.oneIdentifierCredentialOffer
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.proofTypeConfigHardwareBinding
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.requestEncryption
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.responseEncryption
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.verifiableCredentialParamsHardwareBinding
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.verifiableCredentialParamsNoBinding
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.HolderBindingError
import ch.admin.foitt.wallet.platform.holderBinding.domain.usecase.GenerateDPoPKeyPair
import ch.admin.foitt.wallet.platform.holderBinding.domain.usecase.GenerateProofKeyPairs
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.KeyPairError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.model.PayloadEncryptionError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.usecase.GetPayloadEncryption
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.DeleteKeyStoreEntry
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.util.assertErr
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
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.time.Duration.Companion.milliseconds

class ExecuteCredentialIssuanceImplTest {

    @MockK
    private lateinit var mockGetPayloadEncryption: GetPayloadEncryption

    @MockK
    private lateinit var mockGenerateProofKeyPairs: GenerateProofKeyPairs

    @MockK
    private lateinit var mockGenerateDPoPKeyPair: GenerateDPoPKeyPair

    @MockK
    private lateinit var mockFetchCredentialByConfig: FetchCredentialByConfig

    @MockK
    private lateinit var mockHandleCredentialResult: HandleCredentialResult

    @MockK
    private lateinit var mockHandleBatchCredentialResult: HandleBatchCredentialResult

    @MockK
    private lateinit var mockHandleDeferredCredentialResult: HandleDeferredCredentialResult

    @MockK
    private lateinit var mockGetActorEnvironment: GetActorEnvironment

    @MockK(relaxed = true)
    private lateinit var mockDeleteKeyStoreEntry: DeleteKeyStoreEntry

    @MockK
    private lateinit var mockAnyVerifiedCredential: AnyVerifiedCredential

    @MockK
    private lateinit var mockVcSdJwtCredential: VcSdJwtCredential

    private val mockIdentityTrustStatement = mockk<IdentityV2TrustStatement>()
    private val proofKeyPair = bindingKeyPair(PROOF_KEY_ID)
    private val payloadEncryption = mockk<PayloadEncryption>()

    private val rawAndParsedCredentialInfo = RawAndParsedIssuerCredentialInfo(
        issuerCredentialInfo = oneConfigCredentialInformation,
        rawIssuerCredentialInfo = mockk(),
    )

    private val preparedIssuance = PreparedIssuance(
        credentialOffer = oneIdentifierCredentialOffer,
        rawAndParsedCredentialInfo = rawAndParsedCredentialInfo,
        actorDid = ISSUER_DID,
        identityTrustStatement = mockIdentityTrustStatement,
        credentialConfig = credentialConfig,
        verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
        batchSize = BATCH_SIZE,
    )

    private lateinit var useCase: ExecuteCredentialIssuance

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = ExecuteCredentialIssuanceImpl(
            getPayloadEncryption = mockGetPayloadEncryption,
            generateProofKeyPairs = mockGenerateProofKeyPairs,
            generateDPoPKeyPair = mockGenerateDPoPKeyPair,
            fetchCredentialByConfig = mockFetchCredentialByConfig,
            handleCredentialResult = mockHandleCredentialResult,
            handleBatchCredentialResult = mockHandleBatchCredentialResult,
            handleDeferredCredentialResult = mockHandleDeferredCredentialResult,
            getActorEnvironment = mockGetActorEnvironment,
            deleteKeyStoreEntry = mockDeleteKeyStoreEntry,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @SuppressLint("CheckResult")
    @Test
    fun `Executing an issuance creates the keys before fetching the credential`() = runTest {
        useCase(preparedIssuance, txCode = null).assertOk()

        coVerifyOrder {
            mockGetPayloadEncryption(requestEncryption, responseEncryption)
            mockGenerateProofKeyPairs(BATCH_SIZE, proofTypeConfigHardwareBinding, ISSUER_DID)
            mockGenerateDPoPKeyPair(verifiableCredentialParamsHardwareBinding, ISSUER_DID)
            mockFetchCredentialByConfig(
                verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
                bindingKeyPairs = listOf(proofKeyPair),
                payloadEncryption = payloadEncryption,
                dpopKeyPair = null,
            )
        }
    }

    @Test
    fun `Executing an issuance with a tx code passes it to the credential request`() = runTest {
        val paramsWithTxCode = mockk<VerifiableCredentialParams> {
            every { proofTypeConfig } returns proofTypeConfigHardwareBinding
        }
        every {
            verifiableCredentialParamsHardwareBinding.copy(
                proofTypeConfig = any(),
                tokenEndpoint = any(),
                dpopSigningAlgValuesSupported = any(),
                grants = any(),
                issuerEndpoint = any(),
                credentialEndpoint = any(),
                deferredCredentialEndpoint = any(),
                credentialConfiguration = any(),
                nonceEndpoint = any(),
                isBatch = any(),
                txCode = TX_CODE
            )
        } returns paramsWithTxCode

        useCase(preparedIssuance, txCode = TX_CODE).assertOk()

        coVerify {
            mockFetchCredentialByConfig(
                verifiableCredentialParams = paramsWithTxCode,
                bindingKeyPairs = any(),
                payloadEncryption = any(),
                dpopKeyPair = any(),
            )
        }
    }

    @Test
    fun `Executing an issuance saves the credential with the prepared data`() = runTest {
        val result = useCase(preparedIssuance, txCode = null).assertOk()

        assertEquals(FetchCredentialResult.Credential(CREDENTIAL_ID), result)
        coVerify {
            mockHandleCredentialResult(
                issuerUrl = CREDENTIAL_ISSUER,
                anyVerifiedCredential = mockAnyVerifiedCredential,
                identityTrustStatement = mockIdentityTrustStatement,
                rawAndParsedCredentialInfo = rawAndParsedCredentialInfo,
                credentialConfig = credentialConfig,
            )
        }
    }

    @Test
    fun `Executing an issuance for a deferred credential saves the deferred credential`() = runTest {
        val deferredCredential = mockk<AnyDeferredCredential>()
        coEvery { mockFetchCredentialByConfig(any(), any(), any(), any()) } returns Ok(deferredCredential)

        val result = useCase(preparedIssuance, txCode = null).assertOk()

        assertEquals(FetchCredentialResult.DeferredCredential(DEFERRED_CREDENTIAL_ID), result)
        coVerify(exactly = 0) { mockGetActorEnvironment(any()) }
    }

    @Test
    fun `Executing an issuance with a credential did different from the metadata did returns an error`() = runTest {
        every { mockVcSdJwtCredential.issuer } returns "other did"

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.UnverifiedIssuer::class)
    }

    @Test
    fun `Executing an issuance for an issuer outside of the registry returns an error`() = runTest {
        coEvery { mockGetActorEnvironment(ISSUER_DID) } returns ActorEnvironment.EXTERNAL

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.UnknownRegistry::class)

        coVerify(exactly = 0) { mockHandleCredentialResult(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `Generated hardware keys are deleted when fetching the credential fails`() = runTest {
        coEvery { mockGenerateDPoPKeyPair(any(), ISSUER_DID) } returns Ok(bindingKeyPair(DPOP_KEY_ID))
        coEvery {
            mockFetchCredentialByConfig(any(), any(), any(), any())
        } returns Err(CredentialOfferError.createGeneralError(Exception("fetch failed")))

        useCase(preparedIssuance, txCode = null).assertErr()

        coVerify(exactly = 1) {
            mockDeleteKeyStoreEntry(PROOF_KEY_ID)
            mockDeleteKeyStoreEntry(DPOP_KEY_ID)
        }
    }

    @Test
    fun `Generated software keys are not deleted from the key store on failure`() = runTest {
        coEvery {
            mockGenerateProofKeyPairs(BATCH_SIZE, proofTypeConfigHardwareBinding, ISSUER_DID)
        } returns Ok(listOf(bindingKeyPair(PROOF_KEY_ID, KeyBindingType.SOFTWARE)))
        coEvery {
            mockFetchCredentialByConfig(any(), any(), any(), any())
        } returns Err(CredentialOfferError.createGeneralError(Exception("fetch failed")))

        useCase(preparedIssuance, txCode = null).assertErr()

        coVerify(exactly = 0) { mockDeleteKeyStoreEntry(any()) }
    }

    @Test
    fun `Generated keys are kept when the credential is saved`() = runTest {
        useCase(preparedIssuance, txCode = null).assertOk()

        coVerify(exactly = 0) { mockDeleteKeyStoreEntry(any()) }
    }

    @Test
    fun `Generated hardware keys are deleted when handling the credential result fails`() = runTest {
        coEvery {
            mockHandleCredentialResult(any(), any(), any(), any(), any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = IllegalStateException()))

        useCase(preparedIssuance, txCode = null).assertErr()

        coVerify(exactly = 1) { mockDeleteKeyStoreEntry(PROOF_KEY_ID) }
    }

    @Test
    fun `Cancelling while fetching the credential deletes the generated hardware keys`() = runTest {
        coEvery { mockGenerateDPoPKeyPair(any(), ISSUER_DID) } returns Ok(bindingKeyPair(DPOP_KEY_ID))
        val fetchStarted = CompletableDeferred<Unit>()
        coEvery { mockFetchCredentialByConfig(any(), any(), any(), any()) } coAnswers {
            fetchStarted.complete(Unit)
            awaitCancellation()
        }

        val job = launch { useCase(preparedIssuance, txCode = null) }
        fetchStarted.await()
        job.cancelAndJoin()

        coVerify(exactly = 1) {
            mockDeleteKeyStoreEntry(PROOF_KEY_ID)
            mockDeleteKeyStoreEntry(DPOP_KEY_ID)
        }
        coVerify(exactly = 0) { mockHandleCredentialResult(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `Cancelling while handling the credential result completes the handling and keeps the keys`() = runTest {
        val handlingStarted = CompletableDeferred<Unit>()
        var isHandlingCompleted = false
        coEvery { mockHandleCredentialResult(any(), any(), any(), any(), any(), any()) } coAnswers {
            handlingStarted.complete(Unit)
            delay(1000.milliseconds)
            isHandlingCompleted = true
            Ok(FetchCredentialResult.Credential(CREDENTIAL_ID))
        }

        val job = launch { useCase(preparedIssuance, txCode = null) }
        handlingStarted.await()
        job.cancelAndJoin()

        assertTrue(isHandlingCompleted)
        coVerify(exactly = 0) { mockDeleteKeyStoreEntry(any()) }
    }

    @Test
    fun `Cancelling while handling a failing credential result deletes the generated hardware keys`() = runTest {
        val handlingStarted = CompletableDeferred<Unit>()
        coEvery { mockHandleCredentialResult(any(), any(), any(), any(), any(), any()) } coAnswers {
            handlingStarted.complete(Unit)
            delay(1000.milliseconds)
            Err(CredentialError.createGeneralError(throwable = IllegalStateException()))
        }

        val job = launch { useCase(preparedIssuance, txCode = null) }
        handlingStarted.await()
        job.cancelAndJoin()

        coVerify(exactly = 1) { mockDeleteKeyStoreEntry(PROOF_KEY_ID) }
    }

    @Test
    fun `Executing an issuance with a wrong tx code returns an InvalidTxCode error`() = runTest {
        coEvery {
            mockFetchCredentialByConfig(any(), any(), any(), any())
        } returns Err(CredentialOfferError.createInvalidTxCodeError())

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.InvalidTxCode::class)
    }

    @Test
    fun `Executing an issuance with no retries left returns an InvalidGrant error`() = runTest {
        coEvery {
            mockFetchCredentialByConfig(any(), any(), any(), any())
        } returns Err(CredentialOfferError.createInvalidGrantError())

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.InvalidGrant::class)
    }

    @Test
    fun `Executing an issuance maps general errors from fetching the credential`() = runTest {
        val exception = IllegalStateException()
        coEvery {
            mockFetchCredentialByConfig(any(), any(), any(), any())
        } returns Err(CredentialOfferError.createGeneralError(exception))

        val error = useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Executing an issuance maps errors from getting the payload encryption`() = runTest {
        coEvery {
            mockGetPayloadEncryption(any(), any())
        } returns Err(KeyPairError.createIncompatibleDeviceProofKeyStorageError().mapTo(PayloadEncryptionError::IncompatibleDeviceProofKeyStorage))

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.IncompatibleDeviceKeyStorage::class)
    }

    @Test
    fun `Executing an issuance maps errors from generating the proof key pairs`() = runTest {
        coEvery {
            mockGenerateProofKeyPairs(any(), any(), any())
        } returns Err(HolderBindingError.createUnsupportedCryptographicSuiteError())

        useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.UnsupportedCryptographicSuite::class)
    }

    @Test
    fun `Executing an issuance without key binding does not generate proof key pairs`() = runTest {
        val issuance = preparedIssuance.copy(verifiableCredentialParams = verifiableCredentialParamsNoBinding)

        useCase(issuance, txCode = null).assertOk()

        coVerify(exactly = 0) { mockGenerateProofKeyPairs(any(), any(), any()) }
        coVerify {
            mockFetchCredentialByConfig(
                verifiableCredentialParams = verifiableCredentialParamsNoBinding,
                bindingKeyPairs = null,
                payloadEncryption = payloadEncryption,
                dpopKeyPair = null,
            )
        }
    }

    @Test
    fun `Executing an issuance passes errors from handling the credential result through`() = runTest {
        val exception = IllegalStateException("credential error")
        coEvery {
            mockHandleCredentialResult(any(), any(), any(), any(), any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        val error = useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Executing an issuance passes errors from handling the deferred credential result through`() = runTest {
        coEvery { mockFetchCredentialByConfig(any(), any(), any(), any()) } returns Ok(mockk<AnyDeferredCredential>())
        val exception = IllegalStateException("deferred error")
        coEvery {
            mockHandleDeferredCredentialResult(any(), any(), any(), any())
        } returns Err(CredentialError.createGeneralError(throwable = exception))

        val error = useCase(preparedIssuance, txCode = null).assertErrorType(CredentialError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    private fun bindingKeyPair(id: String, type: KeyBindingType = KeyBindingType.HARDWARE): BindingKeyPair =
        mockk {
            every { keyPair } returns mockk {
                every { bindingType } returns type
                every { keyId } returns id
            }
        }

    private fun setupDefaultMocks() {
        coEvery { mockGetPayloadEncryption(requestEncryption, responseEncryption) } returns Ok(payloadEncryption)
        coEvery {
            mockGenerateProofKeyPairs(BATCH_SIZE, proofTypeConfigHardwareBinding, ISSUER_DID)
        } returns Ok(listOf(proofKeyPair))
        coEvery { mockGenerateDPoPKeyPair(any(), ISSUER_DID) } returns Ok(null)
        coEvery { mockFetchCredentialByConfig(any(), any(), any(), any()) } returns Ok(mockAnyVerifiedCredential)
        every { mockAnyVerifiedCredential.vcSdJwtCredential } returns mockVcSdJwtCredential
        every { mockVcSdJwtCredential.issuer } returns ISSUER_DID
        coEvery { mockGetActorEnvironment(any()) } returns ActorEnvironment.PRODUCTION
        coEvery {
            mockHandleCredentialResult(any(), any(), any(), any(), any(), any())
        } returns Ok(FetchCredentialResult.Credential(CREDENTIAL_ID))
        coEvery {
            mockHandleDeferredCredentialResult(any(), any(), any(), any())
        } returns Ok(FetchCredentialResult.DeferredCredential(DEFERRED_CREDENTIAL_ID))
    }

    private companion object {
        const val ISSUER_DID = "issuer did"
        const val BATCH_SIZE = 1
        const val CREDENTIAL_ID = 111L
        const val DEFERRED_CREDENTIAL_ID = 222L
        const val PROOF_KEY_ID = "proof key id"
        const val DPOP_KEY_ID = "dpop key id"
        const val TX_CODE = "123456"
    }
}
