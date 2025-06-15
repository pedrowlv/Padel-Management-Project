package pt.isel.ls

import pt.isel.ls.domain.Club
import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ClubTests {
    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `Club is created successfully`() {
        // Arrange
        val cid = 10
        val clubName = "Clube de Tenis de Liboa"
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"), Uuid.random().toString(), "1234")

        // Act
        val club = Club(cid, clubName, owner)

        // Assert
        assertNotNull(club)
        assertEquals(cid, club.cid)
        assertEquals(clubName, club.name)
        assertEquals(owner, club.owner)
    }

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `Club name cannot be empty`() {
        // Arrange
        val owner = User(1, "Pedro", Email("pedrols@gmail.com"), Uuid.random().toString(), "1234")

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Club(11, "", owner)
            }

        assertEquals("Club name must not be blank", exception.message)
    }

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `Club must have an owner`() {
        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Club(12, "No Owner Club", User(1, "", Email("pedrols@gmail.com"), Uuid.random().toString(), "1234"))
            }

        assertEquals("User name must not be empty and have at least 2 characters", exception.message)
    }
}
