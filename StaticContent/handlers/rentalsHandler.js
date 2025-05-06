import {rentalViews as rentalsViews} from "../views/rentalsViews.js";
import {rentalsData} from "../data/rentalsData.js";
import {limit} from "../utils/config.js";


async function getCourtRentals(mainContent, params){
    try{
        const rentals = await rentalsData.fetchCourtRentals(params.cid, params.crid, limit, rentalsData.state.skip);
        rentalsViews.viewCourtRentals(rentals, mainContent, params.crid, params.cid);
    } catch(error){
        console.error("Error fetching rentals:", error);
    }
}

async function getRentalDetails(mainContent, params){
    try{
        const rental = await rentalsData.fetchRentalDetails(params.rid);
        rentalsViews.viewRentalDetails(rental, mainContent);
    } catch(error){
        console.error("Error fetching rental details:", error);
    }
}

async function getUserRentals(mainContent, params){
    try{
        const rentals = await rentalsData.fetchUserRentals(params.uid, limit, rentalsData.state.skip);
        rentalsViews.viewUserRentals(rentals, mainContent, params.uid);
    } catch(error){
        console.error("Error fetching user rentals:", error);
    }
}

export const rentalsHandler = {
    getCourtRentals,
    getRentalDetails,
    getUserRentals
}