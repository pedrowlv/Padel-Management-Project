package pt.isel.ls.data.mem

import pt.isel.ls.domain.Date
import pt.isel.ls.domain.Duration
import pt.isel.ls.domain.Rental
import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.data.RentalsData
import pt.isel.ls.http.Models.RentalInput
import pt.isel.ls.exceptions.InvalidInput

class RentalsMem : RentalsData {
    private val users = UsersMem().users
    private val clubs = ClubsMem().clubs
    private val courts = CourtsMem().courts

    private val rentals = mutableListOf(Rental(1, Date("2025-11-11"), Duration(Pair(15, 20)), users[0], courts[0]))

    private fun isCourtAvailable(
        crid: Int,
        date: String,
        startTime: Int,
        endTime: Int,
    ): Boolean {
        val rentalsOnDate = rentals.filter { it.court.crid == crid && it.date.date == date }
        for (rental in rentalsOnDate) {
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
        if (rental == null) throw NotFound("rental does not exist")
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
            return throw InvalidDate("rental duration is not available")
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
    ): List<Rental> {
        val returnRentals =
            rentals.filter { it.date.date == date }.filter { it.court.crid == crid }.filter { it.court.club.cid == cid }
        return returnRentals.drop(skip).take(limit)
    }

    override fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental> {
        val returnRentals = rentals.filter { it.user.uid == uid }
        return returnRentals.drop(skip).take(limit)
    }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Int> {
        val club = clubs.find { it.cid == cid }
        val court = courts.find { it.crid == crid }
        if (club == null || court == null) return emptyList()

        val rentalsOnDate = rentals.filter { it.court.crid == crid && it.date.date == date }
        val availableHours = mutableListOf<Int>()

        val bookedHours =
            rentalsOnDate.flatMap {
                (it.duration.startTime until it.duration.endTime).toList()
            }.toSet()

        for (hour in 0 until 24) {
            if (hour !in bookedHours) {
                availableHours.add(hour)
            }
        }

        return availableHours
    }

    override fun deleteRental(
        rid: Int
    ): Boolean {
        val rental = rentals.find { it.rid == rid } ?: throw NotFound("Rental not found")
        rentals.remove(rental)
        return true
    }

    override fun updateRental(rid: Int, newDate: String, newDuration: Int): Rental {
        val index = rentals.indexOfFirst { it.rid == rid }
        if (index == -1) throw NotFound("Rental not found")

        val oldRental = rentals[index]
        val oldStartTime = oldRental.duration.startTime
        val updatedEndTime = oldStartTime + newDuration

        if (updatedEndTime <= oldStartTime || updatedEndTime > 24) {
            throw InvalidInput("Calculated end time ($updatedEndTime) is invalid for start time ($oldStartTime) and duration ($newDuration).")
        }

        val otherRentalsOnCourt = rentals.filter { it.court.crid == oldRental.court.crid && it.rid != rid }

        val isAvailable = otherRentalsOnCourt
            .filter { it.date.date == newDate } // Filter by the new date
            .none { // Check if *none* of the other rentals overlap
                val existingStart = it.duration.startTime
                val existingEnd = it.duration.endTime
                // Overlap condition: (StartA < EndB) and (EndA > StartB)
                oldStartTime < existingEnd && updatedEndTime > existingStart
            }

        if (!isAvailable) {
            throw InvalidDate("The new rental time slot [$oldStartTime-$updatedEndTime] on $newDate is not available for this court.")
        }

        val updatedRental = oldRental.copy(
            date = Date(newDate),
            duration = Duration(Pair(oldStartTime, updatedEndTime)) // Update duration with new end time
        )

        rentals[index] = updatedRental
        return updatedRental
    }
}