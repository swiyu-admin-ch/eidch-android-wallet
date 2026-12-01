package ch.admin.foitt.openid4vc.domain.usecase.implementation

import android.annotation.SuppressLint
import ch.admin.foitt.openid4vc.domain.model.DeferredCredential
import ch.admin.foitt.openid4vc.domain.model.SigningAlgorithm
import ch.admin.foitt.openid4vc.domain.model.VerifiableCredential
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.JWSKeyPair
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialRequestEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialResponseEncryption
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwks
import ch.admin.foitt.openid4vc.domain.model.keyBinding.BindingKeyPair
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingType
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.EncryptionAlgorithm
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.PayloadEncryption
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.PayloadEncryptionKeyPair
import ch.admin.foitt.openid4vc.domain.repository.CredentialOfferRepository
import ch.admin.foitt.openid4vc.domain.usecase.CreateCredentialRequest
import ch.admin.foitt.openid4vc.domain.usecase.CreateCredentialRequestProofsJwt
import ch.admin.foitt.openid4vc.domain.usecase.CreateDPoPProofJwt
import ch.admin.foitt.openid4vc.domain.usecase.DeleteKeyPair
import ch.admin.foitt.openid4vc.domain.usecase.FetchVerifiableCredential
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.CREDENTIAL
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.C_NONCE
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.DPOP_NONCE
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.jwtProofs
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.offerWithPreAuthorizedCode
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.offerWithoutPreAuthorizedCode
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validCredentialResponse
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validDeferredCredentialResponse
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validIssuerConfig
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validIssuerNonce
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.validTokenResponse
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.verifiableCredentialParamsHardwareBinding
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.verifiableCredentialParamsSoftwareBinding
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.verifiableCredentialParamsWithoutBinding
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.verifiableCredentialParamsWithoutBindingWithDpop
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockCredentialOffer.verifiableDeferredCredentialParamsHardwareBinding
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockKeyPairs.VALID_KEY_PAIR_HARDWARE
import ch.admin.foitt.openid4vc.domain.usecase.implementation.mock.MockKeyPairs.VALID_KEY_PAIR_SOFTWARE
import ch.admin.foitt.openid4vc.util.assertErrorType
import ch.admin.foitt.openid4vc.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.nimbusds.jose.jwk.Curve.P_256
import com.nimbusds.jose.jwk.ECKey
import io.mockk.MockKAnnotations
import io.mockk.Ordering
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec

class FetchVerifiableCredentialImplTest {

    @MockK
    private lateinit var mockCredentialOfferRepository: CredentialOfferRepository

    @MockK
    private lateinit var mockCreateCredentialRequestProofsJwt: CreateCredentialRequestProofsJwt

    @MockK
    private lateinit var mockCreateDPoPProofJwt: CreateDPoPProofJwt

    @MockK
    private lateinit var mockCreateCredentialRequest: CreateCredentialRequest

    @MockK
    private lateinit var mockDeleteKeyPair: DeleteKeyPair

    @MockK
    private lateinit var mockBindingKeyPair: BindingKeyPair

    private lateinit var fetchCredentialUseCase: FetchVerifiableCredential

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        initDefaultMocks()

