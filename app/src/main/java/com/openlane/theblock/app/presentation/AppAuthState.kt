package com.openlane.theblock.app.presentation

sealed interface AppAuthState {
    data object Initializing : AppAuthState
    data object NotAuthenticated : AppAuthState
    data object Authenticated : AppAuthState
}
