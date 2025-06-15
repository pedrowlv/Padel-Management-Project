package pt.isel.ls.data.postGres

import pt.isel.ls.data.ClubsData
import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.PaginatedResult
import javax.sql.DataSource

class ClubsPostGres(private val dataSource: DataSource) : ClubsData {
    override fun getClubById(cid: Int): Club {
        dataSource.connection.use {
            val stm =
                it.prepareStatement(
                    """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token, u.password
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
                        rs.getString("password"),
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
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val userStm = conn.prepareStatement("SELECT uid, name, email, token, password FROM users WHERE token = ?")
                userStm.setString(1, token)
                val userRs = userStm.executeQuery()

                if (!userRs.next()) {
                    conn.rollback()
                    throw IllegalArgumentException("User with token $token not found")
                }

                val user =
                    User(
                        userRs.getInt("uid"),
                        userRs.getString("name"),
                        Email(userRs.getString("email")),
                        userRs.getString("token"),
                        userRs.getString("password"),
                    )

                val clubCheckStm = conn.prepareStatement("SELECT cid FROM clubs WHERE name = ?")
                clubCheckStm.setString(1, name)
                val clubCheckRs = clubCheckStm.executeQuery()

                if (clubCheckRs.next()) {
                    conn.rollback()
                    throw InvalidInput("Club name '$name' is already taken")
                }

                val stm =
                    conn.prepareStatement(
                        "INSERT INTO clubs (name, owner) VALUES (?, ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS,
                    )
                stm.setString(1, name)
                stm.setInt(2, user.uid)
                stm.executeUpdate()
                val rs = stm.generatedKeys

                if (rs.next()) {
                    val club = Club(rs.getInt("cid"), rs.getString("name"), user)
                    conn.commit()
                    return club
                } else {
                    conn.rollback()
                    throw InvalidInput("Club creation failed")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }

    override fun getClubs(
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club> {
        dataSource.connection.use { connection ->
            val stm =
                connection.prepareStatement(
                    """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token, u.password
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
                        rs.getString("password"),
                    )
                clubs.add(Club(rs.getInt("cid"), rs.getString("name"), user))
            }

            val countStm = connection.prepareStatement("SELECT COUNT(*) FROM clubs")
            val countRs = countStm.executeQuery()
            countRs.next()
            val totalClubs = countRs.getInt(1)

            val hasNext = skip + limit < totalClubs
            val hasPrevious = skip > 0

            return PaginatedResult(clubs, hasNext, hasPrevious)
        }
    }

    override fun searchClubsByName(
        name: String,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Club> {
        dataSource.connection.use { connection ->
            val stm =
                connection.prepareStatement(
                    """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token, u.password
               FROM clubs c
               JOIN users u ON c.owner = u.uid
               WHERE c.name LIKE ?
               ORDER BY c.cid
               LIMIT ? OFFSET ?""",
                )
            stm.setString(1, "$name%")
            stm.setInt(2, limit)
            stm.setInt(3, skip)
            val rs = stm.executeQuery()

            val clubs = mutableListOf<Club>()
            while (rs.next()) {
                val user =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                        rs.getString("password"),
                    )
                clubs.add(Club(rs.getInt("cid"), rs.getString("name"), user))
            }

            val countStm =
                connection.prepareStatement(
                    "SELECT COUNT(*) FROM clubs WHERE name ILIKE ?",
                )
            countStm.setString(1, "$name%")
            val countRs = countStm.executeQuery()
            countRs.next()
            val totalClubs = countRs.getInt(1)

            val hasNext = skip + limit < totalClubs
            val hasPrevious = skip > 0

            return PaginatedResult(clubs, hasNext, hasPrevious)
        }
    }
}
