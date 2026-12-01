package ch.admin.foitt.wallet.platform.login.domain.usecase

import ch.admin.foitt.errorhandling.domain.model.AppError
import kotlinx.coroutines.flow.Flow

interface AfterLoginWork {
    operator fun invoke(): Flow<AppError>
}
