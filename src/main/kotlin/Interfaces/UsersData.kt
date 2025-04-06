package Interfaces

import Domain.Email
import Domain.User

interface UsersData {
    fun getUsers(uid: Int): User

    fun createUser(
        name: String,
        email: Email,
    ): User
}
