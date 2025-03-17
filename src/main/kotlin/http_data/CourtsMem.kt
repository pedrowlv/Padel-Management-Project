package http_data

import Domain.Court
import Models.ClubOutput
import Models.CourtOutput


val courts = mutableListOf(
    Court(1, "FrFrOng", clubs[0]),
    Court(2, "Badminton", clubs[0])
)

fun getCourtById(crid: Int): CourtOutput{
    val court = courts.find { it.crid == crid }
    return CourtOutput(court!!.crid, court.name, ClubOutput(court.club.cid, court.club.name, court.club.owner))
}

fun getCourtsByClub(cid: Int, limit: Int, skip: Int): List<CourtOutput>{
    val returnCourts = courts.filter { it.club.cid == cid }.drop(skip).take(limit)
    return returnCourts.map { CourtOutput(it.crid, it.name, ClubOutput(it.club.cid, it.club.name, it.club.owner)) }
}