import {div, h2} from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";


function viewError(mainContent, error) {
    helpers.checkLogin()

    const errorMessage = div(
        {className: 'container mt-4'},
        h2({className: 'text-danger'}, "Erro: ", error.message)
    )
    mainContent.replaceChildren(errorMessage);
}

export const errorViews = {
    viewError
}
