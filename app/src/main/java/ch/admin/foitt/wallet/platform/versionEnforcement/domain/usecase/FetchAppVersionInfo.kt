package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase

import androidx.annotation.CheckResult
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.AppVersionInfo
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.FetchVersionEnforcementError
import com.github.michaelbull.result.Result

fun interface FetchAppVersionInfo {
    @CheckResult
    suspend operator fun invoke(): Result<AppVersionInfo, FetchVersionEnforcementError>
}
