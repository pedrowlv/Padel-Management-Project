import {API_BASE_URL, globalToken} from "../utils/config.js";

function fetchClubs(limit, skip) {
    return fetch(API_BASE_URL + `clubs/?limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchClubById(cid) {
    return fetch(API_BASE_URL + "clubs/" + cid)
        .then(res => res.json());
}

function fetchClubsByName(name, limit, skip) {
    return fetch(API_BASE_URL + `clubs/search?name=${name}&limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}


function createClub(name) {
    return fetch(API_BASE_URL + `clubs`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": globalToken
        },
        body: JSON.stringify({ name })
    }).then(res => res.json());
}

export const clubsData = {
    fetchClubs,
    fetchClubById,
    fetchClubsByName,
    createClub,
};


