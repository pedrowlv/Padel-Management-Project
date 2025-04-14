package pt.isel.ls.services

import pt.isel.ls.domain.Club
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.data.ClubsData

class ClubsServices(private val data: ClubsData) {
    private val clubsMem = data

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
