@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.genericScreens.domain.model

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseErrorBody
import ch.admin.foitt.wallet.R

sealed interface GenericErrorScreenState {

    data class Error(
        val image: Int = R.drawable.wallet_ic_cross_circle_colored,
        val title: Int,
        val subtitle: Int,
        val errorText: String? = null,
        val errorDescription: Int? = null,
        val errorCode: String? = null,
        val declineData: DeclineData? = null,
    ) : GenericErrorScreenState

    data class PresentationError(
        val image: Int = R.drawable.wallet_ic_cross_circle_colored,
        val title: Int,
        val subtitle: Int,
        val errorText: String? = null,
        val errorDescription: String? = null,
        val errorCode: String? = null,
        val responseUri: String? = null,
    ) : GenericErrorScreenState

    companion object {
        fun generic(errorCode: String? = null) = Error(
            title = R.string.tk_credentialOffer_error_primary,
            subtitle = R.string.tk_credentialOffer_error_secondary,
            errorCode = errorCode,
        )
    }

    object Offer {
        private val offerErrorTitle = R.string.tk_credentialOffer_error_primary
        private val offerErrorSubtitle = R.string.tk_credentialOffer_error_secondary

        fun generic(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorCode = errorCode,
        )

        fun invalidRequest(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_request",
            errorDescription = R.string.tk_credentialOffer_error_invalidRequest_description,
            errorCode = errorCode,
        )

        fun invalidRequestBearerToken(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_request_bearer_token",
            errorDescription = R.string.tk_credentialOffer_error_invalidRequest_description,
            errorCode = errorCode,
        )

        fun invalidGrant(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_grant",
            errorDescription = R.string.tk_credentialOffer_error_invalidGrant_description,
            errorCode = errorCode,
        )

        fun invalidClient(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_client",
            errorDescription = R.string.tk_credentialOffer_error_invalidClient_description,
            errorCode = errorCode,
        )

        fun invalidCredentialRequest(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_credential_request",
            errorDescription = R.string.tk_credentialOffer_error_invalidCredentialRequest_description,
            errorCode = errorCode,
        )

        fun unknownCredentialConfiguration(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_credential_configuration",
            errorDescription = R.string.tk_credentialOffer_error_unknownCredentialConfiguration_description,
            errorCode = errorCode,
        )

        fun unknownCredentialIdentifier(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_credential_identifier",
            errorDescription = R.string.tk_credentialOffer_error_unknownCredentialIdentifier_description,
            errorCode = errorCode,
        )

        fun invalidProof(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_proof",
            errorDescription = R.string.tk_credentialOffer_error_invalidProof_description,
            errorCode = errorCode,
        )

        fun invalidNonce(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_nonce",
            errorDescription = R.string.tk_credentialOffer_error_invalidNonce_description,
            errorCode = errorCode,
        )

        fun invalidEncryptionParameters(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_encryption_parameters",
            errorDescription = R.string.tk_credentialOffer_error_invalidEncryptionParameters_description,
            errorCode = errorCode,
        )

        fun credentialRequestDenied(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "credentialRequestDenied",
            errorDescription = R.string.tk_credentialOffer_error_credentialRequestDenied_description,
            errorCode = errorCode,
        )

        fun invalidTransactionId(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_transaction_id",
            errorDescription = R.string.tk_credentialOffer_error_invalidTransactionId_description,
            errorCode = errorCode,
        )

        fun insufficientScope(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "insufficient_scope",
            errorDescription = R.string.tk_credentialOffer_error_insufficientScope_description,
            errorCode = errorCode,
        )

        fun invalidToken(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "invalid_token",
            errorDescription = R.string.tk_credentialOffer_error_invalidToken_description,
            errorCode = errorCode,
        )

        fun unauthorizedClient(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "unauthorized_client",
            errorDescription = R.string.tk_credentialOffer_error_unauthorizedClient_description,
            errorCode = errorCode,
        )

        fun unauthorizedGrantType(errorCode: String? = null) = Error(
            title = offerErrorTitle,
            subtitle = offerErrorSubtitle,
            errorText = "unauthorized_grant_type",
            errorDescription = R.string.tk_credentialOffer_error_unauthorizedGrantType_description,
            errorCode = errorCode,
        )

        fun unverifiedIssuer(errorCode: String? = null) = Error(
            image = R.drawable.wallet_ic_blocked_colored,
            title = R.string.tk_error_governance_error_primary,
            subtitle = R.string.tk_error_governance_error_secondary,
            errorText = "unverified_actor",
            errorDescription = R.string.tk_credentialOffer_error_unverifiedIssuer_description,
            errorCode = errorCode,
        )

