package com.openlane.theblock.core.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.OpenlaneBlue
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import kotlinx.coroutines.launch

@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    unreadCount: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val outOfScope = stringResource(R.string.notifications_out_of_scope)
    val showOutOfScope: () -> Unit = { scope.launch { snackbarHostState.showSnackbar(outOfScope) } }

    Surface(color = colorScheme.surface, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(start = 20.dp, end = 8.dp),
        ) {
            Box(Modifier.size(width = 26.dp, height = 24.dp)) {
                Image(
                    painter = painterResource(R.drawable.ic_openlane_mark_ring),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(LocalExtendedColors.current.brandMark),
                )
                Image(
                    painter = painterResource(R.drawable.ic_openlane_mark_arc),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(OpenlaneBlue),
                )
            }
            Text(
                text = title,
                style = typography.headlineSmall,
                color = colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            NotificationButton(
                unreadCount = unreadCount,
                onClick = onNotificationsClick ?: showOutOfScope,
            )
        }
    }
}

// The badge sits outside IconButton because IconButton clips its content to a circle, which cut off
// two-digit counts.
@Composable
private fun NotificationButton(unreadCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.notifications_unread, unreadCount)
    Box(modifier = modifier.size(48.dp)) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .matchParentSize()
                .semantics { contentDescription = description },
        ) {
            Icon(
                Icons.Outlined.Notifications,
                contentDescription = null,
                tint = colorScheme.secondary,
                modifier = Modifier.size(28.dp),
            )
        }
        if (unreadCount > 0) {
            Badge(
                containerColor = colorScheme.tertiary,
                contentColor = colorScheme.onTertiary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 4.dp),
            ) {
                Text(if (unreadCount > 99) "99+" else unreadCount.toString())
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TopBarPreview() {
    TheBlockAppTheme {
        TopBar(title = stringResource(R.string.find_title))
    }
}
