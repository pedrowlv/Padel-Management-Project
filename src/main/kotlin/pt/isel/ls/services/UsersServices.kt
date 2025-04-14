package pt.isel.ls.services

import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.data.UsersData
import pt.isel.ls.http.Models.UserInput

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
