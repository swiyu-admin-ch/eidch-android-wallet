package ch.admin.foitt.wallet.platform.trustRegistry.domain.util

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding

internal fun Jwt.validateType(expectedType: String): Result<String, TrustRegistryError.ValidationError> = binding {
    val actualType = type ?: Err(TrustRegistryError.createMissingTypeError()).bind()
    if (actualType != expectedType) {
        Err(TrustRegistryError.createInvalidTypeError()).bind()
    }
    actualType
}

internal fun Jwt.validateSubject(actorDid: String): Result<String, TrustRegistryError.ValidationError> = binding {
    val sub = subject ?: Err(TrustRegistryError.createMissingSubjectError()).bind()
    if (sub != actorDid) {
        Err(TrustRegistryError.createSubjectMismatchError()).bind()
    }
    sub
}
