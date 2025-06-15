package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class RentalOutput(
    val rid: Int,
    val date: String,
    val duration: Pair<Int, Int>,
    val uid: Int,
    val userName: String,
    val court: Int,
    val courtName: String,
)
