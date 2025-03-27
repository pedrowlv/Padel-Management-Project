package http_data

import Domain.Club
import Domain.Court
import Domain.Email
import Domain.User
import Interfaces.CourtsData
import Models.CourtInput
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection


class CourtsPostGres : CourtsData {

    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
            ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        //println("Using JDBC_DATABASE_URL: $jdbcDatabaseURL")
        dataSource.setURL(jdbcDatabaseURL)
        //dataSource.setURL("jdbc:postgresql://localhost/postgres?user=postgres&password=pedrowlv")
        return dataSource.getConnection()
    }

    override fun getCourtById(crid: Int): Court? {
        val connection = connect()
        connection.autoCommit = false

        connection.use {
            val stmt = it.prepareStatement(
                "SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token " +
                        "FROM courts cr " +
                        "JOIN clubs c ON cr.club = c.cid " +
                        "JOIN users u ON c.owner = u.uid " +
                        "WHERE cr.crid = ?"
            )
            stmt.setInt(1, crid)
            val rs = stmt.executeQuery()
            connection.commit()

            return if (rs.next()) {
                val owner = User(
                    rs.getInt("uid"),
                    rs.getString("user_name"),
                    Email(rs.getString("email")),
                    rs.getString("token")
                )
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), owner)
                Court(rs.getInt("crid"), rs.getString("name"), club)
            } else null
        }
    }

    override fun getCourtsByClub(cid: Int, limit: Int, skip: Int): List<Court> {
        val connection = connect()
        connection.autoCommit = false

        connection.use {
            val stmt = it.prepareStatement(
                "SELECT cr.crid, cr.name, c.cid, c.name AS club_name, u.uid, u.name AS user_name, u.email, u.token " +
                        "FROM courts cr " +
                        "JOIN clubs c ON cr.club = c.cid " +
                        "JOIN users u ON c.owner = u.uid " +
                        "WHERE c.cid = ? LIMIT ? OFFSET ?"
            )
            stmt.setInt(1, cid)
            stmt.setInt(2, limit)
            stmt.setInt(3, skip)
            val rs = stmt.executeQuery()
            connection.commit()

            val courts = mutableListOf<Court>()
            while (rs.next()) {
                val owner = User(
                    rs.getInt("uid"),
                    rs.getString("user_name"),
                    Email(rs.getString("email")),
                    rs.getString("token")
                )
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), owner)
                courts.add(Court(rs.getInt("crid"), rs.getString("name"), club))
            }
            return courts
        }
    }

    override fun createCourt(input: CourtInput, token: String): Court {
        val connection = connect()

        connection.use {
            it.autoCommit = false

            try {
                // Verificar se o user existe
                val userStmt = it.prepareStatement("SELECT * FROM users WHERE token = ?")
                userStmt.setString(1, token)
                val userRs = userStmt.executeQuery()
                if (!userRs.next()) throw IllegalArgumentException("User not found")

                val userFound = User(userRs.getInt("uid"), userRs.getString("name"), Email(userRs.getString("email")), userRs.getString("token"))

                // Verificar se o clube existe e se pertence ao user
                val clubStmt = it.prepareStatement("SELECT cid, name FROM clubs WHERE cid = ? AND owner = ?")
                clubStmt.setInt(1, input.cid)
                clubStmt.setInt(2, userFound.uid)
                val clubRs = clubStmt.executeQuery()
                if (!clubRs.next()) throw IllegalArgumentException("Club not found or does not belong to the user")

                val club = Club(clubRs.getInt("cid"), clubRs.getString("name"), userFound)

                // Obter o próximo ID
                val stmForId = it.prepareStatement("SELECT crid FROM courts ORDER BY crid DESC LIMIT 1")
                val rsForId = stmForId.executeQuery()
                val nextCrid = if (rsForId.next()) rsForId.getInt("crid") + 1 else 1

                //  Criar um novo Court
                val insertStmt = it.prepareStatement("INSERT INTO courts (crid, name, club) VALUES (?, ?, ?) RETURNING crid")
                insertStmt.setInt(1, nextCrid)
                insertStmt.setString(2, input.name)
                insertStmt.setInt(3, club.cid)
                val insertRs = insertStmt.executeQuery()
                connection.commit()

                if (insertRs.next()) {
                    it.commit()
                    return Court(insertRs.getInt("crid"), input.name, club)
                } else {
                    throw Exception("Court creation failed")
                }
            } catch (e: Exception) {
                it.rollback()
                throw e
            }
        }
    }
}
