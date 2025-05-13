import {homeViews} from "../views/homeViews.js";
import {errorViews} from "../views/errorViews.js";

function getHome(mainContent){
    try{
        homeViews.viewHome(mainContent)
    } catch(error) {
        console.error("Error fetching home:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const homeHandler = {
    getHome
}