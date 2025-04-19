import { API_BASE_URL } from "../utils/config.js";

function fetchUserById(uid) {
    return fetch(API_BASE_URL + "users/" + uid)
        .then(res => res.json());
}

export const usersData = {
    fetchUserById
};