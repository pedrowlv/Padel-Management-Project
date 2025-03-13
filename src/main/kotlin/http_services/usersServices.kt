package http_services

import Domain.Email
import Domain.User
import http_data.createUser
import http_data.getUsers
import Models.*

fun SGetUsers(uid: Int?): UserOutput? {
    if(uid == null) {
        throw IllegalArgumentException("uid is null")
    }
    return getUsers(uid)
}

fun SCreateUser(input: UserInput): UserOutput {
    if(input.name.isNullOrEmpty() || input.email.isNullOrEmpty()) {
        throw IllegalArgumentException("wrong name or email")
    }
    return createUser(input.name, Email(input.email))
}