package Interfaces

import Domain.Club

interface ClubsData {
    fun getClubs(limit: Int, skip: Int): List<Club>
    fun getCLubById(cid: Int): Club?
    fun createClubs(name: String, token: String): Club?
}