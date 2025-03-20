package http_services

import Domain.Club
import http_data.ClubsMem

class ClubsServices(private val mem: ClubsMem) {
    private val clubsMem = mem

    fun sGetClubs(
        limit: Int,
        skip: Int,
    ) = clubsMem.getClubs(limit, skip)

    fun sGetClubsById(cid: Int): Club? {
        if (cid <= 0) return null
        return clubsMem.getCLubById(cid)
    }

    fun sCreateClubs(
        name: String,
        token: String,
    ): Club? {
        if (name.isEmpty()) return null
        return clubsMem.createClubs(name, token)
    }
}
