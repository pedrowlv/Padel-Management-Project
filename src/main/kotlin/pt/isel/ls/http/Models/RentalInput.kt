package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class RentalInput(val cid: Int, val crid: Int, val date: String, val startTime: Int, val endTime: Int)
