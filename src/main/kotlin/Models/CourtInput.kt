package Models

import kotlinx.serialization.Serializable

@Serializable
class CourtInput(val name: String, val crid: Int){
    init {
        require(name.isNotEmpty()) { "Invalid name" }
    }
}