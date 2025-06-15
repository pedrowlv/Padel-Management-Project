package pt.isel.ls

import pt.isel.ls.domain.Email
import pt.isel.ls.domain.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UserTests {
    @OptIn(ExperimentalUuidApi::class)
    val usersForTest = mutableListOf(User(1, "Pedro", Email("pedrols@gmail.com"), Uuid.random().toString(), "1234"))

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `User is created successfully`() {
        // Arrange
        val test = usersForTest[0].let { User(it.uid, it.name, it.email, it.token, it.password) }

        // Act
        val user = usersForTest[0]

        // Assert
        assertNotNull(user)
        assertEquals(test.uid, user.uid)
        assertEquals(test.name, user.name)
        assertEquals(test.email, user.email)
        assertEquals(test.token, user.token)
    }

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `Username can only be written with letters`() {
        // Arrange
        val uid = 1
        val invalidName = "pedro123" // Invalid name with numbers
        val email = Email("pedrols@gmail.com")
        val token = Uuid.random().toString()

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                User(uid, invalidName, email, token, "1234")
            }

        assertEquals("User name can only contain letters and spaces", exception.message)
    }

    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `Username cannot be empty`() {
        // Arrange
        val uid = 1
        val invalidName = "" // Invalid empty name
        val email = Email("pedrols@gmail.com")
        val token = Uuid.random().toString()

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                User(uid, invalidName, email, token, "1234")
            }

        assertEquals("User name must not be empty and have at least 2 characters", exception.message)
    }

    @Test
    fun `Token must not be empty`() {
        // Arrange
        val uid = 1
        val name = "pedro"
        val email = Email("pedrols@gmail.com")
        val emptyToken = "" // Empty token

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                User(uid, name, email, emptyToken, "1234")
            }

        assertEquals("Token must not be empty", exception.message)
    }
}
