package ch.admin.foitt.wallet.platform.nonCompliance.domain.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.EncodeDefault.Mode.NEVER
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NonComplianceRequest(
    @SerialName("type")
    val type: String,

    @EncodeDefault(NEVER)
    @SerialName("description")
    val description: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("email")
    val email: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("language")
    val language: String? = null,

    @SerialName("metadata")
    val metadata: NonComplianceMetadata,

    @EncodeDefault(NEVER)
    @SerialName("context")
    val context: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable(with = NonComplianceMetadataSerializer::class)
data class NonComplianceMetadata(
    @EncodeDefault(NEVER)
    @SerialName("verifier")
    val verifier: NonComplianceVerifierMetadata? = null,

    @EncodeDefault(NEVER)
    @SerialName("issuer")
    val issuer: NonComplianceIssuerMetadata? = null,
)

@Serializable
data class NonComplianceVerifierMetadata(
    @EncodeDefault(NEVER)
    @SerialName("verifier_did")
    val verifierDid: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("verifier_url")
    val verifierUrl: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("presentation_action_created_at")
    val presentationActionCreatedAt: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("presented_credential_issuer_did")
    val presentedCredentialIssuerDid: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("presentation_request_jwt")
    val presentationRequestJwt: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("presentation_request_fields")
    val presentationRequestFields: List<NonComplianceRequestField> = emptyList(),
)

@Serializable
data class NonComplianceIssuerMetadata(
    @EncodeDefault(NEVER)
    @SerialName("issuer_did")
    val issuerDid: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("issuer_url")
    val issuerUrl: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("issuance_created_at")
    val issuanceCreatedAt: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("signed_metadata_jwt")
    val signedMetadataJwt: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("oca_bundle")
    val ocaBundle: String? = null,

    @EncodeDefault(NEVER)
    @SerialName("vc_issued")
    val vcIssued: String? = null,
)

@Serializable
data class NonComplianceRequestField(
    @SerialName("name")
    val name: String,

    @EncodeDefault(NEVER)
    @SerialName("constraint")
    val constraint: String? = null
)
