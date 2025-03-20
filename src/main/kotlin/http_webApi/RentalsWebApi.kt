package http_webApi

import Models.ClubOutput
import Models.CourtOutput
import Models.RentalOutput
import Models.UserOutput
import http_server.logRequest
import http_services.RentalsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class RentalsWebApi(private val services: RentalsServices) {

    fun getRentalDetails(request: Request): Response {
        logRequest(request)
        val response = services.sGetRentalDetails(request.path("rid")?.toInt())
        val output = if (response == null) null else RentalOutput(
            response.rid, response.date.date, response.duration,
            UserOutput(
                response.user.uid,
                response.user.name,
                response.user.token
            ),
            response.court.let {
                CourtOutput(
                    it.crid, it.name, it.club.let {
                        ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token))
                    }
                )
            }
        )

        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }
}