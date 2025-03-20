package http_webApi

import Models.UserInput
import Models.UserOutput
import http_server.logRequest
import http_services.UsersServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class UsersWebApi(private val services: UsersServices) {
    fun getUser(request: Request): Response {
        logRequest(request)
        val user = services.sGetUsers(request.path("number")?.toInt())
        val response = if (user == null) null else UserOutput(user.uid, user.name, user.token)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(response))
    }

    fun createUser(request: Request): Response {
        logRequest(request)
        val body = request.bodyString()
        val userInput = Json.decodeFromString<UserInput>(body)
        val output = services.sCreateUser(userInput)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(UserOutput(output.uid, output.name, output.token)))
    }
}
