package pt.isel.ls.data.postGres

import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Court
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.data.CourtsData
import pt.isel.ls.http.Models.CourtInput
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection

class CourtsPostGres : CourtsData {
    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL =
            System.getenv("JDBC_DATABASE_URL")
                ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        dataSource.setURL(jdbcDatabaseURL)
        return dataSource.getConnection()
    }

    override fun getCourtById(crid: Int): Court {
        val connection = connect()

        connection.use {
            val stmt =
                it.prepareStatement(
                    "SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token " +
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
    ): List<Court> {
        val connection = connect()

        connection.use {
            val stmt =
                it.prepareStatement(
                    "SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token " +
                        "FROM courts cr " +
                        "JOIN clubs c ON cr.club = c.cid " +
                        "JOIN users u ON c.owner = u.uid " +
                        "WHERE c.cid = ? LIMIT ? OFFSET ?",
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
                    )
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), owner)
                courts.add(Court(rs.getInt("crid"), rs.getString("name"), club))
            }
            return courts
        }
    }

    override fun createCourt(
        input: CourtInput,
        token: String,
    ): Court {
        val connection = connect()

        connection.use {
            // Verificar se o user existe
            val userStmt = it.prepareStatement("SELECT * FROM users WHERE token = ?")
            userStmt.setString(1, token)
            val userRs = userStmt.executeQuery()
            if (!userRs.next()) throw NotFound("User not found")

            val userFound =
                User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    userRs.getString("token"),
                )

            // Verificar se o clube existe e se pertence ao user
            val clubStmt = it.prepareStatement("SELECT cid, name FROM clubs WHERE cid = ? AND owner = ?")
            clubStmt.setInt(1, input.cid)
            clubStmt.setInt(2, userFound.uid)
            val clubRs = clubStmt.executeQuery()
            if (!clubRs.next()) throw NotFound("Club not found or does not belong to the user")

            val club = Club(clubRs.getInt("cid"), clubRs.getString("name"), userFound)

            //  Criar um novo Court
            val insertStmt =
                it.prepareStatement(
                    "INSERT INTO courts (name, club) VALUES (?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS,
                )
            insertStmt.setString(1, input.name)
            insertStmt.setInt(2, club.cid)
            insertStmt.executeUpdate()
            val rs = insertStmt.generatedKeys

            if (rs.next()) {
                return Court(rs.getInt("crid"), input.name, club)
            } else {
                connection.rollback()
                throw InvalidInput("Court creation failed")
            }
        }
    }
}
