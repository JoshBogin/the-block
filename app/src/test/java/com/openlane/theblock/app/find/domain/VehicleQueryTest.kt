package com.openlane.theblock.app.find.domain

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.aSummary
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleQueryTest {

    private val mazda = aSummary(
        aVehicle(id = VehicleId("mazda"), year = 2025, make = "Mazda", model = "CX-5", trim = "Turbo", lot = "A-0001"),
        price = 21_000,
    )
    private val oldMazda = aSummary(
        aVehicle(
            id = VehicleId("old-mazda"),
            year = 2019,
            make = "Mazda",
            model = "Mazda3",
            trim = "GS",
            lot = "A-0002",
            vin = "JM1BPBLL9K1100001",
        ),
        price = 12_000,
    )
    private val chevy = aSummary(
        aVehicle(
            id = VehicleId("chevy"),
            vin = "D9V7RWMW31KR4Z96R",
            year = 2019,
            make = "Chevrolet",
            model = "Equinox",
            trim = "LS",
            bodyStyle = BodyStyle.Suv,
            fuelType = FuelType.Gasoline,
            drivetrain = Drivetrain.Awd,
            odometerKm = 98_000,
            grade = 3.5,
            titleStatus = TitleStatus.Rebuilt,
            dealership = "Lakeshore Motors",
            lot = "B-0100",
        ),
        price = 9_500,
    )
    private val tesla = aSummary(
        aVehicle(
            id = VehicleId("tesla"),
            vin = "5YJ3E1EA7KF300001",
            year = 2022,
            make = "Tesla",
            model = "Model 3",
            trim = "Long Range",
            bodyStyle = BodyStyle.Sedan,
            fuelType = FuelType.Electric,
            transmission = Transmission.SingleSpeed,
            drivetrain = Drivetrain.Rwd,
            odometerKm = 40_000,
            grade = 4.5,
            lot = "C-0200",
        ),
        price = 32_000,
    )
    private val all = listOf(mazda, oldMazda, chevy, tesla)

    private fun search(query: VehicleQuery) = query.apply(all).map { it.vehicle.id.value }

    @Test
    fun `FIND-01 empty query returns every vehicle`() {
        assertEquals(all.map { it.vehicle.id.value }.toSet(), search(VehicleQuery()).toSet())
        assertEquals(all.size, search(VehicleQuery()).size)
    }

    @Test
    fun `FIND-02 text matches year`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(text = "2022")))
    }

    @Test
    fun `FIND-02 text matches make`() {
        assertEquals(setOf("chevy"), search(VehicleQuery(text = "Chevrolet")).toSet())
    }

    @Test
    fun `FIND-02 text matches model`() {
        assertEquals(listOf("chevy"), search(VehicleQuery(text = "Equinox")))
    }

    @Test
    fun `FIND-02 text matches trim`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(text = "Long Range")))
    }

    @Test
    fun `FIND-02 text matches VIN`() {
        assertEquals(listOf("chevy"), search(VehicleQuery(text = "D9V7RWMW31KR4Z96R")))
    }

    @Test
    fun `FIND-02 text matches lot`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(text = "C-0200")))
    }

    @Test
    fun `FIND-02 text matches dealership`() {
        assertEquals(listOf("chevy"), search(VehicleQuery(text = "Lakeshore")))
    }

    @Test
    fun `FIND-03 text ignores case and surrounding whitespace`() {
        assertEquals(setOf("mazda", "old-mazda"), search(VehicleQuery(text = "  mAzDa ")).toSet())
    }

    @Test
    fun `FIND-04 multi-word text must match every word`() {
        assertEquals(listOf("mazda"), search(VehicleQuery(text = "2025 mazda")))
    }

    @Test
    fun `FIND-05 no matches returns empty`() {
        assertTrue(search(VehicleQuery(text = "zzz")).isEmpty())
    }

    @Test
    fun `FIND-06 make filter`() {
        assertEquals(setOf("mazda", "old-mazda"), search(VehicleQuery(makes = setOf("Mazda"))).toSet())
    }

    @Test
    fun `FIND-06 multiple makes match any of them`() {
        assertEquals(setOf("mazda", "old-mazda", "tesla"), search(VehicleQuery(makes = setOf("Mazda", "Tesla"))).toSet())
    }

    @Test
    fun `FIND-06 picked models narrow only their own make`() {
        val query = VehicleQuery(makes = setOf("Mazda", "Tesla"), models = setOf(MakeModel("Mazda", "CX-5")))

        assertEquals(setOf("mazda", "tesla"), search(query).toSet())
    }

    @Test
    fun `FIND-06 models are ignored when their make is not selected`() {
        val query = VehicleQuery(makes = setOf("Tesla"), models = setOf(MakeModel("Mazda", "CX-5")))

        assertEquals(listOf("tesla"), search(query))
    }

    @Test
    fun `FIND-06 body style filter`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(bodyStyles = setOf(BodyStyle.Sedan))))
    }

    @Test
    fun `FIND-06 fuel filter`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(fuelTypes = setOf(FuelType.Electric))))
    }

    @Test
    fun `FIND-06 multiple fuel types match any of them`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(fuelTypes = setOf(FuelType.Electric, FuelType.Hybrid))))
    }

    @Test
    fun `FIND-06 title status filter`() {
        assertEquals(listOf("chevy"), search(VehicleQuery(titleStatuses = setOf(TitleStatus.Rebuilt))))
    }

    @Test
    fun `FIND-06 multiple title statuses match any of them`() {
        assertEquals(listOf("chevy"), search(VehicleQuery(titleStatuses = setOf(TitleStatus.Rebuilt, TitleStatus.Salvage))))
    }

    @Test
    fun `FIND-06 drivetrain filter`() {
        assertEquals(setOf("chevy", "tesla"), search(VehicleQuery(drivetrains = setOf(Drivetrain.Awd, Drivetrain.Rwd))).toSet())
    }

    @Test
    fun `FIND-06 transmission filter`() {
        assertEquals(listOf("tesla"), search(VehicleQuery(transmissions = setOf(Transmission.SingleSpeed))))
    }

    @Test
    fun `FIND-06 min km filter`() {
        assertEquals(setOf("chevy", "tesla"), search(VehicleQuery(minKm = 40_000)).toSet())
    }

    @Test
    fun `FIND-06 year range filter`() {
        assertEquals(setOf("mazda", "tesla"), search(VehicleQuery(minYear = 2020, maxYear = 2025)).toSet())
    }

    @Test
    fun `FIND-06 max km filter`() {
        assertEquals(setOf("mazda", "old-mazda", "tesla"), search(VehicleQuery(maxKm = 50_000)).toSet())
    }

    @Test
    fun `FIND-06 min grade filter`() {
        assertEquals(setOf("mazda", "old-mazda", "tesla"), search(VehicleQuery(minGrade = 4.0)).toSet())
    }

    @Test
    fun `FIND-06 price range filter`() {
        assertEquals(setOf("mazda", "old-mazda"), search(VehicleQuery(minPrice = Money(10_000), maxPrice = Money(30_000))).toSet())
    }

    @Test
    fun `FIND-07 combined filters return the intersection`() {
        val query = VehicleQuery(text = "mazda", makes = setOf("Mazda"), minPrice = Money(15_000), maxPrice = Money(25_000))

        assertEquals(listOf("mazda"), search(query))
    }

    @Test
    fun `FIND-08 range bounds are inclusive`() {
        assertEquals(listOf("mazda"), search(VehicleQuery(minPrice = Money(21_000), maxPrice = Money(21_000))))
        assertEquals(listOf("tesla"), search(VehicleQuery(minYear = 2022, maxYear = 2022)))
        assertTrue("chevy" in search(VehicleQuery(maxKm = 98_000)))
        assertTrue("chevy" in search(VehicleQuery(minGrade = 3.5)))
    }

    @Test
    fun `FIND-09 inverted range returns nothing`() {
        assertTrue(search(VehicleQuery(minPrice = Money(30_000), maxPrice = Money(10_000))).isEmpty())
        assertTrue(search(VehicleQuery(minYear = 2025, maxYear = 2019)).isEmpty())
    }

    @Test
    fun `FIND-11 sort by price ascending and descending`() {
        assertEquals(listOf("chevy", "old-mazda", "mazda", "tesla"), search(VehicleQuery(sort = VehicleSort.PriceLowToHigh)))
        assertEquals(listOf("tesla", "mazda", "old-mazda", "chevy"), search(VehicleQuery(sort = VehicleSort.PriceHighToLow)))
    }

    @Test
    fun `FIND-11 sort by year newest with ties broken by lot`() {
        assertEquals(listOf("mazda", "tesla", "old-mazda", "chevy"), search(VehicleQuery(sort = VehicleSort.YearNewest)))
    }

    @Test
    fun `FIND-11 sort by mileage lowest`() {
        val sorted = VehicleQuery(sort = VehicleSort.MileageLowest).apply(all).map { it.vehicle.odometer.km }
        assertEquals(sorted.sorted(), sorted)
    }

    @Test
    fun `FIND-11 sort by ending soonest with ties broken by lot`() {
        val soon = aSummary(aVehicle(id = VehicleId("soon"), lot = "Z-0001"), endsAt = T0 + Duration.ofMinutes(5))
        val tieB = aSummary(aVehicle(id = VehicleId("tie-b"), lot = "B-0001"), endsAt = T0 + Duration.ofHours(2))
        val tieA = aSummary(aVehicle(id = VehicleId("tie-a"), lot = "A-0001"), endsAt = T0 + Duration.ofHours(2))

        val sorted = VehicleQuery(sort = VehicleSort.EndingSoonest).apply(listOf(tieB, tieA, soon))

        assertEquals(listOf("soon", "tie-a", "tie-b"), sorted.map { it.vehicle.id.value })
    }
}
