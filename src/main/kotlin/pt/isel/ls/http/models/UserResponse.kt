package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class UserResponse(val uid: Int, val name: String)
