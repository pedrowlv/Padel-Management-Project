package pt.isel.ls

import http.Email
import http.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UserTests {

    @Test
    fun `User is created successfully`() {
        // Arrange
        val uid = 1
        val name = "pedro"
        val email = Email("pedrols@gmail.com")

        // Act
        val user = User(uid, name, email)

        // Assert
        assertNotNull(user)
        assertEquals(uid, user.uid)
        assertEquals(name, user.name)
        assertEquals(email, user.email)
    }

    @Test
    fun `Username can only be written with letters`(){
        val uid = 1
        val name = "pedro123"
        val email = Email("pedrols@gmail.com")

        assert
    }
}