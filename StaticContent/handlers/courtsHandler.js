import {courtsData} from "../data/courtsData.js";
import {courtViews} from "../views/courtsViews.js";

async function getClubCourts(mainContent, params){
    try{
        const clubId = params.cid;
        const courts = await courtsData.fetchClubCourts(params.cid);
        courtViews.viewClubCourts(courts, mainContent, clubId);
    } catch(error) {
        console.error("Error fetching courts:", error);
    }
}

async function getCourtDetails(mainContent, params){
    try{
        const court = await courtsData.fetchCourtById(params.crid);
        courtViews.viewCourtDetails(court, mainContent);
    } catch(error){
        console.error("Error fetching court:", error);
    }
}

export const courtsHandler = {
    getClubCourts,
    getCourtDetails
}