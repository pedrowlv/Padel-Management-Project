package pt.isel.ls.http

import pt.isel.ls.domain.Court
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.ClubOutput
import pt.isel.ls.http.models.CourtInput
import pt.isel.ls.http.models.CourtOutput
import pt.isel.ls.http.models.UserOutput
import pt.isel.ls.server.logRequest
import pt.isel.ls.services.CourtsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.routing.path

class CourtsWebApi(private val services: CourtsServices) {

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

    fun getCourtById(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val response = services.sGetCourtById(request.path("crid")?.toInt())
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(getOutput(response)))
        }
    }

    fun getCourtsByClubId(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val cid = request.query("cid")?.toInt()
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val response = services.sGetCourtsByClub(cid, limit, skip)
            val output =
                response.map {
                    CourtOutput(
                        it.crid,
                        it.name,
                        ClubOutput(it.club.cid, it.club.name, it.club.owner.let { UserOutput(it.uid, it.name, it.token) }),
                    )
                }
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun createCourt(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val body = request.bodyString()
            val input = Json.decodeFromString<CourtInput>(body)
            val token = request.header("Authorization").toString()
            val response = services.sCreateCourt(input, token)
            val output = getOutput(response)
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    private fun getOutput(response: Court): CourtOutput {
        val output =
            response.let {
                CourtOutput(
                    it.crid,
                    it.name,
                    ClubOutput(
                        it.club.cid,
                        it.club.name,
                        it.club.owner.let { UserOutput(it.uid, it.name, it.token) },
                    ),
                )
            }
        return output
    }
}
