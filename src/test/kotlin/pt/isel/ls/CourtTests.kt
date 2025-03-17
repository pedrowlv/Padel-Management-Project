package pt.isel.ls

import Domain.Club
import Domain.Court
import Domain.Email
import Domain.User
import http.Club
import http.Court
import http.Email
import http.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class CourtTests {
    @Test
    fun `Court is created successfully`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"))
        val club = Club(cid, clubName, owner)
        val crid = 100
        val courtName = "Court 1"

        // Act
        val court = Court(crid, courtName, club)

        // Assert
        assertNotNull(court)
        assertEquals(crid, court.crid)
        assertEquals(courtName, court.name)
        assertEquals(club, court.club)
    }

    @Test
    fun `Court name cannot be empty`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"))
        val club = Club(cid, clubName, owner)

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Court(100, "", club)
            }

        assertEquals("Court name cannot be empty", exception.message)
    }
}
/*    @Test
    fun `Court must have an associated club`() {
        // Act & Assert
        val exception = assertFailsWith<IllegalArgumentException> {
            Court(100, "Court 1", null!!)
        }

        assertEquals("Court must have an associated club", exception.message)
    }
}
*/
