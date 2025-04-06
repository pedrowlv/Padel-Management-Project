package http_webApi

import Exceptions.InvalidInput
import Exceptions.NotFound
import Models.ClubInput
import Models.ClubOutput
import Models.UserOutput
import http_server.logRequest
import http_services.ClubsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.routing.path

class ClubsWebApi(private val clubsService: ClubsServices) {
    fun getClubs(request: Request): Response {
        logRequest(request)
        return try {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val response = clubsService.sGetClubs(limit, skip)
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(
                    Json.encodeToString(
                        response.map { ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token)) },
                    ),
                )
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun getClubById(request: Request): Response {
        logRequest(request)
        return try {
            val cid = request.path("cid")?.toInt() ?: 0
            val response = clubsService.sGetClubsById(cid)
            val output =
                response.let {
                    ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token))
                }
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun createClubs(request: Request): Response {
        logRequest(request)
        return try {
            val body = request.bodyString()
            val clubName = Json.decodeFromString<ClubInput>(body)
            val token = request.header("Authorization").toString()
            val created = clubsService.sCreateClubs(clubName.name, token)
            val response = ClubOutput(created.cid, created.name, UserOutput(created.owner.uid, created.owner.name, created.owner.token))
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }
}
