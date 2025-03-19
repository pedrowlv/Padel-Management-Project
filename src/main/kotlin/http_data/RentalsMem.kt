package http_data

import Domain.Date
import Domain.Rental
import Models.ClubOutput
import Models.CourtOutput
import Models.RentalOutput
import Models.UserOutput

val rentals = mutableListOf(Rental(1, Date("12-11-2025"), 3, users[0], courts[0]))

fun getRentalDetails(rid: Int): RentalOutput?  {
    val rental = rentals.find { it.rid == rid }
    if (rental == null) return null
    return RentalOutput(
        rental.rid,
        rental.date.date,
        rental.duration,
        rental.user.let {
            UserOutput(it.uid, it.name, it.token)
        },
        rental.court.let { CourtOutput(it.crid, it.name, ClubOutput(it.club.cid, it.club.name, it.club.owner)) },
    )
}
