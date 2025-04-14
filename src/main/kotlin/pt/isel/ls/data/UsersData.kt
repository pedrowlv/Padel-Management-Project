package pt.isel.ls.data

import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User

interface UsersData {
    fun getUsers(uid: Int): User

    fun createUser(
        name: String,
        email: Email,
    ): User
}
