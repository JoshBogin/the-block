package com.openlane.theblock.core.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun SearchField(
    state: TextFieldState,
    label: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    TextField(
        state = state,
        placeholder = { Text(hint) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(26.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colorScheme.surfaceVariant,
            unfocusedContainerColor = colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
    )
}

@PreviewLightDark
@Composable
private fun SearchFieldPreview() {
    TheBlockAppTheme {
        SearchField(
            state = TextFieldState(),
            label = stringResource(R.string.find_search_label),
            hint = stringResource(R.string.find_search_hint),
        )
    }
}
