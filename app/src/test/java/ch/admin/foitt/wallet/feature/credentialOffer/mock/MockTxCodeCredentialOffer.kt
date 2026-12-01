package ch.admin.foitt.wallet.feature.credentialOffer.mock

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.Grant
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.PreAuthorizedContent
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCode
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCodeInputMode
import java.net.URI

object MockTxCodeCredentialOffer {
    fun credentialOffer(txCode: TxCode?) = CredentialOffer(
        credentialIssuer = URI.create("https://issuer.example.com").toURL(),
        credentialConfigurationIds = listOf("credentialConfigurationId"),
        grants = Grant(preAuthorizedCode = PreAuthorizedContent(preAuthorizedCode = "preAuthorizedCode", txCode = txCode)),
    )

    val numericTxCode = TxCode(length = 6, inputMode = TxCodeInputMode.NUMERIC)
}
