package ch.admin.foitt.wallet.platform.locale.domain.usecase

import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.theme.domain.model.Theme

interface GetLocalizedAndThemedDisplay {
    operator fun invoke(
        credentialDisplays: List<AnyCredentialDisplay>,
        preferredLocaleString: String? = null,
        preferredTheme: Theme = Theme.LIGHT,
    ): AnyCredentialDisplay?
}
