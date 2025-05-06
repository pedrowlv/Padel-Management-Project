package pt.isel.ls.webApiTests

import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.routing.bind
import org.http4k.routing.routes
import pt.isel.ls.data.mem.CourtsMem
import pt.isel.ls.http.CourtsWebApi
import pt.isel.ls.http.models.CourtOutput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.services.CourtsServices
import kotlin.test.Test
import kotlin.test.assertEquals

class CourtsTestsMem {
    private val courtMem = CourtsWebApi(CourtsServices(CourtsMem()))
    private val court = CourtsMem().courts[0]

    val userRoutes =
        routes(
            "/{crid}" bind GET to courtMem::getCourtById,
            "/" bind GET to courtMem::getCourtsByClubId,
            "/" bind POST to courtMem::createCourt,
        )

    @Test
    fun `get a court by id`() {
        val response =
            userRoutes(
                Request(GET, "/1"),
            )
        assertEquals(response.status, Status.OK)
        val std = Json.decodeFromString<CourtOutput>(response.bodyString())
        assertEquals(court.crid, std.crid)
        assertEquals(court.name, std.name)
        assertEquals(court.club.cid, std.club.cid)
        assertEquals(court.club.owner.uid, std.club.owner.uid)
    }

    @Test
    fun `cannot get court`() {
        val response =
            userRoutes(
                Request(GET, "/9"),
            )
        assertEquals(Status.NOT_FOUND, response.status)
        assertEquals("Court not found", response.bodyString())
    }

    @Test
    fun `get courts by club id`() {
        val response =
            userRoutes(
                Request(GET, "/").query("cid", "1").query("limit", "2").query("skip", "0"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<PaginatedResult<CourtOutput>>(response.bodyString())
        assertEquals(2, std.list.size)
        assertEquals(court.crid, std.list[0].crid)
        assertEquals(court.name, std.list[0].name)
        assertEquals(court.club.cid, std.list[0].club.cid)
        assertEquals(court.club.owner.uid, std.list[0].club.owner.uid)
    }

    @Test
    fun `Court created`() {
        val response =
            userRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": "testeeeeee"
                        "cid": 1
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.OK, response.status)
        print(response.bodyString())
    }

    @Test
    fun `cannot create court`() {
        val response =
            userRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "name": "",
                        "cid": 1
                        
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.BAD_REQUEST, response.status)
        assertEquals("Invalid Input", response.bodyString())
    }
}
