package ch.admin.foitt.wallet.platform.credential.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.badges.presentation.SensitiveBadge
import ch.admin.foitt.wallet.platform.composables.Avatar
import ch.admin.foitt.wallet.platform.composables.AvatarSize
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterCard
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadline
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineDefaults
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineStyle
import ch.admin.foitt.wallet.platform.composables.presentation.spaceBarKeyClickable
import ch.admin.foitt.wallet.platform.credential.presentation.mock.CredentialMocks
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialClaimCluster
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialClaimImage
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialClaimText
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialElement
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme
import coil.compose.AsyncImage

fun LazyListScope.credentialElements(
    elements: List<CredentialClaimCluster>,
    showIssuer: Boolean = false,
    issuer: String? = null,
    issuerIcon: Painter? = null,
    issuanceTypeLabel: String? = null,
    onIssuanceInfoClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
) {
    itemsIndexed(elements) { index, cluster ->
        CredentialClaimCluster(
            cluster = cluster,
            firstCluster = elements.indices.first == index,
            contentPadding = contentPadding,
        )
    }

    if (showIssuer) {
        item {
            Spacer(modifier = Modifier.height(Sizes.s06))
            Column(modifier = Modifier.padding(contentPadding)) {
                ClusterHeadline(
                    text = stringResource(R.string.tk_displaydelete_displaycredential1_title5),
                    modifier = Modifier.padding(ClusterHeadlineDefaults.padding(ClusterHeadlineStyle.Section)),
                )
                Spacer(modifier = Modifier.height(Sizes.s02))
                IssuerInfo(
                    issuer = issuer,
                    issuerIcon = issuerIcon,
                    issuanceTypeLabel = issuanceTypeLabel,
                    onIssuanceInfoClick = onIssuanceInfoClick,
                )
            }
        }
    }
}

@Composable
private fun CredentialClaimCluster(
    cluster: CredentialClaimCluster,
    firstCluster: Boolean,
    contentPadding: PaddingValues,
) {
    if (!firstCluster) {
        Spacer(modifier = Modifier.height(Sizes.s06))
    }
    Column(modifier = Modifier.padding(contentPadding)) {
        ClaimClusterHeadline(label = cluster.localizedLabel, depth = 0)
        ClusterCard {
            cluster.items.forEachIndexed { index, item ->
                ClaimItem(element = item, depth = 1, lastItem = index == cluster.items.indices.last, parentIsSensitive = false)
            }
        }
    }
}

@Composable
private fun ClaimClusterHeadline(
    label: String,
    depth: Int,
) {
    val style = when (depth) {
        0 -> ClusterHeadlineStyle.Section
        1 -> ClusterHeadlineStyle.Group
        else -> ClusterHeadlineStyle.SubGroup
    }
    if (label.isNotBlank()) {
        ClusterHeadline(
            text = label,
            modifier = Modifier.padding(ClusterHeadlineDefaults.padding(style)),
            style = style,
        )
    } else {
        Spacer(modifier = Modifier.height(blankClusterHeadlineHeight(style)))
    }
}

private fun blankClusterHeadlineHeight(style: ClusterHeadlineStyle): Dp = when (style) {
    ClusterHeadlineStyle.Section -> Sizes.s08
    ClusterHeadlineStyle.Group -> Sizes.s12
    ClusterHeadlineStyle.SubGroup -> Sizes.s10
}

@Composable
private fun ClaimItem(
    element: CredentialElement,
    depth: Int,
    lastItem: Boolean,
    displayHeadlineContent: Boolean = true,
    parentIsSensitive: Boolean,
) {
    if (element is CredentialClaimCluster) {
        ClaimClusterHeadline(label = element.localizedLabel, depth = depth)
        element.items.forEachIndexed { index, item ->
            ClaimItem(
                element = item,
                depth = depth + 1,
                lastItem = index == element.items.lastIndex,
                displayHeadlineContent = !element.isSimpleTypeCluster,
                parentIsSensitive = parentIsSensitive || element.isSensitive,
            )
        }
    } else {
        ListItem(
            modifier = Modifier.testTag(tag = element.localizedLabel),
            colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
            overlineContent = if (displayHeadlineContent) {
                {
                    WalletTexts.LabelMedium(
                        text = element.localizedLabel
                    )
                }
            } else {
                null
            },
            headlineContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when (element) {
                        is CredentialClaimText -> {
                            WalletTexts.BodyLarge(
                                modifier = Modifier.weight(1f),
                                text = element.value ?: "–"
                            )
                            if (parentIsSensitive || element.isSensitive) {
                                SensitiveBadge()
                            }
                        }

                        is CredentialClaimImage -> {
                            ClaimImage(claimImage = element)
                            if (parentIsSensitive || element.isSensitive) {
                                SensitiveBadge()
                            }
                        }
                    }
                }
            },
        )
        if (!lastItem) {
            ItemDivider()
        }
    }
}

