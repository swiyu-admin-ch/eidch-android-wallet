@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.feature.settings.presentation.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletListItems
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun WalletListItems.SectionHeadlineSettingsItem(
    title: String
) = WalletTexts.TitleMediumEmphasized(
    modifier = Modifier
        .fillMaxWidth()
        .padding(start = Sizes.s08)
        .semantics { heading() },
    text = title,
    color = WalletTheme.colorScheme.secondary,
)

@Composable
fun WalletListItems.LinkSettingsItem(
    title: String,
    onClick: () -> Unit,
    @DrawableRes leadingIcon: Int? = null,
) = SettingsItem(
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    title = title,
    titleAltText = "$title ${stringResource(R.string.tk_global_externalLink_hint)}",
    backgroundColor = WalletTheme.colorScheme.listItemBackground,
    leadingContent = leadingIcon?.let {
        {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null
            )
        }
    },
    trailingContent = {
        Icon(
            painter = painterResource(id = R.drawable.wallet_ic_external_link),
            contentDescription = null
        )
    },
)

@Composable
fun WalletListItems.SwitchSettingsItem(
    title: String,
    subtitle: String?,
    isSwitchEnabled: Boolean = true,
    isSwitchChecked: Boolean,
    onSwitchChange: (Boolean) -> Unit,
    @DrawableRes leadingIcon: Int? = null,
) = SettingsItem(
    modifier = Modifier
        .toggleable(
            value = isSwitchChecked,
            enabled = isSwitchEnabled,
            role = Role.Switch,
            onValueChange = onSwitchChange,
        ),
    title = title,
    subtitle = subtitle,
    leadingContent = leadingIcon?.let {
        {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null
            )
        }
    },
    trailingContent = {
        Switch(
            checked = isSwitchChecked,
            onCheckedChange = null,
            enabled = isSwitchEnabled,
        )
    },
)

@Composable
fun WalletListItems.ClickableTextSettingsItem(
    title: String,
    onClick: () -> Unit,
    @DrawableRes leadingIcon: Int? = null,
) = SettingsItem(
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    title = title,
    backgroundColor = WalletTheme.colorScheme.listItemBackground,
    leadingContent = leadingIcon?.let {
        {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null
            )
        }
    },
    trailingContent = {
        Icon(
            painter = painterResource(id = R.drawable.wallet_ic_chevron_right),
            contentDescription = null
        )
    },
)

@Composable
fun WalletListItems.ButtonSettingsItem(
    title: String,
    onClick: () -> Unit,
    contentColor: Color = LocalContentColor.current,
    @DrawableRes leadingIcon: Int? = null,
) = SettingsItem(
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    title = title,
    titleTextColor = contentColor,
    backgroundColor = WalletTheme.colorScheme.listItemBackground,
    leadingContent = leadingIcon?.let {
        {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null,
                tint = contentColor,
            )
        }
    },
)

@Composable
fun WalletListItems.TextSettingsItem(
    title: String,
    subtitle: String? = null,
    leadingContent: @Composable (() -> Unit)? = null,
) = SettingsItem(
    title = title,
    subtitle = subtitle,
    leadingContent = leadingContent,
)

@Composable
fun WalletListItems.LicenseSettingsItem(
    title: String,
    version: String?,
    onLibraryClick: () -> Unit,
) = ListItem(
    modifier = Modifier.clickable(role = Role.Button, onClick = onLibraryClick),
    colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
    headlineContent = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Sizes.s01),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WalletTexts.BodyLarge(
                text = title,
                modifier = Modifier.weight(1f),
                color = WalletTheme.colorScheme.onSurface,
                maxLines = 1
            )
            version?.let {
                Spacer(Modifier.width(Sizes.s01))

                WalletTexts.LabelSmall(
                    text = it,
                    modifier = Modifier.width(Sizes.s12),
                    color = WalletTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                )
            }
        }
    },
    trailingContent = {
        Icon(
            painter = painterResource(id = R.drawable.wallet_ic_chevron_right),
            contentDescription = null,
        )
    },
)

