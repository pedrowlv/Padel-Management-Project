import {API_BASE_URL, limit} from "../utils/config.js";

const state = {
    skip: 0
};

function fetchCourtRentals(cid, crid) {
    return fetch(`${API_BASE_URL}rentals/courts/${crid}/clubs/${cid}?limit=${limit}&skip=${state.skip}`)
        .then(res => res.json());
}

function fetchRentalDetails(rid) {
    return fetch(API_BASE_URL + "rentals/" + rid)
        .then(res => res.json());
}

function fetchUserRentals(uid) {
    return fetch(`${API_BASE_URL}rentals/users/${uid}?limit=${limit}&skip=${state.skip}`)
        .then(res => res.json());
}

function fetchAvailableHours(crid, cid, date) {
    return fetch(`${API_BASE_URL}rentals/courts/?date=${date}&crid=${crid}&cid=${cid}`)
        .then(res => res.json());
}

function fetchCourtRentalsByDate(crid, cid, date) {
    return fetch(`${API_BASE_URL}rentals/courts/${crid}/clubs/${cid}?date=${date}&limit=${limit}&skip=${state.skip}`)
        .then(res => res.json());
}

export const rentalsData = {
    fetchCourtRentals,
    fetchRentalDetails,
    fetchUserRentals,
    fetchAvailableHours,
    fetchCourtRentalsByDate,
    state
};