package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.claimsPathPointer.ClaimsPathPointer
import ch.admin.foitt.openid4vc.domain.model.claimsPathPointer.ClaimsPathPointerComponent
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.getVerificationTrustStatementJwt
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.PresentationRequestWithRaw
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.VerificationProcessType
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProcessVerificationAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedVerificationClaims
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateVerificationAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toProcessVerificationAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ProcessVerificationAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateVerificationAuthorizationTrustStatement
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class ProcessVerificationAuthorizationTrustStatementImpl @Inject constructor(
    private val protectedVerificationClaims: ProtectedVerificationClaims,
    private val validateVerificationAuthorizationTrustStatement: ValidateVerificationAuthorizationTrustStatement,
) : ProcessVerificationAuthorizationTrustStatement {
    override suspend fun invoke(
        authorizationRequestWithRaw: PresentationRequestWithRaw,
        requestedClaims: List<ClaimsPathPointer>
    ): Result<Unit, ProcessVerificationAuthorizationTrustStatementError> = coroutineBinding {
        if (authorizationRequestWithRaw.verificationProcessType == VerificationProcessType.PROXIMITY) return@coroutineBinding
        val authorizationRequest = authorizationRequestWithRaw.authorizationRequest
        val protectedClaims = getProtectedClaims(requestedClaims)
        if (protectedClaims.isNotEmpty()) {
            val jwt = getPvaTSJwt(authorizationRequest).bind()
            val trustStatement = validateVerificationAuthorizationTrustStatement(jwt, authorizationRequest.clientIdentifier.clientId)
                .mapError(ValidateVerificationAuthorizationTrustStatementError::toProcessVerificationAuthorizationTrustStatementError)
                .bind()
            if (!trustStatement.authorizedFields.containsAll(protectedClaims)) {
                Err(TrustRegistryError.createUnauthorizedProtectedClaimsError()).bind()
            }
        }
    }

    private fun getProtectedClaims(requestedClaims: List<ClaimsPathPointer>) =
        requestedClaims.flatMap { path ->
            path.mapNotNull { component ->
                (component as? ClaimsPathPointerComponent.String)
                    ?.name
                    ?.takeIf(protectedVerificationClaims.claims::contains)
            }
        }.toSet()

    private fun getPvaTSJwt(
        authorizationRequest: AuthorizationRequest
    ): Result<Jwt, ProcessVerificationAuthorizationTrustStatementError> = binding {
        authorizationRequest.getVerificationTrustStatementJwt(VerificationAuthorizationTrustStatement.TYPE)
            ?: Err(TrustRegistryError.createMissingVerificationAuthorizationTrustStatementError()).bind()
    }
}
