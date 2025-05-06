package pt.isel.ls.data

import pt.isel.ls.domain.Court
import pt.isel.ls.http.models.CourtInput
import pt.isel.ls.http.models.PaginatedResult

interface CourtsData {
    fun getCourtById(crid: Int): Court

    fun getCourtsByClub(
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Court>

    fun createCourt(
        input: CourtInput,
        token: String,
    ): Court
}
