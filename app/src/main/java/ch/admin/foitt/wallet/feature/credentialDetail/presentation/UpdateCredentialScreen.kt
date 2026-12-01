package ch.admin.foitt.wallet.feature.credentialDetail.presentation

import androidx.annotation.StringRes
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.credentialDetail.presentation.composables.CredentialRefreshToast
import ch.admin.foitt.wallet.feature.credentialDetail.presentation.model.RefreshToastEvent
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadline
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineDefaults
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineStyle
import ch.admin.foitt.wallet.platform.composables.presentation.HeightReportingLayout
import ch.admin.foitt.wallet.platform.composables.presentation.clusterFooter
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.credential.presentation.IssuerInfo
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.platform.utils.asDayMonthYearHoursMinutesWith
import ch.admin.foitt.wallet.theme.FadingVisibility
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme
import java.time.ZoneId
import java.time.ZonedDateTime

@Composable
internal fun UpdateCredentialScreen(viewModel: UpdateCredentialViewModel) {
    val issuerName = viewModel.issuerName.collectAsStateWithLifecycle().value
    val issuerPainter = viewModel.issuerPainter.collectAsStateWithLifecycle().value
    val isRefreshed = viewModel.isRefreshed.collectAsStateWithLifecycle().value
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value
    val toastEvent = viewModel.toastEvents.collectAsStateWithLifecycle().value
    val refreshDetails = viewModel.refreshDetails.collectAsStateWithLifecycle().value

    UpdateCredentialScreenContent(
        issuerName = issuerName,
        issuerPainter = issuerPainter,
        toastEvent = toastEvent,
        isRefreshed = isRefreshed,
        isLoading = isLoading,
        refreshDetails = refreshDetails,
        onUpdate = viewModel::onUpdate,
    )
}

@Composable
private fun UpdateCredentialScreenContent(
    issuerName: String?,
    issuerPainter: Painter?,
    toastEvent: RefreshToastEvent,
    isRefreshed: Boolean,
    isLoading: Boolean,
    refreshDetails: UpdateCredentialViewModel.RefreshDetails?,
    onUpdate: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxSize()
        .background(color = WalletTheme.colorScheme.surfaceContainerLow)
) {
    val reportedBlockHeight = remember { mutableStateOf(0.dp) }
    FadingVisibility(
        visible = refreshDetails != null,
    ) {
        refreshDetails?.let { refreshDetails ->
            Box(
                Modifier.fillMaxSize()
            ) {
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

                    item { Spacer(modifier = Modifier.height(Sizes.s02)) }

                    updateCredentialInfoCard(refreshDetails.isRefreshable)

                    item { Spacer(modifier = Modifier.height(Sizes.s06)) }

                    lastRenewalSection(refreshDetails)

                    item { Spacer(modifier = Modifier.height(Sizes.s06)) }

                    issuerInfoSection(
                        issuer = issuerName,
                        issuerIcon = issuerPainter,
                    )

                    item { Spacer(modifier = Modifier.height(reportedBlockHeight.value)) }
                }
            }
        }
    }

    if (shouldShowRefreshButton(refreshDetails?.isRefreshable, isRefreshed, toastEvent)) {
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
                            text = stringResource(R.string.credentialUpdate_button_update),
                            enabled = isRefreshButtonEnabled(toastEvent, isLoading, refreshDetails?.isRevoked != false),
                            onClick = onUpdate,
                        )
                    }
                )
            )
        }
    }

    CredentialRefreshToast(toastEvent = toastEvent)

    LoadingOverlay(
        showOverlay = isLoading,
        color = WalletTheme.colorScheme.onPrimaryFixed
    )
}

private fun shouldShowRefreshButton(
    isRefreshable: Boolean?,
    isRefreshed: Boolean,
    toastEvent: RefreshToastEvent
) = isRefreshable == true && !isRefreshed && toastEvent is RefreshToastEvent.None

private fun isRefreshButtonEnabled(
    toastEvent: RefreshToastEvent,
    isLoading: Boolean,
    isRevoked: Boolean,
) = !isLoading && !isRevoked && toastEvent == RefreshToastEvent.None

