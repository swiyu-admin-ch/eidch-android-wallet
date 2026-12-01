package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import android.content.Context
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.DeferredCredentialDisplayData
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedAndThemedDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeferredCredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.toGetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetDeferredCredentialsWithDetailsFlow
import ch.admin.foitt.wallet.platform.theme.domain.model.Theme
import ch.admin.foitt.wallet.platform.utils.andThen
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
import ch.admin.foitt.wallet.platform.utils.mapError
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetDeferredCredentialsWithDetailsFlowImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val deferredCredentialRepository: DeferredCredentialRepository,
    private val getLocalizedAndThemedDisplay: GetLocalizedAndThemedDisplay,
    private val getCredentialDisplay: GetCredentialDisplay,
    private val getImageDataFromUri: GetImageDataFromUri,
) : GetDeferredCredentialsWithDetailsFlow {
    override suspend operator fun invoke(): Flow<Result<List<DeferredCredentialDisplayData>, GetCredentialsWithDetailsFlowError>> =
        deferredCredentialRepository.getAllFlow()
            .mapError(DeferredCredentialRepositoryError::toGetCredentialsWithDetailsFlowError)
            .andThen { deferredCredentials ->
                coroutineBinding {
                    deferredCredentials.toDisplayData().bind()
                }
            }

    private suspend fun List<DeferredCredentialEntity>.toDisplayData():
        Result<List<DeferredCredentialDisplayData>, GetCredentialsWithDetailsFlowError> = coroutineBinding {
        map { deferredCredential ->
            val displays = getCredentialDisplay(deferredCredential.credentialId)
                .mapError(GetCredentialDisplayError::toGetCredentialsWithDetailsFlowError)
                .first()
                .bind()

            val display = getDisplay(displays).bind()

            DeferredCredentialDisplayData(
                credentialId = deferredCredential.credentialId,
                credentialDisplay = display,
                logoData = getImageDataFromUri(display.logo),
                status = deferredCredential.progressionState,
                createdAt = deferredCredential.createdAt
            )
        }
    }

    private fun getDisplay(displays: List<AnyCredentialDisplay>): Result<AnyCredentialDisplay, GetCredentialsWithDetailsFlowError> {
        val currentTheme = when {
            context.resources.configuration.isNightModeActive -> Theme.DARK
            else -> Theme.LIGHT
        }

        return getLocalizedAndThemedDisplay(
            credentialDisplays = displays,
            preferredTheme = currentTheme,
        )?.let { Ok(it) }
            ?: Err(SsiError.createGeneralError(IllegalStateException("No localized display found")))
    }
}
