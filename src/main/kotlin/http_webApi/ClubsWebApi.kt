package http_webApi

import Models.ClubInput
import http_server.logRequest
import http_services.sCreateClubs
import http_services.sGetClubs
import http_services.sGetClubsById
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path


fun getClubs(request: Request): Response {
    logRequest(request)
    val limit = request.query("limit")?.toInt() ?: 2
    val skip = request.query("skip")?.toInt() ?: 0
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetClubs(limit, skip)))
}

fun getClubById(request: Request): Response {
    logRequest(request)
    val cid = request.path("cid")?.toInt() ?: 0
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetClubsById(cid)))
}


fun createClubs(request: Request): Response{
    logRequest(request)
    val body = request.bodyString()
    val clubName = Json.decodeFromString<ClubInput>(body)
    val token = request.header("Authorization").toString()
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sCreateClubs(clubName.name, token)))
}

