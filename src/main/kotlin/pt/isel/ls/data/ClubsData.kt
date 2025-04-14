package pt.isel.ls.data

import pt.isel.ls.domain.Club

interface ClubsData {
    fun getClubs(
        limit: Int,
        skip: Int,
    ): List<Club>

    fun getClubById(cid: Int): Club

    fun createClubs(
        name: String,
        token: String,
    ): Club
}
