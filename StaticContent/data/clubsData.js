import {API_BASE_URL} from "../utils/config.js";

function fetchClubs() {
    return fetch(API_BASE_URL + "clubs/")
        .then(res => res.json());
}

function fetchClubById(clubId) {
    return fetch(API_BASE_URL + "clubs/" + clubId)
        .then(res => res.json());
}

export const clubsData = {
    fetchClubs,
    fetchClubById
};


