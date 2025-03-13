package http_data

import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import Domain.*


@OptIn(ExperimentalUuidApi::class)
val users = mutableListOf(
    User(1, "Alice", Email("aliceForTest@gmail.com"), Uuid.random())
)

fun getUsers(id: Int): User?{
    return users.find { it.uid == id }
}

