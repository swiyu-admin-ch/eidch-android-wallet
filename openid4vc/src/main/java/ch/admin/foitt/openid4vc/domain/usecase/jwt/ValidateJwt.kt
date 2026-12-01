package ch.admin.foitt.openid4vc.domain.usecase.jwt

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import com.github.michaelbull.result.Result

interface ValidateJwt {
    suspend operator fun invoke(jwt: Jwt): Result<Unit, ValidateJwtError>
}
