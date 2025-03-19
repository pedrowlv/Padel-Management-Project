package http_services

import Models.CourtInput
import Models.CourtOutput
import http_data.createCourt
import http_data.getCourtById
import http_data.getCourtsByClub

fun sGetCourtById(crid: Int?): CourtOutput {
    if (crid == null || crid <= 0) {
        throw IllegalArgumentException("Crid is wrong or doesn't exist")
    }
    return getCourtById(crid)
}

fun sGetCourtsByClub(
    cid: Int?,
    limit: Int,
    skip: Int,
): List<CourtOutput>  {
    if (cid == null || cid <= 0) {
        throw IllegalArgumentException("A Court associated to the cid provided doesn't exist")
    }
    return getCourtsByClub(cid, limit, skip)
}

fun sCreateCourt(input: CourtInput): CourtOutput? {
    if (input.name.isEmpty() || input.cid <= 0) return null
    return createCourt(input)
}
