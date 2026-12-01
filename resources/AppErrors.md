# Android Error Codes

| Error code | Description |
|---|---|
| AL-500 | Activity list general error |
| AM-500 | Actor metadata general error |
| AN-500 | Announcement general error |
| AT-200 | Attestation network error |
| AT-201 | Attestation timeout error |
| AT-202 | The attestation service is temporarily deactivated (HTTP 418) |
| AT-203 | The attestation service is unavailable (HTTP 503) |
| AT-400 | The attestation JWT could not be parsed |
| AT-401 | The attestation JWT is missing kid |
| AT-402 | The kid of the attestation JWT is not valid |
| AT-403 | The attestation is signed by a not trusted did |
| AT-404 | The attestation JWT has an unsupported type |
| AT-405 | The attestation JWT uses an unsupported signing algorithm |
| AT-406 | The attestation JWT is missing iat |
| AT-407 | The attestation JWT is missing exp |
| AT-408 | The client attestation JWT is missing nbf |
| AT-409 | The wallet name of client attestation is not matching |
| AT-410 | The client attestation is missing cnf jwk |
| AT-411 | The key attestation is missing attested key |
| AT-412 | The attested key is not a valid JWK |
| AT-413 | The attested key is not the same as the original |
| AT-414 | The client attestation subject key is not matching |
| AT-415 | The key attestation is missing key storage |
| AT-416 | The key attestation has an unsupported key storage |
| AT-417 | The batch key size is not matching |
| AT-418 | The batch key attestation ids are not matching |
| AT-419 | The key attestation has an invalid key storage value |
| AT-500 | Attestation general error |
| BA-400 | Biometrics are unavailable |
| BA-500 | Biometrics authentication general error |
| BA-501 | User canceled biometrics prompt or timeout |
| BA-502 | Biometrics are (temporarily) locked due to too many attempts |
| BA-503 | Biometrics prompt failure |
| BI-501 | Biometrics general error |
| BU-400 | Recovery key confirmation input does not match recovery key |
| BU-500 | Backup general error |
| CD-500 | Credential detail general error |
| CO-500 | Offer general error |
| CP-400 | Presentation request uri has invalid prefix |
| CP-401 | Presentation request has no response_uri |
| CP-402 | Presentation request JWT uses an unsupported signing algorithm |
| CP-403 | Presentation request JWT has no kid |
| CP-404 | Presentation request JWT is not valid or expired |
| CP-405 | Presentation request JWT has an unsupported aud |
| CP-406 | Presentation request JWT has an unsupported type |
| CP-407 | Authorization request client_id is invalid |
| CP-408 | Authorization request is invalid |
| CP-409 | Authorization request transaction data is missing |
| CP-410 | Proximity presentation request has no origin |
| CP-411 | Proximity presentation request has no expected_origins |
| CP-412 | The origin is not part of the expected_origins |
| CP-413 | Authorization request issuer DID is not in swiyu registry |
| CP-414 | Presentation request has no dcql_query |
| CP-415 | The dcql query requests empty claims |
| CP-416 | Presentation request is missing state |
| CP-417 | Presentation request is missing vqps |
| CP-418 | VqPS Scope does not match authorization request scope |
| CP-419 | No compatible credential found in the wallet for this request |
| CP-420 | Wallet does not contain any credential |
| CP-421 | Presentation request has dcql_query and vqps |
| CP-500 | Presentation request general error |
| CR-500 | General crypto error |
| CRD-400 | Issuer credential info is invalid |
| CRD-401 | Batch size is missing or invalid |
| CRD-402 | Credential configuration id does not match the deferred credential's selected configuration id |
| CRD-403 | DID is not in a swiyu registry |
| CRD-404 | Credential issuer DID does not match metadata DID |
| CRD-405 | Missing refresh token |
| CRD-406 | Credential response contains no credentials |
| CRD-407 | Unsupported credential format |
| CRD-408 | No credential matches credential configurations |
| CRD-409 | Transaction ids do not match |
| CRD-410 | Response encryption has an unsupported algorithm |
| CRD-411 | Response encryption does not support any of the enc values |
| CRD-412 | Response encryption has an unsupported zip value |
| CRD-413 | Request encryption key has an unsupported curve |
| CRD-414 | Request encryption key has an unsupported algorithm |
| CRD-415 | Request encryption does not support any of the enc values |
| CRD-416 | Request encryption has an unsupported zip value |
| CRD-500 | Credential general error |
| CRF-500 | Credential refresh general error |
| CS-200 | Credential status network error |
| CS-400 | Credential status list is not in swiyu registries |
| CS-401 | The token status list JWT is missing kid |
| CS-402 | The token status list JWT has an unsupported type |
| CS-403 | The token status list JWT is missing iat claim |
| CS-404 | The token status list JWT subject does not match the status list uri |
| CS-405 | The token status list jwt issuer does not match the credential issuer did |
| CS-500 | Credential status general error |
| DB-400 | Entered passphrase is incorrect |
| DB-401 | Change passphrase could not re-key the DB |
| DB-402 | When trying to open the DB, it is already in the open state |
| DB-403 | DB could not be created |
| DB-404 | DB passphrase could not be changed because the database is not open |
| DP-500 | DPoP general error |
| HB-401 | Issuer metadata 'proof_signing_alg_values_supported' does not contain a supported algorithm |
| HB-500 | Holder binding general error |
| HC-500 | Hash content general error |
| INV-300 | Credential offer deserialization failed |
| INV-400 | Credential offer configuration ids is empty |
| INV-401 | Credential offer grant type is missing |
| INV-402 | Invalid invitation uri |
| INV-403 | Unknown invitation schema |
| INV-404 | Presentation request uri is missing client_id |
| INV-405 | Presentation request uri has an invalid scheme |
| INV-500 | Invitation general error |
| IV-400 | Image mimetype is not supported or is missing magic number |
| JS-500 | Json general error |
| JSC-400 | VC schema contains regular expressions |
| JSC-401 | VC schema could not be fetched or applied |
| JSC-402 | Credential data does not match the VC schema |
| KB-500 | Software key not found (missing public and/or private key) |
| KB-501 | Key binding general error |
| KP-400 | Unsupported key storage security level |
| KP-401 | Device is not capable of defined key storage level |
| KP-500 | Key pair general error |
| KS-400 | IV was provided, but the key configuration does not allow it |
| KS-500 | General keystore error |
| KS-501 | Key invalidated -> biometrics changed on the device |
| KS-502 | Key can not be used for encryption |
| MKB-400 | No matching key binding available |
| MKB-500 | Match key binding general error |
| NC-500 | Non-compliance general error |
| OCA-200 | OCA network error |
| OCA-300 | OCA bundle is an invalid json object (capture_bases) |
| OCA-400 | OCA uri has invalid schema |
| OCA-401 | OCA has invalid root capture base (0 or multiple, must be 1) |
| OCA-402 | OCA capture bases contain invalid references |
| OCA-403 | OCA overlays contain invalid references |
| OCA-404 | OCA overlays contain invalid language code |
| OCA-405 | OCA data source overlay contains invalid claims path pointer |
| OCA-406 | OCA branding overlay contains invalid uri |
| OCA-407 | OCA entry overlay is invalid |
| OCA-408 | Trying to fetch vc metadata for unsupported credential format |
| OCA-409 | The OCA bundle is missing digest |
| OCA-410 | The OCA bundle digest uses an unknown algorithm |
| OCA-411 | The OCA bundle CESR hash validation fails, because digests do not match |
| OCA-412 | The OCA object json canonicalization for CESR failed |
| OCA-413 | The OCA object digest computation failed |
| OCA-414 | VC schema contains vct#integrity, but the vct is not a url |
| OCA-500 | OCA general error |
| OCO-200 | Credential offer network error |
| OCO-300 | Signed metadata jwt can not be parsed |
| OCO-301 | Signed metadata has an invalid content type |
| OCO-302 | Missing deferred credential endpoint |
| OCO-400 | Invalid credential offer (reason is a non-spec error code in access token / fetch credential / fetch deferred credential) |
| OCO-401 | Grant type is not supported |
| OCO-402 | Proof type is not supported |
| OCO-403 | Credential configuration cryptographicBindingMethodsSupported contains no supported value |
| OCO-404 | Unsupported credential format |
| OCO-405 | Access token response invalid_request |
| OCO-406 | Access token response invalid_grant |
| OCO-407 | Access token response invalid_client |
| OCO-408 | Access token response unauthorized_client |
| OCO-409 | Access token response unauthorized_grant_type |
| OCO-410 | Response invalid_dpop_proof (Access token / fetch credential / fetch deferred credential) |
| OCO-411 | Response use_dpop_nonce (Access token / fetch credential / fetch deferred credential) |
| OCO-412 | Fetch (deferred) credential response invalid_request |
| OCO-413 | Fetch (deferred) credential response invalid_token |
| OCO-414 | Fetch (deferred) credential response insufficient_scope |
| OCO-415 | Fetch (deferred) credential response invalid_credential_request |
| OCO-416 | Fetch (deferred) credential response unknown_credential_configuration |
| OCO-417 | Fetch (deferred) credential response unknown_credential_identifier |
| OCO-418 | Fetch (deferred) credential response invalid_proof |
| OCO-419 | Fetch (deferred) credential response invalid_nonce |
| OCO-420 | Fetch (deferred) credential response invalid_encryption_parameters |
| OCO-421 | Fetch (deferred) credential response credential_request_denied |
| OCO-422 | Fetch deferred credential response invalid_transaction_id |
| OCO-423 | The credential_issuer in the metadata does not match the issuer endpoint |
| OCO-424 | Signed issuer metadata JWT uses an unsupported signing algorithm |
| OCO-425 | Signed issuer metadata JWT has an unsupported type |
| OCO-426 | Signed issuer metadata JWT has missing iat claim |
| OCO-427 | Signed issuer metadata JWT has missing sub claim |
| OCO-428 | The sub of the signed issuer metadata JWT does not match the credential issuer |
| OCO-429 | Credential endpoint returned an unexpected HTTP status |
| OCO-430 | Verifiable credential response does not contain credentials |
| OCO-431 | Issuer metadata credential request encryption does not contain a JWK algorithm |
| OCO-432 | Issuer metadata enc_values_supported does not contain a supported algorithm |
| OCO-433 | Credential offer configuration ids does not contain credential configuration id |
| OCO-434 | Signed issuer metadata is missing kid |
| OCO-500 | Credential offer general error |
| ODI-200 | DID resolution network error |
| ODI-400 | DID resolution validation error |
| ODI-500 | DID general error |
| OJE-400 | JWE decryption unsupported header |
| OJE-401 | JWE decryption payload is too large |
| OJE-500 | JWE general error |
| OJK-400 | JWK creation missing public key |
| OJK-500 | JWK creation general error |
| OJS-500 | Json parsing general error |
| OJW-400 | The JWT is not yet valid (nbf is in the future) |
| OJW-401 | The JWT is expired (exp is in the past) |
| OJW-402 | The JWT is issued in the future (iat is in the future) |
| OJW-403 | The JWT has no kid |
| OJW-404 | The JWT has an invalid kid claim (not parsable to did string) |
| OJW-405 | Did document is deactivated |
| OJW-406 | Public key is invalid |
| OJW-407 | JWT signature is invalid |
| OJW-500 | JWT general error |
| OKP-100 | Hardware key pair not found |
| OKP-500 | Key pair general error |
| OKP-501 | Hardware key pair deletion failed |
| OPR-200 | Presentation network error |
| OPR-400 | Presentation can not be declined because of missing response url |
| OPR-401 | Presentation request does not contain a DCQL query |
| OPR-402 | Authorization request uses an unsupported response mode |
| OPR-403 | Authorization request client metadata response encryption does not contain a supported public key JWK |
| OPR-404 | Authorization request client metadata contains no supported encryption value |
| OPR-405 | Credential has no cnf jwk for the key binding |
| OPR-406 | Credential format cannot be presented |
| OPR-500 | Presentation general error |
| OSG-500 | SafeGetUrl general error |
| OTM-200 | Type metadata network error |
| OTM-400 | Type metadata vct does not match credential vct |
| OTM-500 | Type metadata general error |
| OVC-400 | Request object JWT is missing the jwt header |
| OVC-401 | Verifier attestation JWT has no sub claim |
| OVC-402 | The attestation sub claim does not match the client_id |
| OVC-403 | The attestation JWT is not valid |
| OVC-404 | The attestation JWT has an unsupported type |
| OVC-405 | The verifier attestation JWT has no cnf JWK |
| OVC-406 | Request object contains an invalid DID |
| OVC-407 | VCSD-JWT is invalid |
| OVC-408 | Attestation did is not trusted |
| OVC-409 | Credentials in batch are not consistent |
| OVC-410 | Request object JWT is missing kid |
| OVC-500 | VCSD-JWT general error |
| OVS-200 | VC schema network error |
| OVS-500 | VC schema general error |
| PA-500 | General passphrase error |
| PE-400 | No value provided in credential_response_encrypion.enc_values_supported is supported |
| PE-500 | Payload encryption general error |
| PN-200 | Push notification network error |
| PN-400 | Bad request response from push service |
| PN-401 | Push service did not accept client attestation |
| PN-500 | Push notification general error |
| PX-200 | Bluetooth unavailable |
| PX-201 | Bluetooth connection failed |
| PX-202 | Bluetooth peripheral disconnected |
| PX-203 | Bluetooth missing connected peripheral |
| PX-204 | Bluetooth service discovery failed |
| PX-205 | Bluetooth characteristics discovery failed |
| PX-206 | Bluetooth characteristics not found |
| PX-207 | Bluetooth characteristics value update failed |
| PX-208 | Bluetooth descriptor not found |
| PX-209 | Bluetooth descriptor write failed |
| PX-300 | Bluetooth invalid data |
| PX-400 | Bluetooth invalid state |
| PX-401 | Bluetooth unexpected state |
| PX-500 | Proximity general error |
| QR-500 | Qr scanner general error |
| SRI-300 | Integrity is malformed |
| SRI-400 | Integrity algorithm is not supported |
| SRI-401 | Integrity hashes do not match |
| SSI-500 | SSI general error |
| TR-400 | Could not get base domain from trust registry mapping for DID url |
| TR-401 | DID is not in swiyu registries |
| TR-402 | 0 or multiple identity trust statements found |
| TR-403 | Trust statement is missing profile_version |
| TR-404 | Trust statement profile_version has an invalid prefix |
| TR-405 | Trust statement is missing jti |
| TR-406 | Trust statement jti is not UUID v4 |
| TR-407 | Trust statement is missing iat |
| TR-408 | Trust statement is missing exp |
| TR-409 | Trust statement uses an unsupported signing algorithm |
| TR-410 | The issuer is not authorized to issue this vct |
| TR-411 | The issuer is not trusted for this VC schema |
| TR-412 | Trust statement is missing type |
| TR-413 | Trust statement type does not match the expected trust statement type |
| TR-414 | Trust statement is missing sub |
| TR-415 | Trust statement sub does not match the did |
| TR-416 | Trust statement is missing kid |
| TR-417 | Trust statement is missing status |
| TR-418 | Trust statement status is not valid |
| TR-419 | Protected issuance authorization trust statement is missing can_issue |
| TR-420 | Protected issuance trust list statement is missing vct_values |
| TR-421 | Verification authorization trust statement is missing authorized_fields |
| TR-422 | Verification authorization trust statement is missing |
| TR-423 | Requested protected claim is missing trust statement |
| TR-424 | Non-compliance trust list statement is missing non_compliant_actors |
| TR-425 | Non-compliant actor entry is missing reason |
| TR-426 | Non-compliant actor reason is invalid |
| TR-427 | Non-compliant actor is missing actor |
| TR-428 | Verification query public statement is missing request claim |
| TR-429 | Verification query public statement request type is not DCQL |
| TR-430 | Trust statement is not signed by a trusted did |
| TR-431 | Trust statement is expired or not valid |
| TR-500 | Trust registry general error |
| VE-200 | Version enforcement network error |
| VE-400 | Version enforcement response is missing detached-jws header |
| VE-401 | Version enforcement JWS is not a detached JWS |
| VE-402 | Version enforcement JWS is not valid |
| VE-403 | Version enforcement JWS header b64 is not false |
| VE-404 | Version enforcement JWS crit header does not contain b64 |
| VE-405 | Version enforcement JWS uses an unsupported signing algorithm |
| VE-406 | The version enforcement JWS header is missing kid |
| VE-407 | The kid of the version enforcement JWS is not a valid kid |
| VE-408 | The version enforcement JWS is signed by an untrusted did |
| VE-409 | No swiss profile found in version enforcement |
| VE-500 | Version enforcement general error |


