package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class CourtInput(val name: String, val cid: Int)
