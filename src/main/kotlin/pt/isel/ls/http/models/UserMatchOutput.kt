package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class UserMatchOutput(val id: Int, val token: String)
