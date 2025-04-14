package pt.isel.ls.domain

data class Email(val email: String) {
    init {
        require(email.isNotBlank()) { "Email must not be empty" }
        require(email.length in 5..320) { "Email must be between 5 and 320 characters long" }

        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        require(email.matches(emailRegex)) { "Invalid email format." }
    }
}
