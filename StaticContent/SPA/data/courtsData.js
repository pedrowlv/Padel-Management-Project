import {API_BASE_URL, globalToken} from "../utils/config.js";

function fetchClubCourts(clubId, limit, skip) {
    return fetch(`${API_BASE_URL}courts?cid=${clubId}&limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchCourtById(courtId) {
    return fetch(API_BASE_URL + "courts/" + courtId)
        .then(res => res.json());
}

function createCourt(cid, name) {
    return fetch(API_BASE_URL + `courts`, {
        method: "Post",
        headers: {
            "Content-Type": "application/json",
            "Authorization": globalToken
        },
        body: JSON.stringify({ cid, name })
    }).then(res => res.json());
}

export const courtsData = {
    fetchClubCourts,
    fetchCourtById,
    createCourt,
};