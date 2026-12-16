package com.openlane.theblock.app.login.domain

import org.junit.Assert.assertThrows
import org.junit.Test

class CredentialsTest {

    @Test
    fun `AUTH-03 blank username is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Credentials(username = " ", password = "openlane") }
    }

    @Test
    fun `AUTH-03 blank password is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Credentials(username = "buyer", password = "") }
    }
}
