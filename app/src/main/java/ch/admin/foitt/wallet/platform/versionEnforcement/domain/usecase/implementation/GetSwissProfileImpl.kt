package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.GetSwissProfileError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetVersionEnforcement
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.get
import javax.inject.Inject

class GetSwissProfileImpl @Inject constructor(
    private val getVersionEnforcement: GetVersionEnforcement,
) : GetSwissProfile {
    override suspend fun invoke(profileVersion: String?): Result<SwissProfile?, GetSwissProfileError> = coroutineBinding {
        val vcProfiles = getVersionEnforcement().get()
            ?.swissProfileLifecycle?.vc
            ?.filter { it.type == SwissProfile.ProfileType.VERIFIABLE_CREDENTIAL }
            .orEmpty()

        if (vcProfiles.isEmpty()) {
            Err(VersionEnforcementError.createNoSwissProfileInfoError()).bind()
        }

        val version = profileVersion
            ?.takeIf { it.startsWith(VC_PROFILE_PREFIX) }
            ?.removePrefix(VC_PROFILE_PREFIX)

        vcProfiles.firstOrNull { it.version == version }
    }

    private companion object {
        const val VC_PROFILE_PREFIX = "swiss-profile-vc:"
    }
}
