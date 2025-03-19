package Models

import kotlinx.serialization.Serializable

@Serializable
class CourtInput(val name: String, val cid: Int) {
    init {
        require(name.isNotEmpty()) { "Invalid name" }
    }
}
