import {div, h1, img} from "./DLS.js";

function createNothingFoundView(message, actionButtons = []) {
    return div(
        { className: 'container mt-5 text-center' },
        div(
            { className: 'card shadow p-5' },
            img({
                src: 'https://cdn-icons-png.flaticon.com/512/7486/7486754.png',
                alt: 'Nada encontrado',
                className: 'img-fluid mx-auto mb-4',
                style: 'max-height: 180px; opacity: 0.7;'
            }),
            h1({ className: 'text-muted mb-4', style: 'font-size: 2rem;' }, "Nothing Found..."),
            div(
                { className: 'alert alert-light border mb-4' },
                message
            ),
            div(
                { className: 'd-flex justify-content-center gap-3' },
                ...actionButtons
            )
        )
    );
}

export const helpers = {
    createNothingFoundView
}