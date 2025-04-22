package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable // Important for JSON processing
class RentalUpdateInput(
    val newDate: String,
    val newDuration: Int // Represents the desired *length* of the rental in hours
)