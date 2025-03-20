package http_services

import Domain.Rental
import http_data.RentalsMem

class RentalsServices(private val mem: RentalsMem) {
    fun sGetRentalDetails(rid: Int?): Rental? {
        if (rid == null || rid <= 0) return null
        return mem.getRentalDetails(rid)
    }
}
