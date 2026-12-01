package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.composables.documentSelectionItem
import ch.admin.foitt.wallet.platform.composables.WalletPill
import ch.admin.foitt.wallet.platform.composables.WalletPillSize
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadline
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineDefaults
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineStyle
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun EIdDocumentSelectionScreen(
    viewModel: EIdDocumentSelectionViewModel,
    useSwissDocuments: Boolean,
) {
    EIdDocumentSelectionScreenContent(
        useSwissDocuments = useSwissDocuments,
        showEIdMockMrzButton = viewModel.showEIdMockMrzButton,
        onDocumentSelected = viewModel::onDocumentSelected,
        onClickMock = viewModel::onClickMock
    )
}

@Composable
private fun EIdDocumentSelectionScreenContent(
    useSwissDocuments: Boolean,
    showEIdMockMrzButton: Boolean,
    onDocumentSelected: (EIdDocumentSelection) -> Unit,
    onClickMock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = WalletTheme.colorScheme.surfaceContainerLow)
    ) {
        WalletLayouts.LazyColumn(
            modifier = Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .horizontalSafeDrawing()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(Sizes.s04),
            useTopInsets = false,
        ) {
            item {
                WalletLayouts.TopInsetSpacer(
                    shouldScrollUnderTopBar = true,
                    scaffoldPaddings = LocalScaffoldPaddings.current,
                )
            }

            selectDocumentInfoCard()

            item {
                Spacer(Modifier.height(Sizes.s06))
            }

            if (useSwissDocuments) {
                swissDocuments(onDocumentSelected = onDocumentSelected)
            } else {
                residentPermits(onDocumentSelected = onDocumentSelected)
            }

            if (showEIdMockMrzButton) {
                item {
                    Spacer(Modifier.height(Sizes.s06))
                }

                documentSelectionItem(
                    isFirst = true,
                    isLast = true,
                    image = R.drawable.wallet_ic_eid,
                    title = R.string.tk_global_moreoptions_alt,
                    onClick = onClickMock,
                )
            }
        }
    }
}

private fun LazyListScope.swissDocuments(
    onDocumentSelected: (EIdDocumentSelection) -> Unit,
) {
    documentSelectionItem(
        isFirst = true,
        isLast = true,
        image = R.drawable.wallet_passport,
        title = R.string.tk_eidRequest_documentSelection_passport,
        subtitle = R.string.eidRequest_documentSelection_passport_note,
        onClick = { onDocumentSelected(EIdDocumentSelection.PASSPORT) },
        overlineContent = {
            WalletPill(
                labelText = stringResource(R.string.global_recommended),
                size = WalletPillSize.Small,
                mergeDescendants = false,
            )
        }
    )

    item {
        Spacer(Modifier.height(Sizes.s06))
    }

    item {
        ClusterHeadline(
            text = stringResource(R.string.eidRequest_documentSelection_additionalIds_sectionTitle),
            modifier = Modifier.padding(ClusterHeadlineDefaults.padding(ClusterHeadlineStyle.Section))
        )
    }

    documentSelectionItem(
        isFirst = true,
        isLast = true,
        image = R.drawable.wallet_id,
        title = R.string.tk_eidRequest_documentSelection_idCard,
        subtitle = R.string.eidRequest_documentSelection_idCard_note,
        onClick = { onDocumentSelected(EIdDocumentSelection.IDENTITY_CARD) },
    )
}

private fun LazyListScope.residentPermits(
    onDocumentSelected: (EIdDocumentSelection) -> Unit,
) {
    documentSelectionItem(
        isFirst = true,
        isLast = false,
        image = R.drawable.wallet_resident_permit,
        title = R.string.eidRequest_documentSelection_euEfta_residentPermit,
        onClick = { onDocumentSelected(EIdDocumentSelection.EU_EFTA_RESIDENT_PERMIT) },
    )

    documentSelectionItem(
        isFirst = false,
        isLast = false,
        image = R.drawable.wallet_non_eu_efta_residence_permit,
        title = R.string.eidRequest_documentSelection_nonEuEfta_residentPermit,
        onClick = { onDocumentSelected(EIdDocumentSelection.NON_EU_EFTA_RESIDENT_PERMIT) },
    )

    documentSelectionItem(
        isFirst = false,
        isLast = true,
        image = R.drawable.wallet_legitimation_card,
        title = R.string.eidRequest_documentSelection_legitimationCard,
        onClick = { onDocumentSelected(EIdDocumentSelection.LEGITIMATION_CARD) },
    )
}

private fun LazyListScope.selectDocumentInfoCard() {
    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Sizes.s04, vertical = Sizes.s06),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(Sizes.s01)
        ) {
            Image(
                modifier = Modifier
                    .size(Sizes.s16),
                painter = painterResource(R.drawable.wallet_ic_id_card),
                contentDescription = null,
            )

            WalletTexts.TitleMedium(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                text = stringResource(R.string.eidRequest_documentSelection_infoCard_cellTitle),
                textAlign = TextAlign.Start,
            )

            WalletTexts.BodyMedium(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.eidRequest_documentSelection_infoCard_cellBody),
                textAlign = TextAlign.Start,
            )
        }
    }
}

@WalletAllScreenPreview
@Composable
private fun EIdDocumentSelectionScreenPreview() {
    WalletTheme {
        EIdDocumentSelectionScreenContent(
            useSwissDocuments = true,
            showEIdMockMrzButton = false,
            onDocumentSelected = {},
            onClickMock = {}
        )
    }
}
