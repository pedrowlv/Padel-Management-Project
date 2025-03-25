package http_data

import Domain.Club
import Domain.Email
import Domain.User
import Interfaces.ClubsData
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
//import kotlin.uuid.ExperimentalUuidApi
//import kotlin.uuid.Uuid


class ClubsPostGres: ClubsData {

    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
            ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        //println("Using JDBC_DATABASE_URL: $jdbcDatabaseURL")
        dataSource.setURL(jdbcDatabaseURL)
        //dataSource.setURL("jdbc:postgresql://localhost/postgres?user=postgres&password=pedrowlv")
        return dataSource.getConnection()
    }

    override fun getClubById(cid: Int): Club? {

        val connection = connect()
        //connection.autoCommit = false

        connection.use {
            val stm = it.prepareStatement(
                """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token
                   FROM clubs c
                   JOIN users u ON c."user" = u.uid
                   WHERE c.cid = ?"""
            )

            stm.setInt(1, cid)
            val rs = stm.executeQuery()
            //connection.commit()

            return if (rs.next()) {

                val user = User(
                    rs.getInt("uid"),
                    rs.getString("user_name"),
                    Email(rs.getString("email")),
                    rs.getString("token")
                )
                Club(rs.getInt("cid"), rs.getString("name"), user)

            } else null
        }
    }

    //@OptIn(ExperimentalUuidApi::class)
    override fun createClubs(name: String, token: String): Club {

        val connection = connect()
        connection.autoCommit = false

        connection.use {
            try {
                // User pelo token
                val userStm = it.prepareStatement("SELECT uid, name, email, token FROM users WHERE token = ?")
                userStm.setString(1, token)
                val userRs = userStm.executeQuery()

                if (!userRs.next()) throw IllegalArgumentException("User with token $token not found")

                val user = User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    userRs.getString("token")
                )

                // Verificar se já existe um clube com o mesmo nome
                val clubCheckStm = it.prepareStatement("SELECT cid FROM clubs WHERE name = ?")
                clubCheckStm.setString(1, name)
                val clubCheckRs = clubCheckStm.executeQuery()
                if (clubCheckRs.next()) throw IllegalStateException("Club name '$name' is already taken")

                // Obter o próximo ID
                val stmForId = it.prepareStatement("SELECT cid FROM clubs ORDER BY cid DESC LIMIT 1")
                val rsForId = stmForId.executeQuery()
                val nextCid = if (rsForId.next()) rsForId.getInt("cid") + 1 else 1

                // Inserir clube
                val stm = it.prepareStatement("INSERT INTO clubs (cid, name, user) VALUES (?, ?, ?)")
                stm.setInt(1, nextCid)
                stm.setString(2, name)
                stm.setInt(3, user.uid)
                stm.executeUpdate()

                connection.commit()

                val output = it.prepareStatement("SELECT * FROM clubs WHERE cid = ?")
                output.setInt(1, nextCid)
                val rs = output.executeQuery()
                // connection.commit()

                return if (rs.next()) {
                        print(rs.getString("cid"))
                        print(rs.getString("name"))
                        // print(rs.getString("email"))
                    Club(rs.getInt("cid"), rs.getString("name"), user)

                } else {
                    throw Exception("Club creation failed")
                }
            } catch (e: Exception) {
                connection.rollback()
                throw e
            }
        }

    }

    override fun getClubs(limit: Int, skip: Int): List<Club> {
        val connection = connect()
        connection.use {
            val stm = it.prepareStatement(
                """SELECT c.cid, c.name, u.uid, u.name as user_name, u.email, u.token
               FROM clubs c
               JOIN users u ON c."user" = u.uid
               LIMIT ? OFFSET ?"""
            )
            stm.setInt(1, limit)
            stm.setInt(2, skip)
            val rs = stm.executeQuery()

            val clubs = mutableListOf<Club>()
            while (rs.next()) {
                val user = User(
                    rs.getInt("uid"),
                    rs.getString("user_name"),
                    Email(rs.getString("email")),
                    rs.getString("token")
                )
                clubs.add(Club(rs.getInt("cid"), rs.getString("name"), user))
            }
            return clubs
        }
    }
}






