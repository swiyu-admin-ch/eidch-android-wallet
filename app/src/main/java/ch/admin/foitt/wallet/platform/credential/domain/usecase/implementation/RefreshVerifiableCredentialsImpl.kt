package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.openid4vc.domain.model.threshold
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetAllAnyCredentialsByCredentialId
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshCredential
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshVerifiableCredentials
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.repository.CredentialRefreshDataRepository
import ch.admin.foitt.wallet.platform.database.domain.model.BatchRefreshDataEntity
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialWithAuthentication
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableProgressionState
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.ssi.domain.repository.BundleItemRepository
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfile
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.mapBoth
import com.github.michaelbull.result.onErr
import timber.log.Timber
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class RefreshVerifiableCredentialsImpl @Inject constructor(
    private val credentialRefreshDataRepository: CredentialRefreshDataRepository,
    private val bundleItemRepository: BundleItemRepository,
    private val getAllAnyCredentialsByCredentialId: GetAllAnyCredentialsByCredentialId,
    private val getSwissProfile: GetSwissProfile,
    private val refreshCredential: RefreshCredential,
    private val environmentSetupRepository: EnvironmentSetupRepository,
) : RefreshVerifiableCredentials {

    override suspend fun invoke(): List<AppError> = buildList {
        val credentials = credentialRefreshDataRepository.getAllCredentialRefreshData()
            .getOrElse { error -> return listOf(error) }

        credentials.forEach { credential ->
            if (canBeRefreshed(credential) && needsRefresh(credential = credential, onError = { error -> add(error) })) {
                val credentialId = credential.credential.id
                Timber.d(message = "Refreshing verifiable credential $credentialId")
                refreshCredential(credentialId).onErr { error -> add(error) }
            }
        }
    }

    private fun canBeRefreshed(credential: VerifiableCredentialWithAuthentication): Boolean =
        credential.verifiableCredential.progressionState == VerifiableProgressionState.ACCEPTED &&
            credential.authentication?.refreshToken != null

    private suspend fun needsRefresh(
        credential: VerifiableCredentialWithAuthentication,
        onError: (AppError) -> Unit,
    ): Boolean {
        if (isBatchBelowThreshold(credentialId = credential.credential.id, batchData = credential.batchData, onError = onError)) {
            return true
        }
        val anyCredential = getAllAnyCredentialsByCredentialId(credential.credential.id)
            .onErr(onError)
            .get()
            ?.firstOrNull()
        // No profile_version or an unknown version is handled like end-of-life
        val swissProfile = getSwissProfile(anyCredential?.profileVersion)
        val status = swissProfile.mapBoth(
            success = { it?.status ?: SwissProfile.Status.END_OF_LIFE },
            failure = { SwissProfile.Status.CURRENT }
        )

        if (!isAllowedToRefresh(credential, status, swissProfile.get()?.renewalAttemptInterval)) {
            return false
        }
        return isSwissProfileOutdated(status) || isNearExpiry(anyCredential?.validUntilInstant)
    }

    private suspend fun isBatchBelowThreshold(
        credentialId: Long,
        batchData: BatchRefreshDataEntity?,
        onError: (AppError) -> Unit,
    ): Boolean {
        if (!environmentSetupRepository.batchIssuanceEnabled || batchData == null) return false
        val presentableCount = bundleItemRepository.getNeverPresentedCount(credentialId)
            .onErr(onError)
            .get()
        return presentableCount != null && presentableCount <= batchData.batchSize.threshold
    }

    private fun isAllowedToRefresh(
        credential: VerifiableCredentialWithAuthentication,
        status: SwissProfile.Status,
        renewalAttemptInterval: Long?,
    ): Boolean {
        val lastAttempt = credential.verifiableCredential.lastRefreshAttemptAt ?: return true
        val lastAttemptInstant = Instant.ofEpochSecond(lastAttempt)
        val nextAllowedAttempt = lastAttemptInstant.plus(status.getNextAllowedAttemptInterval(renewalAttemptInterval))
        return Instant.now().isAfter(nextAllowedAttempt)
    }

    private fun SwissProfile.Status.getNextAllowedAttemptInterval(renewalAttemptInterval: Long?): Duration {
        val nextAttemptInterval = if (environmentSetupRepository.vcMigrationTestingEnabled) {
            renewalAttemptInterval ?: (this.refreshAttemptIntervalDays * SECONDS_PER_DAY)
        } else {
            this.refreshAttemptIntervalDays * SECONDS_PER_DAY
        }

        return Duration.ofSeconds(nextAttemptInterval)
    }

    private fun isSwissProfileOutdated(status: SwissProfile.Status): Boolean =
        status != SwissProfile.Status.CURRENT

    private fun isNearExpiry(exp: Instant?): Boolean =
        exp != null && exp <= Instant.now().plus(EXPIRY_REFRESH_RANGE_DAYS, ChronoUnit.DAYS)

    private companion object {
        const val SECONDS_PER_DAY = 86400
        const val EXPIRY_REFRESH_RANGE_DAYS = 30L
    }
}
