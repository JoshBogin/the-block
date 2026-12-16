package com.openlane.theblock.app.find.domain

import com.openlane.theblock.builders.aSummary
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilterOptionsTest {

    private val mazda = aSummary(
        aVehicle(id = VehicleId("mazda"), year = 2025, make = "Mazda", model = "CX-5", odometerKm = 24_000, grade = 4.0),
        price = 21_000,
    )
    private val oldMazda = aSummary(
        aVehicle(
            id = VehicleId("old-mazda"),
            year = 2019,
            make = "Mazda",
            model = "Mazda3",
            odometerKm = 60_000,
            grade = 4.0,
            vin = "JM1BPBLL9K1100001",
        ),
        price = 12_000,
    )
    private val chevy = aSummary(
        aVehicle(
            id = VehicleId("chevy"),
            year = 2019,
            make = "Chevrolet",
            model = "Equinox",
            odometerKm = 98_000,
            grade = 3.5,
            titleStatus = TitleStatus.Rebuilt,
        ),
        price = 9_500,
    )
    private val tesla = aSummary(
        aVehicle(
            id = VehicleId("tesla"),
            year = 2022,
            make = "Tesla",
            model = "Model 3",
            bodyStyle = BodyStyle.Sedan,
            fuelType = FuelType.Electric,
            odometerKm = 40_000,
            grade = 4.5,
        ),
        price = 32_000,
    )
    private val all = listOf(mazda, oldMazda, chevy, tesla)

    @Test
    fun `FIND-15 options are counted and sorted alphabetically`() {
        val options = FilterOptions.from(all, VehicleQuery())

        assertEquals(
            listOf(FilterOption("Chevrolet", 1), FilterOption("Mazda", 2), FilterOption("Tesla", 1)),
            options.makes,
        )
        assertEquals(
            listOf(FilterOption("CX-5", 1), FilterOption("Mazda3", 1)),
            options.modelsByMake.getValue("Mazda"),
        )
    }

    @Test
    fun `FIND-15 counts follow the other active filters and keep zero options`() {
        val options = FilterOptions.from(all, VehicleQuery(fuelTypes = setOf(FuelType.Electric)))

        assertEquals(
            listOf(FilterOption("Chevrolet", 0), FilterOption("Mazda", 0), FilterOption("Tesla", 1)),
            options.makes,
        )
    }

    @Test
    fun `FIND-15 a group ignores its own selection`() {
        val options = FilterOptions.from(all, VehicleQuery(makes = setOf("Tesla")))

        assertEquals(listOf(1, 2, 1), options.makes.map { it.count })
        assertEquals(
            listOf(FilterOption(BodyStyle.Sedan, 1), FilterOption(BodyStyle.Suv, 0)),
            options.bodyStyles,
        )
    }

    @Test
    fun `FIND-15 grade thresholds count vehicles at or above each minimum`() {
        val options = FilterOptions.from(all, VehicleQuery(minGrade = 4.5))

        assertEquals(listOf(4, 4, 3, 1), options.minGrades.map { it.count })
    }

    @Test
    fun `FIND-15 ranges span every vehicle regardless of the query`() {
        val options = FilterOptions.from(all, VehicleQuery(makes = setOf("Tesla")))

        assertEquals(Money(9_500)..Money(32_000), options.priceRange)
        assertEquals(2019..2025, options.yearRange)
        assertEquals(24_000..98_000, options.kmRange)
    }

    @Test
    fun `FIND-15 no vehicles means no ranges`() {
        val options = FilterOptions.from(emptyList(), VehicleQuery())

        assertNull(options.priceRange)
        assertNull(options.yearRange)
        assertNull(options.kmRange)
        assertEquals(emptyList<FilterOption<String>>(), options.makes)
    }
}
