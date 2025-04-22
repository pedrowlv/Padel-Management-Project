import { clubsData } from "../data/clubsData.js";
import { clubViews } from "../views/clubsViews.js";
import { limit } from "../utils/config.js";

async function getClubs(mainContent) {
    try {
        const clubs = await clubsData.fetchClubs(limit, clubsData.state.skip);
        clubViews.viewClubs(clubs, mainContent);
    } catch (error) {
        console.error("Erro ao buscar clubes:", error);
    }
}

async function getClubById(mainContent, params) {
    try {
        const club = await clubsData.fetchClubById(params.cid);
        clubViews.viewClubById(club, mainContent);
    } catch (error) {
        console.error("Erro ao buscar clube:", error);
    }
}

export const clubhandler =  {
    getClubs,
    getClubById
};

