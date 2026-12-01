package ch.admin.foitt.wallet.feature.credentialOffer.presentation

sealed interface CredentialOfferTxCodeUiState {
    data object Initial : CredentialOfferTxCodeUiState
    data object Loading : CredentialOfferTxCodeUiState
    data object InvalidCode : CredentialOfferTxCodeUiState
}
