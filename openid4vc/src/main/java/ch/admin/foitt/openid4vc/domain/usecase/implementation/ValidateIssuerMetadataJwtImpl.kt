package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ValidateIssuerMetadataJwtError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toValidateIssuerMetadataJwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.ValidateIssuerMetadataJwt
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class ValidateIssuerMetadataJwtImpl @Inject constructor(
    private val validateJwt: ValidateJwt,
) : ValidateIssuerMetadataJwt {
    override suspend fun invoke(
        credentialIssuerIdentifier: String,
        jwt: Jwt,
        type: String?
    ): Result<Unit, ValidateIssuerMetadataJwtError> = coroutineBinding {
        validateJwt(jwt).mapError(ValidateJwtError::toValidateIssuerMetadataJwtError).bind()

        when {
            SignatureAlgorithm.fromStdName(jwt.algorithm) == null ->
                Err(CredentialOfferError.createUnsupportedMetadataAlgorithmError(jwt.algorithm)).bind()
            type != null && jwt.type != type -> Err(CredentialOfferError.createUnsupportedMetadataTypeError(jwt.type)).bind()
            jwt.issuedAt == null -> Err(CredentialOfferError.createMissingMetadataIssuedAtError()).bind()
            jwt.subject == null -> Err(CredentialOfferError.createMissingMetadataSubjectError()).bind()
            jwt.subject != credentialIssuerIdentifier -> Err(
                CredentialOfferError.createMetadataSubjectMismatchError(
                    subject = jwt.subject,
                    credentialIssuerIdentifier = credentialIssuerIdentifier,
                )
            ).bind()
        }
    }
}
