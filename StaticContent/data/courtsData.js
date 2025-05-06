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

export const courtsData = {
    fetchClubCourts,
    fetchCourtById,
    state
};