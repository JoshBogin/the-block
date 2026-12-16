package com.openlane.theblock.core.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionIcon: ImageVector? = Icons.Filled.Search,
    outlinedAction: Boolean = false,
    iconContainerColor: Color = colorScheme.primaryContainer,
    iconTint: Color = colorScheme.secondary,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 24.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .size(96.dp)
                .background(iconContainerColor, CircleShape),
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = iconTint, modifier = Modifier.size(44.dp))
        }
        Text(title, style = typography.titleLarge, color = colorScheme.secondary, textAlign = TextAlign.Center)
        Text(body, style = typography.bodyLarge, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        val actionModifier = Modifier
            .padding(top = 12.dp)
            .height(48.dp)
        val actionPadding = PaddingValues(horizontal = 24.dp)
        val actionContent: @Composable RowScope.() -> Unit = {
            if (actionIcon != null) {
                Icon(actionIcon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(actionLabel)
        }
        if (outlinedAction) {
            OutlinedButton(
                onClick = onAction,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.secondary),
                border = BorderStroke(1.dp, colorScheme.outline),
                contentPadding = actionPadding,
                modifier = actionModifier,
                content = actionContent,
            )
        } else {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.tertiary, contentColor = colorScheme.onTertiary),
                contentPadding = actionPadding,
                modifier = actionModifier,
                content = actionContent,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyStatePreview() {
    TheBlockAppTheme {
        EmptyState(
            icon = R.drawable.ic_search_off,
            title = stringResource(R.string.find_empty_title),
            body = stringResource(R.string.find_empty_body),
            actionLabel = stringResource(R.string.find_cars),
            onAction = {},
        )
    }
}
