package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class CourtOutput(val crid: Int, val name: String, val club: ClubOutput)
