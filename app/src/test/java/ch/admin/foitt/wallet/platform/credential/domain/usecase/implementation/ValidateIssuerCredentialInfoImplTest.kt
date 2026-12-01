package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialRequestEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialResponseEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwks
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.EncryptionAlgorithm
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ValidateIssuerCredentialInfo
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ValidateIssuerCredentialInfoImplTest {

    @MockK
    private lateinit var mockIssuerCredentialInfo: IssuerCredentialInfo

    @MockK
    private lateinit var mockRequestEncryption: CredentialRequestEncryption

    @MockK
    private lateinit var mockResponseEncryption: CredentialResponseEncryption

    @MockK
    private lateinit var mockJwks: Jwks

    @MockK
    private lateinit var mockJwk: Jwk

    private lateinit var useCase: ValidateIssuerCredentialInfo

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = ValidateIssuerCredentialInfoImpl()

        defaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Valid config returns success`() = runTest {
        useCase(mockIssuerCredentialInfo).assertOk()
    }

    @Test
    fun `Response encryption containing unsupported algorithm returns error`() = runTest {
        every { mockResponseEncryption.algValuesSupported } returns listOf(SUPPORTED_ALGORITHM, OTHER_ALGORITHM)

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Response encryption containing supported and unsupported encryption returns ok`() = runTest {
        every { mockResponseEncryption.encValuesSupported } returns listOf(OTHER_ENCRYPTION, SUPPORTED_ENCRYPTION)

        useCase(mockIssuerCredentialInfo).assertOk()
    }

    @Test
    fun `Response encryption containing only unsupported encryption returns error`() = runTest {
        every { mockResponseEncryption.encValuesSupported } returns listOf(OTHER_ENCRYPTION)

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Response encryption containing unsupported zip value returns error`() = runTest {
        every { mockResponseEncryption.zipValuesSupported } returns listOf(SUPPORTED_ZIP_VALUE, OTHER_ZIP_VALUE)

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Request encryption containing supported and unsupported encryption returns ok`() = runTest {
        every { mockRequestEncryption.encValuesSupported } returns listOf(OTHER_ENCRYPTION, SUPPORTED_ENCRYPTION)

        useCase(mockIssuerCredentialInfo).assertOk()
    }

    @Test
    fun `Request encryption containing only unsupported encryption returns error`() = runTest {
        every { mockRequestEncryption.encValuesSupported } returns listOf(OTHER_ENCRYPTION)

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Request encryption containing unsupported zip value returns error`() = runTest {
        every { mockRequestEncryption.zipValuesSupported } returns listOf(SUPPORTED_ZIP_VALUE, OTHER_ZIP_VALUE)

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Request encryption containing jwk with unsupported curve returns error`() = runTest {
        every { mockJwk.crv } returns OTHER_CURVE

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    @Test
    fun `Request encryption containing jwk with unsupported algorithm returns error`() = runTest {
        every { mockJwk.alg } returns OTHER_ALGORITHM

        useCase(mockIssuerCredentialInfo).assertErrorType(CredentialError.InvalidIssuerCredentialInfo::class)
    }

    private fun defaultMocks() {
        every { mockIssuerCredentialInfo.credentialRequestEncryption } returns mockRequestEncryption
        every { mockIssuerCredentialInfo.credentialResponseEncryption } returns mockResponseEncryption

        every { mockRequestEncryption.jwks } returns mockJwks
        every { mockRequestEncryption.encValuesSupported } returns listOf(SUPPORTED_ENCRYPTION)
        every { mockRequestEncryption.zipValuesSupported } returns listOf(SUPPORTED_ZIP_VALUE)

        every { mockJwks.keys } returns listOf(mockJwk)

        every { mockJwk.crv } returns SUPPORTED_CURVE
        every { mockJwk.alg } returns SUPPORTED_ALGORITHM

        every { mockResponseEncryption.algValuesSupported } returns listOf(SUPPORTED_ALGORITHM)
        every { mockResponseEncryption.encValuesSupported } returns listOf(SUPPORTED_ENCRYPTION)
        every { mockResponseEncryption.zipValuesSupported } returns listOf(SUPPORTED_ZIP_VALUE)
    }

    private companion object {
        const val SUPPORTED_ALGORITHM = "ECDH-ES"
        const val OTHER_ALGORITHM = "other algorithm"
        val SUPPORTED_ENCRYPTION = EncryptionAlgorithm.A256GCM.name
        const val OTHER_ENCRYPTION = "other encryption"
        const val SUPPORTED_ZIP_VALUE = "DEF"
        const val OTHER_ZIP_VALUE = "other zip value"
        const val SUPPORTED_CURVE = "P-256"
        const val OTHER_CURVE = "other curve"
    }
}
