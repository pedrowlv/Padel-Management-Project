package Domain

data class Email(val email: String) {
    init {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        require('@' in email) { "Invalid email" }
        require(email.matches(emailRegex)) { "Invalid email" }
    }

}