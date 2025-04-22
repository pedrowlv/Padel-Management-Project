package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class UserOutput(val uid: Int, val name: String, val token: String)
