package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyCredential
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.CreateAnyVerifiablePresentationError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.CreateVcSdJwtVerifiablePresentationError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationFlowContext
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.toCreateAnyVerifiablePresentationError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtCredential
import ch.admin.foitt.openid4vc.domain.usecase.CreateAnyVerifiablePresentation
import ch.admin.foitt.openid4vc.domain.usecase.vcSdJwt.CreateVcSdJwtVerifiablePresentation
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class CreateAnyVerifiablePresentationImpl @Inject constructor(
    private val createVcSdJwtVerifiablePresentation: CreateVcSdJwtVerifiablePresentation,
) : CreateAnyVerifiablePresentation {
    override suspend fun invoke(
        anyCredential: AnyCredential,
        authorizationRequest: AuthorizationRequest,
        presentationContext: PresentationFlowContext,
    ): Result<String, CreateAnyVerifiablePresentationError> =
        when (anyCredential) {
            is VcSdJwtCredential -> createVcSdJwtVerifiablePresentation(
                credential = anyCredential,
                keyBinding = anyCredential.keyBinding,
                authorizationRequest = authorizationRequest,
                presentationContext = presentationContext,
            ).mapError(CreateVcSdJwtVerifiablePresentationError::toCreateAnyVerifiablePresentationError)

            else -> Err(PresentationRequestError.createUnsupportedCredentialFormatError())
        }
}
