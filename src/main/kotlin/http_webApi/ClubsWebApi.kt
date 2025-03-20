package http_webApi

import Models.ClubInput
import Models.ClubOutput
import Models.UserOutput
import http_server.logRequest
import http_services.ClubsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class ClubsWebApi(private val clubsService: ClubsServices) {
    fun getClubs(request: Request): Response {
        logRequest(request)
        val limit = request.query("limit")?.toInt() ?: 2
        val skip = request.query("skip")?.toInt() ?: 0
        val response = clubsService.sGetClubs(limit, skip)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(
                Json.encodeToString(response.map { ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token)) }),
            )
    }

    fun getClubById(request: Request): Response {
        logRequest(request)
        val cid = request.path("cid")?.toInt() ?: 0
        val response = clubsService.sGetClubsById(cid)
        val output =
            if (response == null) {
                null
            } else {
                ClubOutput(
                    response.cid,
                    response.name,
                    UserOutput(response.owner.uid, response.owner.name, response.owner.token),
                )
            }
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(
                Json.encodeToString(output),
            )
    }

    fun createClubs(request: Request): Response {
        logRequest(request)
        val body = request.bodyString()
        val clubName = Json.decodeFromString<ClubInput>(body)
        val token = request.header("Authorization").toString()
        val created = clubsService.sCreateClubs(clubName.name, token)
        val response =
            if (created == null) {
                null
            } else {
                ClubOutput(
                    created.cid,
                    created.name,
                    UserOutput(created.owner.uid, created.owner.name, created.owner.token),
                )
            }
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(response))
    }
}
