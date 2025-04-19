import router from "./router.js";
import {clubhandler} from "../handlers/clubsHandler.js";
import {userHandler} from "../handlers/usesrHandler.js";
import {courtsHandler} from "../handlers/courtsHandler.js";
import {rentalsHandler} from "../handlers/rentalsHandler.js";
import {homeHandler} from "../handlers/homeHandler.js";


window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){
    router.addRouteHandler("home", homeHandler.getHome)
    router.addRouteHandler("clubs", clubhandler.getClubs)
    router.addRouteHandler("clubs/{cid}", clubhandler.getClubById)
    router.addRouteHandler("clubs/{cid}/courts", courtsHandler.getClubCourts)
    router.addRouteHandler("users/{uid}", userHandler.getUser)
    router.addRouteHandler("courts/{crid}", courtsHandler.getCourtDetails)
    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}", rentalsHandler.getCourtRentals)
    router.addRouteHandler("rentals/{rid}", rentalsHandler.getRentalDetails)
    router.addRouteHandler("rentals/users/{uid}", rentalsHandler.getUserRentals)

    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")

    hashChangeHandler()
}

function hashChangeHandler(){

    const mainContent = document.getElementById("mainContent")
    const path =  window.location.hash.replace("#", "")

    const handler = router.getRouteHandler(path)
    handler(mainContent)
}