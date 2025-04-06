package http_data

import Domain.*
import Exceptions.InvalidDate
import Exceptions.InvalidInput
import Exceptions.NotFound
import Interfaces.RentalsData
import Models.RentalInput
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import java.sql.ResultSet

class RentalsPostGres : RentalsData {
    private fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL =
            System.getenv("JDBC_DATABASE_URL")
                ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        dataSource.setURL(jdbcDatabaseURL)
        return dataSource.getConnection()
    }

    private fun user(rs: ResultSet): User {
        val user =
            User(
                rs.getInt("uid"),
                rs.getString("user_name"),
                Email(rs.getString("email")),
                rs.getString("token"),
            )
        return user
    }

    override fun getRentalDetails(rid: Int): Rental {
        val connection = connect()

        connection.use {
            val stm =
                it.prepareStatement(
                    """SELECT r.rid, r.date, r.starttime, r.endtime,
                           u.uid, u.name AS user_name, u.email, u.token,
                           cr.crid, cr.name AS court_name,
                           c.cid, c.name AS club_name
                   FROM rentals r
                   JOIN users u ON r.user_id = u.uid
                   JOIN courts cr ON r.court_id = cr.crid
                   JOIN clubs c ON cr.crid = c.cid
                   WHERE r.rid = ?""",
                )

            stm.setInt(1, rid)
            val rs = stm.executeQuery()

            return if (rs.next())
                {
                    val user = user(rs)

                    val club =
                        Club(
                            rs.getInt("cid"),
                            rs.getString("club_name"),
                            user,
                        )
                    val court =
                        Court(
                            rs.getInt("crid"),
                            rs.getString("court_name"),
                            club,
                        )
                    val duration =
                        Duration(
                            Pair(rs.getInt("starttime"), rs.getInt("endtime")),
                        )

                    Rental(
                        rs.getInt("rid"),
                        Date(rs.getString("date")),
                        duration,
                        user,
                        court,
                    )
                } else {
                throw NotFound("Rental not found")
            }
        }
    }

    override fun createRental(
        input: RentalInput,
        token: String,
    ): Rental {
        val connection = connect()

        connection.use {
            // Retrieve user by token
            val userStm = it.prepareStatement("SELECT uid, name, email FROM users WHERE token = ?")
            userStm.setString(1, token)
            val userRs = userStm.executeQuery()

            if (!userRs.next()) throw IllegalArgumentException("User not found")

            val user =
                User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    token,
                )

            // Retrieve court by crid
            val courtStm =
                it.prepareStatement(
                    """SELECT cr.crid, cr.name, c.cid, c.name AS club_name,
                   u.uid AS owner_uid, u.name AS owner_name, u.email AS owner_email, u.token
                   FROM courts cr
                   JOIN clubs c ON cr.club = c.cid
                   JOIN users u ON c.owner = u.uid
                   WHERE cr.crid = ?""",
                )
            courtStm.setInt(1, input.crid)
            val courtRs = courtStm.executeQuery()
            if (!courtRs.next()) throw IllegalStateException("Court not found")

            val owner =
                User(
                    courtRs.getInt("owner_uid"),
                    courtRs.getString("owner_name"),
                    Email(courtRs.getString("owner_email")),
                    courtRs.getString("token"),
                )

            val club =
                Club(
                    courtRs.getInt("cid"),
                    courtRs.getString("club_name"),
                    owner,
                )

            val court =
                Court(
                    courtRs.getInt("crid"),
                    courtRs.getString("name"),
                    club,
                )

            // Check if the hours are available
            val checkStm =
                it.prepareStatement(
                    """SELECT 1 FROM rentals
                   WHERE court_id = ? AND date = ? AND
                   (starttime < ? AND endtime > ?)""",
                )
            checkStm.setInt(1, input.crid)
            checkStm.setString(2, input.date)
            checkStm.setInt(3, input.endTime)
            checkStm.setInt(4, input.startTime)
            val checkRs = checkStm.executeQuery()

            if (checkRs.next()) throw InvalidDate("The selected hours are not available")

            // Insert new rental
            val insertStm =
                it.prepareStatement(
                    "INSERT INTO rentals (date, starttime, endtime, user_id, court_id) VALUES (?, ?, ?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS,
                )
            insertStm.setString(1, input.date)
            insertStm.setInt(2, input.startTime)
            insertStm.setInt(3, input.endTime)
            insertStm.setInt(4, user.uid)
            insertStm.setInt(5, court.crid)
            insertStm.executeUpdate()
            val insertRs = insertStm.generatedKeys

            if (insertRs.next()) {
                it.commit()
                return Rental(
                    insertRs.getInt("rid"),
                    Date(insertRs.getString("date")),
                    Duration(Pair(input.startTime, input.endTime)),
                    user,
                    court,
                )
            } else {
                throw InvalidInput("Rental creation failed")
            }
        }
    }

    override fun getRentalsList(
        date: String,
        crid: Int,
        cid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental> {
        val connection = connect()

        connection.use {
            val query =
                """
                SELECT r.rid, r.date, r.starttime, r.endtime,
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

                val club =
                    Club(
                        rs.getInt("cid"),
                        rs.getString("club_name"),
                        user,
                    )
                val court =
                    Court(
                        rs.getInt("crid"),
                        rs.getString("court_name"),
                        club,
                    )

                rentals.add(
                    Rental(
                        rs.getInt("rid"),
                        Date(rs.getString("date")),
                        Duration(Pair(rs.getInt("starttime"), rs.getInt("endtime"))),
                        user,
                        court,
                    ),
                )
            }
            return if (rentals.isNotEmpty()) {
                rentals
            } else {
                throw NotFound("No rentals found")
            }
        }
    }

    override fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental> {
        val connection = connect()

        connection.use {
            val query =
                """
                SELECT r.rid, r.date, r.starttime, r.endtime,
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
                val user =
                    User(
                        rs.getInt("uid"),
                        rs.getString("user_name"),
                        Email(rs.getString("email")),
                        rs.getString("token"),
                    )
                val club =
                    Club(
                        rs.getInt("cid"),
                        rs.getString("club_name"),
                        user,
                    )
                val court =
                    Court(
                        rs.getInt("crid"),
                        rs.getString("court_name"),
                        club,
                    )
                rentals.add(
                    Rental(
                        rs.getInt("rid"),
                        Date(rs.getString("date")), // Retrieve date as string
                        Duration(Pair(rs.getInt("starttime"), rs.getInt("endtime"))),
                        user,
                        court,
                    ),
                )
            }
            return rentals
        }
    }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Int>  {
        val connection = connect()

        connection.use {
            val query =
                """
                SELECT r.starttime, r.endtime
                FROM rentals r
                JOIN courts cr ON r.court_id = cr.crid
                JOIN clubs c ON cr.club = c.cid
                WHERE c.cid = ? AND cr.crid = ? AND r.date = ?
                """.trimIndent()

            val stm = it.prepareStatement(query)
            stm.setInt(1, cid)
            stm.setInt(2, crid)
            stm.setString(3, date)

            val rs = stm.executeQuery()
            val bookedHours = mutableSetOf<Int>()

            while (rs.next()) {
                for (hour in rs.getInt("starttime") until rs.getInt("endtime")) {
                    bookedHours.add(hour)
                }
            }

            return (0 until 24).filter { it !in bookedHours }
        }
    }
}
