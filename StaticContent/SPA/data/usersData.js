import { API_BASE_URL } from "../utils/config.js";

function fetchUserById(uid) {
    return fetch(API_BASE_URL + "users/" + uid)
        .then(res => res.json());
}

function createUser(name, email, password) {
    return fetch(API_BASE_URL + `users`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({ name, email, password })
    }).then(res => res.json());
}

function matchUser(name, password) {
    return fetch(API_BASE_URL + `users/?name=${name}&password=${password}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
        }
    }).then(res => res.json());
}

export const usersData = {
    fetchUserById,
    createUser,
    matchUser
};