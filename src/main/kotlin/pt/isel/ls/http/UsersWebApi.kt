package pt.isel.ls.http

import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.UserInput
import pt.isel.ls.http.models.UserOutput
import pt.isel.ls.server.logRequest
import pt.isel.ls.services.UsersServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class UsersWebApi(private val services: UsersServices) {

    private fun tryCatch(block: () -> Response): Response {
        return try {
            block()
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun getUser(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val user = services.sGetUsers(request.path("number")?.toInt())
            val response = UserOutput(user.uid, user.name, user.token)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        }
    }

    fun createUser(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val body = request.bodyString()
            val userInput = Json.decodeFromString<UserInput>(body)
            val output = services.sCreateUser(userInput)
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(UserOutput(output.uid, output.name, output.token)))
        }
    }

}
