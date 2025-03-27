package http_services

import Domain.Court
import Exceptions.InvalidInput
import Interfaces.CourtsData
import Models.CourtInput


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
    ): List<Court> {
        if (cid == null || cid <= 0) {
            throw InvalidInput("Invalid Input")
        }
        return mem.getCourtsByClub(cid, limit, skip)
    }

    fun sCreateCourt(
        input: CourtInput,
        token: String?,
    ): Court {
        if (input.name.isEmpty() || input.cid <= 0 || token.isNullOrEmpty()) throw InvalidInput("Invalid cid")
        return mem.createCourt(input, token)
    }
}
