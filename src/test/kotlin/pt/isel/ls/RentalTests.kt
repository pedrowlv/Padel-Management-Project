package pt.isel.ls

import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Court
import pt.isel.ls.domain.Date
import pt.isel.ls.domain.Duration
import pt.isel.ls.domain.Rental
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class RentalTests {
    private val usersForTest = UserTests().usersForTest

    @Test
    fun `Rental is created successfully`() {
        // Arrange
        val user = usersForTest[0]

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 50
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        val rentalDate = Date("2026-12-12") // Rental date
        val duration = Duration(Pair(15, 20)) // Duration in hours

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
        val user = usersForTest[0]

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        val rentalDate = Date("2025-12-12") // Current date for the rental

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Duration(Pair(17, 15))
            }

        assertEquals("Start time must be before end time", exception.message)
    }

    @Test
    fun `Rental must have a valid date`() {
        // Arrange
        val user = usersForTest[0]

        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val club = Club(cid, clubName, user)

        val crid = 100
        val courtName = "Court 1"
        val court = Court(crid, courtName, club)

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Rental(200, Date("2000-02-30"), Duration(Pair(12, 14)), user, court) // Invalid date
            }

        assertEquals("Invalid day for month 2", exception.message)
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
