package com.openlane.theblock.app.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.login.domain.Credentials
import com.openlane.theblock.app.login.domain.SignIn
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signIn: SignIn,
) : ViewModel() {

    private val username = MutableStateFlow("")
    private val password = MutableStateFlow("")

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _signInFailed = MutableStateFlow(false)
    val signInFailed: StateFlow<Boolean> = _signInFailed.asStateFlow()

    val canSubmit: StateFlow<Boolean> =
        combine(username, password, _isSigningIn) { user, pass, busy ->
            user.isNotBlank() && pass.isNotBlank() && !busy
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun onUsernameChange(value: String) {
        username.value = value
        _signInFailed.value = false
    }

    fun onPasswordChange(value: String) {
        password.value = value
        _signInFailed.value = false
    }

    fun onSubmit() {
        if (username.value.isBlank() || password.value.isBlank() || _isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            try {
                signIn(Credentials(username.value, password.value))
                password.value = ""
            } catch (expected: IOException) {
                _signInFailed.value = true
            } finally {
                _isSigningIn.value = false
            }
        }
    }
}
