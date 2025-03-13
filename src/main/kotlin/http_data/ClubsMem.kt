package http_data

import Domain.Club
import Models.UserOutput
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
val clubs =
    mutableListOf(
        Club(1, "PadleUnited", UserOutput(1, "Alice", Uuid.random())),
        Club(2, "PadleCity", UserOutput(2, "Gonçalo", Uuid.random())),
    )

fun getClubs(
    skip: Int,
    limit: Int,
): List<Club> {
    val returnClubs = clubs.drop(skip).take(limit)
    return returnClubs
}
