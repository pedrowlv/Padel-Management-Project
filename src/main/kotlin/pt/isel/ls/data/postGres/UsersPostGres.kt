package pt.isel.ls.data.postGres

import org.mindrot.jbcrypt.BCrypt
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
                return User(
                    rs.getInt("uid"),
                    rs.getString("name"),
                    Email(rs.getString("email")),
                    rs.getString("token"),
                    rs.getString("password"),
                )
            } else {
                throw NotFound("Users not found")
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun createUser(
        name: String,
        email: Email,
        password: String,
    ): User {
        val nextUid = Uuid.random().toString()

        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val checkStm = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ?")
                checkStm.setString(1, email.email)
                val checkRs = checkStm.executeQuery()

                if (checkRs.next() && checkRs.getInt(1) > 0) {
                    conn.rollback()
                    throw InvalidInput("User with email already exists")
                }

                val nameCheckStm = conn.prepareStatement("SELECT uid FROM users WHERE name = ?")
                nameCheckStm.setString(1, name)
                val nameCheckRs = nameCheckStm.executeQuery()

                if (nameCheckRs.next()) {
                    conn.rollback()
                    throw InvalidInput("Username already exists")
                }

                val stm =
                    conn.prepareStatement(
                        "INSERT INTO users (name, email, token, password) VALUES (?, ?, ?, ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS,
                    )
                stm.setString(1, name)
                stm.setString(2, email.email)
                stm.setString(3, nextUid)
                stm.setString(4, BCrypt.hashpw(password, BCrypt.gensalt()))

                stm.executeUpdate()
                val rs = stm.generatedKeys

                if (rs.next()) {
                    val user =
                        User(
                            rs.getInt("uid"),
                            rs.getString("name"),
                            Email(rs.getString("email")),
                            rs.getString("token"),
                            rs.getString("password"),
                        )
                    conn.commit()
                    return user
                } else {
                    conn.rollback()
                    throw InvalidInput("User creation failed")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }

    override fun matchUser(
        name: String,
        password: String,
    ): User {
        dataSource.connection.use {
            val stm = it.prepareStatement("SELECT * FROM users WHERE name = ?")
            stm.setString(1, name)
            val rs = stm.executeQuery()

            if (rs.next()) {
                val user =
                    User(
                        rs.getInt("uid"),
                        rs.getString("name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                        rs.getString("password"),
                    )
                if (BCrypt.checkpw(password, user.password)) {
                    return user
                } else {
                    throw NotFound("Invalid password")
                }
            } else {
                throw NotFound("User not found")
            }
        }
    }
}
