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
import ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.composables.documentTypeSelectionItem
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.preview.WalletDefaultPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun EIdDocumentTypeSelectionScreen(
    viewModel: EIdDocumentTypeSelectionViewModel
) {
    EIdDocumentTypeSelectionScreenContent(
        onDocumentTypeSelected = viewModel::onDocumentTypeSelected
    )
}

@Composable
private fun EIdDocumentTypeSelectionScreenContent(
    onDocumentTypeSelected: (Boolean) -> Unit,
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

            selectDocumentTypeInfoCard()

            item {
                Spacer(Modifier.height(Sizes.s06))
            }

            documentTypeSelectionItem(
                isFirst = true,
                isLast = false,
                image = R.drawable.wallet_ic_swiss_flag,
                title = R.string.eidRequest_documentTypeSelection_swissCitizen_cellTitle,
                subtitle = R.string.eidRequest_documentTypeSelection_swissCitizen_cellBody,
                onClick = { onDocumentTypeSelected(true) },
            )

            documentTypeSelectionItem(
                isFirst = false,
                isLast = true,
                image = R.drawable.wallet_ic_globe_colored,
                title = R.string.eidRequest_documentTypeSelection_residentPermit_cellTitle,
                subtitle = R.string.eidRequest_documentTypeSelection_residentPermit_cellBody,
                onClick = { onDocumentTypeSelected(false) },
            )
        }
    }
}

private fun LazyListScope.selectDocumentTypeInfoCard() {
    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true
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
                text = stringResource(R.string.eidRequest_documentTypeSelection_infoCard_cellTitle),
                textAlign = TextAlign.Start,
            )

            WalletTexts.BodyMedium(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.eidRequest_documentTypeSelection_infoCard_cellBody),
                textAlign = TextAlign.Start,
            )
        }
    }
}

@WalletDefaultPreview
@Composable
private fun EIdDocumentTypeSelectionScreenContentPreview() {
    WalletTheme {
        EIdDocumentTypeSelectionScreenContent(
            onDocumentTypeSelected = {}
        )
    }
}
