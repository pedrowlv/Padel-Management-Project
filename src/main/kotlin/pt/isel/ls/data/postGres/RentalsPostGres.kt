package pt.isel.ls.data.postGres

import pt.isel.ls.data.RentalsData
import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Court
import pt.isel.ls.domain.Date
import pt.isel.ls.domain.Duration
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.Rental
import pt.isel.ls.domain.User
import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.http.models.PaginatedResult
import pt.isel.ls.http.models.RentalInput
import java.sql.ResultSet
import javax.sql.DataSource

class RentalsPostGres(private val dataSource: DataSource) : RentalsData {
    private fun user(rs: ResultSet): User {
        val user =
            User(
                rs.getInt("uid"),
                rs.getString("user_name"),
                Email(rs.getString("email")),
                rs.getString("token"),
                rs.getString("password"),
            )
        return user
    }

    override fun getRentalDetails(rid: Int): Rental {
        dataSource.connection.use {
            val stm =
                it.prepareStatement(
                    """SELECT r.rid, r.date, r.starttime, r.endtime,
                           u.uid, u.name AS user_name, u.email, u.token, u.password,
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

            return if (rs.next()) {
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
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val userStm = conn.prepareStatement("SELECT uid, name, email, token, password FROM users WHERE token = ?")
                userStm.setString(1, token)
                val userRs = userStm.executeQuery()

                if (!userRs.next()) {
                    conn.rollback()
                    throw NotFound("User not found")
                }

                val user =
                    User(
                        userRs.getInt("uid"),
                        userRs.getString("name"),
                        Email(userRs.getString("email")),
                        token,
                        userRs.getString("password"),
                    )

                val courtStm =
                    conn.prepareStatement(
                        """SELECT cr.crid, cr.name, c.cid, c.name AS club_name,
               u.uid AS owner_uid, u.name AS owner_name, u.email AS owner_email, u.token, u.password
               FROM courts cr
               JOIN clubs c ON cr.club = c.cid
               JOIN users u ON c.owner = u.uid
               WHERE cr.crid = ?""",
                    )
                courtStm.setInt(1, input.crid)
                val courtRs = courtStm.executeQuery()
                if (!courtRs.next()) {
                    conn.rollback()
                    throw NotFound("Court not found")
                }

                val owner =
                    User(
                        courtRs.getInt("owner_uid"),
                        courtRs.getString("owner_name"),
                        Email(courtRs.getString("owner_email")),
                        courtRs.getString("token"),
                        courtRs.getString("password"),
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

                val checkStm =
                    conn.prepareStatement(
                        """SELECT 1 FROM rentals
                WHERE court_id = ? AND date = ? AND
                NOT (endtime <= ? OR starttime >= ?)""",
                    )
                checkStm.setInt(1, input.crid)
                checkStm.setString(2, input.date)
                checkStm.setInt(3, input.startTime)
                checkStm.setInt(4, input.endTime)
                val checkRs = checkStm.executeQuery()

                if (checkRs.next()) {
                    conn.rollback()
                    throw InvalidDate("The selected hours are not available")
                }

                val insertStm =
                    conn.prepareStatement(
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
                    val rental =
                        Rental(
                            insertRs.getInt("rid"),
                            Date(insertRs.getString("date")),
                            Duration(Pair(input.startTime, input.endTime)),
                            user,
                            court,
                        )
                    conn.commit()
                    return rental
                } else {
                    conn.rollback()
                    throw InvalidInput("Rental creation failed")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }

    override fun getRentalsList(
        date: String,
        crid: Int,
        cid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        dataSource.connection.use { connection ->
            val query =
                """
                SELECT r.rid, r.date, r.starttime, r.endtime,
                       u.uid, u.name AS user_name, u.email, u.token, u.password,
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

            val stmt = connection.prepareStatement(query)
            stmt.setInt(1, cid)
            stmt.setInt(2, crid)

            if (date.isNotEmpty()) {
                stmt.setString(3, date)
                stmt.setInt(4, limit)
                stmt.setInt(5, skip)
            } else {
                stmt.setInt(3, limit)
                stmt.setInt(4, skip)
            }

            val rs = stmt.executeQuery()
            val rentals = mutableListOf<Rental>()

            while (rs.next()) {
                val user = user(rs)
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), user)
                val court = Court(rs.getInt("crid"), rs.getString("court_name"), club)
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

            val countStmt =
                connection.prepareStatement(
                    """SELECT COUNT(*) FROM rentals r
               JOIN courts cr ON r.court_id = cr.crid
               JOIN clubs c ON cr.club = c.cid
               WHERE c.cid = ? AND cr.crid = ? ${if (date.isNotEmpty()) "AND r.date = ?" else ""}""",
                )
            countStmt.setInt(1, cid)
            countStmt.setInt(2, crid)
            if (date.isNotEmpty()) countStmt.setString(3, date)
            val countRs = countStmt.executeQuery()
            countRs.next()
            val totalRentals = countRs.getInt(1)

            val hasNext = skip + limit < totalRentals
            val hasPrevious = skip > 0

            return PaginatedResult(rentals, hasNext, hasPrevious)
        }
    }

