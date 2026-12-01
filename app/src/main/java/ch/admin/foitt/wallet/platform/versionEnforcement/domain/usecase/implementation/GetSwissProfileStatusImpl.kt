package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfileStatus
import com.github.michaelbull.result.get
import javax.inject.Inject

class GetSwissProfileStatusImpl @Inject constructor(
    private val getSwissProfile: GetSwissProfile,
) : GetSwissProfileStatus {
    override suspend fun invoke(profileVersion: String?): SwissProfile.Status? = getSwissProfile(profileVersion).get()?.status
}
