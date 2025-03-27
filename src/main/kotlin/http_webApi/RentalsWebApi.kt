package http_webApi

import Domain.Rental
import Models.*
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
        val output = if (response == null) null else rentalOutput(response)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }

    fun createRental(request: Request): Response{
        logRequest(request)
        val body = request.bodyString()
        val rentalInput = Json.decodeFromString<RentalInput>(body)
        val response = services.sCreateRental(rentalInput, request.header("Authorization").toString() )
        val output = if(response == null) null else rentalOutput(response)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(output))
    }

    fun getRentalsList(request: Request): Response {
        logRequest(request)
        val limit = request.query("limit")?.toInt() ?: 2
        val skip = request.query("skip")?.toInt() ?: 0
        val date = request.path("date").toString()
        val crid = request.path("crid")?.toInt()
        val cid = request.path("cid")?.toInt()
        val response = services.sGetRentalsList(date, crid, cid, limit, skip)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(response.map { rentalOutput(it) }))
    }

    fun getUserRentals(request: Request): Response {
        logRequest(request)
        val limit = request.query("limit")?.toInt() ?: 2
        val skip = request.query("skip")?.toInt() ?: 0
        val uid = request.path("uid")?.toInt()
        val response = services.sGetUserRentals(uid, limit, skip)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(response.map { rentalOutput(it) }))
    }

    fun getAvailableHours(request: Request): Response {
        logRequest(request)
        val cid = request.query("cid")?.toInt()
        val crid = request.query("crid")?.toInt()
        val date = request.query("date").toString()
        val response = services.sGetAvailableHours(cid, crid, date)
        return Response(OK)
            .header("Content-Type", "application/json")
            .body(Json.encodeToString(response))
    }

    private fun rentalOutput(input: Rental) = RentalOutput(
        input.rid, input.date.date, Pair(input.duration.startTime, input.duration.endTime),
        UserOutput(
            input.user.uid,
            input.user.name,
            input.user.token
        ),
        input.court.let {
            CourtOutput(
                it.crid, it.name, it.club.let {
                    ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token))
                }
            )
        }
    )
}