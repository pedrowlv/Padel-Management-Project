package http_data

import Domain.Date
import Domain.Rental
import Interfaces.RentalsData

class RentalsMem: RentalsData {
    private val users = UsersMem().users

    private val courts = CourtsMem().courts

    val rentals = mutableListOf(Rental(1, Date("12-11-2025"), 3, users[0], courts[0]))

    override fun getRentalDetails(rid: Int): Rental? {
        val rental = rentals.find { it.rid == rid }
        if (rental == null) return null
        return rental
    }


}
