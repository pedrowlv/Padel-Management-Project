package pt.isel.ls.data.mem

import pt.isel.ls.data.RentalsData
import pt.isel.ls.domain.Date
import pt.isel.ls.domain.Duration
import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalInput
import pt.isel.ls.http.models.paginateWithInfo

class RentalsMem : RentalsData {
    private val users = UsersMem().users
    private val clubs = ClubsMem().clubs
    private val courts = CourtsMem().courts

    val rentals = mutableListOf(Rental(1, Date("2025-11-11"), Duration(Pair(15, 20)), users[0], courts[0]))

    private fun isCourtAvailable(
        crid: Int,
        date: String,
        startTime: Int,
        endTime: Int,
        excludeRid: Int? = null,
    ): Boolean {
        val rentalsToCheck =
            if (excludeRid != null) {
                rentals.filter { it.court.crid == crid && it.date.date == date && it.rid != excludeRid }
            } else {
                rentals.filter { it.court.crid == crid && it.date.date == date }
            }

        for (rental in rentalsToCheck) {
            val rentalStart = rental.duration.startTime
            val rentalEnd = rental.duration.endTime
            if (startTime < rentalEnd && endTime > rentalStart) {
                return false
            }
        }
        return true
    }

    override fun getRentalDetails(rid: Int): Rental {
        val rental = rentals.find { it.rid == rid }
        if (rental == null) throw NotFound("Rental Not Found")
        return rental
    }

    override fun createRental(
        input: RentalInput,
        token: String,
    ): Rental {
        val club = clubs.find { it.cid == input.cid }
        val court = courts.find { it.crid == input.crid }
        val user = users.find { it.token == token }
        if (club == null || court == null || user == null) throw NotFound("Club, Court or User not found")

        if (!isCourtAvailable(input.crid, input.date, input.startTime, input.endTime)) {
            throw InvalidDate("The time slot [${input.startTime}-${input.endTime}] on ${input.date} is not available for this court")
        }

        val nextRid = (rentals.maxOfOrNull { it.rid } ?: 0) + 1
        val newRental = Rental(nextRid, Date(input.date), Duration(Pair(input.startTime, input.endTime)), user, court)
        rentals.add(newRental)
        return newRental
    }

    override fun getRentalsList(
        date: String,
        crid: Int,
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        val returnRentals =
            rentals.filter { it.court.crid == crid }.filter { it.court.club.cid == cid }
        if (date != "") {
            return returnRentals.filter { it.date.date == date }.paginateWithInfo(limit, skip)
        }
        return returnRentals.paginateWithInfo(limit, skip)
    }

    override fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        val returnRentals = rentals.filter { it.user.uid == uid }
        return returnRentals.paginateWithInfo(limit, skip)
    }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Pair<Int, Int>> {
        val club = clubs.find { it.cid == cid }
        val court = courts.find { it.crid == crid }
        if (club == null || court == null) return emptyList()

        val rentalsOnDate = rentals.filter { it.court.crid == crid && it.date.date == date }
        val bookedHours = rentalsOnDate.flatMap { it.duration.startTime until it.duration.endTime }.toSet()
        val availableHours = (0 until 24).filter { it !in bookedHours }

        if (availableHours.isEmpty()) return emptyList()

        val ranges = mutableListOf<Pair<Int, Int>>()
        var start = availableHours.first()
        var end = start

        for (i in 1 until availableHours.size) {
            if (availableHours[i] == end + 1) {
                end = availableHours[i]
            } else {
                ranges.add(Pair(start, end + 1))
                start = availableHours[i]
                end = availableHours[i]
            }
        }
        ranges.add(Pair(start, end + 1))
        return ranges
    }

    override fun deleteRental(
        rid: Int,
        token: String,
    ): Boolean {
        val rental = rentals.find { it.rid == rid } ?: throw NotFound("Rental not found")
        if (rental.user.token != token) throw InvalidInput("User does not have permission to delete this rental")
        rentals.remove(rental)
        return true
    }

    override fun updateRental(
        rid: Int,
        newDate: String,
        newStart: Int,
        newEnd: Int,
        token: String,
    ): Rental {
        val rental = rentals.find { it.rid == rid } ?: throw NotFound("Rental not found")
        if (rental.user.token != token) throw InvalidInput("User does not have permission to update this rental")

        if (newStart >= newEnd || newStart < 0 || newEnd > 24) {
            throw InvalidInput("Invalid time range: start time must be less than end time and within 0-24 hours")
        }

        if (!isCourtAvailable(rental.court.crid, newDate, newStart, newEnd, rid)) {
            throw InvalidDate("The new time slot [$newStart-$newEnd] on $newDate is not available for this court")
        }

        val updatedRental =
            rental.copy(
                date = Date(newDate),
                duration = Duration(Pair(newStart, newEnd)),
            )

        rentals[rentals.indexOf(rental)] = updatedRental
        return updatedRental
    }
}
