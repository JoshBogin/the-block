package com.openlane.theblock.core.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.openlane.theblock.R

// Stands in for the Bids and Track tabs until their screens are built.
@Composable
fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { TopBar(title = title) },
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        modifier = modifier,
    ) { contentPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            Text(stringResource(R.string.coming_soon), style = typography.titleMedium, color = colorScheme.onSurfaceVariant)
        }
    }
}
