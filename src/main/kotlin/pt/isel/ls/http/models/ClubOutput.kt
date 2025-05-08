package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class ClubOutput(val cid: Int, val name: String, val owner: UserResponse)
