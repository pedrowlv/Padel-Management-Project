package http_services

import http_data.getClubs

fun SGetClubs(
    skip: Int,
    limit: Int,
) = getClubs(skip, limit)