# Prefixes

| Prefix | Name |
|---|---|
| AD | ACTIVITY_DETAIL |
| AL | ACTIVITY_LIST |
| AN | ANNOUNCEMENT |
| AUWP | AUTHENTICATE_WITH_PASSPHRASE |
| AWP | AUTH_WITH_PASSPHRASE |
| BII | BATCH_ISSUANCE_INFO |
| BL | BIOMETRIC_LOGIN |
| BU | BACKUP |
| CD | CREDENTIAL_DETAIL |
| CNP | CONFIRM_NEW_PASSPHRASE |
| CO | CREDENTIAL_OFFER |
| COL | CREDENTIAL_OFFER_LOADING |
| CRK | CONFIRM_RECOVERY_KEY |
| DCO | DECLINE_CREDENTIAL_OFFER |
| DD | DEFERRED_DETAIL |
| DL | DEEPLINK |
| EA | EID_ATTESTATION |
| EB | ENABLE_BIOMETRICS |
| ECP | ENTER_CURRENT_PASSPHRASE |
| EGV | EID_GUARDIAN_VERIFICATION |
| GE | GENERIC_ERROR |
| HO | HOME |
| IF | INVITATION_FAILURE |
| LO | LOCKOUT |
| MA | MAIN |
| NCF | NON_COMPLIANCE_FORM |
| OCP | ONBOARDING_CONFIRM_PASSPHRASE |
| ORB | ONBOARDING_REGISTER_BIOMETRICS |
| PCL | PRESENTATION_CREDENTIAL_LIST |
| PD | PRESENTATION_DECLINED |
| PL | PASSPHRASE_LOGIN |
| PR | PRESENTATION_REQUEST |
| PS | PRESENTATION_SUCCESS |
| QRG | QR_GENERATOR |
| QRS | QR_SCANNER |
| RK | RECOVERY_KEY |
| UC | UPDATE_CREDENTIAL |
