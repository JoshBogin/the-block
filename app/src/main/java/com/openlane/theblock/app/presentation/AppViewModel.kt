package com.openlane.theblock.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.profile.domain.ObserveThemeMode
import com.openlane.theblock.app.profile.domain.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppViewModel @Inject constructor(
    observeCurrentBuyer: ObserveCurrentBuyer,
    observeThemeMode: ObserveThemeMode,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.System)

    val authState: StateFlow<AppAuthState> = observeCurrentBuyer()
        .map { buyer -> if (buyer == null) AppAuthState.NotAuthenticated else AppAuthState.Authenticated }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppAuthState.Initializing)
}
