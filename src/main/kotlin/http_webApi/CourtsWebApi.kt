package http_webApi

import http_server.logRequest
import http_services.sGetCourtById
import http_services.sGetCourtsByClub
import http_services.sGetUsers
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

fun getCourtById(request: Request): Response {
    logRequest(request)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetCourtById(request.query("crid")?.toInt())))
}

fun getCourtsByClubId(request: Request): Response {
    logRequest(request)
    val cid = request.query("cid")?.toInt()?: 1
    val limit = request.query("limit")?.toInt() ?: 2
    val skip = request.query("skip")?.toInt() ?: 0
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetCourtsByClub(cid, limit, skip)))
}