package http_services

import Domain.Club
import Interfaces.ClubsData
import http_data.ClubsMem

class ClubsServices(private val mem: ClubsData) {
    private val clubsMem = mem

    fun sGetClubs(
        limit: Int,
        skip: Int,
    ) = clubsMem.getClubs(limit, skip)

    fun sGetClubsById(cid: Int): Club? {
        if (cid <= 0) return null
        return clubsMem.getClubById(cid)
    }

    fun sCreateClubs(
        name: String,
        token: String,
    ): Club? {
        if (name.isEmpty()) return null
        return clubsMem.createClubs(name, token)
    }
}
