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

function fetchCreateRental(crid, cid, date, startTime, endTime, token) {
    return fetch(API_BASE_URL + `rentals`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '8a96586e-c389-4712-a854-8263fdd920f5'
        },
        body: JSON.stringify({ crid, cid, date, startTime, endTime })
    }).then(res => res.json());
}

function fetchDeleteRental(rid) {
    return fetch(API_BASE_URL + `rentals/${rid}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '8a96586e-c389-4712-a854-8263fdd920f5'
        }
    }).then(res => res.json());
}

function fetchUpdateRental(rid, newDate, newStartTime, newEndTime) {
    return fetch(API_BASE_URL + "rentals/" + rid, {
        method: "PUT",
        headers: {
            "Authorization": '8a96586e-c389-4712-a854-8263fdd920f5',
            "Accept": "application/json",
            "Content-Type": "application/json",
        },
        body: JSON.stringify({ newDate: newDate, newStartTime: newStartTime, newEndTime: newEndTime })
    }).then(res => res.json());
}

export const rentalsData = {
    fetchCourtRentals,
    fetchRentalDetails,
    fetchUserRentals,
    fetchAvailableHours,
    fetchCourtRentalsByDate,
    fetchCreateRental,
    fetchDeleteRental,
    fetchUpdateRental,
    state
};