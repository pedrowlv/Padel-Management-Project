package http_data

import Domain.*
import Interfaces.RentalsData
import Models.RentalInput
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import java.sql.ResultSet

/*
class RentalsPostGres: RentalsData {

    private fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
            ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        //println("Using JDBC_DATABASE_URL: $jdbcDatabaseURL")
        dataSource.setURL(jdbcDatabaseURL)
        //dataSource.setURL("jdbc:postgresql://localhost/postgres?user=postgres&password=pedrowlv")
        return dataSource.getConnection()
    }

    private fun user(rs: ResultSet): User {
        val user = User(
            rs.getInt("uid"),
            rs.getString("user_name"),
            Email(rs.getString("email")),
            rs.getString("token")
        )
        return user
    }

    override fun getRentalDetails(rid: Int): Rental? {

        val connection = connect()
        //connection.autoCommit = false

        connection.use {
            val stm = it.prepareStatement(
                """SELECT r.rid, r.date, r.duration,
                           u.uid, u.name AS user_name, u.email, u.token,
                           cr.crid, cr.name AS court_name,
                           c.cid, c.name AS club_name
                   FROM rentals r
                   JOIN users u ON r.user_id = u.uid
                   JOIN courts cr ON r.court_id = cr.crid
                   JOIN clubs c ON cr.crid = c.cid
                   WHERE r.rid = ?"""
            )

            stm.setInt(1,rid)
            val rs = stm.executeQuery()

            return if(rs.next()){

                val user = user(rs)

                val club = Club(
                    rs.getInt("cid"),
                    rs.getString("club_name"),
                    user
                )
                val court = Court(
                    rs.getInt("crid"),
                    rs.getString("court_name"),
                    club
                )


                // Converter de java.sql.Date para Domain.Date
                val rentalDate = Date(rs.getString("date"))

                Rental(
                    rs.getInt("rid"),
                    rentalDate,
                    rs.getInt("duration"),
                    user,
                    court
                )
            } else null
        }
    }


    override fun createRental(input: RentalInput, token: String): Rental {
        val connection = connect()
        connection.autoCommit = false

        connection.use {
            try {
                // Retrieve user by token
                val userStm = it.prepareStatement("SELECT uid, name, email FROM users WHERE token = ?")
                userStm.setString(1, token)
                val userRs = userStm.executeQuery()

                if (!userRs.next()) throw IllegalArgumentException("User not found")

                val user = User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    token
                )

                // Retrieve court by crid
                val courtStm = it.prepareStatement(
                    """SELECT cr.crid, cr.name, c.cid, c.name AS club_name,
                   u.uid AS owner_uid, u.name AS owner_name, u.email AS owner_email, u.token
                   FROM courts cr
                   JOIN clubs c ON cr.club = c.cid
                   JOIN users u ON c.owner = u.uid
                   WHERE cr.crid = ?"""
                )
                courtStm.setInt(1, input.crid)
                val courtRs = courtStm.executeQuery()
                if (!courtRs.next()) throw IllegalStateException("Court not found")

                val owner = User(
                    courtRs.getInt("owner_uid"),
                    courtRs.getString("owner_name"),
                    Email(courtRs.getString("owner_email")),
                    courtRs.getString("token")
                )

                val club = Club(
                    courtRs.getInt("cid"),
                    courtRs.getString("club_name"),
                    owner
                )

                val court = Court(
                    courtRs.getInt("crid"),
                    courtRs.getString("name"),
                    club
                )

                // Insert new rental
                val insertStm = it.prepareStatement(
                    "INSERT INTO rentals (date, duration, user_id, court_id) VALUES (?, ?, ?, ?) RETURNING rid, date"
                )
                insertStm.setString(1, input.date)
                insertStm.setInt(2, input.duration)
                insertStm.setInt(3, user.uid)
                insertStm.setInt(4, court.crid)
                val insertRs = insertStm.executeQuery()

                if (insertRs.next()) {
                    it.commit()
                    return Rental(
                        insertRs.getInt("rid"),
                        Date(insertRs.getString("date")),
                        input.duration,
                        user,
                        court
                    )
                } else {
                    throw Exception("Rental creation failed")
                }
            } catch (e: Exception) {
                connection.rollback()
                throw e
            }
        }
    }

    override fun getRentalsList(date: String, crid: Int, cid: Int, limit: Int, skip: Int): List<Rental> {
        val connection = connect()

        connection.use {
            val query = """
        SELECT r.rid, r.date, r.duration,
               u.uid, u.name AS user_name, u.email, u.token,
               cr.crid, cr.name AS court_name,
               c.cid, c.name AS club_name
        FROM rentals r
        JOIN users u ON r.user_id = u.uid
        JOIN courts cr ON r.court_id = cr.crid
        JOIN clubs c ON cr.club = c.cid
        WHERE c.cid = ? AND cr.crid = ?
        ${if (date.isNotEmpty()) "AND r.date = ?" else ""}
        LIMIT ? OFFSET ?
    """.trimIndent()

            val stm = it.prepareStatement(query)
            stm.setInt(1, cid)
            stm.setInt(2, crid)

            if (date.isNotEmpty()) {
                stm.setString(3, date)
                stm.setInt(4, limit)
                stm.setInt(5, skip)
            } else {
                stm.setInt(3, limit)
                stm.setInt(4, skip)
            }

            val rs = stm.executeQuery()
            val rentals = mutableListOf<Rental>()

            while (rs.next()) {
                val user = user(rs)

                val club = Club(
                    rs.getInt("cid"),
                    rs.getString("club_name"),
                    user
                )
                val court = Court(
                    rs.getInt("crid"),
                    rs.getString("court_name"),
                    club
                )

                rentals.add(
                    Rental(
                        rs.getInt("rid"),
                        Date(rs.getString("date")),
                        rs.getInt("duration"),
                        user,
                        court
                    )
                )
            }
            return rentals
        }
    }

    override fun getUserRentals(uid: Int, limit: Int, skip: Int): List<Rental> {
        val connection = connect()

        connection.use {
            val query = """
            SELECT r.rid, r.date, r.duration,
                   u.uid, u.name AS user_name, u.email, u.token,
                   cr.crid, cr.name AS court_name,
                   c.cid, c.name AS club_name
            FROM rentals r
            JOIN users u ON r.user_id = u.uid
            JOIN courts cr ON r.court_id = cr.crid
            JOIN clubs c ON cr.club = c.cid
            WHERE u.uid = ?
            LIMIT ? OFFSET ?
        """.trimIndent()

            val stm = it.prepareStatement(query)
            stm.setInt(1, uid)
            stm.setInt(2, limit)
            stm.setInt(3, skip)

            val rs = stm.executeQuery()
            val rentals = mutableListOf<Rental>()

            while (rs.next()) {
                val user = User(
                    rs.getInt("uid"),
                    rs.getString("user_name"),
                    Email(rs.getString("email")),
                    rs.getString("token")
                )
                val club = Club(
                    rs.getInt("cid"),
                    rs.getString("club_name"),
                    user
                )
                val court = Court(
                    rs.getInt("crid"),
                    rs.getString("court_name"),
                    club
                )
                rentals.add(
                    Rental(
                        rs.getInt("rid"),
                        Date(rs.getString("date")),  // Retrieve date as string
                        rs.getInt("duration"),
                        user,
                        court
                    )
                )
            }
            return rentals
        }
    }



}
*/