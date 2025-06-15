package pt.isel.ls.domain

data class User(val uid: Int, val name: String, val email: Email, val token: String, val password: String) {
    init {
        require(uid > 0) { "User ID (uid) must be greater than zero" }
        require(name.isNotBlank() && name.length >= 2) { "User name must not be empty and have at least 2 characters" }
        require(name.matches(Regex("^[A-Za-z0-9]+( [A-Za-z0-9]+)*$"))) { "User name can contain letters, numbers and spaces" }
        require(name.any { it.isLetter() }) { "User name must contain at least one letter" }
        require(token.isNotBlank()) { "Token must not be empty" }
    }
}
