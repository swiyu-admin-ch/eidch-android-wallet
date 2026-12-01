package ch.admin.foitt.wallet.platform.credential.domain.repository

import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance

interface PreparedIssuanceRepository {
    val preparedIssuance: PreparedIssuance?
    fun setPreparedIssuance(preparedIssuance: PreparedIssuance)
}
