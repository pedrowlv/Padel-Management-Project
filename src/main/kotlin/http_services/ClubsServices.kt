package http_services

import Models.ClubOutput
import http_data.createClubs
import http_data.getCLubById
import http_data.getClubs

fun sGetClubs(
    limit: Int,
    skip: Int,
) = getClubs(limit, skip)

fun sGetClubsById(cid: Int): ClubOutput?  {
    if (cid <= 0) return null
    return getCLubById(cid)
}

fun sCreateClubs(
    name: String,
    token: String,
): ClubOutput?  {
    if (name.isEmpty()) return null
    return createClubs(name, token)
}
