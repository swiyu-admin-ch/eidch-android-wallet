package ch.admin.foitt.wallet.platform.trustRegistry.domain.repository

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementRepositoryError
import com.github.michaelbull.result.Result

interface TrustStatementRepository {
    suspend fun fetchProtectedIssuanceTrustListStatement(trustRegistryDomain: String): Result<Jwt, TrustStatementRepositoryError>
    suspend fun fetchNonComplianceTrustListStatement(trustRegistryDomain: String): Result<Jwt, TrustStatementRepositoryError>
}
