package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase

import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.GetSwissProfileError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import com.github.michaelbull.result.Result

fun interface GetSwissProfile {
    suspend operator fun invoke(profileVersion: String?): Result<SwissProfile?, GetSwissProfileError>
}
