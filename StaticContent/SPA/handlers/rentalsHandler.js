import {rentalViews as rentalsViews} from "../views/rentalsViews.js";
import {rentalsData} from "../data/rentalsData.js";
import {limit} from "../utils/config.js";
import {errorViews} from "../views/errorViews.js";
import {homeViews} from "../views/homeViews.js";


async function getCourtRentals(mainContent, params){
    try{
        const rentals = await rentalsData.fetchCourtRentals(params.cid, params.crid, limit, rentalsData.state.skip);
        rentalsViews.viewCourtRentals(rentals, mainContent, params.crid, params.cid);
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

async function getUserRentals(mainContent, params){
    try{
        const rentals = await rentalsData.fetchUserRentals(params.uid, limit, rentalsData.state.skip);
        rentalsViews.viewUserRentals(rentals, mainContent, params.uid);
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

async function getRentalsByDate(mainContent, params){
    try{
        const rentals = await rentalsData.fetchCourtRentalsByDate(params.cid, params.crid, params.date, limit, rentalsData.state.skip);
        rentalsViews.viewCourtRentals(rentals, mainContent, params.crid, params.cid);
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