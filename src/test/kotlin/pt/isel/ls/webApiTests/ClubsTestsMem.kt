package pt.isel.ls.webApiTests

import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.routing.bind
import org.http4k.routing.routes
import pt.isel.ls.data.mem.ClubsMem
import pt.isel.ls.http.ClubsWebApi
import pt.isel.ls.http.models.ClubOutput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.services.ClubsServices
import kotlin.test.Test
import kotlin.test.assertEquals

class ClubsTestsMem {
    private val clubsMem = ClubsWebApi(ClubsServices(ClubsMem()))
    private val clubs = ClubsMem().clubs[0]

    val clubRoutes =
        routes(
            "/search" bind GET to clubsMem::searchClubsByName,
            "/" bind GET to clubsMem::getClubs,
            "/" bind POST to clubsMem::createClubs,
            "/{cid}" bind GET to clubsMem::getClubById,
        )

    @Test
    fun `get a club by id`() {
        val response =
            clubRoutes(
                Request(GET, "/1"),
            )
        assertEquals(response.status, Status.OK)
        val std = Json.decodeFromString<ClubOutput>(response.bodyString())
        assertEquals(clubs.cid, std.cid)
        assertEquals(clubs.name, std.name)
        assertEquals(clubs.owner.uid, std.owner.uid)
        assertEquals(clubs.owner.name, std.owner.name)
    }

    @Test
    fun `cannot get club`() {
        val response =
            clubRoutes(
                Request(GET, "/9"),
            )
        assertEquals(Status.NOT_FOUND, response.status)
        assertEquals("club not found", response.bodyString())
    }

    @Test
    fun `get all clubs`() {
        val response =
            clubRoutes(
                Request(GET, "/").query("skip", "0"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<PaginatedResult<ClubOutput>>(response.bodyString())
        assertEquals(2, std.list.size)
        assertEquals(clubs.cid, std.list[0].cid)
        assertEquals(clubs.name, std.list[0].name)
        assertEquals(clubs.owner.uid, std.list[0].owner.uid)
        assertEquals(clubs.owner.name, std.list[0].owner.name)
    }

    @Test
    fun `Club created`() {
        val response =
            clubRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": "testeeeeee"
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.OK, response.status)
        print(response.bodyString())
    }

    @Test
    fun `cannot create club`() {
        val response =
            clubRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": ""
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.BAD_REQUEST, response.status)
        assertEquals(response.bodyString(), "invalid input")
    }

    @Test
    fun `search clubs by name`() {
        val response =
            clubRoutes(
                Request(GET, "/search").query("name", "padle"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<PaginatedResult<ClubOutput>>(response.bodyString())
        assertEquals(1, std.list.size)
        assertEquals(clubs.cid, std.list[0].cid)
        assertEquals(clubs.name, std.list[0].name)
        assertEquals(clubs.owner.uid, std.list[0].owner.uid)
        assertEquals(clubs.owner.name, std.list[0].owner.name)
    }
}
