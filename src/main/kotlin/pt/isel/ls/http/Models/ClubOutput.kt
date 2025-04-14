package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class ClubOutput(val cid: Int, val name: String, val owner: UserOutput)
