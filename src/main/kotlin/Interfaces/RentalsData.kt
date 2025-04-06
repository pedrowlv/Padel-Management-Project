package Interfaces

import Domain.Rental
import Models.RentalInput

interface RentalsData {
    fun getRentalDetails(rid: Int): Rental

    fun createRental(
        input: RentalInput,
        token: String,
    ): Rental

    fun getRentalsList(
        date: String,
        crid: Int,
        cid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental>

    fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental>

    fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Int>
}
