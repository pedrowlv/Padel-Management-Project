package http_data

import Domain.Email
import Domain.User
import Interfaces.UsersData
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


class UsersPostGres: UsersData {

    fun connect(): Connection {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        //println("Using JDBC_DATABASE_URL: $jdbcDatabaseURL")
        dataSource.setURL(jdbcDatabaseURL)
        //dataSource.setURL("jdbc:postgresql://localhost/postgres?user=postgres&password=pedrowlv")
        return dataSource.getConnection()
    }

    override fun getUsers(uid: Int): User? {

        val connection = connect()
        connection.autoCommit = false

        connection.use {
            val stm = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            stm.setInt(1,uid)
            val rs = stm.executeQuery()
            connection.commit()
            it.close()
            if(rs.next()){
                return User(rs.getInt("uid"), rs.getString("name"), Email( rs.getString("email")), rs.getString("token"))
            }
            else{
                return null
            }

        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun createUser(name: String, email: Email): User {

        val connection = connect()

        connection.autoCommit = false

        val nextUid = Uuid.random().toString()

        connection.use {
            val stmForId = it.prepareStatement("SELECT uid FROM users ORDER BY uid DESC LIMIT 1")
            val rsForId = stmForId.executeQuery()
            val nextId = if (rsForId.next()) rsForId.getInt("uid") + 1 else 1
            val stm = it.prepareStatement("INSERT INTO users (uid, name, email, token) VALUES (?, ?, ?, ?)")
            stm.setInt(1, nextId)
            stm.setString(2, name)
            stm.setString(3, email.email)
            stm.setString(4, nextUid)
            stm.executeUpdate()
            val output = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            output.setInt(1, nextId)
            val rs = output.executeQuery()
            connection.commit()
            it.close()
            return if (rs.next()) {
                print(rs.getString("uid"))
                print(rs.getString("name"))
                print(rs.getString("email"))
                User(rs.getInt("uid"), rs.getString("name"), Email(rs.getString("email")), rs.getString("token"))

            } else {
                throw Exception("User creation failed")
            }
        }
    }

}


