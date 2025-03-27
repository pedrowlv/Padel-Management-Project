package http_data

import Domain.Club
import Domain.Email
import Domain.User
import Exceptions.InvalidInput
import Exceptions.NotFound
import Interfaces.ClubsData
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ClubsMem: ClubsData {
    private val users = UsersMem().users

    @OptIn(ExperimentalUuidApi::class)
    val clubs =
        mutableListOf(
            Club(1, "PadleUnited", User(1, "Alice", Email("alicetest@gmail.com"), Uuid.random().toString())),
            Club(2, "bateBola", User(2, "Gongas", Email("gongastest@gmail.com"), Uuid.random().toString())),
        )

    override fun getClubs(
        limit: Int,
        skip: Int
    ): List<Club> {
        val returnClubs = clubs.drop(skip).take(limit)
        return returnClubs
    }

    override fun getClubById(cid: Int): Club {
        val output = clubs.find { it.cid == cid }
        if (output == null) throw InvalidInput("invalid club id $cid")
        return output
    }

    override fun createClubs(
        name: String,
        token: String,
    ): Club {
        val nextCid = (clubs.maxOfOrNull { it.cid } ?: 0) + 1
        val user = users.find { it.token == token }
        if (user == null || clubs.any { it.name == name }) throw NotFound("Invalid input")
        clubs.add(Club(nextCid, name, user))
        return Club(nextCid, name, user)
    }
}
