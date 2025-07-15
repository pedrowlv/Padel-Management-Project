//export const API_BASE_URL = "http://localhost:8080/"

export const API_BASE_URL = window.location.hostname === "localhost" ? "http://localhost:8080/" : "https://padelapp-ensy.onrender.com/";

export const limit = 2;

export let globalToken = null

export function setGlobalToken(token) {
    globalToken = token;
}