package pt.isel.ls.http.models

import kotlinx.serialization.Serializable

@Serializable
class CourtOutput(val crid: Int, val name: String, val cid: Int, val clubName: String, val ownerUid: Int, val ownerName: String)
