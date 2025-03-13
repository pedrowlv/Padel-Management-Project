package pt.isel.ls.utils

import org.junit.Test
import org.postgresql.ds.PGSimpleDataSource
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DbTests {
    @Test
    fun readDb()  {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        val connection = dataSource.getConnection()
        connection.autoCommit = false

        connection.use {
            try {
                val stm = connection.prepareStatement("select name from courses where name = 'LEIC'")
                val rs = stm.executeQuery()
                val courseRead = rs.next()
                assertTrue(courseRead, "Leic does not exist")
            } finally {
                connection.rollback()
            }
        }
    }

    @Test
    fun insertDb() {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        val connection = dataSource.getConnection()
        connection.autoCommit = false

        connection.use {
            try {
                val stm = connection.prepareStatement("insert into courses(name) values ('LEIM')")
                stm.executeUpdate()
                val returnStm = connection.prepareStatement("select name from courses where name = 'LEIM'")
                val rs = returnStm.executeQuery()
                val courseAdded = rs.next()
                assertTrue(courseAdded, "Leim was not inserted")
            } finally {
                connection.rollback()
            }
        }
    }

    @Test
    fun updateDb() {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        val connection = dataSource.getConnection()
        connection.autoCommit = false

        connection.use {
            try {
                val stm = connection.prepareStatement("update courses set name = 'LEIM' where name = 'LEIC'")
                stm.executeUpdate()
                val returnStm = connection.prepareStatement("select name from courses where name = 'LEIM'")
                val rs = returnStm.executeQuery()
                val courseAdded = rs.next()
                assertTrue(courseAdded, "Leim was not updated")
            } finally {
                connection.rollback()
            }
        }
    }

    @Test
    fun deleteDb() {
        val dataSource = PGSimpleDataSource()
        val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
        dataSource.setURL(jdbcDatabaseURL)
        val connection = dataSource.getConnection()
        connection.autoCommit = false

        connection.use {
            try {
                val stm = connection.prepareStatement("delete from students where number = 12345")
                stm.executeUpdate()
                val returnStm = connection.prepareStatement("Select * from students where number = 12345")
                val rs = returnStm.executeQuery()
                assertFalse(rs.next(), "Alice exists")
            } finally {
                connection.rollback()
            }
        }
    }
}
