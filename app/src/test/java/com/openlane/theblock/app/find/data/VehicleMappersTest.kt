package com.openlane.theblock.app.find.data

import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.di.NetworkModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleMappersTest {

    private val json = NetworkModule.provideJson()

    private fun decode(record: String): VehicleDto = json.decodeFromString(record)

    private fun record(vararg overrides: Pair<String, String>): String {
        val fields = linkedMapOf(
            "id" to "\"4e3cd74f-bb88-4efe-b234-bcb2f7474b40\"",
            "vin" to "\"CG2UAF4T8LRBBVWJY\"",
            "year" to "2025",
            "make" to "\"Mazda\"",
            "model" to "\"CX-5\"",
            "trim" to "\"Turbo\"",
            "body_style" to "\"SUV\"",
            "exterior_color" to "\"Blue\"",
            "interior_color" to "\"Light Grey\"",
            "engine" to "\"2.5L I4\"",
            "transmission" to "\"automatic\"",
            "drivetrain" to "\"FWD\"",
            "odometer_km" to "24534",
            "fuel_type" to "\"gasoline\"",
            "condition_grade" to "4",
            "condition_report" to "\"Very clean vehicle inside and out.\"",
            "damage_notes" to "[]",
            "title_status" to "\"clean\"",
            "province" to "\"Ontario\"",
            "city" to "\"Mississauga\"",
            "auction_start" to "\"2026-04-05T19:00:00\"",
            "starting_bid" to "20500",
            "reserve_price" to "29000",
            "buy_now_price" to "null",
            "images" to "[\"https://placehold.co/800x600?text=1\"]",
            "selling_dealership" to "\"Highway 7 Auto Sales\"",
            "lot" to "\"A-0001\"",
            "current_bid" to "21000",
            "bid_count" to "11",
        )
        overrides.forEach { (key, value) -> fields[key] = value }
        return fields.entries
            .filter { it.value != OMIT }
            .joinToString(prefix = "{", postfix = "}") { "\"${it.key}\": ${it.value}" }
    }

    @Test
    fun `PARSE-02 full record maps every field`() {
        val vehicle = decode(record()).toVehicleOrNull()!!

        assertEquals("4e3cd74f-bb88-4efe-b234-bcb2f7474b40", vehicle.id.value)
        assertEquals("CG2UAF4T8LRBBVWJY", vehicle.vin.value)
        assertEquals(2025, vehicle.year.value)
        assertEquals("Mazda", vehicle.make)
        assertEquals("CX-5", vehicle.model)
        assertEquals("Turbo", vehicle.trim)
        assertEquals(BodyStyle.Suv, vehicle.bodyStyle)
        assertEquals("Blue", vehicle.exteriorColor)
        assertEquals("Light Grey", vehicle.interiorColor)
        assertEquals("2.5L I4", vehicle.engine)
        assertEquals(Transmission.Automatic, vehicle.transmission)
        assertEquals(Drivetrain.Fwd, vehicle.drivetrain)
        assertEquals(24_534, vehicle.odometer.km)
        assertEquals(FuelType.Gasoline, vehicle.fuelType)
        assertEquals(4.0, vehicle.conditionGrade.value, 0.0)
        assertEquals("Very clean vehicle inside and out.", vehicle.conditionReport)
        assertEquals(TitleStatus.Clean, vehicle.titleStatus)
        assertEquals("Mississauga", vehicle.location.city)
        assertEquals("Ontario", vehicle.location.province)
        assertEquals("Highway 7 Auto Sales", vehicle.dealership.name)
        assertEquals("A-0001", vehicle.lot)
        assertEquals(listOf("https://placehold.co/800x600?text=1"), vehicle.photos.map { it.value })
    }

    @Test
    fun `PARSE-03 integer and decimal condition grades both parse`() {
        assertEquals(4.0, decode(record("condition_grade" to "4")).toVehicleOrNull()!!.conditionGrade.value, 0.0)
        assertEquals(3.5, decode(record("condition_grade" to "3.5")).toVehicleOrNull()!!.conditionGrade.value, 0.0)
    }

    @Test
    fun `PARSE-04 null money fields parse as null and bid count defaults to zero`() {
        val dto = decode(
            record(
                "reserve_price" to "null",
                "buy_now_price" to "null",
                "current_bid" to "null",
                "bid_count" to OMIT,
            ),
        )

        assertNull(dto.reservePrice)
        assertNull(dto.buyNowPrice)
        assertNull(dto.currentBid)
        assertEquals(0, dto.bidCount)
        assertNotNull(dto.toVehicleOrNull())
    }

    @Test
    fun `PARSE-05 empty damage notes map to an empty list`() {
        assertTrue(decode(record("damage_notes" to "[]")).toVehicleOrNull()!!.damageNotes.isEmpty())
    }

    @Test
    fun `PARSE-05 damage notes keep their text`() {
        val vehicle = decode(record("damage_notes" to "[\"Scratch on rear bumper\"]")).toVehicleOrNull()!!

        assertEquals(listOf("Scratch on rear bumper"), vehicle.damageNotes.map { it.text })
    }

    @Test
    fun `PARSE-06 unknown enum values map to Other and keep the record`() {
        val vehicle = decode(
            record(
                "body_style" to "\"van\"",
                "fuel_type" to "\"hydrogen\"",
                "transmission" to "\"dual-clutch\"",
                "drivetrain" to "\"6WD\"",
                "title_status" to "\"lemon\"",
            ),
        ).toVehicleOrNull()!!

        assertEquals(BodyStyle.Other, vehicle.bodyStyle)
        assertEquals(FuelType.Other, vehicle.fuelType)
        assertEquals(Transmission.Other, vehicle.transmission)
        assertEquals(Drivetrain.Other, vehicle.drivetrain)
        assertEquals(TitleStatus.Other, vehicle.titleStatus)
    }

    @Test
    fun `PARSE-06 enum values ignore case`() {
        val vehicle = decode(
            record("body_style" to "\"suv\"", "transmission" to "\"CVT\"", "drivetrain" to "\"awd\"", "title_status" to "\"Salvage\""),
        ).toVehicleOrNull()!!

        assertEquals(BodyStyle.Suv, vehicle.bodyStyle)
        assertEquals(Transmission.Cvt, vehicle.transmission)
        assertEquals(Drivetrain.Awd, vehicle.drivetrain)
        assertEquals(TitleStatus.Salvage, vehicle.titleStatus)
    }

    @Test
    fun `PARSE-07 unknown JSON keys are ignored`() {
        assertNotNull(decode(record("mystery_field" to "{\"nested\": true}")).toVehicleOrNull())
    }

    @Test
    fun `PARSE-08 record without id is skipped`() {
        assertNull(decode(record("id" to OMIT)).toVehicleOrNull())
    }

    @Test
    fun `PARSE-08 record without vin is skipped`() {
        assertNull(decode(record("vin" to OMIT)).toVehicleOrNull())
    }

    @Test
    fun `PARSE-08 record with an invalid value is skipped`() {
        assertNull(decode(record("vin" to "\"TOO-SHORT\"")).toVehicleOrNull())
        assertNull(decode(record("condition_grade" to "7")).toVehicleOrNull())
        assertNull(decode(record("odometer_km" to "-1")).toVehicleOrNull())
    }

    @Test
    fun `PARSE-08 bad records are dropped and the rest of the list maps`() {
        val list = json.decodeFromString<List<VehicleDto>>("[${record()}, ${record("id" to OMIT)}, ${record("lot" to "\"A-0002\"")}]")

        val vehicles = list.mapNotNull { it.toVehicleOrNull() }

        assertEquals(listOf("A-0001", "A-0002"), vehicles.map { it.lot })
    }

    @Test
    fun `CACHE-01 vehicle survives the entity round trip`() {
        val vehicle = aVehicle(damageNotes = listOf("Dent on door"), titleStatus = TitleStatus.Rebuilt)

        assertEquals(vehicle, vehicle.toEntity().toDomain())
    }

    private companion object {
        const val OMIT = "__omit__"
    }
}
