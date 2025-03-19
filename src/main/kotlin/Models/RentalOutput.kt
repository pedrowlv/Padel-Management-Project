package Models

import kotlinx.serialization.Serializable

@Serializable
class RentalOutput(val rid: Int, val date: String, val duration: Int, val user: UserOutput, val court: CourtOutput)
