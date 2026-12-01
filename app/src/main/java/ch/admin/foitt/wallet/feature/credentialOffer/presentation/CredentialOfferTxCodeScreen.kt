package ch.admin.foitt.wallet.feature.credentialOffer.presentation

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCode
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCodeInputMode
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveButtonContainer
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.WalletTextField
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterCard
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.bottomSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun CredentialOfferTxCodeScreen(viewModel: CredentialOfferTxCodeViewModel) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val keyboardController = LocalSoftwareKeyboardController.current

    BackHandler(onBack = viewModel::onBack)

    // Hide keyboard on loading so on error the app will return focus to TextField and error msg
    LaunchedEffect(uiState) {
        if (uiState == CredentialOfferTxCodeUiState.Loading) keyboardController?.hide()
    }

    CredentialOfferTxCodeScreenContent(
        uiState = uiState,
        txCode = viewModel.txCode,
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        isContinueEnabled = viewModel.isContinueEnabled.collectAsStateWithLifecycle().value,
        onTextChange = viewModel::onTextFieldValueChange,
        onContinue = viewModel::onContinue,
    )
}

@Composable
private fun CredentialOfferTxCodeScreenContent(
    uiState: CredentialOfferTxCodeUiState,
    txCode: TxCode,
    textFieldValue: TextFieldValue,
    isContinueEnabled: Boolean,
    onTextChange: (TextFieldValue) -> Unit,
    onContinue: () -> Unit,
) {
    when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> WalletLayouts.CompactContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                Spacer(modifier = Modifier.height(Sizes.s04))
                TxCodeInputCard(
                    modifier = Modifier.fillMaxWidth(),
                    uiState = uiState,
                    txCode = txCode,
                    textFieldValue = textFieldValue,
                    onTextChange = onTextChange,
                    onContinue = onContinue,
                )
            },
            stickyBottomContent = {
                AdaptiveButtonContainer(
                    buttons = listOf {
                        ContinueButton(enabled = isContinueEnabled, onContinue = onContinue)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomSafeDrawing()
                        .padding(Sizes.s04),
                )
            },
        )

        else -> WalletLayouts.LargeContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                Spacer(modifier = Modifier.height(Sizes.s04))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    TxCodeInputCard(
                        modifier = Modifier.weight(1f),
                        uiState = uiState,
                        txCode = txCode,
                        textFieldValue = textFieldValue,
                        onTextChange = onTextChange,
                        onContinue = onContinue,
                    )
                    Spacer(modifier = Modifier.width(Sizes.s08))
                    ContinueButton(
                        enabled = isContinueEnabled,
                        onContinue = onContinue,
                    )
                }
            },
        )
    }
    LoadingOverlay(uiState == CredentialOfferTxCodeUiState.Loading)
}

@Composable
private fun TxCodeInputCard(
    uiState: CredentialOfferTxCodeUiState,
    txCode: TxCode,
    textFieldValue: TextFieldValue,
    onTextChange: (TextFieldValue) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
    val errorMessage = errorMessage(uiState)?.let { stringResource(it) }
    val isError = errorMessage != null
    ClusterCard(modifier = Modifier.fillMaxWidth()) {
        WalletTextField.TextInputField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Sizes.s04, vertical = Sizes.s03)
                .semantics {
                    if (errorMessage != null) error(errorMessage)
                },
            textFieldValue = textFieldValue,
            isError = isError,
            onTextFieldValueChange = onTextChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = when (txCode.inputMode) {
                    TxCodeInputMode.NUMERIC -> KeyboardType.NumberPassword
                    TxCodeInputMode.TEXT -> KeyboardType.Password
                },
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onContinue() }),
            label = {
                WalletTexts.BodySmall(
                    text = stringResource(R.string.credentialOffer_txCode_label),
                    color = if (isError) WalletTheme.colorScheme.error else WalletTheme.colorScheme.onSurfaceVariant,
                )
            },
            trailingIcon = if (isError) {
                {
                    Icon(
                        modifier = Modifier.clickable { onTextChange(TextFieldValue("")) },
                        painter = painterResource(R.drawable.ic_cancel),
                        contentDescription = stringResource(R.string.credentialOffer_txCode_clear_button_alt),
                    )
                }
            } else {
                null
            },
            supportingText = errorMessage?.let {
                {
                    WalletTexts.BodySmall(
                        modifier = Modifier.clearAndSetSemantics {},
                        text = errorMessage,
                        color = WalletTheme.colorScheme.error,
                    )
                }
            },
        )
    }
    Spacer(modifier = Modifier.height(Sizes.s02))
    WalletTexts.LabelMedium(
        modifier = Modifier.padding(horizontal = Sizes.s04),
        text = txCode.description?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.credentialOffer_txCode_description_default),
        color = WalletTheme.colorScheme.onSurfaceVariant,
    )
}

@StringRes
private fun errorMessage(uiState: CredentialOfferTxCodeUiState): Int? = when (uiState) {
    CredentialOfferTxCodeUiState.InvalidCode -> R.string.credentialOffer_txCode_error_invalidCode
    CredentialOfferTxCodeUiState.Initial,
    CredentialOfferTxCodeUiState.Loading -> null
}

@Composable
private fun ContinueButton(
    enabled: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) = Buttons.FilledPrimary(
    modifier = modifier,
    text = stringResource(R.string.tk_global_continue_button),
    enabled = enabled,
    onClick = onContinue,
)

@WalletAllScreenPreview
@Composable
private fun CredentialOfferTxCodeScreenPreview() {
    WalletTheme {
        CredentialOfferTxCodeScreenContent(
            uiState = CredentialOfferTxCodeUiState.Initial,
            txCode = TxCode(
                length = 6,
                inputMode = TxCodeInputMode.NUMERIC,
                description = "Please enter the code you received by e-mail",
            ),
            textFieldValue = TextFieldValue("123"),
            isContinueEnabled = false,
            onTextChange = {},
            onContinue = {},
        )
    }
}

@WalletAllScreenPreview
@Composable
private fun CredentialOfferTxCodeScreenErrorPreview() {
    WalletTheme {
        CredentialOfferTxCodeScreenContent(
            uiState = CredentialOfferTxCodeUiState.InvalidCode,
            txCode = TxCode(
                length = 6,
                inputMode = TxCodeInputMode.NUMERIC,
                description = null,
            ),
            textFieldValue = TextFieldValue("123456"),
            isContinueEnabled = true,
            onTextChange = {},
            onContinue = {},
        )
    }
}
