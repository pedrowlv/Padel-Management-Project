package pt.isel.ls.data.mem

import pt.isel.ls.data.ClubsData
import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.paginateWithInfo
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ClubsMem : ClubsData {
    private val users = UsersMem().users

    @OptIn(ExperimentalUuidApi::class)
    val clubs =
        mutableListOf(
            Club(1, "PadleUnited", User(1, "Alice", Email("alicetest@gmail.com"), Uuid.random().toString(), "1234")),
            Club(2, "batetres", User(2, "somosDois", Email("firsttest@gmail.com"), Uuid.random().toString(), "12444")),
            Club(3, "batedois", User(2, "adeus", Email("secondteste@gmail.com"), Uuid.random().toString(), "1200")),
            Club(4, "bateum", User(2, "ola", Email("thirdtest@gmail.com"), Uuid.random().toString(), "1233")),
        )

    override fun getClubs(
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club> {
        return clubs.paginateWithInfo(limit, skip)
    }

    override fun getClubById(cid: Int): Club {
        val output = clubs.find { it.cid == cid }
        if (output == null) throw NotFound("club not found")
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

    override fun searchClubsByName(
        name: String,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club> {
        val filteredClubs =
            clubs.filter {
                it.name.lowercase().startsWith(name.lowercase())
            }
        return filteredClubs.paginateWithInfo(limit, skip)
    }
}
