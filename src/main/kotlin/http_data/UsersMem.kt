package http_data

import Domain.*
import Models.*
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

val users =
    mutableListOf(
        User(1, "Alice", Email("aliceForTest@gmail.com"), "8a96586e-c389-4712-a854-8263fdd920f5"),
    )

fun getUsers(id: Int): UserOutput? {
    val user = users.find { it.uid == id }
    if (user == null) return null
    return UserOutput(user.uid, user.name, user.token)
}

@OptIn(ExperimentalUuidApi::class)
fun createUser(
    name: String,
    email: Email,
): UserOutput {
    val nextUid = (users.maxOfOrNull { it.uid } ?: 0) + 1
    val newUser = User(nextUid, name, email, Uuid.random().toString())
    users.add(newUser)
    return UserOutput(nextUid, name, newUser.token)
}
