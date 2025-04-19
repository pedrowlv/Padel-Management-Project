import {homeViews} from "../views/homeViews.js";

function getHome(mainContent){
    try{
        homeViews.viewHome(mainContent)
    } catch(error) {
        console.error("Error fetching home:", error);
    }
}

export const homeHandler = {
    getHome
}