package http_data

import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import Domain.*
import Models.*


@OptIn(ExperimentalUuidApi::class)
val users = mutableListOf(
    User(1, "Alice", Email("aliceForTest@gmail.com"), Uuid.random())
)

@OptIn(ExperimentalUuidApi::class)
fun getUsers(id: Int): UserOutput?{
    val userFound = users.find { it.uid == id }
    return userFound?.let { UserOutput(it.uid, it.name, it.token) }
}

@OptIn(ExperimentalUuidApi::class)
fun createUser(name: String, email: Email): UserOutput {
    val nextUid = (users.maxOfOrNull { it.uid } ?: 0) + 1
    val newUser = User(nextUid, name, email, Uuid.random())
    users.add(newUser)
    return UserOutput(nextUid, name, newUser.token)
}

