import { clubsData } from "../data/clubsData.js";
import { clubViews } from "../views/clubsViews.js";
import { limit } from "../utils/config.js";
import {errorViews} from "../views/errorViews.js";

async function getClubs(mainContent) {
    try {
        const clubs = await clubsData.fetchClubs(limit, clubsData.state.skip);
        clubViews.viewClubs(clubs, mainContent);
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

async function getClubsByName(mainContent, params) {
    try {
        const clubs = await clubsData.fetchClubsByName(params.name, limit, clubsData.state.skip);
        clubViews.viewClubsByName(clubs, mainContent, params.name);
    } catch (error) {
        console.error("Erro ao buscar clubes:", error);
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

