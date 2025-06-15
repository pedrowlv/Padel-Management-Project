package pt.isel.ls.data.postGres

import pt.isel.ls.data.CourtsData
import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Court
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.CourtInput
import pt.isel.ls.http.models.PaginatedResult
import javax.sql.DataSource

class CourtsPostGres(private val dataSource: DataSource) : CourtsData {
    override fun getCourtById(crid: Int): Court {
        dataSource.connection.use {
            val stmt =
                it.prepareStatement(
                    "SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token, u.password " +
                        "FROM courts cr " +
                        "JOIN clubs c ON cr.club = c.cid " +
                        "JOIN users u ON c.owner = u.uid " +
                        "WHERE cr.crid = ?",
                )
            stmt.setInt(1, crid)
            val rs = stmt.executeQuery()

            return if (rs.next()) {
                val owner =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                        rs.getString("password"),
                    )
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), owner)
                Court(rs.getInt("crid"), rs.getString("name"), club)
            } else {
                throw NotFound("Court not found")
            }
        }
    }

    override fun getCourtsByClub(
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Court> {
        dataSource.connection.use { connection ->
            val stmt =
                connection.prepareStatement(
                    """SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token, u.password
               FROM courts cr
               JOIN clubs c ON cr.club = c.cid
               JOIN users u ON c.owner = u.uid
               WHERE c.cid = ? LIMIT ? OFFSET ?""",
                )
            stmt.setInt(1, cid)
            stmt.setInt(2, limit)
            stmt.setInt(3, skip)
            val rs = stmt.executeQuery()

            val courts = mutableListOf<Court>()
            while (rs.next()) {
                val owner =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                        rs.getString("password"),
                    )
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), owner)
                courts.add(Court(rs.getInt("crid"), rs.getString("name"), club))
            }

            val countStmt =
                connection.prepareStatement(
                    "SELECT COUNT(*) FROM courts WHERE club = ?",
                )
            countStmt.setInt(1, cid)
            val countRs = countStmt.executeQuery()
            countRs.next()
            val totalCourts = countRs.getInt(1)

            val hasNext = skip + limit < totalCourts
            val hasPrevious = skip > 0

            return PaginatedResult(courts, hasNext, hasPrevious)
        }
    }

    override fun createCourt(
        input: CourtInput,
        token: String,
    ): Court {
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val userStmt = conn.prepareStatement("SELECT uid, name, email, token, password FROM users WHERE token = ?")
                userStmt.setString(1, token)
                val userRs = userStmt.executeQuery()

                if (!userRs.next()) {
                    conn.rollback()
                    throw NotFound("User not found")
                }

                val userFound =
                    User(
                        userRs.getInt("uid"),
                        userRs.getString("name"),
                        Email(userRs.getString("email")),
                        userRs.getString("token"),
                        userRs.getString("password"),
                    )

                val clubStmt = conn.prepareStatement("SELECT cid, name FROM clubs WHERE cid = ? AND owner = ?")
                clubStmt.setInt(1, input.cid)
                clubStmt.setInt(2, userFound.uid)
                val clubRs = clubStmt.executeQuery()

                if (!clubRs.next()) {
                    conn.rollback()
                    throw NotFound("Club not found or does not belong to the user")
                }

                val club = Club(clubRs.getInt("cid"), clubRs.getString("name"), userFound)

                val nameCheckStm = conn.prepareStatement("SELECT crid FROM courts WHERE name = ? AND club = ?")
                nameCheckStm.setString(1, input.name)
                nameCheckStm.setInt(2, club.cid)
                val nameCheckRs = nameCheckStm.executeQuery()

                if (nameCheckRs.next()) {
                    conn.rollback()
                    throw InvalidInput("Court Name already exists")
                }

                val insertStmt =
                    conn.prepareStatement(
                        "INSERT INTO courts (name, club) VALUES (?, ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS,
                    )
                insertStmt.setString(1, input.name)
                insertStmt.setInt(2, club.cid)
                insertStmt.executeUpdate()
                val rs = insertStmt.generatedKeys

                if (rs.next()) {
                    val court = Court(rs.getInt("crid"), input.name, club)
                    conn.commit()
                    return court
                } else {
                    conn.rollback()
                    throw InvalidInput("Court creation failed")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }
}
