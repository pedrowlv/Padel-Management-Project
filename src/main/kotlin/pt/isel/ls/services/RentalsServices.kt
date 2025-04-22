package pt.isel.ls.services

import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.data.RentalsData
import pt.isel.ls.http.Models.RentalInput
import kotlinx.datetime.*
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone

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

    fun sGetRentalsList(date: String, crid: Int?, cid: Int?, limit: Int, skip: Int): List<Rental> {
        if(limit <= 0 || skip < 0 || crid == null ||crid <= 0 || cid == null ||cid <= 0) throw InvalidInput("Invalid input, please try again")
        return mem.getRentalsList(date, crid, cid, limit, skip)
    }

    fun sGetUserRentals(
        uid: Int?,
        limit: Int,
        skip: Int,
    ): List<Rental> {
        if (uid == null || uid <= 0 || limit <= 0 || skip < 0) throw InvalidInput("Invalid input, please try again")
        return mem.getUserRentals(uid, limit, skip)
    }

    fun sGetAvailableHours(
        cid: Int?,
        crid: Int?,
        date: String,
    ): List<Int> {
        if (cid == null || crid == null || cid <= 0 || crid <= 0 || date.isEmpty()) throw InvalidInput("Invalid input, please try again")
        return mem.getAvailableHours(cid, crid, date)
    }

    fun sDeleteRental(rid: Int?): Boolean {
        if (rid == null || rid <= 0) throw InvalidInput("Invalid rental id")
        return mem.deleteRental(rid)
    }

    // Uncomment and refine this:
    fun sUpdateRental(rid: Int?, newDate: String, newDuration: Int): Rental {
        if (rid == null || rid <= 0) throw InvalidInput("Invalid rental id")
        if (newDuration <= 0) throw InvalidInput("Invalid new duration: must be positive")
        if (newDate.isBlank() || !newDate.matches(Regex("""^\d{4}-\d{2}-\d{2}$"""))) {
            throw InvalidInput("Invalid date format. Use YYYY-MM-DD.")
        }

        // Check if the date is in the past
        try {
            val rentalDate = LocalDate.parse(newDate)
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            if (rentalDate < today) {
                throw InvalidInput("New rental date ($newDate) must be in the present or future.")
            }
        } catch (e: IllegalArgumentException) {
            // Catch potential parsing errors
            throw InvalidInput("Invalid date value: $newDate")
        }

        // Delegate to the data layer
        return mem.updateRental(rid, newDate, newDuration) // Use 'data'
    }

}
