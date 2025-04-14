package pt.isel.ls

import pt.isel.ls.domain.Email
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class EmailTests {
    @Test
    fun `Email is created successfully`() {
        val sut = Email("testexample0101@isel.pt")
        assertNotNull(sut)
        assertEquals("testexample0101@isel.pt", sut.email)
    }

    @Test
    fun `Email must not be empty`() {
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Email("")
            }
        assertEquals("Email must not be empty", exception.message)
    }

    @Test
    fun `Email must follow a format`() {
        val exception =
            assertFailsWith<IllegalArgumentException> {
                Email("testexample0101@isel")
            }
        assertEquals("Invalid email format.", exception.message)
    }
}
