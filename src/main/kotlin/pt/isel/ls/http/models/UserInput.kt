package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class UserInput(val name: String, val email: String, val password: String)
