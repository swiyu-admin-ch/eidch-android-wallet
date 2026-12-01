package ch.admin.foitt.openid4vc.data

import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.di.OpenId4VcModule.Companion.NAMED_DEFAULT_HTTP_CLIENT
import ch.admin.foitt.openid4vc.domain.model.HttpErrorBody
import ch.admin.foitt.openid4vc.domain.model.TokenType
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.DecodeCredentialPayloadError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchAccessTokenError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchDeferredCredentialError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerConfigurationError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerCredentialInfoError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchVerifiableCredentialError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.IssuerNonce
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.NonceResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TokenResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerConfiguration
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerConfigurationResponse
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toDecodeCredentialPayloadError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toFetchDeferredCredentialError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toFetchIssuerConfigurationError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toFetchIssuerCredentialInfoError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toFetchNonceError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toFetchVerifiableCredentialError
import ch.admin.foitt.openid4vc.domain.model.jwe.DecryptJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.JweSizeLimits
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.PayloadEncryption
import ch.admin.foitt.openid4vc.domain.repository.CredentialOfferRepository
import ch.admin.foitt.openid4vc.domain.usecase.jwe.DecryptJWEWithSoftwareKey
import ch.admin.foitt.openid4vc.utils.Constants
import ch.admin.foitt.openid4vc.utils.ContentType.applicationJwt
import ch.admin.foitt.openid4vc.utils.JsonError
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import ch.admin.foitt.openid4vc.utils.SafeJson
import ch.admin.foitt.openid4vc.utils.acceptLanguageHeader
import ch.admin.foitt.openid4vc.utils.authorizationHeader
import ch.admin.foitt.openid4vc.utils.content
import ch.admin.foitt.openid4vc.utils.dpopHeader
import ch.admin.foitt.openid4vc.utils.removeEmptyPathSegments
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.mapBoth
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onOk
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.URLBuilder
import io.ktor.http.content.TextContent
import io.ktor.http.contentType
import io.ktor.http.formUrlEncode
import io.ktor.http.path
import kotlinx.io.IOException
import java.net.URL
import java.security.PrivateKey
import javax.inject.Inject
import javax.inject.Named