@Composable
private fun ClaimImage(
    claimImage: CredentialClaimImage,
) {
    AsyncImage(
        modifier = Modifier
            .padding(top = Sizes.s02, bottom = Sizes.s01)
            .heightIn(max = Sizes.claimImageMaxHeight)
            .clip(RoundedCornerShape(Sizes.s02)),
        model = claimImage.imageData,
        alignment = Alignment.TopStart,
        contentScale = ContentScale.Fit,
        contentDescription = null,
        filterQuality = FilterQuality.High,
    )
}

@Composable
private fun ItemDivider() = HorizontalDivider(
    modifier = Modifier
        .fillMaxWidth()
        .padding(start = Sizes.s04),
    color = WalletTheme.colorScheme.outlineVariant
)

@Composable
fun IssuerInfo(
    issuer: String?,
    issuerIcon: Painter?,
    modifier: Modifier = Modifier,
    issuanceTypeLabel: String? = null,
    onIssuanceInfoClick: (() -> Unit)? = null,
) = ClusterCard(
    modifier = modifier,
) {
    val issuerName = issuer ?: stringResource(R.string.tk_credential_offer_issuer_name_unknown)
    val issuerPainter = issuerIcon ?: painterResource(id = R.drawable.wallet_ic_actor_default)

    ListItem(
        colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
        headlineContent = { Text(text = issuerName) },
        leadingContent = {
            Avatar(
                imagePainter = issuerPainter,
                size = AvatarSize.SMALL,
                imageTint = WalletTheme.colorScheme.onSurface,
            )
        },
    )
    if (issuanceTypeLabel != null && onIssuanceInfoClick != null) {
        ItemDivider()
        ListItem(
            modifier = Modifier
                .clickable(onClick = onIssuanceInfoClick)
                .spaceBarKeyClickable(onIssuanceInfoClick)
                .semantics {
                    role = Role.Button
                },
            colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
            overlineContent = {
                WalletTexts.LabelMedium(
                    text = stringResource(R.string.tk_credentialDetail_issuanceType_label)
                )
            },
            headlineContent = { Text(text = issuanceTypeLabel) },
            trailingContent = {
                Icon(
                    modifier = Modifier.size(Sizes.s06),
                    painter = painterResource(id = R.drawable.wallet_ic_chevron),
                    contentDescription = null,
                )
            },
        )
    }
}

@WalletComponentPreview
@Composable
private fun IssuerInfoPreview() {
    WalletTheme {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(Sizes.s04),
            contentPadding = PaddingValues(all = Sizes.s04)
        ) {
            item {
                IssuerInfo(
                    issuer = "Issuer with an issuance type",
                    issuerIcon = painterResource(id = R.drawable.wallet_ic_actor_default),
                    issuanceTypeLabel = "Standard",
                    onIssuanceInfoClick = {},
                )
            }
            item {
                IssuerInfo(
                    issuer = "Issuer without an issuance type",
                    issuerIcon = painterResource(id = R.drawable.wallet_ic_actor_default),
                )
            }
            item {
                IssuerInfo(
                    issuer = null,
                    issuerIcon = painterResource(id = R.drawable.wallet_ic_actor_default),
                )
            }
            item {
                IssuerInfo(
                    issuer = "Issuer without an icon",
                    issuerIcon = null,
                )
            }
        }
    }
}

@WalletComponentPreview
@Composable
private fun CredentialElementsPreview() {
    WalletTheme {
        val issuerIcon = painterResource(id = R.drawable.wallet_ic_actor_default)
        LazyColumn(contentPadding = PaddingValues(horizontal = Sizes.s04)) {
            credentialElements(
                elements = CredentialMocks.clusterList,
                showIssuer = true,
                issuer = "Issuer01",
                issuerIcon = issuerIcon,
                issuanceTypeLabel = "Standard",
                onIssuanceInfoClick = {},
            )
        }
    }
}