@Composable
fun WalletListItems.VersionSettingsItem(
    title: String,
    version: String,
) = SettingsItem(
    title = title,
    trailingContent = {
        WalletTexts.LabelSmall(
            text = version,
            color = WalletTheme.colorScheme.onSurfaceVariant,
        )
    }
)

@Composable
fun WalletListItems.DateSettingsItem(
    title: String,
    date: String,
) = SettingsItem(
    title = title,
    trailingContent = {
        WalletTexts.BodyLarge(
            text = date,
            color = WalletTheme.colorScheme.onSurfaceVariant,
        )
    }
)

@Composable
fun WalletListItems.SpecialLinkSettingsItem(
    title: String,
    onClick: () -> Unit,
) = ListItem(
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
    headlineContent = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val linkAltText = stringResource(R.string.tk_global_externalLink_hint)
            WalletTexts.BodyMedium(
                modifier = Modifier.semantics {
                    contentDescription = "$title $linkAltText"
                },
                text = title,
                color = WalletTheme.colorScheme.error,
            )
            Icon(
                painter = painterResource(R.drawable.wallet_ic_chevron_medium),
                contentDescription = null,
                tint = WalletTheme.colorScheme.error,
            )
        }
    },
)

@Composable
fun WalletListItems.LanguageSettingsItem(
    title: String,
    isChecked: Boolean,
    onLanguageClick: () -> Unit
) = SettingsItem(
    modifier = Modifier.selectable(
        selected = isChecked,
        role = Role.RadioButton,
        onClick = onLanguageClick,
    ),
    title = title,
    trailingContent = {
        if (isChecked) {
            Icon(
                painter = painterResource(id = R.drawable.wallet_ic_checkmark_big),
                contentDescription = null,
            )
        }
    }
)

@Composable
private fun SettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    titleTextColor: Color = WalletTheme.colorScheme.onSurface,
    titleAltText: String = title,
    subtitle: String? = null,
    backgroundColor: Color = WalletTheme.colorScheme.listItemBackground,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) = ListItem(
    modifier = modifier,
    colors = ListItemDefaults.colors(containerColor = backgroundColor),
    headlineContent = {
        WalletTexts.BodyLarge(
            modifier = Modifier.semantics {
                contentDescription = titleAltText
            },
            text = title,
            color = titleTextColor,
        )
    },
    supportingContent = subtitle?.let {
        {
            WalletTexts.BodyMedium(
                text = it,
                color = WalletTheme.colorScheme.onSurfaceVariant,
            )
        }
    },
    leadingContent = leadingContent,
    trailingContent = trailingContent,
)

@WalletComponentPreview
@Composable
fun SettingsItemPreview() {
    WalletTheme {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Sizes.s02)
        ) {
            SettingsItem(
                modifier = Modifier.clickable(role = Role.Button, onClick = {}),
                title = "Feedback geben",
            )
            WalletListItems.SectionHeadlineSettingsItem(
                title = "Headline",
            )
            WalletListItems.LinkSettingsItem(
                title = "Item with link to external",
                onClick = {},
            )
            WalletListItems.SwitchSettingsItem(
                title = "Item with switch",
                subtitle = "Subtitle",
                isSwitchEnabled = true,
                isSwitchChecked = true,
                onSwitchChange = {},
            )
            WalletListItems.ClickableTextSettingsItem(
                title = "Item clickable text",
                onClick = {},
            )
            WalletListItems.ButtonSettingsItem(
                title = "Button",
                onClick = {},
            )
            WalletListItems.TextSettingsItem(
                title = "Item only title",
                subtitle = "subtitle",
            )
            WalletListItems.LicenseSettingsItem(
                title = "Library name",
                version = "1.2.3",
                onLibraryClick = {},
            )
            WalletListItems.VersionSettingsItem(
                title = "Build number",
                version = "1.2.3"
            )
            WalletListItems.DateSettingsItem(
                title = "Last Backup",
                date = "01.02.2000 12:34"
            )
            WalletListItems.LanguageSettingsItem(
                title = "English",
                isChecked = true,
                onLanguageClick = {},
            )
            WalletListItems.SpecialLinkSettingsItem(
                title = "special link",
                onClick = {},
            )
        }
    }
}
