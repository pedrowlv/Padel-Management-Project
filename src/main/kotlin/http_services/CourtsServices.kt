package http_services

import Domain.Court
import Interfaces.CourtsData
import Models.CourtInput
import http_data.CourtsMem
import http_data.CourtsPostGres

class CourtsServices(private val mem: CourtsData) {
    fun sGetCourtById(crid: Int?): Court? {
        if (crid == null || crid <= 0) {
            throw IllegalArgumentException("Crid is wrong or doesn't exist")
        }
        return mem.getCourtById(crid)
    }

    fun sGetCourtsByClub(
        cid: Int?,
        limit: Int,
        skip: Int,
    ): List<Court> {
        if (cid == null || cid <= 0) {
            throw IllegalArgumentException("A Court associated to the cid provided doesn't exist")
        }
        return mem.getCourtsByClub(cid, limit, skip)
    }

    fun sCreateCourt(
        input: CourtInput,
        token: String?,
    ): Court? {
        if (input.name.isEmpty() || input.cid <= 0 || token.isNullOrEmpty()) return null
        return mem.createCourt(input, token)
    }
}
