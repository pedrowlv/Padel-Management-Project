package http_services

import Domain.User
import http_data.getUsers

fun SGetUsers(uid: Int?): User? {
    if(uid == null) {
        throw IllegalArgumentException("uid is null")
    }
    return getUsers(uid)
}