package pt.isel.ls.http

import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.server.logRequest
import pt.isel.ls.services.RentalsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path
import pt.isel.ls.http.Models.*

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
            val date = request.query("date")?: ""
            val crid = request.path("crid")?.toInt()
            val cid = request.path("cid")?.toInt()
            val response = services.sGetRentalsList(date, crid, cid, limit, skip)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response.map { rentalOutput(it) }))
        }
    }

    fun getUserRentals(request: Request): Response {
        logRequest(request)
        return tryCatch {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val uid = request.path("uid")?.toInt()
            val response = services.sGetUserRentals(uid, limit, skip)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response.map { rentalOutput(it) }))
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
        return try {
            val rid = request.path("rid")?.toInt() ?: throw IllegalArgumentException("Invalid rental id")
            val result = services.sDeleteRental(rid) // Serviço responsável pela deleção
            Response(Status.NO_CONTENT) // Retorna status 204 se bem-sucedido
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.toString())
        }
    }

    fun updateRental(request: Request): Response {
        logRequest(request)
        return try {
            val rid = request.path("rid")?.toInt() ?: throw IllegalArgumentException("Invalid rental id")
            val body = request.bodyString()
            val updateInput = Json.decodeFromString<RentalUpdateInput>(body) // Certifique-se de que o modelo RentalUpdateInput existe
            val updatedRental = services.sUpdateRental(rid, updateInput.newDate, updateInput.newDuration)
            val output = rentalOutput(updatedRental)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.toString())
        } catch (ex: NotFound) {
            Response(Status.NOT_FOUND).body(ex.toString())
        } catch (ex: InvalidDate) {
            Response(BAD_REQUEST).body(ex.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.toString())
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
