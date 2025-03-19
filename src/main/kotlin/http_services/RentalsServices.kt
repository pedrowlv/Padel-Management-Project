package http_services

import Models.RentalOutput
import http_data.getRentalDetails

fun sGetRentalDetails(rid: Int?): RentalOutput? {
    if (rid == null || rid <= 0) return null
    return getRentalDetails(rid)
}