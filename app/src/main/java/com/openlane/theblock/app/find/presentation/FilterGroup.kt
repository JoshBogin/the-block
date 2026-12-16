package com.openlane.theblock.app.find.presentation

import androidx.annotation.StringRes
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.VehicleQuery

enum class FilterGroup { Price, Mileage, MakeModel, Year, BodyType }

fun VehicleQuery.reset(group: FilterGroup?): VehicleQuery = when (group) {
    null -> VehicleQuery(text = text, sort = sort)
    FilterGroup.Price -> copy(minPrice = null, maxPrice = null)
    FilterGroup.Mileage -> copy(minKm = null, maxKm = null)
    FilterGroup.MakeModel -> copy(makes = emptySet(), models = emptySet())
    FilterGroup.Year -> copy(minYear = null, maxYear = null)
    FilterGroup.BodyType -> copy(bodyStyles = emptySet())
}

val VehicleQuery.activeFilterCount: Int
    get() = listOf(
        minPrice != null || maxPrice != null,
        minKm != null || maxKm != null,
        minYear != null || maxYear != null,
        makes.isNotEmpty(),
        models.isNotEmpty(),
        bodyStyles.isNotEmpty(),
        fuelTypes.isNotEmpty(),
        titleStatuses.isNotEmpty(),
        drivetrains.isNotEmpty(),
        transmissions.isNotEmpty(),
        minGrade != null,
    ).count { it }

@get:StringRes
val FilterGroup.title: Int
    get() = when (this) {
        FilterGroup.Price -> R.string.filter_price
        FilterGroup.Mileage -> R.string.filter_mileage
        FilterGroup.MakeModel -> R.string.filter_make_model
        FilterGroup.Year -> R.string.filter_year
        FilterGroup.BodyType -> R.string.filter_body_type
    }
