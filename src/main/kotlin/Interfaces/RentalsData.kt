package Interfaces

import Domain.Rental

interface RentalsData {
    fun getRentalDetails(rid: Int): Rental?
}