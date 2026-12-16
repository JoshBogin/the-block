package com.openlane.theblock.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.CompactLabelStyle
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun ResultCountPill(text: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .height(28.dp)
            .background(colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_car), contentDescription = null, tint = colorScheme.secondary, modifier = Modifier.size(15.dp))
        Text(text, style = CompactLabelStyle, color = colorScheme.secondary)
    }
}

@PreviewLightDark
@Composable
private fun ResultCountPillPreview() {
    TheBlockAppTheme {
        ResultCountPill(text = stringResource(R.string.label_with_count, stringResource(R.string.nav_find), 24))
    }
}
