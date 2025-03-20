package http_data

import Domain.Email
import Domain.User
import Interfaces.UsersData
import org.postgresql.ds.PGSimpleDataSource
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


class UsersPostGres: UsersData {

    fun connect(): PGSimpleDataSource {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        return dataSource
    }

    override fun getUsers(uid: Int): User? {

        val connection = connect()

        connection.getConnection().use {
            val stm = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            stm.setInt(1,uid)
            val rs = stm.executeQuery()
            if(rs.next()){
                return User(rs.getInt("id"), rs.getString("name"), Email( rs.getString("email")), rs.getString("token"))
            }
            else{
                it.close()
                return null
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun createUser(name: String, email: Email): User {
        val connection = connect()
        val nextUid = Uuid.random().toString()
        connection.connection.use {
            val stmForId = it.prepareStatement("SELECT id FROM users ORDER BY id DESC LIMIT 1")
            val rsForId = stmForId.executeQuery()
            val nextId = if (rsForId.next()) rsForId.getInt("id") + 1 else 1
            val stm = it.prepareStatement("INSERT INTO users (uid, name, email, token) VALUES (?, ?, ?, ?)")
            stm.setInt(1, nextId)
            stm.setString(2, name)
            stm.setString(3, email.email)
            stm.setString(4, nextUid)
            stm.executeUpdate()
            val output = it.prepareStatement("SELECT * FROM users WHERE uid = ?")
            output.setInt(1, nextId)
            val rs = output.executeQuery()
            return if (rs.next()) {
                User(rs.getInt("id"), rs.getString("name"), Email(rs.getString("email")), rs.getString("token"))
            } else {
                throw Exception("User creation failed")
            }
        }
    }

}


