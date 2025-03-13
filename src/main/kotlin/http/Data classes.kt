package http

import kotlinx.serialization.Serializable
import java.util.*

data class User(val uid: Int, val name: String, val email: Email){
    init {
        require(name.isNotBlank()) { "User name cannot be empty" }
        require(name.matches("[a-zA-Z]+".toRegex())) { "Username must contain only letters" }
    }
}


data class Club(val cid: Int, val name: String, val owner: User){
    init {
        require(name.isNotBlank()) { "Club name cannot be empty" }
    }
}

data class Court(val crid: Int, val name: String, val club: Club){
    init {
        require(name.isNotBlank()) { "Court name cannot be empty" }
    }
}

data class Rental(val rid: Int, val date: Date, val duration: Int, val user: User, val court: Court){
    init {
        require(duration > 0) { "Duration must be positive" }
        require(date.after(Date())) { "Rental date must be in the future" }
    }
}

data class Email(val email: String) {
    init {
        require('@' in email) { "Invalid email" }
    }
}

/*criar user input em que so introduz o nome e o email do user por exemplo
e retornar um user output com o uid token e nome
 */
