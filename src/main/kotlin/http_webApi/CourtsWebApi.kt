package http_webApi

import Domain.Court
import Exceptions.InvalidInput
import Exceptions.NotFound
import Models.ClubOutput
import Models.CourtInput
import Models.CourtOutput
import Models.UserOutput
import http_server.logRequest
import http_services.CourtsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.routing.path

class CourtsWebApi(private val services: CourtsServices) {
    fun getCourtById(request: Request): Response {
        logRequest(request)
        return try {
            val response = services.sGetCourtById(request.path("crid")?.toInt())
            Response(Status.OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(getOutput(response)))
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun getCourtsByClubId(request: Request): Response {
        logRequest(request)
        return try {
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
        } catch (ex: InvalidInput) {
            Response(Status.BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun createCourt(request: Request): Response {
        logRequest(request)
        return try {
            val body = request.bodyString()
            val input = Json.decodeFromString<CourtInput>(body)
            val token = request.header("Authorization").toString()
            val response = services.sCreateCourt(input, token)
            val output = getOutput(response)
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
