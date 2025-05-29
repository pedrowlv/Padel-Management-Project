package pt.isel.ls.server

import org.http4k.core.Method.DELETE
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Method.PUT
import org.http4k.core.Request
import org.http4k.routing.ResourceLoader
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.singlePageApp
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.postgresql.ds.PGSimpleDataSource
import org.slf4j.LoggerFactory
import pt.isel.ls.data.mem.ClubsMem
import pt.isel.ls.data.mem.CourtsMem
import pt.isel.ls.data.mem.RentalsMem
import pt.isel.ls.data.mem.UsersMem
import pt.isel.ls.data.postGres.ClubsPostGres
import pt.isel.ls.data.postGres.CourtsPostGres
import pt.isel.ls.data.postGres.RentalsPostGres
import pt.isel.ls.data.postGres.UsersPostGres
import pt.isel.ls.http.ClubsWebApi
import pt.isel.ls.http.CourtsWebApi
import pt.isel.ls.http.RentalsWebApi
import pt.isel.ls.http.UsersWebApi
import pt.isel.ls.services.ClubsServices
import pt.isel.ls.services.CourtsServices
import pt.isel.ls.services.RentalsServices
import pt.isel.ls.services.UsersServices
import javax.sql.DataSource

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
    val dataSource: DataSource = PGSimpleDataSource().apply { setURL(System.getenv("JDBC_DATABASE_URL")) }

    //val users = UsersWebApi(UsersServices(UsersMem()))
    val users = UsersWebApi(UsersServices(UsersPostGres(dataSource)))
    //val clubs = ClubsWebApi(ClubsServices(ClubsMem()))
    val clubs = ClubsWebApi(ClubsServices(ClubsPostGres(dataSource)))
    //val courts = CourtsWebApi(CourtsServices(CourtsMem()))
    val courts = CourtsWebApi(CourtsServices(CourtsPostGres(dataSource)))
    //val rentals = RentalsWebApi(RentalsServices(RentalsMem()))
    val rentals = RentalsWebApi(RentalsServices(RentalsPostGres(dataSource)))

    val userRoutes =
        routes(
            "/{number}" bind GET to users::getUser,
            "/" bind POST to users::createUser,
            "/" bind GET to users::matchUser,
        )

    val clubRoutes =
        routes(
            "/search" bind GET to clubs::searchClubsByName,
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
            "/courts/" bind GET to rentals::getAvailableHours,
            "/courts/{crid}/clubs/{cid}" bind GET to rentals::getRentalsList,
            "/users/{uid}" bind GET to rentals::getUserRentals,
            "/{rid}" bind GET to rentals::getRentalDetails,
            "/" bind POST to rentals::createRental,
            "/{rid}" bind DELETE to rentals::deleteRental,
            "/{rid}" bind PUT to rentals::updateRental,
        )

    val app =
        routes(
            "users" bind userRoutes,
            "clubs" bind clubRoutes,
            "courts" bind courtRoutes,
            "rentals" bind rentalRoutes,
            singlePageApp(ResourceLoader.Directory("StaticContent/SPA")),
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")
    logger.info("ta nice")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
