package com.openlane.theblock.core.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Every field is optional so one bad record is skipped by the mapper instead of failing the whole list.
@Serializable
data class VehicleDto(
    val id: String? = null,
    val vin: String? = null,
    val year: Int? = null,
    val make: String? = null,
    val model: String? = null,
    val trim: String? = null,
    @SerialName("body_style") val bodyStyle: String? = null,
    @SerialName("exterior_color") val exteriorColor: String? = null,
    @SerialName("interior_color") val interiorColor: String? = null,
    val engine: String? = null,
    val transmission: String? = null,
    val drivetrain: String? = null,
    @SerialName("odometer_km") val odometerKm: Int? = null,
    @SerialName("fuel_type") val fuelType: String? = null,
    @SerialName("condition_grade") val conditionGrade: Double? = null,
    @SerialName("condition_report") val conditionReport: String? = null,
    @SerialName("damage_notes") val damageNotes: List<String> = emptyList(),
    @SerialName("title_status") val titleStatus: String? = null,
    val province: String? = null,
    val city: String? = null,
    @SerialName("auction_start") val auctionStart: String? = null,
    @SerialName("starting_bid") val startingBid: Long? = null,
    @SerialName("reserve_price") val reservePrice: Long? = null,
    @SerialName("buy_now_price") val buyNowPrice: Long? = null,
    val images: List<String> = emptyList(),
    @SerialName("selling_dealership") val sellingDealership: String? = null,
    val lot: String? = null,
    @SerialName("current_bid") val currentBid: Long? = null,
    @SerialName("bid_count") val bidCount: Int = 0,
)
