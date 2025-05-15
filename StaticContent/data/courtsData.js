import {API_BASE_URL, limit} from "../utils/config.js";

const state = {
    skip: 0
};

function fetchClubCourts(clubId) {
    return fetch(`${API_BASE_URL}courts?cid=${clubId}&limit=${limit}&skip=${state.skip}`)
        .then(res => res.json());
}

function fetchCourtById(courtId) {
    return fetch(API_BASE_URL + "courts/" + courtId)
        .then(res => res.json());
}

function createCourt(cid, name, token) {
    return fetch(API_BASE_URL + `courts`, {
        method: "Post",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '8a96586e-c389-4712-a854-8263fdd920f5'
        },
        body: JSON.stringify({ cid, name })
    }).then(res => res.json());
}

export const courtsData = {
    fetchClubCourts,
    fetchCourtById,
    createCourt,
    state
};