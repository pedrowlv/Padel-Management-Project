package Domain

import Models.UserOutput

data class Club(val cid: Int, val name: String, val owner: UserOutput)
