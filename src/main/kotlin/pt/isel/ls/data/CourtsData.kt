package pt.isel.ls.data

import pt.isel.ls.domain.Court
import pt.isel.ls.http.models.CourtInput

interface CourtsData {
    fun getCourtById(crid: Int): Court

    fun getCourtsByClub(
        cid: Int,
        limit: Int,
        skip: Int,
    ): List<Court>

    fun createCourt(
        input: CourtInput,
        token: String,
    ): Court
}
