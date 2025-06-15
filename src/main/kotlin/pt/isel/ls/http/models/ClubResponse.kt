package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class ClubResponse(val cid: Int, val name: String)
