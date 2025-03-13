package http_webApi

import http_server.logRequest
import http_services.SGetClubs
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK

fun getClubs(request: Request): Response {
    logRequest(request)
    val limit = request.query("limit")?.toInt() ?: 2
    val skip = request.query("skip")?.toInt() ?: 0
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(SGetClubs(skip, limit)))
}
