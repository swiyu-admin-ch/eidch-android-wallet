package ch.admin.foitt.openid4vc.domain.usecase.jwt.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.Validity
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.openid4vc.domain.usecase.jwt.VerifyJwtSignatureFromDid
import ch.admin.foitt.openid4vc.util.assertErrorType
import ch.admin.foitt.openid4vc.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ValidateJwtImplTest {
    @MockK
    private lateinit var mockVerifyJwtSignatureFromDid: VerifyJwtSignatureFromDid

    @MockK
    private lateinit var mockJwt: Jwt

    private lateinit var useCase: ValidateJwt

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        every { mockJwt.jwtValidity } returns Validity.Valid
        every { mockJwt.keyId } returns KEY_ID

        coEvery { mockVerifyJwtSignatureFromDid(KEY_ID, mockJwt) } returns Ok(Unit)

        useCase = ValidateJwtImpl(
            verifyJwtSignatureFromDid = mockVerifyJwtSignatureFromDid,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Valid jwt passes validation`() = runTest {
        useCase(mockJwt).assertOk()
    }

    @Test
    fun `Not yet valid jwt returns error`() = runTest {
        every { mockJwt.jwtValidity } returns Validity.NotYetValid(mockk())

        useCase(mockJwt).assertErrorType(JwtError.InvalidJwt::class)
    }

    @Test
    fun `Issued in future jwt returns error`() = runTest {
        every { mockJwt.jwtValidity } returns Validity.IssuedInFuture

        useCase(mockJwt).assertErrorType(JwtError.InvalidJwt::class)
    }

    @Test
    fun `Expired jwt returns error`() = runTest {
        every { mockJwt.jwtValidity } returns Validity.Expired(mockk())

        useCase(mockJwt).assertErrorType(JwtError.InvalidJwt::class)
    }

    @Test
    fun `Jwt missing keyId returns error`() = runTest {
        every { mockJwt.keyId } returns null

        useCase(mockJwt).assertErrorType(JwtError.InvalidJwt::class)
    }

    @Test
    fun `Jwt signature validation errors are mapped`() = runTest {
        coEvery { mockVerifyJwtSignatureFromDid(any(), any()) } returns Err(JwtError.createDidDocumentDeactivatedError())

        useCase(mockJwt).assertErrorType(JwtError.DidDocumentDeactivated::class)
    }

    private companion object {
        const val KEY_ID = "keyId"
    }
}
