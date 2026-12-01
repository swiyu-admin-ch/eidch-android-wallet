package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance

fun interface SetPreparedIssuance {
    operator fun invoke(preparedIssuance: PreparedIssuance)
}