internal class CredentialOfferRepositoryImpl @Inject constructor(
    @param:Named(NAMED_DEFAULT_HTTP_CLIENT) private val httpClient: HttpClient,
    private val safeJson: SafeJson,
    private val decryptJWEWithSoftwareKey: DecryptJWEWithSoftwareKey,
) : CredentialOfferRepository {
    private val latestIssuerCredentialInfo: MutableMap<String, RawAndParsedIssuerCredentialInfo> = mutableMapOf()

    override suspend fun fetchRawAndParsedIssuerCredentialInformation(
        issuerEndpoint: URL,
        forceRefresh: Boolean,
    ): Result<RawAndParsedIssuerCredentialInfo, FetchIssuerCredentialInfoError> = coroutineBinding {
        val issuerUrl = issuerEndpoint.toString()
        val cached = latestIssuerCredentialInfo[issuerUrl]

        if (!forceRefresh && cached != null) {
            return@coroutineBinding cached
        }

        fetchRawAndParsedIssuerCredentialInfo(issuerEndpoint)
            .onOk { latestIssuerCredentialInfo[issuerUrl] = it }
            .bind()
    }

    private suspend fun fetchRawAndParsedIssuerCredentialInfo(
        issuerEndpoint: URL,
    ): Result<RawAndParsedIssuerCredentialInfo, FetchIssuerCredentialInfoError> = coroutineBinding {
        val response = fetchIssuerCredentialInfo(issuerEndpoint).bind()
        val jwt = runSuspendCatching { Jwt(response.body()) }
            .mapError { throwable ->
                CredentialOfferError.createInvalidSignedMetadataError(
                    throwable = throwable,
                    details = "issuer credential info jwt parsing failed",
                )
            }
            .bind()
        val info = safeJson.safeDecodeStringTo<IssuerCredentialInfo>(jwt.payloadString)
            .mapError(JsonParsingError::toFetchIssuerCredentialInfoError).bind()
        RawAndParsedIssuerCredentialInfo(
            rawIssuerCredentialInfo = jwt,
            issuerCredentialInfo = info,
        )
    }

    private suspend fun fetchIssuerCredentialInfo(
        issuerEndpoint: URL
    ): Result<HttpResponse, FetchIssuerCredentialInfoError> = coroutineBinding {
        // First prio is OID4VCI/IETF style (f. ex. https://example.com/issuer1 -> https://example.com/.well-known/openid-credential-issuer/issuer1
        runSuspendCatching {
            val builder = URLBuilder(issuerEndpoint.toString())
            builder.path("/.well-known/openid-credential-issuer${issuerEndpoint.path}")

            httpClient.get(builder.buildString().removeEmptyPathSegments()) {
                accept(applicationJwt)
                acceptLanguageHeader()
            }
        }.getOrElse {
            runSuspendCatching {
                // Second prio is OID Connect style (f. ex. https://example.com/issuer1 -> https://example.com/issuer1/.well-known/openid-credential-issuer
                httpClient.get("$issuerEndpoint/.well-known/openid-credential-issuer".removeEmptyPathSegments()) {
                    accept(applicationJwt)
                    acceptLanguageHeader()
                }
            }.mapError { throwable -> throwable.toFetchIssuerCredentialInfoError("fetch issuer credential info failed") }.bind()
        }
    }

    override suspend fun fetchIssuerConfiguration(issuerEndpoint: URL) = coroutineBinding {
        // First prio is OID4VCI/IETF style (f. ex. https://example.com/issuer1 -> https://example.com/.well-known/oauth-authorization-server/issuer1
        val response = runSuspendCatching {
            val builder = URLBuilder(issuerEndpoint.toString())
            builder.path("/.well-known/oauth-authorization-server${issuerEndpoint.path}")

            httpClient.get(builder.buildString().removeEmptyPathSegments()) {
                accept(applicationJwt)
            }
        }.getOrElse {
            runSuspendCatching {
                // Second prio is OID Connect style (f. ex. https://example.com/issuer1 -> https://example.com/issuer1/.well-known/oauth-authorization-server
                httpClient.get("$issuerEndpoint/.well-known/oauth-authorization-server".removeEmptyPathSegments()) {
                    accept(applicationJwt)
                }
            }.mapError(Throwable::toFetchIssuerConfigurationError).bind()
        }

        parseIssuerConfiguration(response).bind()
    }

    private suspend fun parseIssuerConfiguration(
        response: HttpResponse,
    ): Result<IssuerConfigurationResponse, FetchIssuerConfigurationError> = coroutineBinding {
        val rawData = response.body<String>()
        if (response.contentType()?.content == applicationJwt.content) {
            val jwt = runSuspendCatching { Jwt(rawData) }
                .mapError { throwable ->
                    CredentialOfferError.createInvalidSignedMetadataError(
                        throwable = throwable,
                        details = "issuer configuration jwt parsing failed",
                    )
                }.bind()
            val info = parseIssuerConfiguration(jwt.payloadString).bind()
            IssuerConfigurationResponse(jwt, info)
        } else {
            return@coroutineBinding Err(
                CredentialOfferError.createInvalidSignedMetadataContentTypeError()
            ).bind<IssuerConfigurationResponse>()
        }
    }

    private fun parseIssuerConfiguration(rawData: String): Result<IssuerConfiguration, FetchIssuerConfigurationError> {
        return safeJson.safeDecodeStringTo<IssuerConfiguration>(
            rawData
        ).mapError(JsonParsingError::toFetchIssuerConfigurationError)
    }

    override suspend fun fetchNonce(
        nonceEndpoint: URL
    ) = runSuspendCatching<IssuerNonce> {
        val response = httpClient.post(nonceEndpoint)
        val body = response.body<NonceResponse>()
        IssuerNonce(
            cNonce = body.cNonce,
            dpopNonce = response.headers[Constants.DPOP_NONCE_HEADER],
        )
    }.mapError(Throwable::toFetchNonceError)

    override suspend fun fetchAccessToken(
        tokenEndpoint: URL,
        preAuthorizedCode: String,
        dpopProof: String?,
        txCode: String?,
    ) = runSuspendCatching<TokenResponse> {
        val formParameters = Parameters.build {
            append("grant_type", PRE_AUTHORIZED_KEY)
            append("pre-authorized_code", preAuthorizedCode)
            txCode?.let { append("tx_code", it) }
        }.formUrlEncode()

        httpClient.post(tokenEndpoint) {
            header(Constants.SWIYU_API_VERSION_HEADER, Constants.SWIYU_API_VERSION_2)
            dpopProof?.let { dpopHeader(dpopProof) }
            setBody(
                // Using directly FormDataContent automatically adds a charset in the header, which makes the API fails.
                TextContent(formParameters, ContentType.Application.FormUrlEncoded)
            )
        }.body()
    }.mapError { throwable ->
        throwable.toFetchAccessTokenError()
    }

    private suspend fun Throwable.toFetchAccessTokenError(): FetchAccessTokenError = when (this) {
        is ClientRequestException -> {
            when (response.status) {
                HttpStatusCode.BadRequest, HttpStatusCode.Unauthorized -> {
                    val errorBodyString = this.response.bodyAsText()
                    val errorBodyResult = safeJson.safeDecodeStringTo<HttpErrorBody>(errorBodyString)
                    errorBodyResult.mapBoth(
                        success = { errorBody ->
                            handleAccessTokenErrorBody(
                                errorBody = errorBody,
                                dpopNonce = response.headers[Constants.DPOP_NONCE_HEADER],
                            )
                        },
                        failure = { jsonParsingError ->
                            when (jsonParsingError) {
                                is JsonError.General -> jsonParsingError.mapTo(CredentialOfferError::General)
                            }
                        }
                    )
                }

                else -> CredentialOfferError.createGeneralError(this)
            }
        }

        is IOException -> CredentialOfferError.createNetworkInfoError(this)
        else -> CredentialOfferError.createGeneralError(this)
    }

    private fun handleAccessTokenErrorBody(
        errorBody: HttpErrorBody,
        dpopNonce: String?,
    ): FetchAccessTokenError = when (val error = errorBody.error?.lowercase()) {
        // see https://www.rfc-editor.org/rfc/rfc6749.html#section-5.2
        // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-6.3
        "invalid_request" -> CredentialOfferError.createInvalidRequestError()
        "invalid_grant" -> CredentialOfferError.createInvalidGrantError()
        "invalid_tx_code" -> CredentialOfferError.createInvalidTxCodeError()
        "invalid_client" -> CredentialOfferError.createInvalidClientError()
        "unauthorized_client" -> CredentialOfferError.createUnauthorizedClientError()
        "unauthorized_grant_type" -> CredentialOfferError.createUnauthorizedGrantTypeError()
        "use_dpop_nonce" -> CredentialOfferError.createUseDPoPNonceError(dpopNonce)
        "invalid_dpop_proof" -> CredentialOfferError.createInvalidDPoPProofError()
        else -> CredentialOfferError.createInvalidCredentialOfferError(error)
    }

    override suspend fun fetchAccessTokenByRefreshToken(
        tokenEndpoint: URL,
        refreshToken: String,
        dpopProof: String?,
    ) = runSuspendCatching<TokenResponse> {
        val formParameters = Parameters.build {
            append("grant_type", REFRESH_TOKEN_KEY)
            append("refresh_token", refreshToken)
        }.formUrlEncode()

        httpClient.post(tokenEndpoint) {
            header(Constants.SWIYU_API_VERSION_HEADER, Constants.SWIYU_API_VERSION_2)
            dpopProof?.let { dpopHeader(dpopProof) }
            setBody(
                TextContent(formParameters, ContentType.Application.FormUrlEncoded)
            )
        }.body()
    }.mapError { throwable ->
        throwable.toFetchAccessTokenError()
    }

    override suspend fun fetchCredential(
        issuerEndpoint: URL,
        tokenResponse: TokenResponse,
        request: String,
        payloadEncryption: PayloadEncryption,
        dpopProof: String?,
    ): Result<CredentialResponse, FetchVerifiableCredentialError> = coroutineBinding {
        val httpResponse = runSuspendCatching {
            httpClient.post(issuerEndpoint) {
                contentType(applicationJwt)
                authorizationHeader(tokenResponse.tokenType, tokenResponse.accessToken)
                dpopProof?.let { dpopHeader(dpopProof) }
                header(Constants.SWIYU_API_VERSION_HEADER, Constants.SWIYU_API_VERSION_2)
                accept(ContentType.Application.Json) // for error responses
                accept(applicationJwt)
                setBody(request)
            }
        }.mapError { throwable ->
            throwable.toFetchVerifiableCredentialError()
        }.bind()

        decodeCredentialResponse(
            status = httpResponse.status,
            payload = httpResponse.body<String>(),
            keyPair = payloadEncryption.responseEncryptionKeyPair.keyPair.keyPair.private,
        ).mapError(DecodeCredentialPayloadError::toFetchVerifiableCredentialError).bind()
    }

    private suspend fun Throwable.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
        is ClientRequestException -> {
            when (response.status) {
                HttpStatusCode.BadRequest -> {
                    val errorBodyString = this.response.bodyAsText()
                    val errorBodyResult = safeJson.safeDecodeStringTo<HttpErrorBody>(errorBodyString)
                    errorBodyResult.mapBoth(
                        success = { errorBody ->
                            handleVerifiableCredentialErrorBody(
                                errorBody = errorBody,
                                dpopNonce = response.headers[Constants.DPOP_NONCE_HEADER],
                            )
                        },
                        failure = { jsonParsingError ->
                            when (jsonParsingError) {
                                is JsonError.General -> jsonParsingError.mapTo(CredentialOfferError::General)
                            }
                        }
                    )
                }

                else -> CredentialOfferError.createGeneralError(this)
            }
        }

        is IOException -> CredentialOfferError.createNetworkInfoError(this)
        else -> CredentialOfferError.createGeneralError(this)
    }

    private fun handleVerifiableCredentialErrorBody(
        errorBody: HttpErrorBody,
        dpopNonce: String?,
    ): FetchVerifiableCredentialError = when (val error = errorBody.error?.lowercase()) {
        // see https://www.rfc-editor.org/rfc/rfc6750.html#section-3.1
        "invalid_request" -> CredentialOfferError.createInvalidRequestBearerTokenError()
        "invalid_token" -> CredentialOfferError.createInvalidTokenError()
        "insufficient_scope" -> CredentialOfferError.createInsufficientScopeError()
        // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-8.3.1.2
        "invalid_credential_request" -> CredentialOfferError.createInvalidCredentialRequestError()
        "unknown_credential_configuration" -> CredentialOfferError.createUnknownCredentialConfigurationError()
        "unknown_credential_identifier" -> CredentialOfferError.createUnknownCredentialIdentifierError()
        "invalid_proof" -> CredentialOfferError.createInvalidProofError()
        "invalid_nonce" -> CredentialOfferError.createInvalidNonceError()
        "use_dpop_nonce" -> CredentialOfferError.createUseDPoPNonceError(dpopNonce)
        "invalid_dpop_proof" -> CredentialOfferError.createInvalidDPoPProofError()
        "invalid_encryption_parameters" -> CredentialOfferError.createInvalidEncryptionParametersError()
        "credential_request_denied" -> CredentialOfferError.createCredentialRequestDeniedError()
        else -> CredentialOfferError.createInvalidCredentialOfferError(error)
    }

    private fun decodeCredentialResponse(
        status: HttpStatusCode,
        payload: String,
        keyPair: PrivateKey,
    ): Result<CredentialResponse, DecodeCredentialPayloadError> = when (status) {
        HttpStatusCode.OK -> decodeVerifiableCredential(payload = payload, keyPair = keyPair)
        HttpStatusCode.Accepted -> decodeCredentialPayload<CredentialResponse.DeferredCredential>(payload = payload, keyPair = keyPair)
        else -> Err(CredentialOfferError.createUnexpectedCredentialResponseStatusError(status))
    }

    private fun decodeVerifiableCredential(
        payload: String,
        keyPair: PrivateKey,
    ): Result<CredentialResponse, DecodeCredentialPayloadError> = binding {
        val response = decodeCredentialPayload<CredentialResponse.VerifiableCredential>(payload = payload, keyPair = keyPair).bind()
        if (response.credentials.isEmpty()) {
            Err(CredentialOfferError.createNoCredentialsFoundError()).bind()
        }
        response
    }

    private inline fun <reified T> decodeCredentialPayload(
        payload: String,
        keyPair: PrivateKey,
    ): Result<T, DecodeCredentialPayloadError> = binding {
        val jsonObjectString = decryptJWEWithSoftwareKey(
            jweString = payload,
            privateKey = keyPair,
            limits = JweSizeLimits.CREDENTIAL,
        ).mapError(DecryptJWEError::toDecodeCredentialPayloadError).bind()
        safeJson.safeDecodeStringTo<T>(jsonObjectString).mapError(JsonParsingError::toDecodeCredentialPayloadError).bind()
    }

    override suspend fun fetchDeferredCredential(
        issuerEndpoint: String,
        accessToken: String,
        tokenType: TokenType,
        request: String,
        payloadEncryption: PayloadEncryption,
        dpopProof: String?,
    ): Result<CredentialResponse, FetchDeferredCredentialError> = coroutineBinding {
        val httpResponse = runSuspendCatching {
            httpClient.post(issuerEndpoint) {
                contentType(applicationJwt)
                authorizationHeader(tokenType, accessToken)
                dpopProof?.let { dpopHeader(dpopProof) }
                header(Constants.SWIYU_API_VERSION_HEADER, Constants.SWIYU_API_VERSION_2)
                accept(ContentType.Application.Json) // for error responses
                accept(applicationJwt)
                setBody(request)
            }
        }.mapError { throwable ->
            throwable.toFetchDeferredCredentialError()
        }.bind()

        decodeCredentialResponse(
            status = httpResponse.status,
            payload = httpResponse.body<String>(),
            keyPair = payloadEncryption.responseEncryptionKeyPair.keyPair.keyPair.private,
        ).mapError(DecodeCredentialPayloadError::toFetchDeferredCredentialError).bind()
    }

    private suspend fun Throwable.toFetchDeferredCredentialError(): FetchDeferredCredentialError {
        return when (this) {
            is ClientRequestException -> {
                when (response.status) {
                    HttpStatusCode.BadRequest, HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> {
                        val errorBodyString = this.response.bodyAsText()
                        val errorBodyResult = safeJson.safeDecodeStringTo<HttpErrorBody>(errorBodyString)
                        errorBodyResult.mapBoth(
                            success = { errorBody ->
                                handleDeferredCredentialErrorBody(
                                    errorBody = errorBody,
                                    dpopNonce = response.headers[Constants.DPOP_NONCE_HEADER],
                                )
                            },
                            failure = { jsonParsingError ->
                                when (jsonParsingError) {
                                    is JsonError.General -> jsonParsingError.mapTo(CredentialOfferError::General)
                                }
                            }
                        )
                    }

                    else -> CredentialOfferError.createGeneralError(throwable = this, details = "fetch deferred credential failed")
                }
            }

            is IOException -> CredentialOfferError.createNetworkInfoError(this)
            else -> CredentialOfferError.createGeneralError(throwable = this, details = "fetch deferred credential failed")
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun handleDeferredCredentialErrorBody(
        errorBody: HttpErrorBody,
        dpopNonce: String?,
    ): FetchDeferredCredentialError = when (val error = errorBody.error?.lowercase()) {
        // see https://www.rfc-editor.org/rfc/rfc6750.html#section-3.1
        "invalid_request" -> CredentialOfferError.createInvalidRequestBearerTokenError()
        "invalid_token" -> CredentialOfferError.createInvalidTokenError()
        "insufficient_scope" -> CredentialOfferError.createInsufficientScopeError()
        // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-8.3.1.2
        "invalid_credential_request" -> CredentialOfferError.createInvalidCredentialRequestError()
        "unknown_credential_configuration" -> CredentialOfferError.createUnknownCredentialConfigurationError()
        "unknown_credential_identifier" -> CredentialOfferError.createUnknownCredentialIdentifierError()
        "invalid_proof" -> CredentialOfferError.createInvalidProofError()
        "invalid_nonce" -> CredentialOfferError.createInvalidNonceError()
        "use_dpop_nonce" -> CredentialOfferError.createUseDPoPNonceError(dpopNonce)
        "invalid_dpop_proof" -> CredentialOfferError.createInvalidDPoPProofError()
        "invalid_encryption_parameters" -> CredentialOfferError.createInvalidEncryptionParametersError()
        "credential_request_denied" -> CredentialOfferError.createCredentialRequestDeniedError()
        // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-9.3
        "invalid_transaction_id" -> CredentialOfferError.createInvalidTransactionIdError()
        else -> CredentialOfferError.createInvalidCredentialOfferError(error)
    }

    companion object {
        private const val PRE_AUTHORIZED_KEY = "urn:ietf:params:oauth:grant-type:pre-authorized_code"
        private const val REFRESH_TOKEN_KEY = "refresh_token"
    }
}
