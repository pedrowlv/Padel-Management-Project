import {courtsData} from "../data/courtsData.js";
import {courtViews} from "../views/courtsViews.js";
import {limit} from "../utils/config.js";
import {errorViews} from "../views/errorViews.js";


async function getClubCourts(mainContent, params, queryParams){
    try{
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;

        const clubId = params.cid;
        const courts = await courtsData.fetchClubCourts(params.cid, limitValue, skipValue);
        courtViews.viewClubCourts(courts, mainContent, clubId, limitValue, skipValue);
    } catch(error) {
        console.error("Error fetching courts:", error);
        errorViews.viewError(mainContent, error.message)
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

async function createCourt(mainContent, params){
    try{
        const created = await courtsData.createCourt(params.cid, params.name);
        courtViews.viewCourtDetails(created, mainContent);
    } catch(error){
        console.error("Error creating court:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const courtsHandler = {
    getClubCourts,
    getCourtDetails,
    createCourt
}