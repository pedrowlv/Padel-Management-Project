package http_server

import http_data.*
import http_services.ClubsServices
import http_services.CourtsServices
import http_services.RentalsServices
import http_services.UsersServices
import http_webApi.*
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.routing.ResourceLoader
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.singlePageApp
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("PadleServer")

fun logRequest(request: Request) {
    logger.info(
        "incoming request: method={}, uri={}, content-type={} accept={}",
        request.method,
        request.uri,
        request.header("content-type"),
        request.header("accept"),
    )
}

fun main() {
    val users = UsersWebApi(UsersServices(UsersMem()))
    // val users = UsersWebApi(UsersServices(UsersPostGres()))
    val clubs = ClubsWebApi(ClubsServices(ClubsMem()))
    // val clubs = ClubsWebApi(ClubsServices(ClubsPostGres()))
    val courts = CourtsWebApi(CourtsServices(CourtsMem()))
    // val courts = CourtsWebApi(CourtsServices(CourtsPostGres()))
    val rentals = RentalsWebApi(RentalsServices(RentalsMem()))
    // val rentals = RentalsWebApi(RentalsServices(RentalsPostGres()))

    val userRoutes =
        routes(
            "/{number}" bind GET to users::getUser,
            "/" bind POST to users::createUser,
        )

    val clubRoutes =
        routes(
            "/" bind GET to clubs::getClubs,
            "/{cid}" bind GET to clubs::getClubById,
            "/" bind POST to clubs::createClubs,
        )

    val courtRoutes =
        routes(
            "/" bind GET to courts::getCourtsByClubId,
            "/{crid}" bind GET to courts::getCourtById,
            "/" bind POST to courts::createCourt,
        )

    val rentalRoutes =
        routes(
            "/{rid}" bind GET to rentals::getRentalDetails,
            "/" bind POST to rentals::createRental,
            "/courts/{crid}/clubs/{cid}" bind GET to rentals::getRentalsList,
            "/users/{uid}" bind GET to rentals::getUserRentals,
            "/" bind GET to rentals::getAvailableHours,
        )

    val app =
        routes(
            "users" bind userRoutes,
            "clubs" bind clubRoutes,
            "courts" bind courtRoutes,
            "rentals" bind rentalRoutes,
            singlePageApp(ResourceLoader.Directory("StaticContent")),
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")
    logger.info("ta nice")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
