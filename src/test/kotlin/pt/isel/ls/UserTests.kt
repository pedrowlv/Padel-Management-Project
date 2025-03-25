package pt.isel.ls

import http.Email
import http.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UserTests {
    @OptIn(ExperimentalUuidApi::class)
    @Test
    fun `User is created successfully`() {
        // Arrange
        val uid = 1
        val name = "pedro"
        val email = Email("pedrols@gmail.com")
        val token = Uuid.random().toString()

        // Act
        val user = User(uid, name, email)

        // Assert
        assertNotNull(user)
        assertEquals(uid, user.uid)
        assertEquals(name, user.name)
        assertEquals(email, user.email)
    }

    @Test
    fun `Username can only be written with letters`() {
        // Arrange
        val uid = 1
        val invalidName = "pedro123" // Invalid name with numbers
        val email = Email("pedrols@gmail.com")

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                User(uid, invalidName, email)
            }

        assertEquals("Username must contain only letters", exception.message)
    }

    @Test
    fun `Username cannot be empty`() {
        // Arrange
        val uid = 1
        val invalidName = "" // Invalid empty name
        val email = Email("pedrols@gmail.com")

        // Act & Assert
        val exception =
            assertFailsWith<IllegalArgumentException> {
                User(uid, invalidName, email)
            }

        assertEquals("User name cannot be empty", exception.message)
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
                User(uid, name, email, emptyToken)
            }

        assertEquals("Token must not be empty", exception.message)
    }
}