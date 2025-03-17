package Domain

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class User
    @OptIn(ExperimentalUuidApi::class)
    constructor(val uid: Int, val name: String, val email: Email, val token: String) {
        init {
            require(name.matches(Regex("^[A-Za-z]+$"))) { "Name can only contain letters" }
        }
    }
