package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.HeightReportingLayout
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
internal fun EIdOnSiteIntroScreen(viewModel: EIdOnSiteIntroViewModel) {
    EIdOnSiteIntroScreenContent(
        onOpenRequestForm = viewModel::onOpenRequestForm,
        onSkip = viewModel::onSkip,
    )
}

@Composable
private fun EIdOnSiteIntroScreenContent(
    onOpenRequestForm: () -> Unit,
    onSkip: () -> Unit,
) {
    var buttonBarHeight by remember { mutableStateOf(Sizes.s00) }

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

            onSiteInfoCard()

            item {
                WalletTexts.TitleSmall(
                    modifier = Modifier
                        .padding(start = Sizes.s04, top = Sizes.s06, end = Sizes.s04, bottom = Sizes.s02)
                        .semantics { heading() },
                    text = stringResource(R.string.eidRequest_onSiteIntro_howItWorks_sectionTitle),
                    color = WalletTheme.colorScheme.secondary,
                )
            }

            howItWorksCard()

            item {
                WalletTexts.BodySmall(
                    modifier = Modifier.padding(start = Sizes.s04, top = Sizes.s03, end = Sizes.s04),
                    text = stringResource(R.string.eidRequest_onSiteIntro_fee_note),
                    color = WalletTheme.colorScheme.secondary,
                )
            }

            item {
                Spacer(modifier = Modifier.height(buttonBarHeight))
            }
        }

        HeightReportingLayout(
            modifier = Modifier.align(Alignment.BottomCenter),
            onContentHeightMeasured = { height -> buttonBarHeight = height },
        ) {
            AdaptiveBottomButtonBar(
                modifier = Modifier.widthIn(max = Sizes.contentMaxWidth),
                backgroundColor = WalletTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(R.string.eidRequest_onSiteIntro_onSiteRequest_button),
                            onClick = onOpenRequestForm,
                            startIcon = painterResource(R.drawable.wallet_ic_external_link),
                        )
                    },
                    {
                        Buttons.TonalSecondary(
                            text = stringResource(R.string.eidRequest_onSiteIntro_skip_button),
                            onClick = onSkip,
                        )
                    },
                ),
            )
        }
    }
}

private fun LazyListScope.onSiteInfoCard() {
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
                modifier = Modifier.size(Sizes.s16),
                painter = painterResource(R.drawable.wallet_ic_supervisor_account),
                contentDescription = null,
            )

            WalletTexts.TitleMedium(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                text = stringResource(R.string.eidRequest_onSiteIntro_infoCard_cellTitle),
                textAlign = TextAlign.Start,
            )

            WalletTexts.BodyMedium(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.eidRequest_onSiteIntro_infoCard_cellBody),
                textAlign = TextAlign.Start,
            )
        }
    }
}

private fun LazyListScope.howItWorksCard() {
    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Sizes.s04),
        ) {
            HowItWorksStep(
                icon = R.drawable.wallet_ic_mobile3,
                iconContainerColor = WalletTheme.colorScheme.lightPrimary,
                iconColor = WalletTheme.colorScheme.onLightPrimary,
                title = R.string.eidRequest_onSiteIntro_fillForm_title,
                body = R.string.eidRequest_onSiteIntro_fillForm_body,
                isLast = false,
            )
            HowItWorksStep(
                icon = R.drawable.wallet_ic_mobile3,
                iconContainerColor = WalletTheme.colorScheme.lightPrimary,
                iconColor = WalletTheme.colorScheme.onLightPrimary,
                title = R.string.eidRequest_onSiteIntro_bookAppointment_title,
                body = R.string.eidRequest_onSiteIntro_bookAppointment_body,
                isLast = false,
            )
            HowItWorksStep(
                icon = R.drawable.wallet_ic_domain,
                iconContainerColor = WalletTheme.colorScheme.sensitiveBadge,
                iconColor = WalletTheme.colorScheme.onSensitiveBadge,
                title = R.string.eidRequest_onSiteIntro_visitOffice_title,
                body = R.string.eidRequest_onSiteIntro_visitOffice_body,
                isLast = false,
            )
            HowItWorksStep(
                icon = R.drawable.wallet_ic_checkmark,
                iconContainerColor = WalletTheme.colorScheme.lightTertiary,
                iconColor = WalletTheme.colorScheme.onLightTertiary,
                title = R.string.eidRequest_onSiteIntro_receiveEId_title,
                body = null,
                isLast = true,
            )
        }
    }
}

@Composable
private fun HowItWorksStep(
    @DrawableRes icon: Int,
    iconContainerColor: Color,
    iconColor: Color,
    @StringRes title: Int,
    @StringRes body: Int?,
    isLast: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .semantics(mergeDescendants = true) {},
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(Sizes.s07)
                    .background(color = iconContainerColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.size(Sizes.s03),
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconColor,
                )
            }
            if (!isLast) {
                VerticalDivider(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = Sizes.s02)
                        .heightIn(min = Sizes.s04),
                    thickness = Sizes.line01,
                    color = WalletTheme.colorScheme.outlineVariant,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = Sizes.s02),
        ) {
            WalletTexts.TitleMedium(
                text = stringResource(title),
                color = WalletTheme.colorScheme.onSurface,
            )
            body?.let {
                WalletTexts.BodyMedium(
                    text = stringResource(it),
                )
            }
        }
    }
}

@WalletAllScreenPreview
@Composable
private fun EIdOnSiteIntroScreenPreview() {
    WalletTheme {
        EIdOnSiteIntroScreenContent(
            onOpenRequestForm = {},
            onSkip = {},
        )
    }
}
