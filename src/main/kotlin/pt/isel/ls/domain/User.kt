package pt.isel.ls.domain

data class User(val uid: Int, val name: String, val email: Email, val token: String, val password: String) {
    init {
        require(uid > 0) { "User ID (uid) must be greater than zero" }
        require(name.isNotBlank() && name.length >= 2) { "User name must not be empty and have at least 2 characters" }
        require(name.matches(Regex("^[A-Za-z]+( [A-Za-z]+)*$"))) { "User name can only contain letters and spaces" }
        require(token.isNotBlank()) { "Token must not be empty" }
    }
}
