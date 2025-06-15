package pt.isel.ls.http

import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.routing.path
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.ClubInput
import pt.isel.ls.http.models.ClubOutput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.UserResponse
import pt.isel.ls.server.logRequest
import pt.isel.ls.services.ClubsServices

class ClubsWebApi(private val clubsService: ClubsServices) {
    private fun tryCatch(block: () -> Response): Response {
        return try {
            block()
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST)
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND)
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR)
        }
    }

    fun getClubs(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val response = clubsService.sGetClubs(limit, skip)
            val output =
                PaginatedResult(
                    response.list.map {
                        ClubOutput(it.cid, it.name, UserResponse(it.owner.uid, it.owner.name))
                    },
                    response.next,
                    response.previous,
                )
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun getClubById(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val cid = request.path("cid")?.toInt() ?: 0
            val response = clubsService.sGetClubsById(cid)
            val output =
                response.let {
                    ClubOutput(it.cid, it.name, UserResponse(it.owner.uid, it.owner.name))
                }
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun createClubs(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val body = request.bodyString()
            val clubName = Json.decodeFromString<ClubInput>(body)
            val token = request.header("Authorization").toString()
            val created = clubsService.sCreateClubs(clubName.name, token)
            val response = ClubOutput(created.cid, created.name, UserResponse(created.owner.uid, created.owner.name))
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        }
    }

    fun searchClubsByName(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val name = request.query("name") ?: ""
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val response = clubsService.sSearchClubsByName(name, limit, skip)
            val output =
                PaginatedResult(
                    response.list.map {
                        ClubOutput(it.cid, it.name, UserResponse(it.owner.uid, it.owner.name))
                    },
                    response.next,
                    response.previous,
                )
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }
}
