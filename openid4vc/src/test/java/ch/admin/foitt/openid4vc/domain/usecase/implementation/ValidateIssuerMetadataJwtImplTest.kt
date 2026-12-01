package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.usecase.ValidateIssuerMetadataJwt
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.openid4vc.util.assertErrorType
import ch.admin.foitt.openid4vc.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class ValidateIssuerMetadataJwtImplTest {

    @MockK
    private lateinit var mockValidateJwt: ValidateJwt

    @MockK
    private lateinit var jwt: Jwt

    private lateinit var useCase: ValidateIssuerMetadataJwt

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = ValidateIssuerMetadataJwtImpl(validateJwt = mockValidateJwt)
        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `UseCase should just run for a valid jwt`() = runTest {
        useCase(ISSUER, jwt, TYPE).assertOk()
    }

    @Test
    fun `UseCase should just run for a valid jwt with the fully-specified Ed25519 algorithm`() = runTest {
        every { jwt.algorithm } returns "Ed25519"

        useCase(ISSUER, jwt, TYPE).assertOk()
    }

    @Test
    fun `UseCase should just run for a valid jwt without specifying type`() = runTest {
        useCase(ISSUER, jwt, null).assertOk()
    }

    @Test
    fun `UseCase should map jwt validation errors`() = runTest {
        coEvery { mockValidateJwt(any()) } returns Err(JwtError.createExpiredError())
        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    @Test
    fun `UseCase should return an error when algorithm is unsupported`() = runTest {
        every { jwt.algorithm } returns "unsupported"

        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    @Test
    fun `UseCase should return an error when type is wrong`() = runTest {
        useCase(ISSUER, jwt, "otherType").assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)

        every { jwt.type } returns "otherType"
        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    @Test
    fun `UseCase should return an error when issuedAt is missing`() = runTest {
        every { jwt.issuedAt } returns null

        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    @Test
    fun `UseCase should return an error when subject is missing`() = runTest {
        every { jwt.subject } returns null

        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    @Test
    fun `UseCase should return an error when subject is not matching credential issuer identifier`() = runTest {
        useCase("otherIssuer", jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)

        every { jwt.subject } returns "otherSubject"

        useCase(ISSUER, jwt, TYPE).assertErrorType(CredentialOfferError.InvalidSignedMetadata::class)
    }

    private fun setupDefaultMocks() {
        every { jwt.algorithm } returns "ES256"
        every { jwt.type } returns TYPE
        every { jwt.issuedAt } returns MOCK_INSTANT
        every { jwt.subject } returns ISSUER

        coEvery { mockValidateJwt(jwt = jwt) } returns Ok(Unit)
    }

    private companion object {
        const val ISSUER = "issuer"
        const val TYPE = "type"
        val MOCK_INSTANT: Instant = Instant.now()
    }
}
