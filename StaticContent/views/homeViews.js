import {h1, div} from "../html/DLS.js";

function viewHome(mainContent) {
    const home = div(
        {className: 'container mt-4'},
        h1({className: 'display-4'}, "Home")
    )
    mainContent.replaceChildren(home);
}

export const homeViews = {
    viewHome
}