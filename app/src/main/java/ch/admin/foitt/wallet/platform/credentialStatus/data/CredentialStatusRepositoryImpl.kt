package ch.admin.foitt.wallet.platform.credentialStatus.data

import ch.admin.foitt.openid4vc.di.OpenId4VcModule.Companion.NAMED_DEFAULT_HTTP_CLIENT
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.FetchStatusFromTokenStatusListError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.toFetchStatusFromTokenStatusListError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.repository.CredentialStatusRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import javax.inject.Named

class CredentialStatusRepositoryImpl @Inject constructor(
    @param:Named(NAMED_DEFAULT_HTTP_CLIENT) private val httpClient: HttpClient,
) : CredentialStatusRepository {
    override suspend fun fetchTokenStatusListJwt(url: String): Result<String, FetchStatusFromTokenStatusListError> =
        runSuspendCatching<String> {
            httpClient.get(url) {
                header(HttpHeaders.Accept, "application/statuslist+jwt")
            }.body()
        }.mapError { throwable -> throwable.toFetchStatusFromTokenStatusListError("fetchTokenStatusListJwt error") }
}
