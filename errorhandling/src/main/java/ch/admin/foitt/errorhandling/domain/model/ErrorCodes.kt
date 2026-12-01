@file:Suppress("TooManyFunctions")

package ch.admin.foitt.errorhandling.domain.model

@JvmInline
value class ErrorCode(val value: String) {
    override fun toString(): String = value
}

/**
 * General ErrorCode Format: $PREFIX$CATEGORY-$RANDOM
 * PREFIX: 2-4 uppercase characters indicating the feature (e.g., "CO" for CredentialOffer).
 * CATEGORY: A 3-digit number where the hundreds digit encodes the error type:
 * 0xx: General / Catch-all
 * 1xx: Lifecycle / Setup
 * 2xx: Connection / Network
 * 3xx: Parsing / Deserialization
 * 4xx: Validation / Business Logic
 * 5xx: Internal

 * Example: "CO201-8343"
 */
object ErrorCodes {
    object Keystore {
        private const val PREFIX = "KS" // keystore

        /** IV was provided, but the key configuration does not allow it */
        fun ivNotAllowedError() = createErrorCode(prefix = PREFIX, category = "400")

        /** General keystore error */
        fun generalKeystoreError() = createErrorCode(prefix = PREFIX, category = "500")

        /** Key invalidated -> biometrics changed on the device */
        fun invalidatedKeyError() = createErrorCode(prefix = PREFIX, category = "501")

        /** Key can not be used for encryption */
        fun invalidKeyError() = createErrorCode(prefix = PREFIX, category = "502")
    }

    object Passphrase {
        private const val PREFIX = "PA" // passphrase

