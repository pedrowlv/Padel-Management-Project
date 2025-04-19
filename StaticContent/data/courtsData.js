import { API_BASE_URL } from "../utils/config.js";

function fetchClubCourts(clubId) {
    return fetch(`${API_BASE_URL}courts?cid=${clubId}`)
        .then(res => res.json());
}

function fetchCourtById(courtId) {
    return fetch(API_BASE_URL + "courts/" + courtId)
        .then(res => res.json());
}

export const courtsData = {
    fetchClubCourts,
    fetchCourtById
};