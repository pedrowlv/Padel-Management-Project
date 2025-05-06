package pt.isel.ls.http

import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path
import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.ClubOutput
import pt.isel.ls.http.models.CourtOutput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalInput
import pt.isel.ls.http.models.RentalOutput
import pt.isel.ls.http.models.RentalUpdateInput
import pt.isel.ls.http.models.UserOutput
import pt.isel.ls.server.logRequest
import pt.isel.ls.services.RentalsServices

class RentalsWebApi(private val services: RentalsServices) {
    private fun tryCatch(block: () -> Response): Response {
        return try {
            block()
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.message.toString())
        } catch (ex: InvalidDate) {
            Response(BAD_REQUEST).body(ex.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body("Internal server error")
        }
    }

    fun getRentalDetails(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val response = services.sGetRentalDetails(request.path("rid")?.toInt())
            val output = rentalOutput(response)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun createRental(request: Request): Response {
        logRequest(request)
        val body = request.bodyString()
        val rentalInput = Json.decodeFromString<RentalInput>(body)
        return tryCatch {
            val response = services.sCreateRental(rentalInput, request.header("Authorization").toString())
            val output = rentalOutput(response)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun getRentalsList(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val date = request.query("date") ?: ""
            val crid = request.path("crid")?.toInt()
            val cid = request.path("cid")?.toInt()
            val response = services.sGetRentalsList(date, crid, cid, limit, skip)
            val output =
                PaginatedResult(
                    response.list.map { rentalOutput(it) },
                    response.next,
                    response.previous,
                )
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun getUserRentals(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val uid = request.path("uid")?.toInt()
            val response = services.sGetUserRentals(uid, limit, skip)
            val output =
                PaginatedResult(
                    response.list.map { rentalOutput(it) },
                    response.next,
                    response.previous,
                )
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    fun getAvailableHours(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val cid = request.query("cid")?.toInt()
            val crid = request.query("crid")?.toInt()
            val date = request.query("date").toString()
            val response = services.sGetAvailableHours(cid, crid, date)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        }
    }

    fun deleteRental(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val rid = request.path("rid")?.toInt()
            val result = services.sDeleteRental(rid, request.header("Authorization").toString())
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(result))
        }
    }

    fun updateRental(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val rid = request.path("rid")?.toInt() ?: throw IllegalArgumentException("Invalid rental id")
            val body = request.bodyString()
            val updateInput = Json.decodeFromString<RentalUpdateInput>(body)
            val updatedRental =
                services.sUpdateRental(
                    rid,
                    updateInput.newDate,
                    updateInput.newStartTime,
                    updateInput.newEndTime,
                    request.header("Authorization").toString(),
                )
            val output = rentalOutput(updatedRental)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        }
    }

    private fun rentalOutput(input: Rental) =
        RentalOutput(
            input.rid,
            input.date.date,
            Pair(input.duration.startTime, input.duration.endTime),
            UserOutput(
                input.user.uid,
                input.user.name,
                input.user.token,
            ),
            input.court.let {
                CourtOutput(
                    it.crid,
                    it.name,
                    it.club.let {
                        ClubOutput(it.cid, it.name, UserOutput(it.owner.uid, it.owner.name, it.owner.token))
                    },
                )
            },
        )
}
