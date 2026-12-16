package com.openlane.theblock.app.login.domain

data class Credentials(val username: String, val password: String) {
    init {
        require(username.isNotBlank())
        require(password.isNotBlank())
    }
}
