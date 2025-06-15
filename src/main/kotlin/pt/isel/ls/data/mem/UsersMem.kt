package pt.isel.ls.data.mem

import org.mindrot.jbcrypt.BCrypt
import pt.isel.ls.data.UsersData
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UsersMem : UsersData {
    val users =
        mutableListOf(
            User(
                1,
                "Alice",
                Email("aliceForTest@gmail.com"),
                "8a96586e-c389-4712-a854-8263fdd920f5",
                BCrypt.hashpw("1234", BCrypt.gensalt()),
            ),
        )

    override fun getUsers(uid: Int): User {
        val user = users.find { it.uid == uid }
        if (user == null) throw NotFound("User not found")
        return user
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun createUser(
        name: String,
        email: Email,
        password: String,
    ): User {
        if (users.any { it.email == email || it.name == name }) throw InvalidInput("User already exists")
        val nextUid = (users.maxOfOrNull { it.uid } ?: 0) + 1
        val newUser = User(nextUid, name, email, Uuid.random().toString(), BCrypt.hashpw(password, BCrypt.gensalt()))
        users.add(newUser)
        return newUser
    }

    override fun matchUser(
        name: String,
        password: String,
    ): User {
        val user = users.find { it.name == name && BCrypt.checkpw(password, it.password) }
        if (user == null) throw NotFound("No user matches the given criteria")
        return user
    }
}
