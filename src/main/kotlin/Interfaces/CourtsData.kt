package Interfaces

import Domain.Court
import Models.CourtInput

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
