package pt.isel.ls.services

import pt.isel.ls.data.UsersData
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.http.models.UserInput

class UsersServices(private val mem: UsersData) {
    fun sGetUsers(uid: Int?): User {
        if (uid == null || uid <= 0) {
            throw InvalidInput("invalid uid")
        }
        return mem.getUsers(uid)
    }

    fun sCreateUser(input: UserInput): User {
        if (input.name.isEmpty() || input.email.isEmpty() || input.password.isEmpty()) {
            throw InvalidInput("wrong name or email")
        }
        return mem.createUser(input.name, Email(input.email), input.password)
    }

    fun sMatchUser(
        name: String,
        password: String,
    ): User {
        if (name.isEmpty() || password.isEmpty()) {
            throw InvalidInput("Invalid input")
        }
        return mem.matchUser(name, password)
    }
}
