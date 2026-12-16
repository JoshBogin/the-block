package com.openlane.theblock.app.find.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class VehicleValuesTest {

    @Test
    fun `VO-01 valid VIN is accepted`() {
        assertEquals("CG2UAF4T8LRBBVWJY", Vin("CG2UAF4T8LRBBVWJY").value)
    }

    @Test
    fun `VO-02 VIN with 16 characters is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Vin("CG2UAF4T8LRBBVWJ") }
    }

    @Test
    fun `VO-02 VIN containing I O or Q is rejected`() {
        listOf("IG2UAF4T8LRBBVWJY", "OG2UAF4T8LRBBVWJY", "QG2UAF4T8LRBBVWJY").forEach { vin ->
            assertThrows(vin, IllegalArgumentException::class.java) { Vin(vin) }
        }
    }

    @Test
    fun `VO-03 condition grade bounds are inclusive`() {
        assertEquals(1.0, ConditionGrade(1.0).value, 0.0)
        assertEquals(5.0, ConditionGrade(5.0).value, 0.0)
    }

    @Test
    fun `VO-03 condition grade outside 1 to 5 is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { ConditionGrade(0.9) }
        assertThrows(IllegalArgumentException::class.java) { ConditionGrade(5.1) }
    }

    @Test
    fun `VO-04 zero odometer is accepted`() {
        assertEquals(0, Odometer(0).km)
    }

    @Test
    fun `VO-04 negative odometer is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Odometer(-1) }
    }
}
