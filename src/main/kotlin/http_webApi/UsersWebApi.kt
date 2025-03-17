package http_webApi

import Models.UserInput
import http_server.logRequest
import http_services.sCreateUser
import http_services.sGetUsers
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

fun sGetUser(request: Request): Response {
    logRequest(request)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetUsers(request.path("number")?.toInt())))
}

fun sCreateUser(request: Request): Response {
    logRequest(request)
    val body = request.bodyString()
    val userInput = Json.decodeFromString<UserInput>(body)
    val output = sCreateUser(userInput)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(output))
}
