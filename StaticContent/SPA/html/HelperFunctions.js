import {div, h1, img} from "./DLS.js";

function createNothingFoundView(message, actionButtons = []) {
    return div(
        { className: 'container mt-3 text-center' },
        div(
            { className: 'card shadow p-3' },
            img({
                src: 'https://cdn-icons-png.flaticon.com/512/7486/7486754.png',
                alt: 'Nothing Found',
                className: 'img-fluid mx-auto mb-2',
                style: 'max-height: 120px; opacity: 0.7;'
            }),
            h1({ className: 'text-muted mb-2', style: 'font-size: 1.5rem;' }, "Nothing Found..."),
            div(
                { className: 'alert alert-light border mb-2 py-2' },
                message
            ),
            div(
                { className: 'd-flex justify-content-center gap-2' },
                ...actionButtons
            )
        )
    );
}

export const helpers = {
    createNothingFoundView
}