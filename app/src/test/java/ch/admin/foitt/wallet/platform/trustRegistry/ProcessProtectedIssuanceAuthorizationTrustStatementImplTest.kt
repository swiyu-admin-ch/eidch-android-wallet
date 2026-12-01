package ch.admin.foitt.wallet.platform.trustRegistry

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationObject
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ProcessProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ProcessProtectedIssuanceTrustListStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation.ProcessProtectedIssuanceAuthorizationTrustStatementImpl
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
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

class ProcessProtectedIssuanceAuthorizationTrustStatementImplTest {
    @MockK
    private lateinit var mockProcessProtectedIssuanceTrustListStatement: ProcessProtectedIssuanceTrustListStatement

    @MockK
    private lateinit var mockValidateProtectedIssuanceAuthorizationTrustStatement:
        ValidateProtectedIssuanceAuthorizationTrustStatement

    @MockK
    private lateinit var mockProtectedIssuanceAuthorizationTrustStatementJwt: Jwt

    @MockK
    private lateinit var mockProtectedIssuanceAuthorizationTrustStatement: ProtectedIssuanceAuthorizationTrustStatement

    @MockK
    private lateinit var mockProtectedIssuanceAuthorizationObject: ProtectedIssuanceAuthorizationObject

    private lateinit var useCase: ProcessProtectedIssuanceAuthorizationTrustStatement

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)

        useCase = ProcessProtectedIssuanceAuthorizationTrustStatementImpl(
            processProtectedIssuanceTrustListStatement = mockProcessProtectedIssuanceTrustListStatement,
            validateProtectedIssuanceAuthorizationTrustStatement = mockValidateProtectedIssuanceAuthorizationTrustStatement,
        )

        every { mockProtectedIssuanceAuthorizationObject.vct } returns VCT

        every {
            mockProtectedIssuanceAuthorizationTrustStatement.protectedIssuanceAuthorizationObject
        } returns mockProtectedIssuanceAuthorizationObject

        coEvery {
            mockProcessProtectedIssuanceTrustListStatement(
                issuerDid = ISSUER_DID,
                vct = VCT,
            )
        } returns Ok(true)

        coEvery {
            mockValidateProtectedIssuanceAuthorizationTrustStatement(
                trustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
                actorDid = ISSUER_DID,
            )
        } returns Ok(mockProtectedIssuanceAuthorizationTrustStatement)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `A ProtectedIssuanceAuthorizationTrustStatement is correctly processed and returns Ok`() = runTest {
        useCase(
            protectedIssuanceAuthorizationTrustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
            actorDid = ISSUER_DID,
            vct = VCT,
        ).assertOk()
    }

    @Test
    fun `Processing a piaTS when issuance is not protected returns Ok`() = runTest {
        coEvery {
            mockProcessProtectedIssuanceTrustListStatement(
                issuerDid = ISSUER_DID,
                vct = VCT,
            )
        } returns Ok(false)

        useCase(
            protectedIssuanceAuthorizationTrustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
            actorDid = ISSUER_DID,
            vct = VCT,
        ).assertOk()
    }

    @Test
    fun `Processing a ProtectedIssuanceAuthorizationTrustStatement where issuance is protected but piaTS is missing returns error`() = runTest {
        useCase(
            protectedIssuanceAuthorizationTrustStatement = null,
            actorDid = ISSUER_DID,
            vct = VCT,
        ).assertErrorType(TrustRegistryError.ValidationError::class)
    }

    @Test
    fun `Processing a ProtectedIssuanceAuthorizationTrustStatement maps validation errors`() = runTest {
        val exception = IllegalStateException("trust error")
        coEvery {
            mockValidateProtectedIssuanceAuthorizationTrustStatement(any(), any())
        } returns Err(TrustRegistryError.createGeneralError(exception))

        useCase(
            protectedIssuanceAuthorizationTrustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
            actorDid = ISSUER_DID,
            vct = VCT,
        ).assertErrorType(TrustRegistryError.General::class)
    }

    @Test
    fun `A ProtectedIssuanceAuthorizationTrustStatement that does not contain the vct value returns an error`() = runTest {
        every { mockProtectedIssuanceAuthorizationObject.vct } returns "other vct"

        useCase(
            protectedIssuanceAuthorizationTrustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
            actorDid = ISSUER_DID,
            vct = VCT,
        ).assertErrorType(TrustRegistryError.ValidationError::class)
    }

    @Test
    fun `A ProtectedIssuanceAuthorizationTrustStatement that does not equal the credential vct returns an error`() = runTest {
        val otherVct = "other vct"
        coEvery {
            mockProcessProtectedIssuanceTrustListStatement(
                issuerDid = ISSUER_DID,
                vct = otherVct,
            )
        } returns Ok(true)

        useCase(
            protectedIssuanceAuthorizationTrustStatement = mockProtectedIssuanceAuthorizationTrustStatementJwt,
            actorDid = ISSUER_DID,
            vct = otherVct,
        ).assertErrorType(TrustRegistryError.ValidationError::class)
    }

    private companion object Companion {
        const val ISSUER_DID = "issuer did"
        const val VCT = "vct"
    }
}
