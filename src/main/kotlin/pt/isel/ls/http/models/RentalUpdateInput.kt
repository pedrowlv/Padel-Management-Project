package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class RentalUpdateInput(
    val newDate: String,
    val newStartTime: Int,
    val newEndTime: Int,
)
