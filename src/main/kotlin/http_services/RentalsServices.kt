package http_services

import Domain.Rental
import Interfaces.RentalsData
import Models.RentalInput
import http_data.RentalsMem

class RentalsServices(private val mem: RentalsData) {

    fun sGetRentalDetails(rid: Int?): Rental? {
        if (rid == null || rid <= 0) return null
        return mem.getRentalDetails(rid)
    }

    fun sCreateRental(input: RentalInput, token: String): Rental? {
        if(input.date.isEmpty() || input.duration <= 0 || input.cid <= 0 || input.crid <= 0 || token.isEmpty()) return null
        return mem.createRental(input, token)
    }

    fun sGetRentalsList(date: String, crid: Int?, cid: Int?, limit: Int, skip: Int): List<Rental> {
        if(date.isEmpty() || limit <= 0 || skip < 0 || crid == null ||crid <= 0 || cid == null ||cid <= 0) throw  IllegalArgumentException("Invalid input")
        return mem.getRentalsList(date, crid, cid, limit, skip)
    }

    fun sGetUserRentals(uid: Int?, limit: Int, skip: Int): List<Rental> {
        if(uid == null || uid <= 0 || limit <= 0 || skip < 0) throw IllegalArgumentException("Invalid input, please try again")
        return mem.getUserRentals(uid, limit, skip)
    }
}
