package http_webApi

import Models.ClubOutput
import Models.CourtInput
import Models.CourtOutput
import Models.UserOutput
import http_server.logRequest
import http_services.CourtsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class CourtsWebApi(private val services: CourtsServices) {
    fun getCourtById(request: Request): Response {
        logRequest(request)
        val response = services.sGetCourtById(request.path("crid")?.toInt())
        val output =
            if (response == null) {
                null
            } else {
                CourtOutput(
                    response.crid,
                    response.name,
                    ClubOutput(
                        response.club.cid,
                        response.club.name,
                        response.club.owner.let {
                            UserOutput(it.uid, it.name, it.token)
                        },
                    ),
                )
            }
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }

    fun getCourtsByClubId(request: Request): Response {
        logRequest(request)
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
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }

    fun createCourt(request: Request): Response {
        logRequest(request)
        val input = Json.decodeFromString<CourtInput>(request.bodyString())
        val token = request.header("Authorization").toString()
        val response = services.sCreateCourt(input, token)
        val output =
        if ( response == null) {
            null
        } else {
            CourtOutput(
                response.crid,
                response.name,
                ClubOutput(
                    response.club.cid,
                    response.club.name,
                    response.club.owner.let {
                        UserOutput(it.uid, it.name, it.token)
                    },
                ),
            )
        }
        print(response!!.club)
        print(response.name)
        print(response.crid)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }
}
