package ch.admin.foitt.wallet.feature.qr.presentation.qrscan

sealed interface QrInfoState {
    data object Empty : QrInfoState
    data object Hint : QrInfoState
    data object Loading : QrInfoState
    data class NetworkError(val errorCode: String) : QrInfoState
    data class ExpiredCredentialOffer(val errorCode: String) : QrInfoState
    data class InvalidCredentialOffer(val errorCode: String) : QrInfoState
    data class UnknownIssuer(val errorCode: String) : QrInfoState
    data class UnknownVerifier(val errorCode: String) : QrInfoState
    data class InvalidQr(val errorCode: String) : QrInfoState
    data class UnexpectedError(val errorCode: String?) : QrInfoState
    data class InvalidPresentation(val errorCode: String) : QrInfoState
    data class UnsupportedKeyStorageSecurityLevel(val errorCode: String) : QrInfoState
    data class IncompatibleDeviceKeyStorage(val errorCode: String) : QrInfoState
}
