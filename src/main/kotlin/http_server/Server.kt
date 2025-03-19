package http_server

import http_webApi.*
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.routing.bind
import org.http4k.routing.routes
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
    val userRoutes =
        routes(
            "/{number}" bind GET to ::sGetUser,
            "/" bind POST to ::sCreateUser,
        )

    val clubRoutes =
        routes(
            "/" bind GET to ::getClubs,
            "/{cid}" bind GET to ::getClubById,
            "/" bind POST to ::createClubs,
        )

    val courtRoutes =
        routes(
            "/clubs/" bind GET to ::getCourtsByClubId,
            "/" bind GET to ::getCourtById,
            "/" bind POST to ::createCourt,
        )

    val rentalRoutes =
        routes(
            "/{rid}" bind GET to ::getRentalDetails,
        )

    val app =
        routes(
            "users" bind userRoutes,
            "clubs" bind clubRoutes,
            "courts" bind courtRoutes,
            "rentals" bind rentalRoutes,
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")
    logger.info("ta nice")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
