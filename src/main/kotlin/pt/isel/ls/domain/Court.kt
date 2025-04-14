package pt.isel.ls.domain

data class Court(val crid: Int, val name: String, val club: Club) {
    init {
        require(crid > 0) { "Court ID (crid) must be greater than zero" }
        require(name.isNotBlank()) { "Court name must not be blank" }
        require(name.length in 3..50) { "Court name must be between 3 and 50 characters long" }
        require(name.matches(Regex("^[A-Za-z0-9 ]+$"))) { "Court name must only contain letters, numbers and spaces" }
    }
}