private fun LazyListScope.updateCredentialInfoCard(isRefreshable: Boolean?) {
    val (titleRes, bodyRes) = if (isRefreshable == true) {
        R.string.credentialUpdate_title to R.string.credentialUpdate_body
    } else {
        R.string.credentialUpdate_notRefreshable_title to R.string.credentialUpdate_notRefreshable_body
    }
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
                painter = painterResource(R.drawable.wallet_ic_update_credential),
                contentDescription = null,
            )

            WalletTexts.TitleMedium(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                text = stringResource(titleRes),
                textAlign = TextAlign.Start,
            )

            WalletTexts.BodyMedium(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(bodyRes),
                textAlign = TextAlign.Start,
            )
        }
    }
}

private fun LazyListScope.lastRenewalSection(refreshDetails: UpdateCredentialViewModel.RefreshDetails) {
    val (sectionTitleRes, cellTitleRes) = if (refreshDetails.isRefreshable) {
        R.string.credentialUpdate_issuanceDate_sectionTitle to R.string.credentialUpdate_issuanceDate_cellTitle
    } else {
        R.string.credentialUpdate_refreshDate_sectionTitle to R.string.credentialUpdate_refreshDate_cellTitle
    }

    lastRenewalCluster(
        sectionTitleRes = sectionTitleRes,
        cellTitleRes = cellTitleRes,
        lastRenewal = refreshDetails.lastRenewal,
    )

    if (refreshDetails.isRevoked) {
        clusterFooter(
            text = R.string.credentialUpdate_revoked_note
        )
    }
}

private fun LazyListScope.lastRenewalCluster(
    @StringRes sectionTitleRes: Int,
    @StringRes cellTitleRes: Int,
    lastRenewal: ZonedDateTime?,
) {
    item {
        ClusterHeadline(
            text = stringResource(sectionTitleRes),
            modifier = Modifier.padding(ClusterHeadlineDefaults.padding(ClusterHeadlineStyle.Section)),
        )
    }

    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true
    ) {
        val locale = LocalConfiguration.current.locales[0]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = Sizes.s04,
                    vertical = Sizes.s02
                )
        ) {
            WalletTexts.LabelMedium(
                text = stringResource(cellTitleRes),
            )

            WalletTexts.BodyLarge(
                text = lastRenewal?.asDayMonthYearHoursMinutesWith(", ", locale).orEmpty(),
                color = WalletTheme.colorScheme.onSurface
            )
        }
    }
}

private fun LazyListScope.issuerInfoSection(
    issuer: String?,
    issuerIcon: Painter?,
) {
    item {
        ClusterHeadline(
            text = stringResource(R.string.tk_displaydelete_displaycredential1_title5),
            modifier = Modifier.padding(ClusterHeadlineDefaults.padding(ClusterHeadlineStyle.Section)),
        )
    }

    item {
        IssuerInfo(
            issuer = issuer,
            issuerIcon = issuerIcon,
        )
    }
}

//region preview
private val previewDate = ZonedDateTime.of(2026, 5, 12, 14, 32, 0, 0, ZoneId.systemDefault())
private val previewRefreshDetails = UpdateCredentialViewModel.RefreshDetails(
    isRefreshable = true,
    isRevoked = false,
    wasRefreshedOnce = false,
    lastRenewal = previewDate,
)

private data class PreviewParams(
    val toastEvent: RefreshToastEvent = RefreshToastEvent.None,
    val refreshDetails: UpdateCredentialViewModel.RefreshDetails = previewRefreshDetails,
    val isRefreshed: Boolean = false,
)

private class UpdateCredentialScreenPreviewParams : PreviewParameterProvider<PreviewParams> {
    override val values: Sequence<PreviewParams> = sequenceOf(
        PreviewParams(),
        PreviewParams(refreshDetails = previewRefreshDetails.copy(isRefreshable = false)),
        PreviewParams(refreshDetails = previewRefreshDetails.copy(isRevoked = true)),
        PreviewParams(toastEvent = RefreshToastEvent.Success(R.string.tk_credential_issuanceType_renewUsages_successToast_title))
    )
}

@WalletAllScreenPreview
@Composable
private fun UpdateCredentialScreenPreview(
    @PreviewParameter(UpdateCredentialScreenPreviewParams::class) params: PreviewParams,
) {
    WalletTheme {
        UpdateCredentialScreenContent(
            issuerName = "Issuer01",
            issuerPainter = painterResource(id = R.drawable.wallet_ic_actor_default),
            toastEvent = params.toastEvent,
            isRefreshed = params.isRefreshed,
            isLoading = false,
            refreshDetails = params.refreshDetails,
            onUpdate = {},
        )
    }
}
//endregion
