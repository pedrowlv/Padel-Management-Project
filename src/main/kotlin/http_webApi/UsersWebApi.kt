package http_webApi

import Exceptions.InvalidInput
import Exceptions.NotFound
import Models.UserInput
import Models.UserOutput
import http_server.logRequest
import http_services.UsersServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class UsersWebApi(private val services: UsersServices) {

    fun getUser(request: Request): Response {
        logRequest(request)
        return try {
            val user = services.sGetUsers(request.path("number")?.toInt())
            val response = UserOutput(user.uid, user.name, user.token)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message ?: "Invalid input")
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message ?: "User not found")
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun createUser(request: Request): Response {
        logRequest(request)
        return try {
            val body = request.bodyString()
            val userInput = Json.decodeFromString<UserInput>(body)
            val output = services.sCreateUser(userInput)
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(UserOutput(output.uid, output.name, output.token)))
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message ?: "Invalid input")
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }
}
