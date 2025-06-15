package pt.isel.ls.webApiTests

import kotlinx.serialization.json.Json
import org.http4k.core.Method.DELETE
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Method.PUT
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.routing.bind
import org.http4k.routing.routes
import pt.isel.ls.data.mem.RentalsMem
import pt.isel.ls.http.RentalsWebApi
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalOutput
import pt.isel.ls.services.RentalsServices
import kotlin.test.Test
import kotlin.test.assertEquals

class RentalsMemTests {
    private val rentalsMem = RentalsWebApi(RentalsServices(RentalsMem()))
    private val rentals = RentalsMem().rentals[0]

    val rentalRoutes =
        routes(
            "/{rid}" bind GET to rentalsMem::getRentalDetails,
            "/" bind POST to rentalsMem::createRental,
            "/courts/{crid}/clubs/{cid}" bind GET to rentalsMem::getRentalsList,
            "/users/{uid}" bind GET to rentalsMem::getUserRentals,
            "/" bind GET to rentalsMem::getAvailableHours,
            "/{rid}" bind DELETE to rentalsMem::deleteRental,
            "/{rid}" bind PUT to rentalsMem::updateRental,
        )

    @Test
    fun `get a rental by id`() {
        val response =
            rentalRoutes(
                Request(GET, "/1"),
            )
        assertEquals(response.status, Status.OK)
        val std = Json.decodeFromString<RentalOutput>(response.bodyString())
        assertEquals(rentals.rid, std.rid)
        assertEquals(rentals.date.date, std.date)
        assertEquals(rentals.user.uid, std.uid)
        assertEquals(rentals.court.crid, std.court)
    }

    @Test
    fun `cannot get rental`() {
        val response =
            rentalRoutes(
                Request(GET, "/9"),
            )
        assertEquals(Status.NOT_FOUND, response.status)
    }

    @Test
    fun `get Rentals by cid and crid`() {
        val response =
            rentalRoutes(
                Request(GET, "/courts/1/clubs/1?limit=3&skip=0").query("date", "").query("limit", "2").query("skip", "0"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<PaginatedResult<RentalOutput>>(response.bodyString())
        assertEquals(rentals.rid, std.list[0].rid)
        assertEquals(rentals.date.date, std.list[0].date)
        assertEquals(rentals.user.uid, std.list[0].uid)
        assertEquals(rentals.court.crid, std.list[0].court)
    }

    @Test
    fun `Rental created`() {
        val response =
            rentalRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "cid": 1,
                        "crid": 1,
                        "date": "2025-12-27",
                        "startTime": 5,
                        "endTime": 20
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.OK, response.status)
    }

    @Test
    fun `cannot create rental`() {
        val response =
            rentalRoutes(
                Request(POST, "/").body(
                    """
                    {
                        "cid": 1,
                        "crid": 1,
                        "date": "2025-01-08",
                        "startTime": 5,
                        "endTime": 20
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        assertEquals(Status.BAD_REQUEST, response.status)
    }

    @Test
    fun `get Rentals by user`() {
        val response =
            rentalRoutes(
                Request(GET, "/users/1").query("limit", "2").query("skip", "0"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<PaginatedResult<RentalOutput>>(response.bodyString())
        assertEquals(rentals.rid, std.list[0].rid)
        assertEquals(rentals.date.date, std.list[0].date)
        assertEquals(rentals.user.uid, std.list[0].uid)
        assertEquals(rentals.court.crid, std.list[0].court)
    }

    @Test
    fun `get available hours`() {
        val response =
            rentalRoutes(
                Request(GET, "/").query("cid", "1").query("crid", "1").query("date", "2025-11-11"),
            )
        assertEquals(Status.OK, response.status)
        val std = Json.decodeFromString<List<Int>>(response.bodyString())
        val expected = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 20, 21, 22, 23)
        assertEquals(expected, std)
    }

    @Test
    fun `Delete rental`() {
        val response =
            rentalRoutes(
                Request(DELETE, "/1").header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        val check =
            rentalRoutes(
                Request(GET, "/1"),
            )
        assertEquals(Status.OK, response.status)
        assertEquals(Status.NOT_FOUND, check.status)
    }

    @Test
    fun `Update rental`() {
        val check =
            rentalRoutes(
                Request(GET, "/1"),
            )
        val std = Json.decodeFromString<RentalOutput>(check.bodyString())
        assertEquals(15, std.duration.first)
        val response =
            rentalRoutes(
                Request(PUT, "/1").body(
                    """
                    {
                    
                        "newDate": "2025-12-27",
                        "newStartTime": 5,
                        "newEndTime": 20
                    }
                    """.trimIndent(),
                ).header("Authorization", "8a96586e-c389-4712-a854-8263fdd920f5"),
            )
        val new = Json.decodeFromString<RentalOutput>(response.bodyString())
        assertEquals(Status.OK, response.status)
        assertEquals(5, new.duration.first)
    }
}