        /** General passphrase error */
        fun generalPassphraseError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Crypto {
        private const val PREFIX = "CR" // crypto

        /** General crypto error */
        fun generalCryptoError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Database {
        private const val PREFIX = "DB" // database

        /** Entered passphrase is incorrect */
        fun wrongPassphraseError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Change passphrase could not re-key the DB */
        fun reKeyError() = createErrorCode(prefix = PREFIX, category = "401")

        /** When trying to open the DB, it is already in the open state */
        fun alreadyOpenError() = createErrorCode(prefix = PREFIX, category = "402")

        /** DB could not be created */
        fun setupFailedError() = createErrorCode(prefix = PREFIX, category = "403")

        /** DB passphrase could not be changed because the database is not open */
        fun databaseNotOpenError() = createErrorCode(prefix = PREFIX, category = "404")
    }

    object BiometricAuthentication {
        private const val PREFIX = "BA" // biometric authentication

        /** Biometrics are unavailable */
        fun biometricsUnavailableError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Biometrics authentication general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")

        /** User canceled biometrics prompt or timeout */
        fun promptCancelledError() = createErrorCode(prefix = PREFIX, category = "501")

        /** Biometrics are (temporarily) locked due to too many attempts */
        fun promptLockedError() = createErrorCode(prefix = PREFIX, category = "502")

        /** Biometrics prompt failure */
        fun promptFailureError() = createErrorCode(prefix = PREFIX, category = "503")
    }

    object Biometrics {
        private const val PREFIX = "BI" // biometrics

        /** Biometrics general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "501")
    }

    object KeyBinding {
        private const val PREFIX = "KB" // key binding

        /** Software key not found (missing public and/or private key) */
        fun softwareKeyNotFoundError() = createErrorCode(prefix = PREFIX, category = "500")

        /** Key binding general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "501")
    }

    object HolderBinding {
        private const val PREFIX = "HB" // holder binding

        /** Issuer metadata 'proof_signing_alg_values_supported' does not contain a supported algorithm */
        fun unsupportedCryptographicSuiteError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Holder binding general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object DPoPKeyPair {
        private const val PREFIX = "DP" // dpop key pair

        /** DPoP general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDPresentationRequest {
        private const val PREFIX = "OPR" // oid presentation request

        /** Presentation network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Presentation can not be declined because of missing response url */
        fun missingResponseUrlError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Presentation request does not contain a DCQL query */
        fun missingDcqlQueryIdError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Authorization request uses an unsupported response mode */
        fun unsupportedResponseModeError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Authorization request client metadata response encryption does not contain a supported public key JWK */
        fun missingEncryptionJwkError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Authorization request client metadata contains no supported encryption value */
        fun unsupportedResponseEncryptionError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Credential has no cnf jwk for the key binding */
        fun missingCnfJwkError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Credential format cannot be presented */
        fun unsupportedCredentialFormatError() = createErrorCode(prefix = PREFIX, category = "406")

        /** Presentation general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object CredentialOffer {
        private const val PREFIX = "CO" // credential offer

        /** Offer general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDCredentialOffer {
        private const val PREFIX = "OCO" // oid credential offer

        /** Credential offer network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Signed metadata jwt can not be parsed */
        fun invalidSignedMetadataError() = createErrorCode(prefix = PREFIX, category = "300")

        /** Signed metadata has an invalid content type */
        fun invalidSignedMetadataContentTypeError() = createErrorCode(prefix = PREFIX, category = "301")

        /** Missing deferred credential endpoint */
        fun missingDeferredCredentialEndpointError() = createErrorCode(prefix = PREFIX, category = "302")

        /** Invalid credential offer (reason is a non-spec error code in access token / fetch credential / fetch deferred credential) */
        fun invalidCredentialOfferError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Grant type is not supported */
        fun unsupportedGrantTypeError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Proof type is not supported */
        fun unsupportedProofTypeError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Credential configuration cryptographicBindingMethodsSupported contains no supported value */
        fun unsupportedCryptographicSuiteError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Unsupported credential format */
        fun unsupportedCredentialFormatError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Access token response invalid_request */
        fun invalidRequestError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Access token response invalid_grant */
        fun invalidGrantError() = createErrorCode(prefix = PREFIX, category = "406")

        /** Access token response invalid_client */
        fun invalidClientError() = createErrorCode(prefix = PREFIX, category = "407")

        /** Access token response unauthorized_client */
        fun unauthorizedClientError() = createErrorCode(prefix = PREFIX, category = "408")

        /** Access token response unauthorized_grant_type */
        fun unauthorizedGrantTypeError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Response invalid_dpop_proof (Access token / fetch credential / fetch deferred credential) */
        fun invalidDPoPProofError() = createErrorCode(prefix = PREFIX, category = "410")

        /** Response use_dpop_nonce (Access token / fetch credential / fetch deferred credential) */
        fun useDPoPNonceError() = createErrorCode(prefix = PREFIX, category = "411")

        /** Fetch (deferred) credential response invalid_request */
        fun invalidRequestBearerTokenError() = createErrorCode(prefix = PREFIX, category = "412")

        /** Fetch (deferred) credential response invalid_token */
        fun invalidTokenError() = createErrorCode(prefix = PREFIX, category = "413")

        /** Fetch (deferred) credential response insufficient_scope */
        fun insufficientScopeError() = createErrorCode(prefix = PREFIX, category = "414")

        /** Fetch (deferred) credential response invalid_credential_request */
        fun invalidCredentialRequestError() = createErrorCode(prefix = PREFIX, category = "415")

        /** Fetch (deferred) credential response unknown_credential_configuration */
        fun unknownCredentialConfigurationError() = createErrorCode(prefix = PREFIX, category = "416")

        /** Fetch (deferred) credential response unknown_credential_identifier */
        fun unknownCredentialIdentifierError() = createErrorCode(prefix = PREFIX, category = "417")

        /** Fetch (deferred) credential response invalid_proof */
        fun invalidProofError() = createErrorCode(prefix = PREFIX, category = "418")

        /** Fetch (deferred) credential response invalid_nonce */
        fun invalidNonceError() = createErrorCode(prefix = PREFIX, category = "419")

        /** Fetch (deferred) credential response invalid_encryption_parameters */
        fun invalidEncryptionParametersError() = createErrorCode(prefix = PREFIX, category = "420")

        /** Fetch (deferred) credential response credential_request_denied */
        fun credentialRequestDeniedError() = createErrorCode(prefix = PREFIX, category = "421")

        /** Fetch deferred credential response invalid_transaction_id */
        fun invalidTransactionIdError() = createErrorCode(prefix = PREFIX, category = "422")

        /** The credential_issuer in the metadata does not match the issuer endpoint */
        fun credentialIssuerMismatchError() = createErrorCode(prefix = PREFIX, category = "423")

        /** Signed issuer metadata JWT uses an unsupported signing algorithm */
        fun unsupportedMetadataAlgorithmError() = createErrorCode(prefix = PREFIX, category = "424")

        /** Signed issuer metadata JWT has an unsupported type */
        fun unsupportedMetadataTypeError() = createErrorCode(prefix = PREFIX, category = "425")

        /** Signed issuer metadata JWT has missing iat claim */
        fun missingMetadataIssuedAtError() = createErrorCode(prefix = PREFIX, category = "426")

        /** Signed issuer metadata JWT has missing sub claim */
        fun missingMetadataSubjectError() = createErrorCode(prefix = PREFIX, category = "427")

        /** The sub of the signed issuer metadata JWT does not match the credential issuer */
        fun metadataSubjectMismatchError() = createErrorCode(prefix = PREFIX, category = "428")

        /** Credential endpoint returned an unexpected HTTP status */
        fun unexpectedCredentialResponseStatusError() = createErrorCode(prefix = PREFIX, category = "429")

        /** Verifiable credential response does not contain credentials */
        fun noCredentialsFoundError() = createErrorCode(prefix = PREFIX, category = "430")

        /** Issuer metadata credential request encryption does not contain a JWK algorithm */
        fun missingPublicKeyAlgorithmError() = createErrorCode(prefix = PREFIX, category = "431")

        /** Issuer metadata enc_values_supported does not contain a supported algorithm */
        fun unsupportedRequestEncryptionError() = createErrorCode(prefix = PREFIX, category = "432")

        /** Credential offer configuration ids does not contain credential configuration id */
        fun credentialConfigIdMismatchError() = createErrorCode(prefix = PREFIX, category = "433")

        /** Signed issuer metadata is missing kid */
        fun missingMetadataKeyIdError() = createErrorCode(prefix = PREFIX, category = "434")

        /** Access token response invalid_tx_code (wrong transaction code) */
        fun invalidTxCodeError() = createErrorCode(prefix = PREFIX, category = "435")

        /** Credential offer general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDJson {
        private const val PREFIX = "OJS" // oid json

        /** Json parsing general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDSafeGet {
        private const val PREFIX = "OSG" // oid safe get

        /** SafeGetUrl general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDJwk {
        private const val PREFIX = "OJK" // oid jwk

        /** JWK creation missing public key */
        fun unsupportedCryptographicSuiteError() = createErrorCode(prefix = PREFIX, category = "400")

        /** JWK creation general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDJwt {
        private const val PREFIX = "OJW" // oid jwt

        /** The JWT is not yet valid (nbf is in the future) */
        fun notYetValidError() = createErrorCode(prefix = PREFIX, category = "400")

        /** The JWT is expired (exp is in the past) */
        fun expiredError() = createErrorCode(prefix = PREFIX, category = "401")

        /** The JWT is issued in the future (iat is in the future) */
        fun issuedInFutureError() = createErrorCode(prefix = PREFIX, category = "402")

        /** The JWT has no kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "403")

        /** The JWT has an invalid kid claim (not parsable to did string) */
        fun invalidDidError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Did document is deactivated */
        fun didDocumentDeactivatedError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Public key is invalid */
        fun invalidPublicKeyError() = createErrorCode(prefix = PREFIX, category = "406")

        /** JWT signature is invalid */
        fun invalidSignatureError() = createErrorCode(prefix = PREFIX, category = "407")

        /** JWT general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDJwe {
        private const val PREFIX = "OJE" // oid jwe

        /** JWE decryption unsupported header */
        fun unsupportedHeaderError() = createErrorCode(prefix = PREFIX, category = "400")

        /** JWE decryption payload is too large */
        fun payloadSizeExceededError() = createErrorCode(prefix = PREFIX, category = "401")

        /** JWE general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDDid {
        private const val PREFIX = "ODI" // oid did resolution

        /** DID resolution network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** DID resolution validation error */
        fun validationError() = createErrorCode(prefix = PREFIX, category = "400")

        /** DID general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDKeyPair {
        private const val PREFIX = "OKP" // oid key pair

        /** Hardware key pair not found */
        fun notFoundError() = createErrorCode(prefix = PREFIX, category = "100")

        /** Key pair general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")

        /** Hardware key pair deletion failed */
        fun deleteFailedError() = createErrorCode(prefix = PREFIX, category = "501")
    }

    object OIDTypeMetadata {
        private const val PREFIX = "OTM" // oid type metadata

        /** Type metadata network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Type metadata vct does not match credential vct */
        fun invalidDataError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Type metadata general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDVcSchema {
        private const val PREFIX = "OVS" // oid vc schema

        /** VC schema network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** VC schema general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object OIDVcSdJwt {
        private const val PREFIX = "OVC" // oid vc sd-jwt

        /** Request object JWT is missing the jwt header */
        fun missingAttestationJwtError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Verifier attestation JWT has no sub claim */
        fun missingAttestationSubjectError() = createErrorCode(prefix = PREFIX, category = "401")

        /** The attestation sub claim does not match the client_id */
        fun attestationSubjectMismatchError() = createErrorCode(prefix = PREFIX, category = "402")

        /** The attestation JWT is not valid */
        fun invalidAttestationValidityError() = createErrorCode(prefix = PREFIX, category = "403")

        /** The attestation JWT has an unsupported type */
        fun invalidAttestationTypeError() = createErrorCode(prefix = PREFIX, category = "404")

        /** The verifier attestation JWT has no cnf JWK */
        fun missingConfirmationKeyError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Request object contains an invalid DID */
        fun invalidRequestObjectError() = createErrorCode(prefix = PREFIX, category = "406")

        /** VCSD-JWT is invalid */
        fun invalidVcSdJwtError() = createErrorCode(prefix = PREFIX, category = "407")

        /** Attestation did is not trusted */
        fun unverifiedVerifierError() = createErrorCode(prefix = PREFIX, category = "408")

        /** Credentials in batch are not consistent */
        fun batchConsistencyError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Request object JWT is missing kid */
        fun missingRequestObjectKeyIdError() = createErrorCode(prefix = PREFIX, category = "410")

        /** VCSD-JWT general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object SRI {
        private const val PREFIX = "SRI" // sub resource integrity

        /** Integrity is malformed */
        fun malformedIntegrityError() = createErrorCode(prefix = PREFIX, category = "300")

        /** Integrity algorithm is not supported */
        fun unsupportedAlgorithmError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Integrity hashes do not match */
        fun validationError() = createErrorCode(prefix = PREFIX, category = "401")
    }

    object Credential {
        private const val PREFIX = "CRD" // credential

        /** Issuer credential info is invalid */
        fun invalidIssuerCredentialInfoError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Batch size is missing or invalid */
        fun invalidBatchSizeError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Credential configuration id does not match the deferred credential's selected configuration id */
        fun issuerCredentialConfigurationIdMismatchError() = createErrorCode(prefix = PREFIX, category = "402")

        /** DID is not in a swiyu registry */
        fun unknownRegistryError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Credential issuer DID does not match metadata DID */
        fun unverifiedIssuerError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Missing refresh token */
        fun missingRefreshTokenError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Credential response contains no credentials */
        fun missingPayloadError() = createErrorCode(prefix = PREFIX, category = "406")

        /** Unsupported credential format */
        fun unsupportedCredentialFormatError() = createErrorCode(prefix = PREFIX, category = "407")

        /** No credential matches credential configurations */
        fun unsupportedCredentialIdentifierError() = createErrorCode(prefix = PREFIX, category = "408")

        /** Transaction ids do not match */
        fun transactionIdMismatchError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Response encryption has an unsupported algorithm */
        fun unsupportedResponseEncryptionAlgorithmError() = createErrorCode(prefix = PREFIX, category = "410")

        /** Response encryption does not support any of the enc values */
        fun unsupportedResponseEncryptionEncError() = createErrorCode(prefix = PREFIX, category = "411")

        /** Response encryption has an unsupported zip value */
        fun unsupportedResponseEncryptionZipError() = createErrorCode(prefix = PREFIX, category = "412")

        /** Request encryption key has an unsupported curve */
        fun unsupportedRequestEncryptionCurveError() = createErrorCode(prefix = PREFIX, category = "413")

        /** Request encryption key has an unsupported algorithm */
        fun unsupportedRequestEncryptionAlgorithmError() = createErrorCode(prefix = PREFIX, category = "414")

        /** Request encryption does not support any of the enc values */
        fun unsupportedRequestEncryptionEncError() = createErrorCode(prefix = PREFIX, category = "415")

        /** Request encryption has an unsupported zip value */
        fun unsupportedRequestEncryptionZipError() = createErrorCode(prefix = PREFIX, category = "416")

        /** Credential general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object CredentialRefresh {
        private const val PREFIX = "CRF" // credential refresh

        /** Credential refresh general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object CredentialDetail {
        private const val PREFIX = "CD" // credential detail

        /** Credential detail general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object CredentialPresentation {
        private const val PREFIX = "CP" // credential presentation

        /** Presentation request uri has invalid prefix */
        fun invalidUriError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Presentation request has no response_uri */
        fun missingResponseUriError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Presentation request JWT uses an unsupported signing algorithm */
        fun unsupportedAlgorithmError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Presentation request JWT has no kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Presentation request JWT is not valid or expired */
        fun invalidJwtValidityError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Presentation request JWT has an unsupported aud */
        fun invalidAudienceError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Presentation request JWT has an unsupported type */
        fun invalidJwtTypeError() = createErrorCode(prefix = PREFIX, category = "406")

        /** Authorization request client_id is invalid */
        fun invalidClientIdentifierError() = createErrorCode(prefix = PREFIX, category = "407")

        /** Authorization request is invalid */
        fun invalidAuthorizationRequestError() = createErrorCode(prefix = PREFIX, category = "408")

        /** Authorization request transaction data is missing */
        fun invalidTransactionDataError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Proximity presentation request has no origin */
        fun missingOriginError() = createErrorCode(prefix = PREFIX, category = "410")

        /** Proximity presentation request has no expected_origins */
        fun missingExpectedOriginsError() = createErrorCode(prefix = PREFIX, category = "411")

        /** The origin is not part of the expected_origins */
        fun untrustedOriginError() = createErrorCode(prefix = PREFIX, category = "412")

        /** Authorization request issuer DID is not in swiyu registry */
        fun unknownRegistryError() = createErrorCode(prefix = PREFIX, category = "413")

        /** Presentation request has no dcql_query */
        fun missingDcqlQueryError() = createErrorCode(prefix = PREFIX, category = "414")

        /** Presentation request has dcql_query and vqps */
        fun verifiedAndUnverifiedDcqlQueryError() = createErrorCode(prefix = PREFIX, category = "415")

        /** The dcql query requests empty claims */
        fun emptyClaimsError() = createErrorCode(prefix = PREFIX, category = "416")

        /** Presentation request is missing state */
        fun missingStateError() = createErrorCode(prefix = PREFIX, category = "417")

        /** Presentation request is missing verification query public statement (vqps) jwt */
        fun missingVqPsError() = createErrorCode(prefix = PREFIX, category = "418")

        /** VqPS Scope does not match authorization request scope */
        fun scopeMismatchError() = createErrorCode(prefix = PREFIX, category = "419")

        /** No compatible credential found in the wallet for this request */
        fun noCompatibleCredentialError() = createErrorCode(prefix = PREFIX, category = "420")

        /** Wallet does not contain any credential */
        fun emptyWalletError() = createErrorCode(prefix = PREFIX, category = "421")

        /** Presentation request is missing identity trust statement (idTS) jwt */
        fun missingIdTSError() = createErrorCode(prefix = PREFIX, category = "422")

        /** Presentation request general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Proximity {
        private const val PREFIX = "PX" // proximity

        /** Bluetooth unavailable */
        fun bluetoothUnavailableError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Bluetooth connection failed */
        fun connectionFailedError() = createErrorCode(prefix = PREFIX, category = "201")

        /** Bluetooth peripheral disconnected */
        fun peripheralDisconnectedError() = createErrorCode(prefix = PREFIX, category = "202")

        /** Bluetooth missing connected peripheral */
        fun missingConnectedPeripheralError() = createErrorCode(prefix = PREFIX, category = "203")

        /** Bluetooth service discovery failed */
        fun serviceDiscoveryFailedError() = createErrorCode(prefix = PREFIX, category = "204")

        /** Bluetooth characteristics discovery failed */
        fun characteristicDiscoveryFailedError() = createErrorCode(prefix = PREFIX, category = "205")

        /** Bluetooth characteristics not found */
        fun characteristicNotFoundError() = createErrorCode(prefix = PREFIX, category = "206")

        /** Bluetooth characteristics value update failed */
        fun characteristicValueUpdateFailedError() = createErrorCode(prefix = PREFIX, category = "207")

        /** Bluetooth descriptor not found */
        fun descriptorNotFoundError() = createErrorCode(prefix = PREFIX, category = "208")

        /** Bluetooth descriptor write failed */
        fun descriptorWriteFailedError() = createErrorCode(prefix = PREFIX, category = "209")

        /** Bluetooth invalid data */
        fun invalidDataError() = createErrorCode(prefix = PREFIX, category = "300")

        /** Bluetooth invalid state */
        fun invalidStateError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Bluetooth unexpected state */
        fun unexpectedStateError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Proximity general error */
        fun unknownError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Invitation {
        private const val PREFIX = "INV" // invitation

        /** Credential offer deserialization failed */
        fun deserializationError() = createErrorCode(prefix = PREFIX, category = "300")

        /** Credential offer configuration ids is empty */
        fun noCredentialsFoundError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Credential offer grant type is missing */
        fun unsupportedGrantTypeError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Invalid invitation uri */
        fun invalidUriError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Unknown invitation schema */
        fun unknownSchemaError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Presentation request uri is missing client_id */
        fun missingClientIdError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Presentation request uri has an invalid scheme */
        fun invalidPresentationSchemeError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Invitation general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object QrScanner {
        private const val PREFIX = "QR" // qr scanner

        /** Qr scanner general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object ActivityList {
        private const val PREFIX = "AL" // activity list

        /** Activity list general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object NonCompliance {
        private const val PREFIX = "NC" // non-compliance

        /** Non-compliance general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Backup {
        private const val PREFIX = "BU" // backup

        /** Recovery key confirmation input does not match recovery key */
        fun recoveryKeyMismatchError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Backup general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object PushNotification {
        private const val PREFIX = "PN" // push notification

        /** Push notification network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Bad request response from push service */
        fun invalidFormatError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Push service did not accept client attestation */
        fun invalidClientAttestationError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Push notification general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Ssi {
        private const val PREFIX = "SSI" // ssi

        /** SSI general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object ActorMetaData {
        private const val PREFIX = "AM" // actor metadata

        /** No issuer credential info found */
        fun issuerCredentialConfigurationMissingError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Actor metadata general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Attestation {
        private const val PREFIX = "AT" // app, key, client attestation

        /** Attestation network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Attestation timeout error */
        fun socketTimeoutError() = createErrorCode(prefix = PREFIX, category = "201")

        /** The attestation service is temporarily deactivated (HTTP 418) */
        fun serviceDeactivatedError() = createErrorCode(prefix = PREFIX, category = "202")

        /** The attestation service is unavailable (HTTP 503) */
        fun serviceUnavailableError() = createErrorCode(prefix = PREFIX, category = "203")

        /** The attestation JWT could not be parsed */
        fun invalidJwtError() = createErrorCode(prefix = PREFIX, category = "400")

        /** The attestation JWT is missing kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "401")

        /** The kid of the attestation JWT is not valid */
        fun invalidKeyIdError() = createErrorCode(prefix = PREFIX, category = "402")

        /** The attestation is signed by a not trusted did */
        fun untrustedDidError() = createErrorCode(prefix = PREFIX, category = "403")

        /** The attestation JWT has an unsupported type */
        fun unsupportedTypeError() = createErrorCode(prefix = PREFIX, category = "404")

        /** The attestation JWT uses an unsupported signing algorithm */
        fun unsupportedAlgorithmError() = createErrorCode(prefix = PREFIX, category = "405")

        /** The attestation JWT is missing iat */
        fun missingIssuedAtError() = createErrorCode(prefix = PREFIX, category = "406")

        /** The attestation JWT is missing exp */
        fun missingExpirationError() = createErrorCode(prefix = PREFIX, category = "407")

        /** The client attestation JWT is missing nbf */
        fun missingNotBeforeError() = createErrorCode(prefix = PREFIX, category = "408")

        /** The wallet name of client attestation is not matching */
        fun invalidWalletNameError() = createErrorCode(prefix = PREFIX, category = "409")

        /** The client attestation is missing cnf jwk */
        fun missingConfirmationKeyError() = createErrorCode(prefix = PREFIX, category = "410")

        /** The key attestation is missing attested key */
        fun missingAttestedKeyError() = createErrorCode(prefix = PREFIX, category = "411")

        /** The attested key is not a valid JWK */
        fun invalidAttestedJwkError() = createErrorCode(prefix = PREFIX, category = "412")

        /** The attested key is not the same as the original */
        fun attestedKeyMismatchError() = createErrorCode(prefix = PREFIX, category = "413")

        /** The client attestation subject key is not matching */
        fun subjectKeyMismatchError() = createErrorCode(prefix = PREFIX, category = "414")

        /** The key attestation is missing key storage */
        fun missingKeyStorageError() = createErrorCode(prefix = PREFIX, category = "415")

        /** The key attestation has an unsupported key storage */
        fun unsupportedKeyStorageError() = createErrorCode(prefix = PREFIX, category = "416")

        /** The batch key size is not matching */
        fun batchSizeMismatchError() = createErrorCode(prefix = PREFIX, category = "417")

        /** The batch key attestation ids are not matching */
        fun batchIdMismatchError() = createErrorCode(prefix = PREFIX, category = "418")

        /** The key attestation has an invalid key storage value */
        fun invalidKeyStorageError() = createErrorCode(prefix = PREFIX, category = "419")

        /** Attestation general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object CredentialStatus {
        private const val PREFIX = "CS" // credential status

        /** Credential status network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Credential status list is not in swiyu registries */
        fun unknownRegistryError() = createErrorCode(prefix = PREFIX, category = "400")

        /** The token status list JWT is missing kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "401")

        /** The token status list JWT has an unsupported type */
        fun invalidTypeError() = createErrorCode(prefix = PREFIX, category = "402")

        /** The token status list JWT is missing iat claim */
        fun missingIssuedAtError() = createErrorCode(prefix = PREFIX, category = "403")

        /** The token status list JWT subject does not match the status list uri */
        fun subjectMismatchError() = createErrorCode(prefix = PREFIX, category = "404")

        /** The token status list jwt issuer does not match the credential issuer did */
        fun issuerMismatchError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Credential status general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object ImageValidation {
        private const val PREFIX = "IV" // image validation

        /** Image mimetype is not supported or is missing magic number */
        fun unsupportedImageFormatError() = createErrorCode(prefix = PREFIX, category = "400")
    }

    object Json {
        private const val PREFIX = "JS" // json

        /** Json general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object JsonSchema {
        private const val PREFIX = "JSC" // json schema

        /** VC schema contains regular expressions */
        fun containsRegularExpressionError() = createErrorCode(prefix = PREFIX, category = "400")

        /** VC schema could not be fetched or applied */
        fun validationError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Credential data does not match the VC schema */
        fun dataDoesNotMatchSchemaError() = createErrorCode(prefix = PREFIX, category = "402")
    }

    object KeyPair {
        private const val PREFIX = "KP" // key pair

        /** Unsupported key storage security level */
        fun unsupportedKeyStorageSecurityLevelError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Device is not capable of defined key storage level */
        fun incompatibleDeviceKeyStorageError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Key pair general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object MatchKeyBinding {
        private const val PREFIX = "MKB" // match key binding

        /** No matching key binding available */
        fun noMatchingKeyBindingError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Match key binding general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Oca {
        private const val PREFIX = "OCA" // overlays capture architecture

        /** OCA network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** OCA bundle is an invalid json object (capture_bases) */
        fun invalidJsonObjectError() = createErrorCode(prefix = PREFIX, category = "300")

        /** OCA uri has invalid schema */
        fun invalidUriError() = createErrorCode(prefix = PREFIX, category = "400")

        /** OCA has invalid root capture base (0 or multiple, must be 1) */
        fun invalidRootCaptureBaseError() = createErrorCode(prefix = PREFIX, category = "401")

        /** OCA capture bases contain invalid references */
        fun invalidCaptureBaseReferenceAttributeError() = createErrorCode(prefix = PREFIX, category = "402")

        /** OCA overlays contain invalid references */
        fun invalidOverlayCaptureBaseDigestError() = createErrorCode(prefix = PREFIX, category = "403")

        /** OCA overlays contain invalid language code */
        fun invalidOverlayLanguageCodeError() = createErrorCode(prefix = PREFIX, category = "404")

        /** OCA data source overlay contains invalid claims path pointer */
        fun invalidDataSourceOverlayError() = createErrorCode(prefix = PREFIX, category = "405")

        /** OCA branding overlay contains invalid uri */
        fun invalidBrandingOverlayError() = createErrorCode(prefix = PREFIX, category = "406")

        /** OCA entry overlay is invalid */
        fun invalidEntryOverlayError() = createErrorCode(prefix = PREFIX, category = "407")

        /** Trying to fetch vc metadata for unsupported credential format */
        fun unsupportedCredentialFormatError() = createErrorCode(prefix = PREFIX, category = "408")

        /** The OCA bundle is missing digest */
        fun missingDigestKeyError() = createErrorCode(prefix = PREFIX, category = "409")

        /** The OCA bundle digest uses an unknown algorithm */
        fun unknownDigestAlgorithmError() = createErrorCode(prefix = PREFIX, category = "410")

        /** The OCA bundle CESR hash validation fails, because digests do not match */
        fun digestMismatchError() = createErrorCode(prefix = PREFIX, category = "411")

        /** The OCA object json canonicalization for CESR failed */
        fun canonicalizationError() = createErrorCode(prefix = PREFIX, category = "412")

        /** The OCA object digest computation failed */
        fun digestComputationError() = createErrorCode(prefix = PREFIX, category = "413")

        /** VC schema contains vct#integrity, but the vct is not a url */
        fun integrityWithoutVctUrlError() = createErrorCode(prefix = PREFIX, category = "414")

        /** OCA general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object PayloadEncryption {
        private const val PREFIX = "PE" // payload encryption

        /** No value provided in credential_response_encrypion.enc_values_supported is supported */
        fun unsupportedEncryptionError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Payload encryption general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object TrustRegistry {
        private const val PREFIX = "TR" // trust registry

        /** Could not get base domain from trust registry mapping for DID url */
        fun noTrustRegistryMappingError() = createErrorCode(prefix = PREFIX, category = "400")

        /** DID is not in swiyu registries */
        fun unknownRegistryError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Trust statement is missing profile_version */
        fun missingProfileVersionError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Trust statement profile_version has an invalid prefix */
        fun invalidProfileVersionPrefixError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Trust statement is missing jti */
        fun missingJtiError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Trust statement jti is not UUID v4 */
        fun invalidJtiError() = createErrorCode(prefix = PREFIX, category = "405")

        /** Trust statement is missing iat */
        fun missingIssuedAtError() = createErrorCode(prefix = PREFIX, category = "406")

        /** Trust statement is missing exp */
        fun missingExpirationError() = createErrorCode(prefix = PREFIX, category = "407")

        /** Trust statement uses an unsupported signing algorithm */
        fun unsupportedAlgorithmError() = createErrorCode(prefix = PREFIX, category = "408")

        /** The issuer is not authorized to issue this vct */
        fun vctMismatchError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Trust statement is missing type */
        fun missingTypeError() = createErrorCode(prefix = PREFIX, category = "410")

        /** Trust statement type does not match the expected trust statement type */
        fun invalidTypeError() = createErrorCode(prefix = PREFIX, category = "411")

        /** Trust statement is missing sub */
        fun missingSubjectError() = createErrorCode(prefix = PREFIX, category = "412")

        /** Trust statement sub does not match the did */
        fun subjectMismatchError() = createErrorCode(prefix = PREFIX, category = "413")

        /** Trust statement is missing kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "414")

        /** Trust statement is missing status */
        fun missingStatusError() = createErrorCode(prefix = PREFIX, category = "415")

        /** Trust statement status is not valid */
        fun statusNotValidError() = createErrorCode(prefix = PREFIX, category = "416")

        /** Protected issuance authorization trust statement is missing can_issue */
        fun missingCanIssueError() = createErrorCode(prefix = PREFIX, category = "417")

        /** Protected issuance trust list statement is missing vct_values */
        fun missingVctValuesError() = createErrorCode(prefix = PREFIX, category = "418")

        /** Verification authorization trust statement is missing authorized_fields */
        fun missingAuthorizedFieldsError() = createErrorCode(prefix = PREFIX, category = "419")

        /** Verification authorization trust statement is missing */
        fun missingVerificationAuthorizationTrustStatementError() = createErrorCode(prefix = PREFIX, category = "420")

        /** Requested protected claim is missing trust statement */
        fun unauthorizedProtectedClaimsError() = createErrorCode(prefix = PREFIX, category = "421")

        /** Non-compliance trust list statement is missing non_compliant_actors */
        fun missingNonCompliantActorsError() = createErrorCode(prefix = PREFIX, category = "422")

        /** Non-compliant actor entry is missing reason */
        fun missingNonComplianceReasonError() = createErrorCode(prefix = PREFIX, category = "423")

        /** Non-compliant actor reason is invalid */
        fun invalidNonComplianceReasonError() = createErrorCode(prefix = PREFIX, category = "424")

        /** Non-compliant actor is missing actor */
        fun missingNonCompliantActorError() = createErrorCode(prefix = PREFIX, category = "425")

        /** Verification query public statement is missing request claim */
        fun missingVqPsRequestClaimError() = createErrorCode(prefix = PREFIX, category = "426")

        /** Verification query public statement request type is not DCQL */
        fun unsupportedVqPsRequestTypeError() = createErrorCode(prefix = PREFIX, category = "427")

        /** Issuance is protected, but piaTS is missing */
        fun missingPiaTSError() = createErrorCode(prefix = PREFIX, category = "428")

        /** Trust registry general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object VersionEnforcement {
        private const val PREFIX = "VE" // version enforcement

        /** Version enforcement network error */
        fun networkError() = createErrorCode(prefix = PREFIX, category = "200")

        /** Version enforcement response is missing detached-jws header */
        fun missingDetachedJwsError() = createErrorCode(prefix = PREFIX, category = "400")

        /** Version enforcement JWS is not a detached JWS */
        fun jwsNotDetachedError() = createErrorCode(prefix = PREFIX, category = "401")

        /** Version enforcement JWS is not valid */
        fun invalidJwsError() = createErrorCode(prefix = PREFIX, category = "402")

        /** Version enforcement JWS header b64 is not false */
        fun invalidB64HeaderError() = createErrorCode(prefix = PREFIX, category = "403")

        /** Version enforcement JWS crit header does not contain b64 */
        fun missingB64CritHeaderError() = createErrorCode(prefix = PREFIX, category = "404")

        /** Version enforcement JWS uses an unsupported signing algorithm */
        fun unsupportedAlgorithmError() = createErrorCode(prefix = PREFIX, category = "405")

        /** The version enforcement JWS header is missing kid */
        fun missingKeyIdError() = createErrorCode(prefix = PREFIX, category = "406")

        /** The kid of the version enforcement JWS is not a valid kid */
        fun invalidKeyIdError() = createErrorCode(prefix = PREFIX, category = "407")

        /** The version enforcement JWS is signed by an untrusted did */
        fun untrustedDidError() = createErrorCode(prefix = PREFIX, category = "408")

        /** No swiss profile found in version enforcement */
        fun noSwissProfileInfoError() = createErrorCode(prefix = PREFIX, category = "409")

        /** Version enforcement general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object HashContent {
        private const val PREFIX = "HC" // Hash Content

        /** Hash content general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    object Announcement {
        private const val PREFIX = "AN" // announcement

        /** Announcement general error */
        fun generalError() = createErrorCode(prefix = PREFIX, category = "500")
    }

    private fun createErrorCode(prefix: String, category: String): ErrorCode {
        // append 4-digit random number every time an ErrorCode is created
        return ErrorCode("${prefix}$category-${(1000..9999).random()}")
    }
}
