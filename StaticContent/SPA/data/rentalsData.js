import {API_BASE_URL, limit} from "../utils/config.js";


function fetchCourtRentals(cid, crid, limit, skip) {
    return fetch(`${API_BASE_URL}rentals/courts/${crid}/clubs/${cid}?limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchRentalDetails(rid) {
    return fetch(API_BASE_URL + "rentals/" + rid)
        .then(res => res.json());
}

function fetchUserRentals(uid, limit, skip) {
    return fetch(`${API_BASE_URL}rentals/users/${uid}?limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchAvailableHours(crid, cid, date) {
    return fetch(`${API_BASE_URL}rentals/courts/?date=${date}&crid=${crid}&cid=${cid}`)
        .then(res => res.json());
}

function fetchCourtRentalsByDate(crid, cid, date, limit, skip) {
    return fetch(`${API_BASE_URL}rentals/courts/${crid}/clubs/${cid}?date=${date}&limit=${limit}&skip=${skip}`)
        .then(res => res.json());
}

function fetchCreateRental(crid, cid, date, startTime, endTime, token) {
    return fetch(API_BASE_URL + `rentals`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '61c54435-fecc-4d29-8463-48bd1f94408a'
        },
        body: JSON.stringify({ crid, cid, date, startTime, endTime })
    }).then(res => res.json());
}

function fetchDeleteRental(rid) {
    return fetch(API_BASE_URL + `rentals/${rid}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            "Authorization": '61c54435-fecc-4d29-8463-48bd1f94408a'
        }
    }).then(res => res.json());
}

function fetchUpdateRental(rid, newDate, newStartTime, newEndTime) {
    return fetch(API_BASE_URL + "rentals/" + rid, {
        method: "PUT",
        headers: {
            "Authorization": '61c54435-fecc-4d29-8463-48bd1f94408a',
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
};