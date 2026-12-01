package ch.admin.foitt.openid4vc.domain.usecase.jwt.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.Validity
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureFromDidError
import ch.admin.foitt.openid4vc.domain.model.jwt.toValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.openid4vc.domain.usecase.jwt.VerifyJwtSignatureFromDid
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ValidateJwtImpl @Inject constructor(
    private val verifyJwtSignatureFromDid: VerifyJwtSignatureFromDid,
) : ValidateJwt {
    override suspend fun invoke(jwt: Jwt): Result<Unit, ValidateJwtError> = coroutineBinding {
        when (jwt.jwtValidity) {
            is Validity.NotYetValid -> Err(JwtError.createNotYetValidError()).bind()
            is Validity.Expired -> Err(JwtError.createExpiredError()).bind()
            Validity.IssuedInFuture -> Err(JwtError.createIssuedInFutureError()).bind()
            Validity.Valid -> Unit
        }

        val kid = jwt.keyId ?: Err(JwtError.createMissingKeyIdError()).bind()

        verifyJwtSignatureFromDid(kid, jwt)
            .mapError(VerifyJwtSignatureFromDidError::toValidateJwtError).bind()
    }
}
