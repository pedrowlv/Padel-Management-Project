package http

import kotlinx.serialization.Serializable
import java.util.*

data class User(val uid: Int, val name: String, val email: Email)

data class Club(val cid: Int, val name: String, val owner: User)

data class Court(val crid: Int, val name: String, val club: Club)

data class Rental(val rid: Int, val date: Date, val user: User, val court: Court)

data class Email(val email: String) {
    init {
        require('@' in email) { "Invalid email" }
    }
}

/*criar user input em que so introduz o nome e o email do user por exemplo
e retornar um user output com o uid token e nome
 */
