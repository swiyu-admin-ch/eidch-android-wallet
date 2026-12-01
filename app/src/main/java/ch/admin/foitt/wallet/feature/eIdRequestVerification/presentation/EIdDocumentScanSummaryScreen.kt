package ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.documentScanner.DocumentScannerErrorContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.documentScanner.EIdDocumentScanSummaryUiState
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.presentation.HeightReportingLayout
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.DocumentScannerErrorType
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdUiDocumentType
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun EIdDocumentScanSummaryScreen(viewModel: EIdDocumentScanSummaryViewModel) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    BackHandler(enabled = true, viewModel::onClose)

    when (uiState) {
        is EIdDocumentScanSummaryUiState.Initial -> {
            LoadingOverlay(true)
        }

        is EIdDocumentScanSummaryUiState.Error -> {
            DocumentScannerErrorContent(
                type = DocumentScannerErrorType.Generic,
                onButton = viewModel::onRetry,
                onHelp = viewModel::onHelp,
                title = R.string.tk_error_generic_primary,
                content = R.string.tk_error_generic_secondary,
                buttonText = R.string.tk_error_generic_button_primary
            )
        }

        is EIdDocumentScanSummaryUiState.Ready -> {
            val frontsidePainter = remember(uiState.frontsideImage) {
                val bitmap = BitmapFactory.decodeByteArray(uiState.frontsideImage, 0, uiState.frontsideImage.size).asImageBitmap()
                BitmapPainter(bitmap)
            }

            val backsidePainter = remember(uiState.backsideImage) {
                uiState.backsideImage?.let { image ->
                    val bitmap = BitmapFactory.decodeByteArray(image, 0, image.size).asImageBitmap()
                    BitmapPainter(bitmap)
                }
            }

            EIdDocumentScanSummaryScreenContent(
                documentType = uiState.documentType,
                frontsidePainter = frontsidePainter,
                backsidePainter = backsidePainter,
                onContinue = viewModel::onContinue,
                onRetry = viewModel::onRetry,
            )
        }
    }
}

@Composable
private fun EIdDocumentScanSummaryScreenContent(
    documentType: EIdUiDocumentType,
    frontsidePainter: Painter,
    backsidePainter: Painter?,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = WalletTheme.colorScheme.surfaceContainerLow)
    ) {
        var reportedBlockHeight by remember {
            mutableStateOf(0.dp)
        }

        WalletLayouts.LazyColumn(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxWidth()
                .padding(
                    start = Sizes.s04,
                    end = Sizes.s04,
                ),
            useTopInsets = false,
            useBottomInsets = false,
        ) {
            item {
                WalletLayouts.TopInsetSpacer(
                    shouldScrollUnderTopBar = true,
                    scaffoldPaddings = LocalScaffoldPaddings.current,
                )
            }
            item {
                Spacer(modifier = Modifier.height(Sizes.s03))
            }

            backsidePainter?.let {
                documentImage(
                    headerText = R.string.tk_eidRequest_scanDocumentSubmit_firstScanImageTitle,
                    contentDescription = R.string.tk_eidRequest_scanDocumentSubmit_firstScanImageAlt,
                    painter = frontsidePainter,
                    documentType = documentType,
                    isFirst = true,
                )

                documentImage(
                    headerText = R.string.tk_eidRequest_scanDocumentSubmit_secondScanImageTitle,
                    contentDescription = R.string.tk_eidRequest_scanDocumentSubmit_secondScanImageAlt,
                    painter = backsidePainter,
                    documentType = documentType,
                    isLast = true,
                )
            } ?: documentImage(
                headerText = R.string.tk_eidRequest_scanDocumentSubmit_yourScanImageTitle,
                contentDescription = R.string.tk_eidRequest_scanDocumentSubmit_yourScanImageAlt,
                painter = frontsidePainter,
                documentType = documentType,
                isFirst = true,
                isLast = true,
            )

            item {
                Spacer(Modifier.height(reportedBlockHeight))
            }
        }

        HeightReportingLayout(
            modifier = Modifier.align(Alignment.BottomCenter),
            onContentHeightMeasured = { height ->
                reportedBlockHeight = height
            },
        ) {
            AdaptiveBottomButtonBar(
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(R.string.global_continue_body),
                            onClick = onContinue,
                        )
                    },
                    {
                        Buttons.TonalSecondary(
                            text = stringResource(R.string.tk_eidRequest_scanDocumentSubmit_secondaryButton),
                            onClick = onRetry,
                        )
                    }
                )
            )
        }
    }
}

private fun LazyListScope.documentImage(
    @StringRes headerText: Int,
    painter: Painter,
    @StringRes contentDescription: Int,
    documentType: EIdUiDocumentType,
    isFirst: Boolean = false,
    isLast: Boolean = false,
) = this.clusterLazyListItem(
    isFirstItem = isFirst,
    isLastItem = isLast,
) {
    val documentTypeText = stringResource(documentType.stringRes())

    ListItem(
        colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
        overlineContent = { WalletTexts.LabelMedium(text = stringResource(headerText)) },
        headlineContent = {
            Image(
                painter = painter,
                contentDescription = stringResource(contentDescription, documentTypeText),
                modifier = Modifier
                    .padding(top = Sizes.s02, bottom = if (isLast) Sizes.s02 else Sizes.s00)
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .heightIn(max = Sizes.scanSummaryImageMaxHeight)
                    .clip(RoundedCornerShape(Sizes.s02)),
                contentScale = ContentScale.FillWidth,
            )
        },
    )
}

@StringRes
private fun EIdUiDocumentType.stringRes(): Int = when (this) {
    EIdUiDocumentType.IDENTITY_CARD -> R.string.tk_eidRequest_documentSelection_idCard
    EIdUiDocumentType.PASSPORT -> R.string.tk_eidRequest_documentSelection_passport
    EIdUiDocumentType.RESIDENT_PERMIT -> R.string.tk_eidRequest_documentSelection_residentPermit
}

@WalletAllScreenPreview
@Composable
private fun EIdDocumentScanSummaryScreenContentPreview() {
    WalletTheme {
        EIdDocumentScanSummaryScreenContent(
            documentType = EIdUiDocumentType.IDENTITY_CARD,
            frontsidePainter = ColorPainter(Color.Cyan),
            backsidePainter = ColorPainter(Color.Cyan),
            onContinue = {},
            onRetry = {},
        )
    }
}
