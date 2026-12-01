package ch.admin.foitt.wallet.platform.nonCompliance.domain.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject

object NonComplianceMetadataSerializer : KSerializer<NonComplianceMetadata> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("NonComplianceMetadata")

    override fun serialize(encoder: Encoder, value: NonComplianceMetadata) {
        val jsonEncoder = encoder as JsonEncoder
        val json = jsonEncoder.json

        val mergedJsonObject = buildJsonObject {
            value.verifier?.let { verifier ->
                val verifierJson = json.encodeToJsonElement(NonComplianceVerifierMetadata.serializer(), verifier).jsonObject
                verifierJson.forEach { (key, element) ->
                    put(key, element)
                }
            }
            value.issuer?.let { issuer ->
                val issuerJson = json.encodeToJsonElement(NonComplianceIssuerMetadata.serializer(), issuer).jsonObject
                issuerJson.forEach { (key, element) ->
                    put(key, element)
                }
            }
        }

        jsonEncoder.encodeJsonElement(mergedJsonObject)
    }

    override fun deserialize(decoder: Decoder): NonComplianceMetadata {
        throw UnsupportedOperationException("Deserialization not supported")
    }
}
