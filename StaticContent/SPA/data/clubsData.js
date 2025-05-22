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
            "Authorization": '61c54435-fecc-4d29-8463-48bd1f94408a'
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