        fetchCredentialUseCase = FetchVerifiableCredentialImpl(
            credentialOfferRepository = mockCredentialOfferRepository,
            createDPoPProofJwt = mockCreateDPoPProofJwt,
            createCredentialRequestProofsJwt = mockCreateCredentialRequestProofsJwt,
            createCredentialRequest = mockCreateCredentialRequest,
            deleteKeyPair = mockDeleteKeyPair,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `when credential has software key binding it returns a VerifiableCredential with a software key binding`() = runTest {
        val result = fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertOk() as VerifiableCredential

        assertEquals(CREDENTIAL, result.credential)
        assertEquals(VALID_KEY_PAIR_SOFTWARE.keyId, result.keyBinding?.identifier)
        assertEquals(VALID_KEY_PAIR_SOFTWARE.algorithm, result.keyBinding?.algorithm)
        assertEquals(KeyBindingType.SOFTWARE, result.keyBinding?.bindingType)
        assertNotNull(result.keyBinding?.publicKey)
        assertNotNull(result.keyBinding?.privateKey)

        verifySuccessCalls(
            keyPair = VALID_KEY_PAIR_SOFTWARE,
            payloadEncryption = payloadEncryption,
        )
    }

    @Test
    fun `when credential has hardware key binding it returns a VerifiableCredential with a hardware key binding`() = runTest {
        val result = fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertOk() as VerifiableCredential

        assertEquals(CREDENTIAL, result.credential)
        assertEquals(VALID_KEY_PAIR_HARDWARE.keyId, result.keyBinding?.identifier)
        assertEquals(VALID_KEY_PAIR_HARDWARE.algorithm, result.keyBinding?.algorithm)
        assertEquals(KeyBindingType.HARDWARE, result.keyBinding?.bindingType)
        assertNull(result.keyBinding?.publicKey)
        assertNull(result.keyBinding?.privateKey)

        verifySuccessCalls(
            keyPair = VALID_KEY_PAIR_HARDWARE,
            payloadEncryption = payloadEncryption,
        )
    }

    @Test
    fun `when credential has no key binding (empty proof type) it returns a VerifiableCredential without key binding`() = runTest {
        val result = fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsWithoutBinding,
            credentialBindingKeyPairs = null,
            payloadEncryption = payloadEncryption,
        ).assertOk() as VerifiableCredential

        assertEquals(CREDENTIAL, result.credential)
        assertEquals(null, result.keyBinding)

        verifySuccessCalls(
            keyPair = null,
            payloadEncryption = payloadEncryption,
        )
    }

