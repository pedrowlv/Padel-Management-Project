package http_data

import Models.UserOutput
import org.postgresql.ds.PGSimpleDataSource

/*
fun getUsersSql(id: Int): UserOutput {
    val dataSource = PGSimpleDataSource()
    val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
    dataSource.setURL(jdbcDatabaseURL)
    val connection = dataSource.getConnection()
    connection.autoCommit = false

    connection.use{
        val stm = connection.prepareStatement("SELECT * FROM user WHERE uid = ?")
    }

}

 */