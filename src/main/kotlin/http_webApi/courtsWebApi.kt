package http_webApi


import http_server.logRequest
import http_services.SGetUsers
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

fun getUser(request: Request): Response {
    logRequest(request)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(SGetUsers(request.path("number")?.toInt())))
}