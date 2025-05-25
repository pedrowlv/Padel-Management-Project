import { clubsData } from "../data/clubsData.js";
import { clubViews } from "../views/clubsViews.js";
import { limit } from "../utils/config.js";
import {errorViews} from "../views/errorViews.js";

async function getClubs(mainContent, params, queryParams) {
    try {
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;

        const clubs = await clubsData.fetchClubs(limitValue, skipValue);
        clubViews.viewClubs(clubs, mainContent, limitValue, skipValue);
    } catch (error) {
        console.error("Erro ao buscar clubes:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getClubById(mainContent, params) {
    try {
        const club = await clubsData.fetchClubById(params.cid);
        clubViews.viewClubById(club, mainContent);
    } catch (error) {
        console.error("Erro ao buscar clube:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getClubsByName(mainContent, params, queryParams) { // 'params' será {} para a rota 'clubs/search/'
    try {
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;
        const clubName = queryParams?.name

        const clubs = await clubsData.fetchClubsByName(clubName, limitValue, skipValue);
        clubViews.viewClubsByName(clubs, mainContent, clubName, limitValue, skipValue);
    } catch (error) {
        console.error("Erro ao buscar clubes por nome:", error);
        errorViews.viewError(mainContent, error.message)
    }
}


async function createClub(mainContent, params) {
    try{
        const created = await clubsData.createClub(params.name);
        clubViews.viewClubById(created, mainContent);
    } catch (error) {
        console.error("Erro ao criar Clube:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const clubhandler =  {
    getClubs,
    getClubById,
    getClubsByName,
    createClub
};

