package ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.anycredential.Validity
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialFormat
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientIdentifier
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.RequestObject
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.RequestObjectVerificationOutcome
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.getVerificationTrustStatementJwt
import ch.admin.foitt.openid4vc.domain.usecase.VerifyRequestObjectSignature
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CredentialPresentationError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.PresentationRequestWithRaw
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ValidatePresentationRequestError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.VerificationProcessType
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.toValidatePresentationRequestError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.ValidatePresentationRequest
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.ValidateVerificationQueryPublicStatement
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.jsonPrimitive
import uniffi.kapun_dcql_rust.DcqlQuery
import javax.inject.Inject

class ValidatePresentationRequestImpl @Inject constructor(
    private val safeJson: SafeJson,
    private val environmentSetupRepository: EnvironmentSetupRepository,
    private val validateIdentityTrustStatement: ValidateIdentityTrustStatement,
    private val verifyRequestObjectSignature: VerifyRequestObjectSignature,
    private val getActorEnvironment: GetActorEnvironment,
    private val validateVqPs: ValidateVerificationQueryPublicStatement,
) : ValidatePresentationRequest {
    override suspend fun invoke(
        verificationProcessType: VerificationProcessType,
        requestObject: RequestObject
    ): Result<PresentationRequestWithRaw, ValidatePresentationRequestError> = coroutineBinding {
        val request = validateAuthorizationRequest(verificationProcessType, requestObject).bind()
        val verificationOutcome = verifyRequestObjectSignature(
            requestObject = requestObject,
            trustedAttestationDids = environmentSetupRepository.attestationsServiceTrustedDids,
        ).mapError { error ->
            error.toValidatePresentationRequestError(request.responseUri, request.state)
        }.bind()

        when (verificationOutcome) {
            RequestObjectVerificationOutcome.DID_PATH -> validateIdentityTrust(request).bind()
            RequestObjectVerificationOutcome.ATTESTATION_TRUSTED -> {}
        }

        PresentationRequestWithRaw(
            authorizationRequest = request,
            rawPresentationRequest = requestObject.jwt.rawJwt,
            verificationProcessType = verificationProcessType,
            dcqlQuery = request.getDcqlQuery().bind(),
            hasVerifiedQuery = verificationOutcome == RequestObjectVerificationOutcome.ATTESTATION_TRUSTED ||
                request.scope != null &&
                request.getVerificationTrustStatementJwt(VerificationQueryPublicStatement.TYPE) != null,
        )
    }

    private suspend fun validateAuthorizationRequest(
        verificationProcessType: VerificationProcessType,
        requestObject: RequestObject
    ): Result<AuthorizationRequest, ValidatePresentationRequestError> = coroutineBinding {
        val jwt = requestObject.jwt
        val authorizationRequest = safeJson.safeDecodeElementTo<AuthorizationRequest>(jwt.payloadJson)
            .mapError(JsonParsingError::toValidatePresentationRequestError)
            .bind()

        val responseUri = if (verificationProcessType == VerificationProcessType.NETWORK) {
            authorizationRequest.responseUri ?: Err(CredentialPresentationError.createMissingResponseUriError()).bind()
        } else {
            null
        }
        validateJwtClaims(jwt, verificationProcessType, responseUri).bind()
        validateRequestParameters(
            jwt = jwt,
            authorizationRequest = authorizationRequest,
            requestObject = requestObject,
            verificationProcessType = verificationProcessType,
            responseUri = responseUri,
        ).bind()
        if (authorizationRequest.transactionData != null) {
            Err(
                CredentialPresentationError.createInvalidTransactionDataError(
                    responseUri = responseUri,
                    state = authorizationRequest.state,
                )
            ).bind<Unit>()
        }

        if (verificationProcessType == VerificationProcessType.PROXIMITY) {
            validateOrigin(
                origin = requestObject.origin,
                expectedOrigins = authorizationRequest.expectedOrigins,
                state = authorizationRequest.state,
            ).bind()
        }

        if (authorizationRequest.clientIdentifier.clientIdPrefix == ClientIdentifier.ClientIdPrefix.DecentralizedIdentifier) {
            val verifierEnvironment = getActorEnvironment(authorizationRequest.clientIdentifier.clientId)
            if (verifierEnvironment == ActorEnvironment.EXTERNAL) {
                Err(
                    CredentialPresentationError.createUnknownRegistryError(
                        responseUri = responseUri,
                        state = authorizationRequest.state,
                    )
                ).bind()
            }
        }

        authorizationRequest
    }

    private fun validateJwtClaims(
        jwt: Jwt,
        verificationProcessType: VerificationProcessType,
        responseUri: String?,
    ): Result<Unit, ValidatePresentationRequestError> = binding {
        when {
            jwt.algorithm != SignatureAlgorithm.ES256.stdName ->
                Err(CredentialPresentationError.createUnsupportedAlgorithmError(responseUri = responseUri, state = null)).bind()
            verificationProcessType == VerificationProcessType.NETWORK && jwt.keyId == null ->
                Err(CredentialPresentationError.createMissingKeyIdError(responseUri = responseUri, state = null)).bind()
            jwt.jwtValidity != Validity.Valid ->
                Err(CredentialPresentationError.createInvalidJwtValidityError(responseUri = responseUri, state = null)).bind()
        }
        // aud is currently optional due to expand phase
        runSuspendCatching {
            val aud = jwt.payloadJson[CLAIM_AUDIENCE]?.jsonPrimitive?.content
            if (aud != null) {
                check(aud == "https://self-issued.me/v2" || aud == jwt.iss) { "neither static nor dynamic discovery is used" }
            }
        }.mapError { throwable ->
            CredentialPresentationError.createInvalidAudienceError(responseUri = responseUri, state = null, throwable = throwable)
        }.bind()
    }

    private fun validateRequestParameters(
        jwt: Jwt,
        authorizationRequest: AuthorizationRequest,
        requestObject: RequestObject,
        verificationProcessType: VerificationProcessType,
        responseUri: String?,
    ): Result<Unit, ValidatePresentationRequestError> = binding {
        val state = authorizationRequest.state
        when {
            jwt.type != JWT_HEADER_TYP ->
                Err(CredentialPresentationError.createInvalidJwtTypeError(responseUri = responseUri, state = state)).bind()
            !authorizationRequest.clientIdentifier.isValid(requestObject, verificationProcessType) ->
                Err(CredentialPresentationError.createInvalidClientIdentifierError(responseUri = responseUri, state = state)).bind()
            !authorizationRequest.isValid() ->
                Err(CredentialPresentationError.createInvalidAuthorizationRequestError(responseUri = responseUri, state = state)).bind()
        }
    }

    private fun validateOrigin(
        origin: String?,
        expectedOrigins: List<String>?,
        state: String?,
    ): Result<Unit, ValidatePresentationRequestError> = binding {
        val actualOrigin = origin ?: Err(CredentialPresentationError.createMissingOriginError(responseUri = null, state = state)).bind()
        val allowedOrigins = expectedOrigins
            ?: Err(CredentialPresentationError.createMissingExpectedOriginsError(responseUri = null, state = state)).bind()
        if (actualOrigin !in allowedOrigins) {
            Err(CredentialPresentationError.createUntrustedOriginError(responseUri = null, state = state)).bind()
        }
    }

    private fun ClientIdentifier.isValid(requestObject: RequestObject, verificationProcessType: VerificationProcessType) =
        hasSameClientId(requestObject.clientId) && prefixMatchesType(verificationProcessType)

    private fun ClientIdentifier.prefixMatchesType(type: VerificationProcessType) =
        when (type) {
            VerificationProcessType.NETWORK -> clientIdPrefix == ClientIdentifier.ClientIdPrefix.DecentralizedIdentifier
            VerificationProcessType.PROXIMITY -> clientIdPrefix == ClientIdentifier.ClientIdPrefix.VerifierAttestationJwt
        }

    private fun AuthorizationRequest.isValid() =
        responseType == VP_TOKEN &&
            responseMode in SUPPORTED_RESPONSE_MODES &&
            (responseMode != DIRECT_POST_JWT || !clientMetaData?.jwks?.keys.isNullOrEmpty())

    private suspend fun validateIdentityTrust(
        request: AuthorizationRequest
    ): Result<IdentityV2TrustStatement?, ValidatePresentationRequestError> = coroutineBinding {
        val identityV2Jwt = request.getVerificationTrustStatementJwt(IdentityV2TrustStatement.TYPE)
            ?: Err(CredentialPresentationError.createMissingIdTSError(responseUri = request.responseUri, state = request.state)).bind()
        validateIdentityTrustStatement(
            trustStatement = identityV2Jwt,
            actorDid = request.clientIdentifier.clientId,
        ).mapError { error ->
            error.toValidatePresentationRequestError(request.responseUri, request.state)
        }.bind()
    }

    private suspend fun AuthorizationRequest.getDcqlQuery(): Result<DcqlQuery, ValidatePresentationRequestError> = coroutineBinding {
        val dcqlQuery = dcqlQuery
        val query = when {
            scope != null && dcqlQuery != null ->
                Err(CredentialPresentationError.createVerifiedAndUnverifiedDcqlQueryError(responseUri = responseUri, state = state)).bind()
            scope != null -> parseQueryFromVqPS(clientIdentifier.clientId).bind()
            dcqlQuery != null -> dcqlQuery
            else -> Err(CredentialPresentationError.createMissingDcqlQueryError(responseUri = responseUri, state = state)).bind()
        }
        if (query.hasEmptyClaims()) {
            Err(CredentialPresentationError.createEmptyClaimsError(responseUri = responseUri, state = state)).bind()
        }
        if (query.requestsCredentialWithoutHolderBinding() && state == null) {
            Err(CredentialPresentationError.createMissingStateError(responseUri = responseUri, state = null)).bind()
        }
        query
    }

    private suspend fun AuthorizationRequest.parseQueryFromVqPS(
        actorDid: String,
    ): Result<DcqlQuery, ValidatePresentationRequestError> = coroutineBinding {
        val vqPSJwt = getVerificationTrustStatementJwt(VerificationQueryPublicStatement.TYPE)
            ?: Err(CredentialPresentationError.createMissingVqPsError(responseUri = responseUri, state = state)).bind()
        val vqPS = validateVqPs(
            jwt = vqPSJwt,
            actorDid = actorDid,
        ).mapError { it.toValidatePresentationRequestError(responseUri, state) }.bind()
        if (vqPS.request.scope != scope) {
            Err(CredentialPresentationError.createScopeMismatchError(responseUri = responseUri, state = state)).bind()
        }
        vqPS.request.query
    }

    private fun DcqlQuery.hasEmptyClaims() = credentials?.any {
        (it.format == CredentialFormat.VC_SD_JWT.format || it.format == CredentialFormat.DC_SD_JWT.format) &&
            it.claims?.isEmpty() == true
    } ?: false

    // State field must be provided if no holder binding is requested (field is optional and defaults to true)
    // see https://openid.net/specs/openid-4-verifiable-presentations-1_0.html#section-5.3
    private fun DcqlQuery.requestsCredentialWithoutHolderBinding() = credentials?.any {
        it.requireCryptographicHolderBinding == false
    } ?: true

    private fun ClientIdentifier.hasSameClientId(
        clientId: String?
    ) = clientId == null || clientId.removePrefix(ClientIdentifier.ClientIdPrefix.DecentralizedIdentifier.value + ":") == this.clientId

    private companion object {
        const val JWT_HEADER_TYP = "oauth-authz-req+jwt"
        const val VP_TOKEN = "vp_token"
        const val DIRECT_POST_JWT = "direct_post.jwt"
        const val DC_API_JWT = "dc_api.jwt"
        const val DC_API = "dc_api"
        val SUPPORTED_RESPONSE_MODES = listOf(DIRECT_POST_JWT, DC_API_JWT, DC_API)
        const val CLAIM_AUDIENCE = "aud"
    }
}
