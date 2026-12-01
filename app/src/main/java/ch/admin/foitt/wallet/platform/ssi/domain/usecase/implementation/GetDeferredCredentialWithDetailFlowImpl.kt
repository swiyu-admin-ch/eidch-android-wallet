package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import android.content.Context
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.DeferredCredentialDisplayData
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedAndThemedDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeferredCredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.toGetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetDeferredCredentialWithDetailFlow
import ch.admin.foitt.wallet.platform.theme.domain.model.Theme
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetDeferredCredentialWithDetailFlowImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val deferredCredentialRepository: DeferredCredentialRepository,
    private val getLocalizedAndThemedDisplay: GetLocalizedAndThemedDisplay,
    private val getCredentialDisplay: GetCredentialDisplay,
    private val getImageDataFromUri: GetImageDataFromUri,
) : GetDeferredCredentialWithDetailFlow {
    override suspend operator fun invoke(
        credentialId: Long
    ): Flow<Result<DeferredCredentialDisplayData?, GetCredentialsWithDetailsFlowError>> = combine(
        getCredentialDisplay(credentialId),
        deferredCredentialRepository.getNullableByIdFlow(credentialId),
    ) { credentialDisplayResult, deferredCredentialResult ->
        coroutineBinding {
            val deferredCredential = deferredCredentialResult
                .mapError(DeferredCredentialRepositoryError::toGetCredentialsWithDetailsFlowError)
                .bind() ?: return@coroutineBinding null

            val credentialDisplays = credentialDisplayResult.get() ?: return@coroutineBinding null

            val display = getDisplay(credentialDisplays).bind()

            DeferredCredentialDisplayData(
                credentialId = deferredCredential.credentialId,
                credentialDisplay = display,
                logoData = getImageDataFromUri(display.logo),
                status = deferredCredential.progressionState,
                createdAt = deferredCredential.createdAt,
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
