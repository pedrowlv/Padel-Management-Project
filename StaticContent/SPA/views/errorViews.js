import {div, h2, img, p} from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";

function viewError(mainContent) {
    helpers.checkLogin()

    const errorMessage = div(
        {className: 'container mt-5'},
        div(
            {className: 'text-center mb-4'},
            img({
                src: 'https://assets.dochipo.com/editor/illustrations/404-error/04bbcfda-9eb0-4547-a71f-a6255977433a.png',
                alt: 'Error icon',
                className: 'img-fluid',
                style: 'max-width: 300px;'
            })
        ),
        div(
            {className: 'text-center'},
            h2({className: 'text-danger mb-3'}, "Erro:"),
            div(
                {className: 'row justify-content-center'},
                div(
                    {className: 'col-md-6'},
                    p({className: 'alert alert-danger'}, "Look like something went wrong...")
                )
            )
        )
    );

    mainContent.replaceChildren(errorMessage);
}

export const errorViews = {
    viewError
}