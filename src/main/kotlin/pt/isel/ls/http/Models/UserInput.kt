package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class UserInput(val name: String, val email: String)
