package http_services

import Domain.Email
import Domain.User
import Interfaces.UsersData
import Models.*


class UsersServices(private val mem: UsersData) {
    fun sGetUsers(uid: Int?): User? {
        if (uid == null) {
            throw IllegalArgumentException("uid is null")
        }
        return mem.getUsers(uid)
    }

    fun sCreateUser(input: UserInput): User {
        if (input.name.isNullOrEmpty() || input.email.isNullOrEmpty()) {
            throw IllegalArgumentException("wrong name or email")
        }
        return mem.createUser(input.name, Email(input.email))
    }
}
