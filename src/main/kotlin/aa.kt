import org.postgresql.ds.PGSimpleDataSource

fun testDatabaseConnection() {
    val dataSource = PGSimpleDataSource()
    val jdbcDatabaseURL = System.getenv("jdbc:postgresql://localhost:5432/postgres?user=postgres&password=pedrowlv")
    val ola = dataSource.setURL(jdbcDatabaseURL)

    /*if (jdbcDatabaseURL.isNullOrEmpty()) {
        println("JDBC_DATABASE_URL environment variable is not set")
        return
    }
    dataSource.setURL(jdbcDatabaseURL)
    try {
        val connection = dataSource.getConnection()
        connection.use {
            println("Connection to the database was successful!")
        }
    } catch (e: Exception) {
        println("Failed to connect to the database: ${e.message}")
    }

     */
}

fun main() {
    testDatabaseConnection()
}