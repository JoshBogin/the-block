package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.AuctionStatus

data class VehicleQuery(
    val text: String = "",
    val makes: Set<String> = emptySet(),
    val models: Set<MakeModel> = emptySet(),
    val bodyStyles: Set<BodyStyle> = emptySet(),
    val fuelTypes: Set<FuelType> = emptySet(),
    val titleStatuses: Set<TitleStatus> = emptySet(),
    val drivetrains: Set<Drivetrain> = emptySet(),
    val transmissions: Set<Transmission> = emptySet(),
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val minKm: Int? = null,
    val maxKm: Int? = null,
    val minGrade: Double? = null,
    val minPrice: Money? = null,
    val maxPrice: Money? = null,
    val sort: VehicleSort = VehicleSort.EndingSoonest,
) {
    /** Check which vehicles match the query and filters.
     * Must match all non-null or non-empty fields.
     *
     * @param summary The vehicle summary to check.
     * @return True if the vehicle matches the query and filters.*/
    fun matches(summary: VehicleSummary): Boolean {
        val v = summary.vehicle
        return matchesText(v) &&
            matchesMakeAndModel(v) &&
            bodyStyles.allows(v.bodyStyle) &&
            fuelTypes.allows(v.fuelType) &&
            titleStatuses.allows(v.titleStatus) &&
            drivetrains.allows(v.drivetrain) &&
            transmissions.allows(v.transmission) &&
            (minYear == null || v.year.value >= minYear) &&
            (maxYear == null || v.year.value <= maxYear) &&
            (minKm == null || v.odometer.km >= minKm) &&
            (maxKm == null || v.odometer.km <= maxKm) &&
            (minGrade == null || v.conditionGrade.value >= minGrade) &&
            (minPrice == null || summary.price >= minPrice) &&
            (maxPrice == null || summary.price <= maxPrice)
    }

    // A make with no models picked matches all its models; picking models narrows only that make.
    private fun matchesMakeAndModel(v: Vehicle): Boolean {
        if (makes.isEmpty()) return true
        val make = makes.firstOrNull { it.equals(v.make, ignoreCase = true) } ?: return false
        val pickedModels = models.filter { it.make.equals(make, ignoreCase = true) }
        return pickedModels.isEmpty() || pickedModels.any { it.model.equals(v.model, ignoreCase = true) }
    }

    private fun <T> Set<T>.allows(value: T) = isEmpty() || value in this

    fun apply(summaries: List<VehicleSummary>): List<VehicleSummary> =
        summaries.filter(::matches).sortedWith(comparator())

    /** Check which text matches the query.
     * All Vehicles match empty string. All words in query must be in vehicle text fields.
     *
     * @param v The vehicle to check.
     * @return True if the vehicle matches the query.
     */
    private fun matchesText(v: Vehicle): Boolean {
        val words = text.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return true
        val haystack = listOf(v.year.value.toString(), v.make, v.model, v.trim, v.vin.value, v.lot, v.dealership.name)
            .joinToString(" ")
            .lowercase()
        return words.all { it in haystack }
    }

    private fun comparator(): Comparator<VehicleSummary> {
        val byLot = compareBy<VehicleSummary> { it.vehicle.lot }
        return when (sort) {
            // Live lots first, then upcoming, then ended, so "ending soonest" isn't topped by lots that already ended.
            VehicleSort.EndingSoonest -> compareBy<VehicleSummary>({ it.status.sortGroup() }, { it.endsAt })
            VehicleSort.PriceLowToHigh -> compareBy { it.price }
            VehicleSort.PriceHighToLow -> compareByDescending { it.price }
            VehicleSort.YearNewest -> compareByDescending { it.vehicle.year.value }
            VehicleSort.MileageLowest -> compareBy { it.vehicle.odometer.km }
        }.then(byLot)
    }

    private fun AuctionStatus.sortGroup() = when (this) {
        AuctionStatus.Live -> 0
        AuctionStatus.Upcoming -> 1
        is AuctionStatus.Ended -> 2
    }
}

data class MakeModel(val make: String, val model: String)

enum class VehicleSort { EndingSoonest, PriceLowToHigh, PriceHighToLow, YearNewest, MileageLowest }
