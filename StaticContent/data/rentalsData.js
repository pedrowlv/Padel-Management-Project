import { API_BASE_URL } from "../utils/config.js";

function fetchCourtRentals(cid, crid) {
    return fetch(`${API_BASE_URL}rentals/courts/${crid}/clubs/${cid}`)
        .then(res => res.json());
}

function fetchRentalDetails(rid) {
    return fetch(API_BASE_URL + "rentals/" + rid)
        .then(res => res.json());
}

function fetchUserRentals(uid) {
    return fetch(`${API_BASE_URL}rentals/users/${uid}`)
        .then(res => res.json());
}

export const rentalsData = {
    fetchCourtRentals,
    fetchRentalDetails,
    fetchUserRentals
};