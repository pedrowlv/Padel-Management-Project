package pt.isel.ls.data

import pt.isel.ls.domain.Rental
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalInput

interface RentalsData {
    fun getRentalDetails(rid: Int): Rental

    fun createRental(
        input: RentalInput,
        token: String,
    ): Rental

    fun getRentalsList(
        date: String,
        crid: Int,
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental>

    fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental>

    fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Pair<Int, Int>>

    fun deleteRental(
        rid: Int,
        token: String,
    ): Boolean

    fun updateRental(
        rid: Int,
        newDate: String,
        newStart: Int,
        newEnd: Int,
        token: String,
    ): Rental
}
