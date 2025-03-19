package http_data

import Domain.Court
import Models.ClubOutput
import Models.CourtInput
import Models.CourtOutput

val courts =
    mutableListOf(
        Court(1, "FrFrOng", clubs[0]),
        Court(2, "Badminton", clubs[0]),
    )

fun getCourtById(crid: Int): CourtOutput  {
    val court = courts.find { it.crid == crid }
    return CourtOutput(court!!.crid, court.name, ClubOutput(court.club.cid, court.club.name, court.club.owner))
}

fun getCourtsByClub(
    cid: Int,
    limit: Int,
    skip: Int,
): List<CourtOutput>  {
    val returnCourts = courts.filter { it.club.cid == cid }.drop(skip).take(limit)
    return returnCourts.map { CourtOutput(it.crid, it.name, ClubOutput(it.club.cid, it.club.name, it.club.owner)) }
}

fun createCourt(input: CourtInput): CourtOutput?  {
    val club = clubs.find { it.cid == input.cid }
    if (club == null) return null
    val nextCid = (courts.maxOfOrNull { it.crid } ?: 0) + 1
    courts.add(Court(nextCid, input.name, club))
    return CourtOutput(nextCid, input.name, ClubOutput(club.cid, club.name, club.owner))
}
