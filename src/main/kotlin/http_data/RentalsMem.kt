package http_data

import Domain.Date
import Domain.Rental
import Interfaces.RentalsData
import Models.RentalInput

class RentalsMem: RentalsData {
    private val users = UsersMem().users
    private val clubs = ClubsMem().clubs
    private val courts = CourtsMem().courts

    val rentals = mutableListOf(Rental(1, Date("12-11-2025"), 3, users[0], courts[0]))

    override fun getRentalDetails(rid: Int): Rental? {
        val rental = rentals.find { it.rid == rid }
        if (rental == null) return null
        return rental
    }

    override fun createRental(input: RentalInput, token: String): Rental?{
        val club = clubs.find { it.cid == input.cid }
        val court = courts.find { it.crid == input.crid }
        val user = users.find { it.token == token }
        if (club == null || court == null || user == null) return null
        val nextRid = (rentals.maxOfOrNull { it.rid } ?: 0) + 1
        val newRental = Rental(nextRid, Date(input.date), input.duration, user, court)
        rentals.add(newRental)
        return newRental
    }

    override fun getRentalsList(date: String, crid: Int, cid: Int, limit: Int, skip: Int): List<Rental> {
        val returnRentals = rentals.filter { it.date.date == date }.filter { it.court.crid == crid }.filter { it.court.club.cid == cid }
        return returnRentals.drop(skip).take(limit)
    }

    override fun getUserRentals(uid: Int, limit: Int, skip: Int): List<Rental> {
        val returnRentals = rentals.filter { it.user.uid == uid }
        return returnRentals.drop(skip).take(limit)
    }

}
