package pt.isel.ls

import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Court
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class CourtTests {
    private val users = UserTests().usersForTest

    @Test
    fun `Court is created successfully`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Lisboa"
        val owner = users[0]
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
        val owner = users[0]
        val club = Club(cid, clubName, owner)

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Court(100, "", club)
            }

        assertEquals("Court name must not be blank", exception.message)
    }

    @Test
    fun `Court must have a valid club`() {
        // Act & Assert
        assertFailsWith<IllegalArgumentException> {
            Court(10, "Court 1", Club(0, "", User(0, "", Email(""), "")))
        }
    }
}
