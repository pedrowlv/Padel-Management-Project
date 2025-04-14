package pt.isel.ls.http.Models

import kotlinx.serialization.Serializable

@Serializable
class CourtInput(val name: String, val cid: Int)
