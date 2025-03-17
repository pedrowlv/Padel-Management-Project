package http_services

import Models.CourtOutput
import http_data.getCourtById
import http_data.getCourtsByClub

fun sGetCourtById(crid: Int?): CourtOutput? {
    if(crid == null) {
        throw IllegalArgumentException("Crid is wrong or doesn't exist")
    }
    if(crid <= 0) return null
    return getCourtById(crid)
}

fun sGetCourtsByClub(cid: Int, limit: Int, skip: Int): List<CourtOutput>{
    if(cid <= 0) {
        throw IllegalArgumentException("A Court associated to the cid provided doesn't exist")
    }
    return getCourtsByClub(cid, limit, skip)
}