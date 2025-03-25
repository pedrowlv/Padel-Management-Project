package http_data

import Domain.Court
import Domain.Club
import Domain.Email
import Domain.Rental
import Domain.User
import Interfaces.RentalsData
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import java.sql.Date
// import kotlin.uuid.ExperimentalUuidApi
// import kotlin.uuid.Uuid


class RentalsPostGres: RentalsData {

    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
            ?: throw IllegalStateException("JDBC_DATABASE_URL not set")
        //println("Using JDBC_DATABASE_URL: $jdbcDatabaseURL")
        dataSource.setURL(jdbcDatabaseURL)
        //dataSource.setURL("jdbc:postgresql://localhost/postgres?user=postgres&password=pedrowlv")
        return dataSource.getConnection()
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
                   JOIN clubs c ON cr.club_id = c.cid
                   WHERE r.rid = ?"""
            )

            stm.setInt(1,rid)
            val rs = stm.executeQuery()

            //connection.commit()
            //it.close()

            return if(rs.next()){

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


                // Converter de java.sql.Date para Domain.Date
                val rentalDate = Domain.Date(rs.getDate("date").toLocalDate().toString())

                Rental(
                    rs.getInt("rid"),
                    rentalDate, // Domain.Date
                    rs.getInt("duration"),
                    user,
                    court
                )
            } else null
        }
    }

    // @OptIn(ExperimentalUuidApi::class)
    override fun createRental(userToken: String, courtId: Int, date: Date, duration: Int): Rental {

        val connection = connect()
        connection.autoCommit = false

        // val nextUid = Uuid.random().toString()

        connection.use {
            try{

                val userStm = it.prepareStatement("SELECT uid, name, email FROM users WHERE token = ?")
                userStm.setString(1, userToken)
                val userRs = userStm.executeQuery()

                if (!userRs.next()) throw IllegalArgumentException("User not found")

                val user = User(
                    userRs.getInt("uid"),
                    userRs.getString("name"),
                    Email(userRs.getString("email")),
                    userToken
                )

                // Verificar se já existe um clube com o mesmo nome
                val courtStm = it.prepareStatement(
                    """SELECT cr.crid, cr.name, c.cid, c.name AS club_name, 
                               u.uid AS owner_uid, u.name AS owner_name, u.email AS owner_email 
                           FROM courts cr 
                           JOIN clubs c ON cr.club_id = c.cid 
                           JOIN users u ON c.owner_uid = u.uid 
                           WHERE cr.crid = ?"""
                )
                courtStm.setInt(1, courtId)
                val courtRs = courtStm.executeQuery()
                if (!courtRs.next()) throw IllegalStateException("Court not found")

                val owner = User(
                    courtRs.getInt("owner_uid"),
                    courtRs.getString("owner_name"),
                    Email(courtRs.getString("owner_email")),
                    ""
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

                // Converter de Domain.Date para java.sql.Date
                val sqlDate = java.sql.Date.valueOf(date.date)  // Converter o valor da data para java.sql.Date


                val insertStm = it.prepareStatement(
                    "INSERT INTO rentals (date, duration, user_id, court_id) VALUES (?, ?, ?, ?) RETURNING rid"
                )
                insertStm.setDate(1, sqlDate) // Passar o sqlDate
                insertStm.setInt(2, duration)
                insertStm.setInt(3, user.uid)
                insertStm.setInt(4, court.crid)
                val insertRs = insertStm.executeQuery()

                if (insertRs.next()) {
                    it.commit()
                    // Converte o java.sql.Date para Domain.Date
                    val domainDate = Domain.Date(date.toLocalDate().toString())  // Aqui convertemos para o formato que Domain.Date exige
                    return Rental(
                        insertRs.getInt("rid"),
                        domainDate,
                        duration,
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
    override fun getRentalsList(date: String, crid: Int?, cid: Int?, limit: Int, skip: Int): List<Rental> {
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
            JOIN clubs c ON cr.club_id = c.cid
            WHERE c.cid = ? AND cr.crid = ?
            ${if (date.isNotEmpty()) "AND r.date = ?" else ""}
            LIMIT ? OFFSET ?
        """.trimIndent()

            val stm = it.prepareStatement(query)
            var index = 1
            stm.setInt(index++, cid!!)
            stm.setInt(index++, crid!!)
            if (date.isNotEmpty()) stm.setDate(index++, Date.valueOf(date))
            stm.setInt(index++, limit)
            stm.setInt(index, skip)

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

                // Convertendo de java.sql.Date para Domain.Date
                val rentalDate = Domain.Date(rs.getDate("date").toLocalDate().toString())

                rentals.add(
                    Rental(
                        rs.getInt("rid"),
                        Domain.Date(rs.getDate("date").toLocalDate().toString()), // Aqui é a conversão de java.sql.Date para Domain.Date
                        rs.getInt("duration"),
                        user,
                        court
                    )
                )
            }
            return rentals
        }
    }
    override fun getUserRentals(uid: Int?, limit: Int, skip: Int): List<Rental> {
        if (uid == null || uid <= 0) throw IllegalArgumentException("Invalid user ID")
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
            JOIN clubs c ON cr.club_id = c.cid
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
                        Domain.Date(rs.getDate("date").toLocalDate().toString()),  // Converte para Domain.Date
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