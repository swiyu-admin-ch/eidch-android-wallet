package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialRequestEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialResponseEncryption
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.model.payloadEncryption.EncryptionAlgorithm
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.ValidateIssuerCredentialInfoError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ValidateIssuerCredentialInfo
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import javax.inject.Inject

class ValidateIssuerCredentialInfoImpl @Inject constructor() : ValidateIssuerCredentialInfo {
    override fun invoke(issuerCredentialInfo: IssuerCredentialInfo): Result<Unit, ValidateIssuerCredentialInfoError> = binding {
        validateResponseEncryption(
            responseEncryption = issuerCredentialInfo.credentialResponseEncryption,
        ).bind()
        validateRequestEncryption(
            requestEncryption = issuerCredentialInfo.credentialRequestEncryption,
        ).bind()
    }

    private fun validateResponseEncryption(responseEncryption: CredentialResponseEncryption) = when {
        responseEncryption.algValuesSupported.any { it !in supportedAlgorithms } ->
            Err(CredentialError.createUnsupportedResponseEncryptionAlgorithmError())
        responseEncryption.encValuesSupported.none { it in supportedEncryptions } ->
            Err(CredentialError.createUnsupportedResponseEncryptionEncError())
        responseEncryption.zipValuesSupported?.any { it !in supportedZipValues } == true ->
            Err(CredentialError.createUnsupportedResponseEncryptionZipError())
        else -> Ok(Unit)
    }

    private fun validateRequestEncryption(requestEncryption: CredentialRequestEncryption) = when {
        requestEncryption.jwks.keys.any { it.crv !in supportedCurves } ->
            Err(CredentialError.createUnsupportedRequestEncryptionCurveError())
        requestEncryption.jwks.keys.any { it.alg !in supportedAlgorithms } ->
            Err(CredentialError.createUnsupportedRequestEncryptionAlgorithmError())
        requestEncryption.encValuesSupported.none { it in supportedEncryptions } ->
            Err(CredentialError.createUnsupportedRequestEncryptionEncError())
        requestEncryption.zipValuesSupported?.any { it !in supportedZipValues } == true ->
            Err(CredentialError.createUnsupportedRequestEncryptionZipError())
        else -> Ok(Unit)
    }

    private companion object {
        val supportedAlgorithms = listOf("ECDH-ES")
        val supportedEncryptions = listOf(EncryptionAlgorithm.A256GCM.name)
        val supportedZipValues = listOf("DEF")
        val supportedCurves = listOf("P-256")
    }
}
