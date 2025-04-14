package pt.isel.ls.data.postGres

import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.data.ClubsData
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
// import kotlin.uuid.ExperimentalUuidApi
// import kotlin.uuid.Uuid

class ClubsPostGres : ClubsData {
    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL =
            System.getenv("JDBC_DATABASE_URL")
                ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        dataSource.setURL(jdbcDatabaseURL)
        return dataSource.getConnection()
    }

    override fun getClubById(cid: Int): Club {
        val connection = connect()

        connection.use {
            val stm =
                it.prepareStatement(
                    """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token
                   FROM clubs c
                   JOIN users u ON c.owner = u.uid
                   WHERE c.cid = ?""",
                )

            stm.setInt(1, cid)
            val rs = stm.executeQuery()

            return if (rs.next()) {
                val user =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                    )
                Club(rs.getInt("cid"), rs.getString("name"), user)
            } else {
                throw NotFound("Invalid club")
            }
        }
    }

    override fun createClubs(
        name: String,
        token: String,
    ): Club {
        val connection = connect()

        connection.use {
            // User pelo token
            val userStm = it.prepareStatement("SELECT uid, name, email, token FROM users WHERE token = ?")
            userStm.setString(1, token)
            val userRs = userStm.executeQuery()

            if (!userRs.next()) throw IllegalArgumentException("User with token $token not found")

            val user =
                User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    userRs.getString("token"),
                )

            // Verificar se já existe um clube com o mesmo nome
            val clubCheckStm = it.prepareStatement("SELECT cid FROM clubs WHERE name = ?")
            clubCheckStm.setString(1, name)
            val clubCheckRs = clubCheckStm.executeQuery()
            if (clubCheckRs.next()) throw InvalidInput("Club name '$name' is already taken")

            // Inserir clube
            val stm = it.prepareStatement("INSERT INTO clubs (name, owner) VALUES (?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS)
            stm.setString(1, name)
            stm.setInt(2, user.uid)
            stm.executeUpdate()
            val rs = stm.generatedKeys

            return if (rs.next()) {
                Club(rs.getInt("cid"), rs.getString("name"), user)
            } else {
                throw InvalidInput("Club creation failed")
            }
        }
    }

    override fun getClubs(
        limit: Int,
        skip: Int,
    ): List<Club> {
        val connection = connect()
        connection.use {
            val stm =
                it.prepareStatement(
                    """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token
               FROM clubs c
               JOIN users u ON c.owner = u.uid
               LIMIT ? OFFSET ?""",
                )
            stm.setInt(1, limit)
            stm.setInt(2, skip)
            val rs = stm.executeQuery()

            val clubs = mutableListOf<Club>()
            while (rs.next()) {
                val user =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                    )
                clubs.add(Club(rs.getInt("cid"), rs.getString("name"), user))
            }
            return clubs
        }
    }
}
