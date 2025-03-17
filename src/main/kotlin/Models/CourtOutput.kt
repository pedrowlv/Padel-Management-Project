package Models

import Domain.Club
import kotlinx.serialization.Serializable

@Serializable
class CourtOutput(val crid: Int, val name: String, val club: ClubOutput)