package com.openlane.theblock.app.find.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val vin: String,
    val year: Int,
    val make: String,
    val model: String,
    val trim: String,
    val bodyStyle: String,
    val exteriorColor: String,
    val interiorColor: String,
    val engine: String,
    val transmission: String,
    val drivetrain: String,
    val odometerKm: Int,
    val fuelType: String,
    val conditionGrade: Double,
    val conditionReport: String,
    val damageNotes: List<String>,
    val titleStatus: String,
    val city: String,
    val province: String,
    val dealership: String,
    val lot: String,
    val photos: List<String>,
)
