package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model

sealed interface EIdUnsupportedDeviceReason {
    object NoGyroscope : EIdUnsupportedDeviceReason
    object NoNFC : EIdUnsupportedDeviceReason
}
