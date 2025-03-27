package pt.isel.ls.http_tests

import kotlin.test.Test

class UserTestsMem {

    val app = routes(
        "students" bind GET to ::getStudents,
        "students/{number}" bind GET to ::getStudent,
        "students" bind POST to ::postStudent,
    )

        @Test
        fun `get a user`() {
            val response = app(
                Request(GET, "/students/10")
            )
            assertEquals(response.status, Status.OK)
            val std = Json.decodeFromString<Student>(response.bodyString())
            assertEquals(Student("Filipe", 10), std)
        }
}