package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyCredentialResult
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyDeferredCredential
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyVerifiedBatchCredential
import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyVerifiedCredential
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchCredentialByConfigError
import ch.admin.foitt.openid4vc.domain.model.keyBinding.BindingKeyPair
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingType
import ch.admin.foitt.openid4vc.domain.usecase.FetchCredentialByConfig
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.model.toFetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.toUnverifiedIssuerError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleBatchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.usecase.HandleDeferredCredentialResult
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.GenerateDPoPKeyPairError
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.GenerateProofKeyPairError
import ch.admin.foitt.wallet.platform.holderBinding.domain.usecase.GenerateDPoPKeyPair
import ch.admin.foitt.wallet.platform.holderBinding.domain.usecase.GenerateProofKeyPairs
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.model.GetPayloadEncryptionTypeError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.usecase.GetPayloadEncryption
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.DeleteKeyStoreEntry
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.runCatching
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class ExecuteCredentialIssuanceImpl @Inject constructor(
    private val getPayloadEncryption: GetPayloadEncryption,
    private val generateProofKeyPairs: GenerateProofKeyPairs,
    private val generateDPoPKeyPair: GenerateDPoPKeyPair,
    private val fetchCredentialByConfig: FetchCredentialByConfig,
    private val handleCredentialResult: HandleCredentialResult,
    private val handleBatchCredentialResult: HandleBatchCredentialResult,
    private val handleDeferredCredentialResult: HandleDeferredCredentialResult,
    private val getActorEnvironment: GetActorEnvironment,
    private val deleteKeyStoreEntry: DeleteKeyStoreEntry,
) : ExecuteCredentialIssuance {
    override suspend fun invoke(
        preparedIssuance: PreparedIssuance,
        txCode: String?,
    ): Result<FetchCredentialResult, FetchCredentialError> {
        val generatedKeyPairs = mutableListOf<BindingKeyPair>()
        var isResultHandled = false
        return try {
            executeIssuance(
                preparedIssuance = preparedIssuance,
                txCode = txCode,
                generatedKeyPairs = generatedKeyPairs,
                onResultHandled = { isResultHandled = true },
            )
        } catch (e: CancellationException) {
            // Keys of a handled (saved) credential must be kept
            if (!isResultHandled) {
                withContext(NonCancellable) { deleteGeneratedHardwareKeys(generatedKeyPairs) }
            }
            throw e
        }.onErr { deleteGeneratedHardwareKeys(generatedKeyPairs) }
    }

    private suspend fun executeIssuance(
        preparedIssuance: PreparedIssuance,
        txCode: String?,
        generatedKeyPairs: MutableList<BindingKeyPair>,
        onResultHandled: () -> Unit,
    ): Result<FetchCredentialResult, FetchCredentialError> = coroutineBinding {
        val issuerInfo = preparedIssuance.rawAndParsedCredentialInfo.issuerCredentialInfo
        val verifiableCredentialParams = preparedIssuance.verifiableCredentialParams.copy(txCode = txCode)
        val actorDid = preparedIssuance.actorDid

        val payloadEncryption = getPayloadEncryption(
            requestEncryption = issuerInfo.credentialRequestEncryption,
            responseEncryption = issuerInfo.credentialResponseEncryption,
        ).mapError(GetPayloadEncryptionTypeError::toFetchCredentialError)
            .bind()

        val proofKeyPairs = verifiableCredentialParams.proofTypeConfig?.let { proofTypeConfig ->
            generateProofKeyPairs(preparedIssuance.batchSize, proofTypeConfig, actorDid)
                .mapError(GenerateProofKeyPairError::toFetchCredentialError)
                .onOk { generatedKeyPairs += it }
                .bind()
        }

        val dpopKeyPair = generateDPoPKeyPair(verifiableCredentialParams, actorDid)
            .mapError(GenerateDPoPKeyPairError::toFetchCredentialError)
            .onOk { keyPair -> keyPair?.let { generatedKeyPairs += it } }
            .bind()

        val anyCredentialResult = fetchCredentialByConfig(
            verifiableCredentialParams = verifiableCredentialParams,
            bindingKeyPairs = proofKeyPairs,
            payloadEncryption = payloadEncryption,
            dpopKeyPair = dpopKeyPair,
        ).mapError(FetchCredentialByConfigError::toFetchCredentialError).bind()

        validateIssuerDid(anyCredentialResult).bind()

        // Do not start saving after a cancellation
        currentCoroutineContext().ensureActive()

        //  cancellable. Split handleResult into a network and a persistence part after the DB refactoring.
        withContext(NonCancellable) {
            handleResult(
                preparedIssuance = preparedIssuance,
                anyCredentialResult = anyCredentialResult,
            ).onOk { onResultHandled() }
        }.bind()
    }

    /**
     * Reject issuers whose DID is not on the BaseRegistry.
     * For deferred credentials, the DID is not yet available and will be checked in [SaveCredentialFromDeferredImpl].
     */
    private suspend fun validateIssuerDid(anyCredentialResult: AnyCredentialResult): Result<Unit, FetchCredentialError> {
        val issuerDid = when (anyCredentialResult) {
            is AnyVerifiedCredential -> anyCredentialResult.vcSdJwtCredential.issuer
            is AnyVerifiedBatchCredential -> anyCredentialResult.vcSdJwtCredentials.first().issuer
            is AnyDeferredCredential -> null
        }
        if (issuerDid != null && getActorEnvironment(issuerDid) == ActorEnvironment.EXTERNAL) {
            return Err(CredentialError.createUnknownRegistryError())
        }
        return Ok(Unit)
    }

    private suspend fun handleResult(
        preparedIssuance: PreparedIssuance,
        anyCredentialResult: AnyCredentialResult,
    ): Result<FetchCredentialResult, FetchCredentialError> = coroutineBinding {
        val issuerUrl = preparedIssuance.credentialOffer.credentialIssuer
        when (anyCredentialResult) {
            is AnyVerifiedCredential -> {
                compareCredentialAndMetadataDids(
                    credentialDid = anyCredentialResult.vcSdJwtCredential.issuer,
                    metadataDid = preparedIssuance.actorDid,
                ).bind()

                handleCredentialResult(
                    issuerUrl = issuerUrl,
                    anyVerifiedCredential = anyCredentialResult,
                    identityTrustStatement = preparedIssuance.identityTrustStatement,
                    rawAndParsedCredentialInfo = preparedIssuance.rawAndParsedCredentialInfo,
                    credentialConfig = preparedIssuance.credentialConfig,
                ).bind()
            }

            is AnyVerifiedBatchCredential -> {
                compareCredentialAndMetadataDids(
                    credentialDid = anyCredentialResult.vcSdJwtCredentials.first().issuer,
                    metadataDid = preparedIssuance.actorDid,
                ).bind()

                handleBatchCredentialResult(
                    issuerUrl = issuerUrl,
                    batchSize = preparedIssuance.batchSize,
                    anyVerifiedBatchCredential = anyCredentialResult,
                    identityTrustStatement = preparedIssuance.identityTrustStatement,
                    rawAndParsedCredentialInfo = preparedIssuance.rawAndParsedCredentialInfo,
                    credentialConfig = preparedIssuance.credentialConfig,
                ).bind()
            }

            is AnyDeferredCredential -> handleDeferredCredentialResult(
                issuerUrl = issuerUrl,
                deferredCredential = anyCredentialResult,
                rawAndParsedCredentialInfo = preparedIssuance.rawAndParsedCredentialInfo,
                credentialConfig = preparedIssuance.credentialConfig,
            ).bind()
        }
    }

    private fun compareCredentialAndMetadataDids(
        credentialDid: String,
        metadataDid: String
    ): Result<Unit, FetchCredentialError> = runCatching {
        check(credentialDid == metadataDid)
    }.mapError(Throwable::toUnverifiedIssuerError)

    private suspend fun deleteGeneratedHardwareKeys(keyPairs: List<BindingKeyPair>) {
        keyPairs
            .filter { it.keyPair.bindingType == KeyBindingType.HARDWARE }
            .forEach { bindingKeyPair ->
                deleteKeyStoreEntry(bindingKeyPair.keyPair.keyId)
            }
    }
}
