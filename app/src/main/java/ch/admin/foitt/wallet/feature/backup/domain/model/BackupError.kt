package ch.admin.foitt.wallet.feature.backup.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo

interface BackupError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        BackupMetadataRepositoryError,
        GetRecoveryKeyError,
        CreateRecoveryKeyError,
        GetOrCreateRecoveryKeyError,
        GetLastBackupError

    companion object {
        fun createGeneralError(throwable: Throwable? = null) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.Backup.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface BackupMetadataRepositoryError : BackupError
sealed interface GetRecoveryKeyError : BackupError
sealed interface CreateRecoveryKeyError : BackupError
sealed interface GetOrCreateRecoveryKeyError : BackupError
sealed interface GetLastBackupError : BackupError

fun Throwable.toBackupMetadataRepositoryError(): BackupMetadataRepositoryError = BackupError.createGeneralError(this)

fun BackupMetadataRepositoryError.toGetRecoveryKeyError(): GetRecoveryKeyError = when (this) {
    is BackupError.General -> mapTo(BackupError::General)
}

fun BackupMetadataRepositoryError.toCreateRecoveryKeyError(): CreateRecoveryKeyError = when (this) {
    is BackupError.General -> mapTo(BackupError::General)
}

fun GetRecoveryKeyError.toGetOrCreateRecoveryKeyError(): GetOrCreateRecoveryKeyError = when (this) {
    is BackupError.General -> mapTo(BackupError::General)
}

fun CreateRecoveryKeyError.toGetOrCreateRecoveryKeyError(): GetOrCreateRecoveryKeyError = when (this) {
    is BackupError.General -> mapTo(BackupError::General)
}

fun BackupMetadataRepositoryError.toGetLastBackupError(): GetLastBackupError = when (this) {
    is BackupError.General -> mapTo(BackupError::General)
}
