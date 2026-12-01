package ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialStatusError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.TokenStatusListResponse
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.ValidateTokenStatusListError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.toValidateTokenStatusListError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.ValidateTokenStatusList
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ValidateTokenStatusListImpl @Inject constructor(
    private val validateJwt: ValidateJwt,
    private val didResolverHelper: DidResolverHelper,
    private val getActorEnvironment: GetActorEnvironment,
    private val safeJson: SafeJson,
) : ValidateTokenStatusList {
    override suspend fun invoke(
        credentialIssuer: String,
        statusListJwt: String,
        subject: String,
    ): Result<TokenStatusListResponse, ValidateTokenStatusListError> = coroutineBinding {
        val jwt = runSuspendCatching {
            Jwt(statusListJwt)
        }.mapError { throwable ->
            throwable.toValidateTokenStatusListError("ValidateTokenStatusList jwt parsing error")
        }.bind()

        validateJwt(jwt).mapError(ValidateJwtError::toValidateTokenStatusListError).bind()

        val keyId = jwt.keyId ?: Err(CredentialStatusError.createMissingKeyIdError()).bind()
        val did = didResolverHelper.getDidStringFromAbsoluteKeyId(keyId)
            .mapError { throwable ->
                throwable.toValidateTokenStatusListError("ValidateTokenStatusList error")
            }.bind()

        when {
            jwt.type != SUPPORTED_STATUS_TYPE -> Err(CredentialStatusError.createInvalidTypeError()).bind()
            jwt.issuedAt == null -> Err(CredentialStatusError.createMissingIssuedAtError()).bind()
            jwt.subject != subject -> Err(CredentialStatusError.createSubjectMismatchError()).bind()
            getActorEnvironment(did) == ActorEnvironment.EXTERNAL -> Err(CredentialStatusError.createUnknownRegistryError()).bind()
            credentialIssuer != did -> Err(CredentialStatusError.createIssuerMismatchError()).bind()
        }

        parseResponse(jwt.payloadString).bind()
    }

    private fun parseResponse(payload: String) = safeJson.safeDecodeStringTo<TokenStatusListResponse>(string = payload)
        .mapError(JsonParsingError::toValidateTokenStatusListError)

    companion object {
        private const val SUPPORTED_STATUS_TYPE = "statuslist+jwt"
    }
}
