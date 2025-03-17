package pt.isel.ls

import Domain.Club
import Domain.Email
import Domain.User
import http.Club
import http.Email
import http.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class ClubTests {
    @Test
    fun `Club is created successfully`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Liboa"
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"))

        // Act
        val club = Club(cid, clubName, owner)

        // Assert
        assertNotNull(club)
        assertEquals(cid, club.cid)
        assertEquals(clubName, club.name)
        assertEquals(owner, club.owner)
    }

    @Test
    fun `Club name cannot be empty`() {
        // Arrange
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"))

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Club(11, "", owner)
            }

        assertEquals("Club name cannot be empty", exception.message)
    }
}
/*    @Test
    fun `Club must have an owner`() {
        // Act & Assert
        val exception = assertFailsWith<IllegalArgumentException> {
            Club(12, "No Owner Club", null)
        }

        assertEquals("Club owner cannot be null", exception.message)
    }
}
*/
