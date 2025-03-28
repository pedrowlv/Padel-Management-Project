package http_webApi

import Domain.Rental
import Exceptions.InvalidDate
import Exceptions.InvalidInput
import Exceptions.NotFound
import Models.*
import http_server.logRequest
import http_services.RentalsServices
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.path

class RentalsWebApi(private val services: RentalsServices) {

    fun getRentalDetails(request: Request): Response {
        logRequest(request)
        return try {
            val response = services.sGetRentalDetails(request.path("rid")?.toInt())
            val output = rentalOutput(response)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch(ex: NotFound) {
            Response(NOT_FOUND).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.message.toString())
        }
    }

    fun createRental(request: Request): Response {
        logRequest(request)
        val body = request.bodyString()
        val rentalInput = Json.decodeFromString<RentalInput>(body)
        return try {
            val response = services.sCreateRental(rentalInput, request.header("Authorization").toString())
            val output = rentalOutput(response)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(output))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch (ex: NotFound){
            Response(NOT_FOUND).body(ex.message.toString())
        } catch (ex: InvalidDate){
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.message.toString())
        }
    }

    fun getRentalsList(request: Request): Response {
        logRequest(request)
        return try {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val date = request.query("date")?: ""
            val crid = request.path("crid")?.toInt()
            val cid = request.path("cid")?.toInt()
            val response = services.sGetRentalsList(date, crid, cid, limit, skip)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response.map { rentalOutput(it) }))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch (ex: InvalidDate) {
            Response(BAD_REQUEST).body(ex.message.toString())
        }  catch (ex: NotFound) {
            Response(NOT_FOUND).body(ex.message.toString())
        }
        catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.message.toString())
        }
    }

    fun getUserRentals(request: Request): Response {
        logRequest(request)
        return try {
            val limit = request.query("limit")?.toInt() ?: 2
            val skip = request.query("skip")?.toInt() ?: 0
            val uid = request.path("uid")?.toInt()
            val response = services.sGetUserRentals(uid, limit, skip)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response.map { rentalOutput(it) }))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch(ex:NotFound){
            Response(NOT_FOUND).body(ex.message.toString())
        }
        catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.message.toString())
        }
    }

    fun getAvailableHours(request: Request): Response {
        logRequest(request)
        return try {
            val cid = request.query("cid")?.toInt()
            val crid = request.query("crid")?.toInt()
            val date = request.query("date").toString()
            val response = services.sGetAvailableHours(cid, crid, date)
            Response(OK)
                .header("Content-Type", "application/json")
                .body(Json.encodeToString(response))
        } catch (ex: InvalidInput) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch(ex:NotFound){
            Response(NOT_FOUND).body(ex.message.toString())
        }
        catch (ex: InvalidDate) {
            Response(BAD_REQUEST).body(ex.message.toString())
        } catch (ex: Exception) {
            Response(Status.INTERNAL_SERVER_ERROR).body(ex.message.toString())
        }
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