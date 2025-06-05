import router from "./router.js";
import {clubhandler} from "../handlers/clubsHandler.js";
import {userHandler} from "../handlers/usesrHandler.js";
import {courtsHandler} from "../handlers/courtsHandler.js";
import {rentalsHandler} from "../handlers/rentalsHandler.js";
import {homeHandler} from "../handlers/homeHandler.js";
import {loginHandler} from "../handlers/loginHandler.js";


window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){
    router.addRouteHandler("home", homeHandler.getHome)
    router.addRouteHandler("login", loginHandler.getLogin)
    router.addRouteHandler("afterlogin", loginHandler.afterLogin)
    router.addRouteHandler("signup", loginHandler.getSignUp)

    router.addRouteHandler("clubs/create/{name}", clubhandler.createClub)
    router.addRouteHandler("clubs", clubhandler.getClubs)
    router.addRouteHandler("clubs/{cid}", clubhandler.getClubById)
    router.addRouteHandler("clubs/{cid}/courts", courtsHandler.getClubCourts)
    router.addRouteHandler("clubs/search/", clubhandler.getClubsByName)

    router.addRouteHandler("users/create", userHandler.createUser)
    router.addRouteHandler("users/{uid}", userHandler.getUser)

    router.addRouteHandler("courts/{crid}", courtsHandler.getCourtDetails)
    router.addRouteHandler("courts/clubs/{cid}/create/{name}", courtsHandler.createCourt)

    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/create/{date}/{startTime}/{endTime}", rentalsHandler.createRental)
    router.addRouteHandler("rentals/update/{rid}/{date}/{startTime}/{endTime}", rentalsHandler.updateRental)
    router.addRouteHandler("rentals/delete/{rid}", rentalsHandler.deleteRental)
    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/date/{date}", rentalsHandler.getRentalsByDate)
    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/available/{date}", rentalsHandler.getAvailableHours)
    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}", rentalsHandler.getCourtRentals)
    router.addRouteHandler("rentals/users/{uid}", rentalsHandler.getUserRentals)
    router.addRouteHandler("rentals/{rid}", rentalsHandler.getRentalDetails)

    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")

    hashChangeHandler()
}

function hashChangeHandler(){
    const mainContent = document.getElementById("mainContent");
    const path = window.location.hash.replace("#", "");

    const [normalPath, query] = path.split("?");
    const queryParams = {};
    if (query) {
        query.split('&').forEach(param => {
            const [key, value] = param.split('=');
            queryParams[key] = decodeURIComponent(value);
        });
    }

    const routeInvoker = router.getRouteHandler(normalPath, queryParams);
    routeInvoker(mainContent);
}