package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credential.di.CredentialIssuerEntryPoint
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.SetPreparedIssuance
import ch.admin.foitt.wallet.platform.navigation.DestinationScopedComponentManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.ComponentScope
import javax.inject.Inject

class SetPreparedIssuanceImpl @Inject constructor(
    private val destinationScopedComponentManager: DestinationScopedComponentManager,
) : SetPreparedIssuance {
    override operator fun invoke(preparedIssuance: PreparedIssuance) {
        val repository = destinationScopedComponentManager.getEntryPoint(
            entryPointClass = CredentialIssuerEntryPoint::class.java,
            componentScope = ComponentScope.CredentialIssuer,
        ).preparedIssuanceRepository()

        repository.setPreparedIssuance(preparedIssuance)
    }
}
