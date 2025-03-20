package Domain

import Models.UserOutput

data class Club(val cid: Int, val name: String, val owner: UserOutput) {
    init {
        require(cid > 0) { "Club ID (cid) must be greater than zero" }
        require(name.isNotBlank()) { "Club name must not be blank" }
        require(name.length in 3..50) { "Club name must be between 3 and 50 characters long" }
        require(name.matches(Regex("^[A-Za-z0-9 ]+$"))) { "Club name can only contain letters, numbers and spaces"}
    }
}