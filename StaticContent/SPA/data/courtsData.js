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
            "Authorization": '61c54435-fecc-4d29-8463-48bd1f94408a'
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