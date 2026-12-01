package ch.admin.foitt.openid4vc.domain.usecase.jwt

import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwt.ResolvePublicKeyError
import com.github.michaelbull.result.Result

interface ResolvePublicKey {
    suspend operator fun invoke(kid: String): Result<Jwk, ResolvePublicKeyError>
}
