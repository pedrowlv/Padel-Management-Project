package Models

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
class UserOutput
    @OptIn(ExperimentalUuidApi::class)
    constructor(val uid: Int, val name: String, val token: String) {
        init {
            require(name.isNotEmpty()) { "Invalid name" }
        }
    }
