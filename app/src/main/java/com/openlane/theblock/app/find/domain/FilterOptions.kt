package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.Money

data class FilterOption<T>(val value: T, val count: Int)

data class FilterOptions(
    val makes: List<FilterOption<String>>,
    val modelsByMake: Map<String, List<FilterOption<String>>>,
    val bodyStyles: List<FilterOption<BodyStyle>>,
    val fuelTypes: List<FilterOption<FuelType>>,
    val titleStatuses: List<FilterOption<TitleStatus>>,
    val drivetrains: List<FilterOption<Drivetrain>>,
    val transmissions: List<FilterOption<Transmission>>,
    val minGrades: List<FilterOption<Double>>,
    val priceRange: ClosedRange<Money>?,
    val yearRange: IntRange?,
    val kmRange: IntRange?,
) {
    companion object {
        private val GradeThresholds = listOf(2.0, 3.0, 4.0, 4.5)

        /**
         * Each group's counts apply every other filter in [query] but ignore the group's own
         * selection, so picking one make doesn't zero out the others. Ranges always span [all]
         * so sliders keep stable bounds.
         */
        fun from(all: List<VehicleSummary>, query: VehicleQuery): FilterOptions {
            val vehicles = all.map { it.vehicle }
            val forMakes = all.matching(query.copy(makes = emptySet(), models = emptySet()))
            val forGrades = all.matching(query.copy(minGrade = null))
            return FilterOptions(
                makes = vehicles.options(forMakes) { it.make },
                modelsByMake = vehicles.groupBy { it.make }.mapValues { (make, models) ->
                    models.options(forMakes.filter { it.make == make }) { it.model }
                },
                bodyStyles = vehicles.options(all.matching(query.copy(bodyStyles = emptySet()))) { it.bodyStyle },
                fuelTypes = vehicles.options(all.matching(query.copy(fuelTypes = emptySet()))) { it.fuelType },
                titleStatuses = vehicles.options(all.matching(query.copy(titleStatuses = emptySet()))) { it.titleStatus },
                drivetrains = vehicles.options(all.matching(query.copy(drivetrains = emptySet()))) { it.drivetrain },
                transmissions = vehicles.options(all.matching(query.copy(transmissions = emptySet()))) { it.transmission },
                minGrades = GradeThresholds.map { min ->
                    FilterOption(min, forGrades.count { it.conditionGrade.value >= min })
                },
                priceRange = all.map { it.price }.let { if (it.isEmpty()) null else it.min()..it.max() },
                yearRange = vehicles.map { it.year.value }.let { if (it.isEmpty()) null else it.min()..it.max() },
                kmRange = vehicles.map { it.odometer.km }.let { if (it.isEmpty()) null else it.min()..it.max() },
            )
        }

        private fun List<VehicleSummary>.matching(query: VehicleQuery) =
            filter(query::matches).map { it.vehicle }

        private fun <T> List<Vehicle>.options(counted: List<Vehicle>, key: (Vehicle) -> T): List<FilterOption<T>> {
            val counts = counted.groupingBy(key).eachCount()
            return map(key).distinct()
                .map { FilterOption(it, counts[it] ?: 0) }
                .sortedBy { it.value.toString().lowercase() }
        }
    }
}
