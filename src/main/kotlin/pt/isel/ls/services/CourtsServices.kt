package pt.isel.ls.services

import pt.isel.ls.data.CourtsData
import pt.isel.ls.domain.Court
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.http.models.CourtInput
import pt.isel.ls.http.models.PaginatedResult

class CourtsServices(private val mem: CourtsData) {
    fun sGetCourtById(crid: Int?): Court {
        if (crid == null || crid <= 0) {
            throw InvalidInput("Crid is wrong or doesn't exist")
        }
        return mem.getCourtById(crid)
    }

    fun sGetCourtsByClub(
        cid: Int?,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Court> {
        if (cid == null || cid <= 0) {
            throw InvalidInput("Invalid Input")
        }
        return mem.getCourtsByClub(cid, limit, skip)
    }

    fun sCreateCourt(
        input: CourtInput,
        token: String?,
    ): Court {
        if (input.name.isEmpty() || input.cid <= 0 || token.isNullOrEmpty()) throw InvalidInput("Invalid Input")
        return mem.createCourt(input, token)
    }
}
