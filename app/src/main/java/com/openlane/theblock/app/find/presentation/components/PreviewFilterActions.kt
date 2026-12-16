package com.openlane.theblock.app.find.presentation.components

import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.MakeModel
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.app.find.presentation.FilterActions
import com.openlane.theblock.app.find.presentation.FilterGroup
import com.openlane.theblock.core.domain.Money

internal object PreviewFilterActions : FilterActions {
    override fun onMakeToggle(make: String) = Unit
    override fun onModelToggle(model: MakeModel) = Unit
    override fun onBodyStyleToggle(style: BodyStyle) = Unit
    override fun onFuelTypeToggle(fuel: FuelType) = Unit
    override fun onTitleStatusToggle(status: TitleStatus) = Unit
    override fun onDrivetrainToggle(drivetrain: Drivetrain) = Unit
    override fun onTransmissionToggle(transmission: Transmission) = Unit
    override fun onMinGradeSelect(min: Double?) = Unit
    override fun onPriceRangeChange(min: Money?, max: Money?) = Unit
    override fun onYearRangeChange(min: Int?, max: Int?) = Unit
    override fun onKmRangeChange(min: Int?, max: Int?) = Unit
    override fun onResetFilters(group: FilterGroup?) = Unit
}
