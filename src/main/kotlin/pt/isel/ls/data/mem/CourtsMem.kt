package pt.isel.ls.data.mem

import pt.isel.ls.data.CourtsData
import pt.isel.ls.domain.Court
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.CourtInput
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.paginateWithInfo

class CourtsMem : CourtsData {
    private val clubs = ClubsMem().clubs
    private val users = UsersMem().users

    val courts =
        mutableListOf(
            Court(1, "FrFrOng", clubs[0]),
            Court(2, "Badminton", clubs[0]),
        )

    override fun getCourtById(crid: Int): Court {
        val court = courts.find { it.crid == crid }
        if (court == null) throw NotFound("Court not found")
        return court
    }

    override fun getCourtsByClub(
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Court> {
        val returnCourts = courts.filter { it.club.cid == cid }.paginateWithInfo(limit, skip)
        return returnCourts
    }

    override fun createCourt(
        input: CourtInput,
        token: String,
    ): Court {
        val club = clubs.find { it.cid == input.cid }
        val user = users.find { it.token == token }
        if (club == null || user == null) throw NotFound("Club or User not found")
        if (courts.any { it.name == input.name && it.club.cid == input.cid }) {
            throw NotFound("Court already exists")
        }
        val nextCid = (courts.maxOfOrNull { it.crid } ?: 0) + 1
        val newCourt = Court(nextCid, input.name, club)
        courts.add(newCourt)
        return newCourt
    }
}
