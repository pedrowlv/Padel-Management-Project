package pt.isel.ls.data.postGres

import pt.isel.ls.exceptions.InvalidDate
import pt.isel.ls.exceptions.InvalidInput
import pt.isel.ls.exceptions.NotFound
import pt.isel.ls.data.RentalsData
import pt.isel.ls.http.Models.RentalInput
import org.postgresql.ds.PGSimpleDataSource
import pt.isel.ls.domain.*
import java.sql.Connection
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
            )
        return user
    }

    override fun getRentalDetails(rid: Int): Rental {

        dataSource.connection.use {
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

        dataSource.connection.use {
            // Retrieve user by token
            val userStm = it.prepareStatement("SELECT uid, name, email FROM users WHERE token = ?")
            userStm.setString(1, token)
            val userRs = userStm.executeQuery()

            if (!userRs.next()) throw NotFound("User not found")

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
            if (!courtRs.next()) throw NotFound("Court not found")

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
            val checkStm = it.prepareStatement(
                """SELECT 1 FROM rentals
                    WHERE court_id = ? AND date = ? AND
                    NOT (endtime <= ? OR starttime >= ?)"""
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
                return Rental(
                    insertRs.getInt("rid"),
                    Date(insertRs.getString("date")),
                    Duration(Pair(input.startTime, input.endTime)),
                    user,
                    court,
                )
            } else {
                it.rollback()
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

        dataSource.connection.use {
            val query = """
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
                        Duration(Pair(rs.getInt("starttime"), rs.getInt("endtime"))),
                        user,
                        court
                    )
                )
            }
            return if(rentals.isNotEmpty()) rentals
            else throw NotFound("No rentals found")
        }
    }

    override fun getUserRentals(
        uid: Int,
        limit: Int,
        skip: Int,
    ): List<Rental> {

        dataSource.connection.use {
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
    ): List<Int> {

        dataSource.connection.use {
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
    override fun deleteRental(
        rid: Int
    ): Boolean {
        dataSource.connection.use {
            val deleteStm = it.prepareStatement("DELETE FROM rentals WHERE rid = ?")
            deleteStm.setInt(1, rid)
            val affectedRows = deleteStm.executeUpdate()
            it.commit()
            if (affectedRows > 0) {
                return true
            } else {
                throw NotFound("Rental not found")
            }
        }
    }

    override fun updateRental(rid: Int, newDate: String, newDuration: Int): Rental {

        dataSource.connection.use {

            val selectStmt = it.prepareStatement("SELECT starttime, court_id FROM rentals WHERE rid = ? FOR UPDATE")
            selectStmt.setInt(1, rid)
            val rsSelect = selectStmt.executeQuery()

            if (!rsSelect.next()) throw NotFound("Rental with ID $rid not found")

            val startTime = rsSelect.getInt("starttime")
            val courtId = rsSelect.getInt("court_id")

            // 2. Calcula o novo horário final com base na nova duração
            val newEndTime = startTime + newDuration
            if (newEndTime <= startTime || newEndTime > 24) {
                throw InvalidInput("Calculated end time ($newEndTime) is invalid for start time ($startTime) and duration ($newDuration).")
            }

            // 3. Verificação de disponibilidade integrada via SQL (substituição da chamada à isCourtAvailable)
            //    Verifica se existe conflito com outros rentals no mesmo court para a nova data e novo período
            val checkSql = """
                SELECT 1 FROM rentals
                WHERE court_id = ?         -- Mesma quadra
                  AND date = ?             -- Para a nova data
                  AND (starttime < ? AND endtime > ?)  -- Verifica sobreposição de horários
                  AND rid != ?             -- Ignora o próprio rental que está sendo atualizado
                LIMIT 1
            """.trimIndent()
            val checkStmt = it.prepareStatement(checkSql)
            checkStmt.setInt(1, courtId)
            checkStmt.setString(2, newDate)
            checkStmt.setInt(3, newEndTime) // Novo horário final é o limite superior (exclusivo)
            checkStmt.setInt(4, startTime)  // Horário de início é o limite inferior (inclusivo)
            checkStmt.setInt(5, rid)

            val checkRs = checkStmt.executeQuery()
            if (checkRs.next()) {
                throw InvalidDate("The new rental time slot [$startTime-$newEndTime] on $newDate is not available for this court.")
            }

            // 4. Se disponível, executa o UPDATE do rental e comita a transação
            val updateStmt =
                it.prepareStatement("UPDATE rentals SET date = ?::date, endtime = ? WHERE rid = ?")

            updateStmt.setString(1, newDate)
            updateStmt.setInt(2, newEndTime)
            updateStmt.setInt(3, rid)
            val affectedRows = updateStmt.executeUpdate() // Utiliza executeQuery() devido ao RETURNING
        }
        return Rental(
            /*
            insertRs.getInt("rid"),
            Date(insertRs.getString("date")),
            Duration(Pair(input.startTime, input.endTime)),
            user,
            court,

             */
        )
    }
}