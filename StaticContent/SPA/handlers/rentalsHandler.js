import {rentalViews as rentalsViews} from "../views/rentalsViews.js";
import {rentalsData} from "../data/rentalsData.js";
import {limit} from "../utils/config.js";
import {errorViews} from "../views/errorViews.js";
import {homeViews} from "../views/homeViews.js";


async function getCourtRentals(mainContent, params, queryParams){
    try{
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;

        const rentals = await rentalsData.fetchCourtRentals(params.cid, params.crid, limitValue, skipValue);
        rentalsViews.viewCourtRentals(rentals, mainContent, params.crid, params.cid, limitValue, skipValue);
    } catch(error){
        console.error("Error fetching rentals:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getRentalDetails(mainContent, params){
    try{
        const rental = await rentalsData.fetchRentalDetails(params.rid);
        rentalsViews.viewRentalDetails(rental, mainContent);
    } catch(error){
        console.error("Error fetching rental details:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getUserRentals(mainContent, params, queryParams){
    try{
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;

        const rentals = await rentalsData.fetchUserRentals(params.uid, limitValue, skipValue);
        rentalsViews.viewUserRentals(rentals, mainContent, params.uid, limitValue, skipValue);
    } catch(error){
        console.error("Error fetching user rentals:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getAvailableHours(mainContent, params){
    try{
        const availableHours = await rentalsData.fetchAvailableHours(params.crid, params.cid, params.date);
        rentalsViews.viewAvailableHours(availableHours, mainContent, params.crid, params.cid);
    } catch(error){
        console.error("Error fetching available hours:", error);
    }
}

async function getRentalsByDate(mainContent, params, queryParams){
    try{
        const skipValue = queryParams?.skip ? parseInt(queryParams.skip) : 0;
        const limitValue = queryParams?.limit ? parseInt(queryParams.limit) : limit;

        const rentals = await rentalsData.fetchCourtRentalsByDate(params.crid, params.cid, params.date, limitValue, skipValue);
        rentalsViews.viewCourtRentals(rentals, mainContent, params.crid, params.cid, limitValue, skipValue);
    } catch(error){
        console.error("Error fetching rentals by date:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function createRental(mainContent, params){
    try{
        const created = await rentalsData.fetchCreateRental(params.crid, params.cid, params.date, params.startTime, params.endTime, params.token);
        rentalsViews.viewRentalDetails(created, mainContent);
    } catch(error){
        console.error("Error creating rental:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function deleteRental(mainContent, params){
    try{
        await rentalsData.fetchDeleteRental(params.rid);
        homeViews.viewHome(mainContent)
    } catch(error){
        console.error("Error deleting rental:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function updateRental(mainContent, params){
    try{
        const updated = await rentalsData.fetchUpdateRental(params.rid, params.date, params.startTime, params.endTime);
        rentalsViews.viewRentalDetails(updated, mainContent);
    } catch(error){
        console.error("Error updating rental:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const rentalsHandler = {
    getCourtRentals,
    getRentalDetails,
    getUserRentals,
    getAvailableHours,
    getRentalsByDate,
    createRental,
    deleteRental,
    updateRental
}