package http_data

import Domain.Club
import Models.ClubOutput
import Models.UserOutput
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
val clubs =
    mutableListOf(
        Club(1, "PadleUnited", UserOutput(1, "Alice", Uuid.random().toString())),
        Club(2, "bateBola", UserOutput(2, "Gonçalo", Uuid.random().toString())),
    )

fun getClubs(
    limit: Int,
    skip: Int,
): List<ClubOutput> {
    val returnClubs = clubs.drop(skip).take(limit)
    return returnClubs.map { ClubOutput(it.cid, it.name, it.owner) }
}

fun getCLubById(cid: Int): ClubOutput?  {
    val output = clubs.find { it.cid == cid }
    if (output == null) return null
    return ClubOutput(output.cid, output.name, output.owner)
}

fun createClubs(
    name: String,
    token: String,
): ClubOutput?  {
    val nextCid = (clubs.maxOfOrNull { it.cid } ?: 0) + 1
    val user = users.find { it.token == token }
    if (user == null) return null
    clubs.add(Club(nextCid, name, UserOutput(user.uid, user.name, user.token)))
    return ClubOutput(nextCid, name, UserOutput(user.uid, user.name, user.token))
}
