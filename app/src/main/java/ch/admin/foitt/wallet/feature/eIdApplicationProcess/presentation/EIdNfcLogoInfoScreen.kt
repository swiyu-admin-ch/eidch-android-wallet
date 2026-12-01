package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.HeightReportingLayout
import ch.admin.foitt.wallet.platform.composables.presentation.clusterFooter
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
fun EIdNfcLogoInfoScreen(viewModel: EIdNfcLogoInfoViewModel) {
    EIdNfcLogoInfoScreenContent(
        documentSelection = viewModel.documentSelection.collectAsStateWithLifecycle().value,
        onPositiveClick = viewModel::onPositiveClick,
        onNegativeClick = viewModel::onNegativeClick,
    )
}

@Composable
private fun EIdNfcLogoInfoScreenContent(
    documentSelection: EIdDocumentSelection,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = WalletTheme.colorScheme.surfaceContainerLow)
    ) {
        val reportedBlockHeight = remember { mutableStateOf(0.dp) }

        WalletLayouts.LazyColumn(
            modifier = Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .horizontalSafeDrawing()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                horizontal = Sizes.s04,
                vertical = Sizes.s06,
            ),
            useTopInsets = false,
        ) {
            item {
                WalletLayouts.TopInsetSpacer(
                    shouldScrollUnderTopBar = true,
                    scaffoldPaddings = LocalScaffoldPaddings.current,
                )
            }

            standardIssuanceInfoItem(documentSelection = documentSelection)

            item { Spacer(modifier = Modifier.height(reportedBlockHeight.value)) }
        }

        HeightReportingLayout(
            modifier = Modifier.align(Alignment.BottomCenter),
            onContentHeightMeasured = { height ->
                reportedBlockHeight.value = height
            },
        ) {
            AdaptiveBottomButtonBar(
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(R.string.eidRequest_nfcLogoInfo_positive_button),
                            onClick = onPositiveClick,
                        )

                        Buttons.TonalSecondary(
                            text = stringResource(R.string.eidRequest_nfcLogoInfo_negative_button),
                            onClick = onNegativeClick,
                        )
                    }
                )
            )
        }
    }
}

private fun LazyListScope.standardIssuanceInfoItem(
    documentSelection: EIdDocumentSelection,
) {
    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Sizes.s04,
                    top = Sizes.s06,
                    end = Sizes.s04,
                    bottom = Sizes.s03,
                ),
        ) {
            Image(
                modifier = Modifier
                    .size(Sizes.s14),
                painter = painterResource(R.drawable.wallet_ic_chip),
                contentDescription = null,
            )

            Spacer(Modifier.height(Sizes.s04))

            WalletTexts.TitleMedium(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                text = stringResource(R.string.eidRequest_nfcLogoInfo_infoCard_cellTitle),
                textAlign = TextAlign.Start,
            )

            Spacer(Modifier.height(Sizes.s01))

            WalletTexts.BodyMedium(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.eidRequest_nfcLogoInfo_infoCard_cellBody),
                textAlign = TextAlign.Start,
            )

            Spacer(Modifier.height(Sizes.s06))

            val nfcLogoRes = when (documentSelection) {
                EIdDocumentSelection.IDENTITY_CARD,
                EIdDocumentSelection.PASSPORT -> R.drawable.wallet_swiss_id_nfc_logo
                EIdDocumentSelection.EU_EFTA_RESIDENT_PERMIT,
                EIdDocumentSelection.NON_EU_EFTA_RESIDENT_PERMIT,
                EIdDocumentSelection.LEGITIMATION_CARD -> R.drawable.wallet_resident_permit_nfc_logo
            }
            Image(
                painter = painterResource(nfcLogoRes),
                contentDescription = stringResource(R.string.eidRequest_nfcLogoInfo_card_alt),
                modifier = Modifier
                    .padding(top = Sizes.s02)
                    .fillMaxWidth()
                    .heightIn(max = Sizes.claimImageMaxHeight)
                    .clip(RoundedCornerShape(Sizes.s02)),
                contentScale = ContentScale.Crop,
            )
        }
    }

    clusterFooter(
        text = R.string.eidRequest_nfcLogoInfo_infoCard_note
    )
}

@WalletAllScreenPreview
@Composable
private fun EIdNfcLogoInfoScreenContentPreview() {
    WalletTheme {
        EIdNfcLogoInfoScreenContent(
            documentSelection = EIdDocumentSelection.IDENTITY_CARD,
            onPositiveClick = {},
            onNegativeClick = {},
        )
    }
}
