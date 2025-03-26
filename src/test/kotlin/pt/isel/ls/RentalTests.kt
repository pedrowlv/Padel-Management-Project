package pt.isel.ls

import Domain.*
import http.Club
import http.Court
import http.Email
import http.Rental
import http.User
import java.util.*
import java.util.Date
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class RentalTests {
    @Test
    fun `Rental is created successfully`() {
        // Arrange
        val uid = 1
        val userName = "Pedro"
        val email = Email("pedrols@gmail.com")
        val user = User(uid, userName, email)

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        val rentalDate = Date() // Current date for the rental
        val duration = 2 // Duration in hours

        // Act
        val rental = Rental(200, rentalDate, duration, user, court)

        // Assert
        assertNotNull(rental)
        assertEquals(200, rental.rid)
        assertEquals(rentalDate, rental.date)
        assertEquals(duration, rental.duration)
        assertEquals(user, rental.user)
        assertEquals(court, rental.court)
    }

    @Test
    fun `Rental must have a valid duration`() {
        // Arrange
        val uid = 1
        val userName = "Pedro"
        val email = Email("pedrols@gmail.com")
        val user = User(uid, userName, email)

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        val rentalDate = Date() // Current date for the rental
        val invalidDuration = -1 // Invalid duration (negative)

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Rental(200, rentalDate, invalidDuration, user, court)
            }

        assertEquals("Duration must be positive", exception.message)
    }

    @Test
    fun `Rental must have a valid date`() {
        // Arrange
        val uid = 1
        val userName = "Pedro"
        val email = Email("pedrols@gmail.com")
        val user = User(uid, userName, email)

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Rental(200, Date(0), 2, user, court) // Invalid date
            }

        assertEquals("Rental date must be in the future", exception.message)
    }
}

/*
    @Test
    fun `Rental must have a user`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, User(1, "Pedro", Email("pedrols@gmail.com")))

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        val rentalDate = Date() // Current date for the rental
        val duration = 2

        // Act & Assert
        val exception = assertFailsWith<IllegalArgumentException> {
            Rental(200, rentalDate, duration, null!!, court)
        }

        assertEquals("Rental must have a user", exception.message)
    }
*/

/*
    @Test
    fun `Rental must have a court`() {
        // Arrange
        val uid = 1
        val userName = "Pedro"
        val email = Email("pedrols@gmail.com")
        val user = User(uid, userName, email)

        val rentalDate = Date() // Current date for the rental
        val duration = 2

        // Act & Assert
        val exception = assertFailsWith<IllegalArgumentException> {
            Rental(200, rentalDate, duration, user, null!!)
        }

        assertEquals("Rental must have a court", exception.message)
    }
*/
