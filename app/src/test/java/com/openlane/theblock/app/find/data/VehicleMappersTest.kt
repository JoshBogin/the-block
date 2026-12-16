package com.openlane.theblock.app.find.data

import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.core.data.remote.VehicleDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VehicleMappersTest {

    private val dto = VehicleDto(
        id = "a",
        vin = "CG2UAF4T8LRBBVWJY",
        year = 2025,
        make = "Mazda",
        model = "CX-5",
        bodyStyle = "SUV",
        transmission = "automatic",
        drivetrain = "4wd",
        odometerKm = 24_534,
        fuelType = "gasoline",
        conditionGrade = 4.0,
        titleStatus = "salvage",
        city = "Kelowna",
        province = "BC",
        lot = "A-0001",
    )

    @Test
    fun `PARSE-02 a full record maps`() {
        val vehicle = dto.toVehicleOrNull()!!

        assertEquals("a", vehicle.id.value)
        assertEquals(2025, vehicle.year.value)
        assertEquals(BodyStyle.Suv, vehicle.bodyStyle)
        assertEquals(Drivetrain.FourWd, vehicle.drivetrain)
        assertEquals(TitleStatus.Salvage, vehicle.titleStatus)
        assertEquals("Kelowna", vehicle.location.city)
    }

    @Test
    fun `PARSE-03 whole and fractional grades map`() {
        assertEquals(4.0, dto.copy(conditionGrade = 4.0).toVehicleOrNull()!!.conditionGrade.value, 0.0)
        assertEquals(3.5, dto.copy(conditionGrade = 3.5).toVehicleOrNull()!!.conditionGrade.value, 0.0)
    }

    @Test
    fun `PARSE-06 an unknown body style maps to Other`() {
        assertEquals(BodyStyle.Other, dto.copy(bodyStyle = "van").toVehicleOrNull()!!.bodyStyle)
    }

    @Test
    fun `PARSE-08 a record missing a required field is skipped`() {
        assertNull(dto.copy(id = null).toVehicleOrNull())
        assertNull(dto.copy(vin = null).toVehicleOrNull())
    }

    @Test
    fun `an entity round trip keeps the vehicle`() {
        val vehicle = aVehicle(damageNotes = listOf("Scratch on bumper"))

        assertEquals(vehicle, vehicle.toEntity().toDomain())
    }
}
