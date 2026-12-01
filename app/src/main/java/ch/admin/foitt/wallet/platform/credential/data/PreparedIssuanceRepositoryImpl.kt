package ch.admin.foitt.wallet.platform.credential.data

import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.repository.PreparedIssuanceRepository
import javax.inject.Inject

class PreparedIssuanceRepositoryImpl @Inject constructor() : PreparedIssuanceRepository {
    override var preparedIssuance: PreparedIssuance? = null
        private set

    override fun setPreparedIssuance(preparedIssuance: PreparedIssuance) {
        this.preparedIssuance = preparedIssuance
    }
}
