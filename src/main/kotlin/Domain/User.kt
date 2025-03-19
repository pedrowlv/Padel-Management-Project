package Domain

data class User(val uid: Int, val name: String, val email: Email, val token: String) {
    init {
        require(name.matches(Regex("^[A-Za-z]+$"))) { "Name can only contain letters" }
    }
}
