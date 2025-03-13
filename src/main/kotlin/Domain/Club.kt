package Domain

import Models.UserOutput
import kotlinx.serialization.Serializable

@Serializable
data class Club(val cid: Int, val name: String, val owner: UserOutput)
