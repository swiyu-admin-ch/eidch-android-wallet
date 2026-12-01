package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.GetSignedMetadataDidError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toGeneralError
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.usecase.GetSignedMetadataDid
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class GetSignedMetadataDidImpl @Inject constructor(
    private val didResolverHelper: DidResolverHelper,
) : GetSignedMetadataDid {
    override suspend fun invoke(signedMetadataJwt: Jwt): Result<String, GetSignedMetadataDidError> = coroutineBinding {
        val keyId = signedMetadataJwt.keyId ?: Err(CredentialOfferError.createMissingMetadataKeyIdError()).bind()
        didResolverHelper.getDidStringFromAbsoluteKeyId(keyId)
            .mapError(Throwable::toGeneralError)
            .bind()
    }
}
