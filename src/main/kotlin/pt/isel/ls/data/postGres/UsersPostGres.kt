package pt.isel.ls.data.postGres

import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.data.UsersData
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UsersPostGres : UsersData {
    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        return dataSource.getConnection()
    }

    override fun getUsers(uid: Int): User {
        val connection = connect()

        connection.use {
            val stm = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            stm.setInt(1, uid)
            val rs = stm.executeQuery()
            it.close()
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
        val connection = connect()

        val nextUid = Uuid.random().toString()

        connection.use {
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
                throw InvalidInput("User creation failed")
            }
        }
    }
}
