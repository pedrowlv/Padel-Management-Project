package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class UserOutput(val uid: Int, val name: String, val token: String)
