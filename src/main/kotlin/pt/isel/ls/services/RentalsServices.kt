package pt.isel.ls.services

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import pt.isel.ls.data.RentalsData
import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalInput

class RentalsServices(private val mem: RentalsData) {
    fun sGetRentalDetails(rid: Int?): Rental {
        if (rid == null || rid <= 0) throw InvalidInput("invalid rid")
        return mem.getRentalDetails(rid)
    }

    fun sCreateRental(
        input: RentalInput,
        token: String,
    ): Rental {
        if (input.date.isEmpty() || input.cid <= 0 || input.crid <= 0 || token.isEmpty()) {
            throw InvalidInput(
                "invalid input, please try again",
            )
        }

        val rentalDate = LocalDate.parse(input.date)
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        if (rentalDate < today) {
            throw InvalidInput("rental creation date has to be in the present or future date")
        }

        return mem.createRental(input, token)
    }

    fun sGetRentalsList(
        date: String,
        crid: Int?,
        cid: Int?,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        if (limit <= 0 || skip < 0 || crid == null || crid <= 0 || cid == null || cid <= 0) {
            throw InvalidInput(
                "Invalid input, please try again",
            )
        }
        return mem.getRentalsList(date, crid, cid, limit, skip)
    }

    fun sGetUserRentals(
        uid: Int?,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        if (uid == null || uid <= 0 || limit <= 0 || skip < 0) throw InvalidInput("Invalid input, please try again")
        return mem.getUserRentals(uid, limit, skip)
    }

    fun sGetAvailableHours(
        cid: Int?,
        crid: Int?,
        date: String,
    ): List<Pair<Int, Int>> {
        if (cid == null || crid == null || cid <= 0 || crid <= 0 || date.isEmpty()) throw InvalidInput("Invalid input, please try again")
        return mem.getAvailableHours(cid, crid, date)
    }

    fun sDeleteRental(
        rid: Int?,
        token: String,
    ): Boolean {
        if (rid == null || rid <= 0 || token.isEmpty()) throw InvalidInput("Invalid rental id or token")
        return mem.deleteRental(rid, token)
    }

    fun sUpdateRental(
        rid: Int?,
        newDate: String,
        newStart: Int,
        newEnd: Int,
        token: String,
    ): Rental {
        if (rid == null || rid <= 0) throw InvalidInput("Invalid rental id")

        if (newDate.isBlank() || !newDate.matches(Regex("""^\d{4}-\d{2}-\d{2}$"""))) {
            throw InvalidInput("Invalid date format. Use YYYY-MM-DD.")
        }

        val rentalDate = LocalDate.parse(newDate)
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        if (rentalDate < today) {
            throw InvalidInput("rental creation date has to be in the present or future date")
        }

        return mem.updateRental(rid, newDate, newStart, newEnd, token)
    }
}
