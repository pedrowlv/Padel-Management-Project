package pt.isel.ls.data

import pt.isel.ls.domain.Club
import pt.isel.ls.http.models.PaginatedResult

interface ClubsData {
    fun getClubs(
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club>

    fun getClubById(cid: Int): Club

    fun createClubs(
        name: String,
        token: String,
    ): Club

    fun searchClubsByName(
        name: String,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club>
}