    @Test
    fun `when fetching the token fails return an invalid credential offer error`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(any(), any(), any())
        } returns Err(CredentialOfferError.createInvalidCredentialOfferError(null))

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.InvalidCredentialOffer::class)

        coVerify(exactly = 0) {
            mockDeleteKeyPair(VALID_KEY_PAIR_SOFTWARE.keyId)
        }
    }

    @Test
    fun `when fetching the token fails return an invalid credential offer error and delete the key pair for a hardware bound credential`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(any(), any(), any())
        } returns Err(CredentialOfferError.createInvalidCredentialOfferError(null))

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.InvalidCredentialOffer::class)

        coVerify(exactly = 1) {
            mockDeleteKeyPair(VALID_KEY_PAIR_HARDWARE.keyId)
        }
    }

    @Test
    fun `credential offer without pre-authorized code should return an unsupported grant type error, token not fetched`() = runTest {
        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding.copy(grants = offerWithoutPreAuthorizedCode.grants),
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.UnsupportedGrantType::class)

        coVerify(exactly = 0) {
            mockCredentialOfferRepository.fetchAccessToken(any(), any(), any())
        }
    }

    @Test
    fun `when fetching the nonce fails return an invalid credential offer error`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchNonce(any())
        } returns Err(CredentialOfferError.createNetworkInfoError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.NetworkInfoError::class)

        coVerify(exactly = 0) {
            mockDeleteKeyPair(VALID_KEY_PAIR_SOFTWARE.keyId)
        }
    }

    @Test
    fun `when fetching the nonce fails return an invalid credential offer error and delete the key pair for a hardware bound credential`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchNonce(any())
        } returns Err(CredentialOfferError.createNetworkInfoError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.NetworkInfoError::class)

        coVerify(exactly = 1) {
            mockDeleteKeyPair(VALID_KEY_PAIR_HARDWARE.keyId)
        }
    }

    @Test
    fun `when creating the CredentialRequestProof fails return an error`() = runTest {
        coEvery {
            mockCreateCredentialRequestProofsJwt(any(), any(), any())
        } returns Err(CredentialOfferError.createUnsupportedCryptographicSuiteError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.UnsupportedCryptographicSuite::class)

        coVerify(exactly = 0) {
            mockDeleteKeyPair(VALID_KEY_PAIR_SOFTWARE.keyId)
        }
    }

    @Test
    fun `when creating the CredentialRequestProof fails return error and delete the key pair for a hardware bound credential`() = runTest {
        coEvery {
            mockCreateCredentialRequestProofsJwt(any(), any(), any())
        } returns Err(CredentialOfferError.createUnsupportedCryptographicSuiteError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.UnsupportedCryptographicSuite::class)

        coVerify(exactly = 1) {
            mockDeleteKeyPair(VALID_KEY_PAIR_HARDWARE.keyId)
        }
    }

    @Test
    fun `when fetching the credential returns a deferred response, successfully return a deferred credential`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchCredential(
                issuerEndpoint = validIssuerCredentialInfo.credentialEndpoint,
                tokenResponse = any(),
                request = any(),
                payloadEncryption = any(),
                dpopProof = any(),
            )
        } returns Ok(validDeferredCredentialResponse)

        val result = fetchCredentialUseCase(
            verifiableCredentialParams = verifiableDeferredCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertOk() as DeferredCredential

        assertEquals(CredentialFormat.VC_SD_JWT, result.format)
        assertEquals(VALID_KEY_PAIR_HARDWARE.keyId, result.keyBindings?.first()?.identifier)
        assertEquals(VALID_KEY_PAIR_HARDWARE.algorithm, result.keyBindings?.first()?.algorithm)
        assertEquals(validDeferredCredentialResponse.transactionId, result.transactionId)
        assertEquals(verifiableDeferredCredentialParamsHardwareBinding.deferredCredentialEndpoint, result.endpoint)
        assertEquals(validDeferredCredentialResponse.interval, result.pollInterval)
        assertEquals(validTokenResponse.accessToken, result.accessToken)
    }

    @Test
    fun `when fetching the credential fails return error`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchCredential(any(), any(), any(), any(), any())
        } returns Err(CredentialOfferError.createNetworkInfoError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsSoftwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_SOFTWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.NetworkInfoError::class)

        coVerify(exactly = 0) {
            mockDeleteKeyPair(any())
        }
    }

    @Test
    fun `when fetching the credential fails return error and delete the key pair for a hardware bound credential`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchCredential(any(), any(), any(), any(), any())
        } returns Err(CredentialOfferError.createNetworkInfoError())

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsHardwareBinding,
            credentialBindingKeyPairs = listOf(BindingKeyPair(VALID_KEY_PAIR_HARDWARE, null)),
            payloadEncryption = payloadEncryption,
        ).assertErrorType(CredentialOfferError.NetworkInfoError::class)

        coVerify(exactly = 1) {
            mockDeleteKeyPair(VALID_KEY_PAIR_HARDWARE.keyId)
        }
    }

    @Test
    fun `when dpop is enabled it fetches nonce before token request and before credential request`() = runTest {
        coEvery {
            mockCreateDPoPProofJwt(
                method = "POST",
                url = verifiableCredentialParamsWithoutBindingWithDpop.tokenEndpoint,
                keyPair = VALID_KEY_PAIR_SOFTWARE,
                nonce = DPOP_NONCE,
                accessToken = null,
                keyAttestationJwt = null,
                requestBody = null,
            )
        } returns Ok(DPOP_TOKEN_PROOF)
        coEvery {
            mockCreateDPoPProofJwt(
                method = "POST",
                url = verifiableCredentialParamsWithoutBindingWithDpop.tokenEndpoint,
                keyPair = VALID_KEY_PAIR_SOFTWARE,
                nonce = RETRY_DPOP_NONCE,
                accessToken = null,
                keyAttestationJwt = null,
                requestBody = null,
            )
        } returns Ok(RETRY_DPOP_TOKEN_PROOF)
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(
                tokenEndpoint = validIssuerConfig.tokenEndpoint,
                preAuthorizedCode = offerWithPreAuthorizedCode.grants.preAuthorizedCode!!.preAuthorizedCode,
                dpopProof = DPOP_TOKEN_PROOF,
            )
        } returns Err(CredentialOfferError.createUseDPoPNonceError(RETRY_DPOP_NONCE))
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(
                tokenEndpoint = validIssuerConfig.tokenEndpoint,
                preAuthorizedCode = offerWithPreAuthorizedCode.grants.preAuthorizedCode!!.preAuthorizedCode,
                dpopProof = RETRY_DPOP_TOKEN_PROOF,
            )
        } returns Ok(validTokenResponse)
        coEvery {
            mockCreateDPoPProofJwt(
                method = "POST",
                url = verifiableCredentialParamsWithoutBindingWithDpop.credentialEndpoint,
                keyPair = VALID_KEY_PAIR_SOFTWARE,
                nonce = DPOP_NONCE,
                accessToken = validTokenResponse.accessToken,
                keyAttestationJwt = null,
                requestBody = null,
            )
        } returns Ok(DPOP_CREDENTIAL_PROOF)

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsWithoutBindingWithDpop,
            credentialBindingKeyPairs = null,
            payloadEncryption = payloadEncryption,
            dpopKeyPair = mockBindingKeyPair
        ).assertOk()

        coVerify(exactly = 1) {
            mockCreateDPoPProofJwt(
                method = "POST",
                url = verifiableCredentialParamsWithoutBindingWithDpop.tokenEndpoint,
                keyPair = VALID_KEY_PAIR_SOFTWARE,
                nonce = DPOP_NONCE,
                accessToken = null,
                keyAttestationJwt = null,
                requestBody = null,
            )
        }
    }

    @Test
    fun `when params contain a tx code it is sent with the token request and its dpop nonce retry`() = runTest {
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(any(), any(), any(), any())
        } returnsMany listOf(
            Err(CredentialOfferError.createUseDPoPNonceError(RETRY_DPOP_NONCE)),
            Ok(validTokenResponse),
        )

        fetchCredentialUseCase(
            verifiableCredentialParams = verifiableCredentialParamsWithoutBindingWithDpop.copy(txCode = TX_CODE),
            credentialBindingKeyPairs = null,
            payloadEncryption = payloadEncryption,
            dpopKeyPair = mockBindingKeyPair,
        ).assertOk()

        coVerify(exactly = 2) {
            mockCredentialOfferRepository.fetchAccessToken(
                tokenEndpoint = validIssuerConfig.tokenEndpoint,
                preAuthorizedCode = offerWithPreAuthorizedCode.grants.preAuthorizedCode!!.preAuthorizedCode,
                dpopProof = any(),
                txCode = TX_CODE,
            )
        }
    }

    private fun initDefaultMocks() {
        coEvery {
            mockCredentialOfferRepository.fetchAccessToken(validIssuerConfig.tokenEndpoint, any(), any(), any())
        } returns Ok(validTokenResponse)
        coEvery {
            mockCredentialOfferRepository.fetchNonce(validIssuerCredentialInfo.nonceEndpoint)
        } returns Ok(validIssuerNonce)
        coEvery {
            mockCreateCredentialRequestProofsJwt(any(), any(), any())
        } returns Ok(jwtProofs)
        coEvery {
            mockCreateDPoPProofJwt(any(), any(), any(), any(), any(), any(), any())
        } returns Ok(DPOP_TOKEN_PROOF)
        coEvery {
            mockCreateCredentialRequest(payloadEncryption, any())
        } returns Ok(REQUEST_PAYLOAD)
        coEvery {
            mockCredentialOfferRepository.fetchCredential(
                issuerEndpoint = validIssuerCredentialInfo.credentialEndpoint,
                tokenResponse = any(),
                request = any(),
                payloadEncryption = any(),
                dpopProof = any(),
            )
        } returns Ok(validCredentialResponse)
        coEvery {
            mockDeleteKeyPair(any())
        } returns Ok(Unit)

        every {
            mockBindingKeyPair.keyPair
        } returns VALID_KEY_PAIR_SOFTWARE

        every {
            mockBindingKeyPair.attestationJwt
        } returns null
    }

    @SuppressLint("CheckResult")
    private fun verifySuccessCalls(
        keyPair: JWSKeyPair?,
        payloadEncryption: PayloadEncryption,
    ) {
        coVerify(ordering = Ordering.SEQUENCE) {
            mockCredentialOfferRepository.fetchAccessToken(
                tokenEndpoint = validIssuerConfig.tokenEndpoint,
                preAuthorizedCode = offerWithPreAuthorizedCode.grants.preAuthorizedCode!!.preAuthorizedCode,
                dpopProof = null,
            )
            keyPair?.let {
                mockCredentialOfferRepository.fetchNonce(validIssuerCredentialInfo.nonceEndpoint)
                mockCreateCredentialRequestProofsJwt(
                    keyPairs = listOf(BindingKeyPair(it, null)),
                    issuer = offerWithPreAuthorizedCode.credentialIssuer.toString(),
                    cNonce = C_NONCE,
                )
            }
            mockCreateCredentialRequest(
                payloadEncryption = payloadEncryption,
                credentialType = any(),
            )

            mockCredentialOfferRepository.fetchCredential(
                issuerEndpoint = validIssuerCredentialInfo.credentialEndpoint,
                tokenResponse = validTokenResponse,
                request = REQUEST_PAYLOAD,
                payloadEncryption = payloadEncryption,
                dpopProof = null,
            )
        }

        coVerify(exactly = 0) {
            mockDeleteKeyPair(any())
            mockCreateDPoPProofJwt(any(), any(), any(), any(), any(), any(), any())
            if (keyPair == null) {
                mockCreateCredentialRequestProofsJwt(any(), any(), any())
            }
        }
    }

    private companion object {
        const val DPOP_TOKEN_PROOF = "dpop-token-proof"
        const val RETRY_DPOP_TOKEN_PROOF = "retry-dpop-token-proof"
        const val DPOP_CREDENTIAL_PROOF = "dpop-credential-proof"
        const val RETRY_DPOP_NONCE = "retry-dpop-nonce"
        const val REQUEST_PAYLOAD = "requestPayload"
        const val TX_CODE = "123456"

        val issuerKeyPair = createKeyPair()
        val issuerPublicKey: ECKey = ECKey.Builder(P_256, issuerKeyPair.public as ECPublicKey).build()
        val walletKeyPair = createKeyPair()

        val responseEncryption = CredentialResponseEncryption(
            algValuesSupported = listOf("ECDH-ES"),
            encValuesSupported = listOf(EncryptionAlgorithm.A256GCM.name),
            zipValuesSupported = listOf("DEF"),
            encryptionRequired = true,
        )
        val requestEncryption = CredentialRequestEncryption(
            jwks = Jwks(
                listOf(
                    Jwk(
                        x = issuerPublicKey.x.toString(),
                        y = issuerPublicKey.y.toString(),
                        crv = issuerPublicKey.curve.name,
                        kty = issuerPublicKey.keyType.value,
                        alg = "ECDH-ES",
                    )
                )
            ),
            encValuesSupported = listOf(EncryptionAlgorithm.A256GCM.name),
            zipValuesSupported = listOf("DEF"),
            encryptionRequired = true,
        )

        val payloadEncryption = PayloadEncryption(
            requestEncryption = requestEncryption,
            responseEncryption = responseEncryption,
            responseEncryptionKeyPair = PayloadEncryptionKeyPair(
                keyPair = JWSKeyPair(
                    algorithm = SigningAlgorithm.ES256,
                    keyPair = walletKeyPair,
                    keyId = "walletKeyId",
                    bindingType = KeyBindingType.SOFTWARE,
                ),
                alg = responseEncryption.algValuesSupported.first(),
                enc = responseEncryption.encValuesSupported.first(),
                zip = responseEncryption.zipValuesSupported?.first(),
            )
        )

        fun createKeyPair(): KeyPair {
            val generator = KeyPairGenerator.getInstance("EC")
            val spec = ECGenParameterSpec("secp256r1")
            generator.initialize(spec)
            return generator.generateKeyPair()
        }
    }
}