    override fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): PaginatedResult<Rental> {
        dataSource.connection.use { connection ->
            val query =
                """
                SELECT r.rid, r.date, r.starttime, r.endtime,
                       u.uid, u.name AS user_name, u.email, u.token, u.password,
                       cr.crid, cr.name AS court_name,
                       c.cid, c.name AS club_name
                FROM rentals r
                JOIN users u ON r.user_id = u.uid
                JOIN courts cr ON r.court_id = cr.crid
                JOIN clubs c ON cr.club = c.cid
                WHERE u.uid = ?
                LIMIT ? OFFSET ?
                """.trimIndent()

            val stmt = connection.prepareStatement(query)
            stmt.setInt(1, uid)
            stmt.setInt(2, limit)
            stmt.setInt(3, skip)

            val rs = stmt.executeQuery()
            val rentals = mutableListOf<Rental>()

            while (rs.next()) {
                val user = user(rs)
                val club = Club(rs.getInt("cid"), rs.getString("club_name"), user)
                val court = Court(rs.getInt("crid"), rs.getString("court_name"), club)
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

            val countStmt =
                connection.prepareStatement(
                    """SELECT COUNT(*) FROM rentals r
               WHERE r.user_id = ?""",
                )
            countStmt.setInt(1, uid)
            val countRs = countStmt.executeQuery()
            countRs.next()
            val totalRentals = countRs.getInt(1)

            val hasNext = skip + limit < totalRentals
            val hasPrevious = skip > 0

            return PaginatedResult(rentals, hasNext, hasPrevious)
        }
    }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: String,
    ): List<Pair<Int, Int>> {
        dataSource.connection.use {
            val query = """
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

            val availableHours = (0 until 24).filter { it !in bookedHours }
            if (availableHours.isEmpty()) return emptyList()

            val ranges = mutableListOf<Pair<Int, Int>>()
            var start = availableHours.first()
            var end = start

            for (i in 1 until availableHours.size) {
                if (availableHours[i] == end + 1) {
                    end = availableHours[i]
                } else {
                    ranges.add(Pair(start, end + 1))
                    start = availableHours[i]
                    end = availableHours[i]
                }
            }
            ranges.add(Pair(start, end + 1))
            return ranges
        }
    }

    override fun deleteRental(
        rid: Int,
        token: String,
    ): Boolean {
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val selectStm =
                    conn.prepareStatement(
                        """SELECT u.token
                   FROM rentals r
                   JOIN users u ON r.user_id = u.uid
                   WHERE r.rid = ?""",
                    )
                selectStm.setInt(1, rid)
                val rs = selectStm.executeQuery()

                if (!rs.next()) {
                    conn.rollback()
                    throw NotFound("Rental not found")
                }

                val rentalToken = rs.getString("token")

                if (rentalToken != token) {
                    conn.rollback()
                    throw InvalidInput("User does not have permission to delete this rental")
                }

                val deleteStm = conn.prepareStatement("DELETE FROM rentals WHERE rid = ?")
                deleteStm.setInt(1, rid)
                val affectedRows = deleteStm.executeUpdate()

                if (affectedRows == 0) {
                    conn.rollback()
                    throw InvalidInput("Failed to delete rental with ID $rid.")
                }

                conn.commit()
                return true
            } catch (ex: Exception) {
                conn.rollback()
                throw ex
            } finally {
                conn.autoCommit = true
            }
        }
    }

    override fun updateRental(
        rid: Int,
        newDate: String,
        newStart: Int,
        newEnd: Int,
        token: String,
    ): Rental {
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            try {
                val selectStmt =
                    conn.prepareStatement(
                        """SELECT r.court_id, u.token
                   FROM rentals r
                   JOIN users u ON r.user_id = u.uid
                   WHERE r.rid = ?""",
                    )
                selectStmt.setInt(1, rid)
                val rs = selectStmt.executeQuery()

                if (!rs.next()) {
                    conn.rollback()
                    throw NotFound("Rental with ID $rid not found")
                }

                val courtId = rs.getInt("court_id")
                val rentalToken = rs.getString("token")

                if (rentalToken != token) {
                    conn.rollback()
                    throw InvalidInput("User does not have permission to update this rental")
                }

                val checkStmt =
                    conn.prepareStatement(
                        """SELECT 1 FROM rentals
                   WHERE court_id = ? AND date = ? AND
                   (starttime < ? AND endtime > ?) AND rid != ?""",
                    )
                checkStmt.setInt(1, courtId)
                checkStmt.setString(2, newDate)
                checkStmt.setInt(3, newEnd)
                checkStmt.setInt(4, newStart)
                checkStmt.setInt(5, rid)

                val checkRs = checkStmt.executeQuery()
                if (checkRs.next()) {
                    conn.rollback()
                    throw InvalidDate("The new time slot [$newStart-$newEnd] on $newDate is not available for this court.")
                }

                val updateStmt =
                    conn.prepareStatement(
                        "UPDATE rentals SET date = ?, starttime = ?, endtime = ? WHERE rid = ?",
                    )
                updateStmt.setString(1, newDate)
                updateStmt.setInt(2, newStart)
                updateStmt.setInt(3, newEnd)
                updateStmt.setInt(4, rid)

                if (updateStmt.executeUpdate() == 0) {
                    conn.rollback()
                    throw InvalidInput("Failed to update rental with ID $rid.")
                }

                // Recupera os dados completos do aluguel atualizado
                val detailsStmt =
                    conn.prepareStatement(
                        """SELECT r.rid, r.date, r.starttime, r.endtime,
                          u.uid, u.name AS user_name, u.email, u.token, u.password,
                          cr.crid, cr.name AS court_name,
                          c.cid, c.name AS club_name
                   FROM rentals r
                   JOIN users u ON r.user_id = u.uid
                   JOIN courts cr ON r.court_id = cr.crid
                   JOIN clubs c ON cr.club = c.cid
                   WHERE r.rid = ?""",
                    )
                detailsStmt.setInt(1, rid)
                val detailsRs = detailsStmt.executeQuery()

                if (!detailsRs.next()) {
                    conn.rollback()
                    throw NotFound("Rental details not found after update")
                }

                val user =
                    User(
                        detailsRs.getInt("uid"),
                        detailsRs.getString("user_name"),
                        Email(detailsRs.getString("email")),
                        detailsRs.getString("token"),
                        detailsRs.getString("password"),
                    )
                val club =
                    Club(
                        detailsRs.getInt("cid"),
                        detailsRs.getString("club_name"),
                        user,
                    )
                val court =
                    Court(
                        detailsRs.getInt("crid"),
                        detailsRs.getString("court_name"),
                        club,
                    )
                val updatedRental =
                    Rental(
                        detailsRs.getInt("rid"),
                        Date(detailsRs.getString("date")),
                        Duration(Pair(detailsRs.getInt("starttime"), detailsRs.getInt("endtime"))),
                        user,
                        court,
                    )

                conn.commit()
                return updatedRental
            } catch (ex: Exception) {
                conn.rollback()
                throw ex
            } finally {
                conn.autoCommit = true
            }
        }
    }
}
