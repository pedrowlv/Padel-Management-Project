package http_webApi


import Domain.User
import Models.UserInput
import http_server.logRequest
import http_services.SCreateUser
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

fun createUser(request: Request): Response {
    logRequest(request)
    val body = request.bodyString()
    val userInput = Json.decodeFromString<UserInput>(body)
    val output = SCreateUser(userInput)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(output))
}