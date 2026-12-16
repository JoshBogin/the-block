package com.openlane.theblock.app.find.domain

@JvmInline
value class Vin(val value: String) {
    init {
        require(
            value.length == 17 && value.all { it.isLetterOrDigit() } &&
                value.none { it in "IOQ" },
        )
    }
}

@JvmInline
value class ModelYear(val value: Int)

@JvmInline
value class Odometer(val km: Int) {
    init {
        require(km >= 0)
    }
}

@JvmInline
value class ConditionGrade(val value: Double) {
    init {
        require(value in 1.0..5.0)
    }
}

data class Location(val city: String, val province: String)

@JvmInline
value class Dealership(val name: String)

@JvmInline
value class PhotoUrl(val value: String)

@JvmInline
value class DamageNote(val text: String)

enum class BodyStyle { Suv, Sedan, Truck, Hatchback, Coupe, Other }

enum class FuelType { Gasoline, Hybrid, Electric, Diesel, Other }

enum class Transmission { Automatic, Cvt, Manual, SingleSpeed, Other }

enum class Drivetrain { Fwd, Awd, FourWd, Rwd, Other }

enum class TitleStatus { Clean, Rebuilt, Salvage, Other }
