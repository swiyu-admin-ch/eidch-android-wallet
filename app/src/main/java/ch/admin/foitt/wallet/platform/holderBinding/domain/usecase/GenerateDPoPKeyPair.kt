package ch.admin.foitt.wallet.platform.holderBinding.domain.usecase

import ch.admin.foitt.openid4vc.domain.model.VerifiableCredentialParams
import ch.admin.foitt.openid4vc.domain.model.keyBinding.BindingKeyPair
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.GenerateDPoPKeyPairError
import com.github.michaelbull.result.Result

fun interface GenerateDPoPKeyPair {
    suspend operator fun invoke(
        verifiableCredentialParams: VerifiableCredentialParams,
        actorDid: String,
    ): Result<BindingKeyPair?, GenerateDPoPKeyPairError>
}
