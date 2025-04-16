import router from "./router.js";
import handlers from "./handlers.js";

window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){
    router.addRouteHandler("home", handlers.getHome)
    router.addRouteHandler("clubs", handlers.getClubs)
    router.addRouteHandler("clubs/{cid}", handlers.getClubById)
    router.addRouteHandler("clubs/{cid}/courts", handlers.getClubCourts)
    router.addRouteHandler("users/{uid}", handlers.getClubOwner)
    router.addRouteHandler("courts/{crid}", handlers.getCourtById)
    router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}", handlers.getCourtRentals)
    router.addRouteHandler("rentals/{rid}", handlers.getRentalDetails)
    router.addRouteHandler("rentals/users/{uid}", handlers.getUserRentals)

    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")

    hashChangeHandler()
}

function hashChangeHandler(){

    const mainContent = document.getElementById("mainContent")
    const path =  window.location.hash.replace("#", "")

    const handler = router.getRouteHandler(path)
    handler(mainContent)
}