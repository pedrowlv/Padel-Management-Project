package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class RentalOutput(val rid: Int, val date: String, val duration: Pair<Int, Int>, val user: UserOutput, val court: CourtOutput)
