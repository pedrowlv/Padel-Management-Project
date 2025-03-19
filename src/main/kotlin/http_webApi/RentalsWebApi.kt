package http_webApi

import http_server.logRequest
import http_services.sGetRentalDetails
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

fun getRentalDetails(request: Request): Response {
    logRequest(request)
    return Response(OK)
        .header("Content-Type", "application/json")
        .body(Json.encodeToString(sGetRentalDetails(request.path("rid")?.toInt())))
}