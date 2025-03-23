package Models

import Domain.Date
import kotlinx.serialization.Serializable

@Serializable
class RentalInput(val cid: Int, val crid: Int, val date: String, val duration: Int)
