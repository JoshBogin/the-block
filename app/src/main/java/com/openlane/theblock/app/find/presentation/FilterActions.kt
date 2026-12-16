package com.openlane.theblock.app.find.presentation

import androidx.compose.runtime.Stable
import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.MakeModel
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.core.domain.Money

@Stable
interface FilterActions {
    fun onMakeToggle(make: String)
    fun onModelToggle(model: MakeModel)
    fun onBodyStyleToggle(style: BodyStyle)
    fun onFuelTypeToggle(fuel: FuelType)
    fun onTitleStatusToggle(status: TitleStatus)
    fun onDrivetrainToggle(drivetrain: Drivetrain)
    fun onTransmissionToggle(transmission: Transmission)
    fun onMinGradeSelect(min: Double?)
    fun onPriceRangeChange(min: Money?, max: Money?)
    fun onYearRangeChange(min: Int?, max: Int?)
    fun onKmRangeChange(min: Int?, max: Int?)
    fun onResetFilters(group: FilterGroup? = null)
}
