package http_services

import Domain.Club
import Exceptions.InvalidInput
import Interfaces.ClubsData
import http_data.ClubsMem

class ClubsServices(private val mem: ClubsData) {
    private val clubsMem = mem

    fun sGetClubs(
        limit: Int,
        skip: Int,
    ) = clubsMem.getClubs(limit, skip)

    fun sGetClubsById(cid: Int): Club {
        if (cid <= 0) throw InvalidInput("invalid cid")
        return clubsMem.getClubById(cid)
    }

    fun sCreateClubs(
        name: String,
        token: String,
    ): Club {
        if (name.isEmpty() || token.isEmpty()) throw InvalidInput("invalid input")
        return clubsMem.createClubs(name, token)
    }
}
