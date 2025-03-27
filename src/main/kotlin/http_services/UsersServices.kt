package http_services

import Domain.Email
import Domain.User
import Exceptions.InvalidInput
import Interfaces.UsersData
import Models.*


class UsersServices(private val mem: UsersData) {
    fun sGetUsers(uid: Int?): User {
        if (uid == null || uid <= 0) {
            throw InvalidInput("invalid uid")
        }
        return mem.getUsers(uid)
    }

    fun sCreateUser(input: UserInput): User {
        if (input.name.isNullOrEmpty() || input.email.isNullOrEmpty()) {
            throw InvalidInput("wrong name or email")
        }
        return mem.createUser(input.name, Email(input.email))
    }
}