        fun unauthorizedIssuance(errorCode: String? = null) = Error(
            image = R.drawable.wallet_ic_blocked_colored,
            title = R.string.tk_error_governance_error_primary,
            subtitle = R.string.tk_error_governance_error_secondary,
            errorText = "unauthorized_issuance",
            errorDescription = R.string.tk_credentialOffer_error_unauthorizedIssuance_description,
            errorCode = errorCode,
        )
    }

    object Presentation {
        private val presentationErrorTitle = R.string.tk_present_error_primary
        private val presentationErrorSubtitle = R.string.tk_present_error_secondary
        private val presentationErrorGovErrorTitle = R.string.tk_error_governance_error_primary
        private val presentationErrorGovErrorSubtitle = R.string.tk_error_governance_error_secondary

        fun generic(errorCode: String? = null) = Error(
            title = presentationErrorTitle,
            subtitle = presentationErrorSubtitle,
            errorCode = errorCode,
        )

        fun invalidRequest(errorCode: String? = null) = Error(
            title = presentationErrorTitle,
            subtitle = presentationErrorSubtitle,
            errorText = "invalid_request",
            errorDescription = R.string.tk_credentialOffer_error_invalidRequest_description,
            errorCode = errorCode,
            declineData = null, // is already declined in the viewmodel
        )

        fun invalidClient(
            responseUri: String?,
            state: String?,
            errorCode: String? = null,
        ) = Error(
            title = presentationErrorTitle,
            subtitle = presentationErrorSubtitle,
            errorText = "invalid_client",
            errorDescription = R.string.tk_credentialOffer_error_invalidClient_description,
            errorCode = errorCode,
            declineData = responseUri?.let {
                DeclineData(
                    responseUri = it,
                    reason = AuthorizationResponseErrorBody.ErrorType.INVALID_CLIENT,
                    state = state,
                )
            },
        )

        fun invalidTransactionData(responseUri: String?, state: String?, errorCode: String? = null) = Error(
            title = presentationErrorTitle,
            subtitle = presentationErrorSubtitle,
            errorText = "invalid_request",
            errorDescription = R.string.tk_present_error_invalidTransactionData_secondary,
            errorCode = errorCode,
            declineData = responseUri?.let {
                DeclineData(
                    responseUri = it,
                    reason = AuthorizationResponseErrorBody.ErrorType.INVALID_REQUEST,
                    state = state,
                )
            },
        )

        fun presentationError(
            errorText: String?,
            errorDescription: String?,
            errorCode: String? = null,
        ) = PresentationError(
            title = presentationErrorTitle,
            subtitle = presentationErrorSubtitle,
            errorText = errorText,
            errorDescription = errorDescription,
            errorCode = errorCode,
        )

        fun unverifiedVerifier(
            responseUri: String?,
            state: String?,
            errorCode: String? = null,
        ) = Error(
            image = R.drawable.wallet_ic_blocked_colored,
            title = presentationErrorGovErrorTitle,
            subtitle = presentationErrorGovErrorSubtitle,
            errorText = "unverified_actor",
            errorDescription = R.string.tk_present_error_unverifiedVerifier_secondary,
            errorCode = errorCode,
            declineData = responseUri?.let {
                DeclineData(
                    responseUri = it,
                    reason = AuthorizationResponseErrorBody.ErrorType.ACCESS_DENIED,
                    state = state,
                )
            },
        )

        fun unauthorizedVerification(
            responseUri: String?,
            state: String?,
            errorCode: String? = null,
        ) = Error(
            image = R.drawable.wallet_ic_blocked_colored,
            title = presentationErrorGovErrorTitle,
            subtitle = presentationErrorGovErrorSubtitle,
            errorText = "unauthorized_verification",
            errorDescription = R.string.tk_present_error_unauthorizedVerification_secondary,
            errorCode = errorCode,
            declineData = responseUri?.let {
                DeclineData(
                    responseUri = it,
                    reason = AuthorizationResponseErrorBody.ErrorType.ACCESS_DENIED,
                    state = state,
                )
            },
        )
    }

    object General {
        private val title = R.string.tk_error_governance_error_primary
        private val subtitle = R.string.tk_error_governance_error_secondary

        fun unknownRegistry(
            responseUri: String?,
            state: String?,
            errorCode: String? = null,
        ) = Error(
            image = R.drawable.wallet_ic_blocked_colored,
            title = title,
            subtitle = subtitle,
            errorText = "unknown_registry",
            errorDescription = R.string.tk_gov_error_unknownRegistry_description,
            errorCode = errorCode,
            declineData = responseUri?.let {
                DeclineData(
                    responseUri = it,
                    reason = AuthorizationResponseErrorBody.ErrorType.ACCESS_DENIED,
                    state = state,
                )
            },
        )

        fun invalidRedirectUri(errorCode: String? = null) = Error(
            title = R.string.tk_error_redirectUri_invalid_primary,
            subtitle = R.string.tk_error_redirectUri_invalid_secondary,
            errorCode = errorCode,
        )
    }
}
