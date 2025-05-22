package pt.isel.ls.data.postGres

import pt.isel.ls.data.UsersData
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import javax.sql.DataSource
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UsersPostGres(private val dataSource: DataSource) : UsersData {
    override fun getUsers(uid: Int): User {
        dataSource.connection.use {
            val stm = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            stm.setInt(1, uid)
            val rs = stm.executeQuery()
            if (rs.next()) {
                return User(rs.getInt("uid"), rs.getString("name"), Email(rs.getString("email")), rs.getString("token"))
            } else {
                throw NotFound("Users not found")
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun createUser(
        name: String,
        email: Email,
    ): User {
        val nextUid = Uuid.random().toString()

        dataSource.connection.use {

            val checkStm = it.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ?")
            checkStm.setString(1, email.email)
            val checkRs = checkStm.executeQuery()

            if (checkRs.next() && checkRs.getInt(1) > 0) {
                throw InvalidInput("User with email already exists")
            }

            val nameCheckStm = it.prepareStatement("SELECT uid FROM users WHERE name = ?")
            nameCheckStm.setString(1, name)
            val nameCheckRs = nameCheckStm.executeQuery()

            if (nameCheckRs.next()) {
                throw InvalidInput("Username already exists")
            }

            val stm =
                it.prepareStatement(
                    "INSERT INTO users (name, email, token) VALUES (?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS,
                )
            stm.setString(1, name)
            stm.setString(2, email.email)
            stm.setString(3, nextUid)
            stm.executeUpdate()
            val rs = stm.generatedKeys

            return if (rs.next()) {
                User(rs.getInt("uid"), rs.getString("name"), Email(rs.getString("email")), rs.getString("token"))
            } else {
                it.rollback()
                throw InvalidInput("User creation failed")
            }
        }
    }
}
