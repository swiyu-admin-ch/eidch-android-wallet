package ch.admin.foitt.wallet.platform.composables.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun ClusterCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors().copy(containerColor = WalletTheme.colorScheme.listItemBackground),
    shape: Shape = RoundedCornerShape(Sizes.s05),
    content: @Composable ColumnScope.() -> Unit,
) = Card(
    modifier = modifier,
    colors = colors,
    shape = shape,
    content = content,
)

@WalletComponentPreview
@Composable
private fun ClusterCardPreview() {
    WalletTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Sizes.s04)) {
            ClusterCard {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
                    headlineContent = { Text(text = "Single item") },
                )
            }
            ClusterCard(modifier = Modifier.padding(horizontal = Sizes.s04)) {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
                    headlineContent = { Text(text = "First item") },
                )
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = WalletTheme.colorScheme.listItemBackground),
                    headlineContent = { Text(text = "Second item") },
                )
            }
        }
    }
}
