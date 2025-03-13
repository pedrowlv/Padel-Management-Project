package http

import kotlinx.serialization.json.Json
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("PadleServer")

val users =
    mutableListOf(
        User(1, "Alice", Email("alice04@gmail.com"))
    )

fun getUser(request: Request): Response {
    logRequest(request)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(users.find { it.uid == request.path("number")?.toInt() }))
}

fun logRequest(request: Request) {
    logger.info(
        "incoming request: method={}, uri={}, content-type={} accept={}",
        request.method,
        request.uri,
        request.header("content-type"),
        request.header("accept"),
    )
}

fun main()  {
    val userRoutes =
        routes(
            "/{number}" bind GET to ::getUser,
        )

    val app =
        routes(
            "users" bind userRoutes,
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
