package pt.isel.ls.webApiTests

import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.routing.bind
import org.http4k.routing.routes
import pt.isel.ls.data.mem.UsersMem
import pt.isel.ls.http.UsersWebApi
import pt.isel.ls.http.models.UserOutput
import pt.isel.ls.services.UsersServices
import kotlin.test.Test
import kotlin.test.assertEquals

class UserTestsMem {
    private val usersMem = UsersWebApi(UsersServices(UsersMem()))
    private val users = UsersMem().users[0]

    val userRoutes =
        routes(
            "/{number}" bind GET to usersMem::getUser,
            "/" bind POST to usersMem::createUser,
        )

    @Test
    fun `get a user`() {
        val response =
            userRoutes(
                Request(GET, "/1"),
            )
        assertEquals(response.status, Status.OK)
        val std = Json.decodeFromString<UserOutput>(response.bodyString())
        assertEquals(users.uid, std.uid)
        assertEquals(users.name, std.name)
        assertEquals(users.token, std.token)
    }

    @Test
    fun `cannot get a user`() {
        val response =
            userRoutes(
                Request(GET, "/9"),
            )
        assertEquals(response.status, Status.NOT_FOUND)
        assertEquals(response.bodyString(), "User not found")
    }

    @Test
    fun `User created`() {
        val response =
            userRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": "final",
                        "email": "final@org.pt"
                    }
                    """.trimIndent(),
                ),
            )
        assertEquals(response.status, Status.OK)
        print(response.bodyString())
    }

    @Test
    fun `cannot create user`() {
        val response =
            userRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": "",
                        "email": "final@org.pt"
                    }
                    """.trimIndent(),
                ),
            )
        assertEquals(response.status, Status.BAD_REQUEST)
        assertEquals(response.bodyString(), "wrong name or email")
    }
}
