import { API_BASE_URL } from "../utils/config.js";

const state = {
    skip: 0
};

function fetchClubs(limit, skip) {
    return fetch(API_BASE_URL + `clubs/?limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchClubById(clubId) {
    return fetch(API_BASE_URL + "clubs/" + clubId)
        .then(res => res.json());
}

function fetchClubsByName(name, limit, skip) {
    return fetch(API_BASE_URL + `clubs/search?name=${name}&limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}


function createClub(name, token) {
    return fetch(API_BASE_URL + `clubs`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '8a96586e-c389-4712-a854-8263fdd920f5'
        },
        body: JSON.stringify({ name })
    }).then(res => res.json());
}

export const clubsData = {
    fetchClubs,
    fetchClubById,
    fetchClubsByName,
    createClub,
    state
};


