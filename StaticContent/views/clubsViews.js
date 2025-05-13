import {ul, li, div, h1, a, button, img, input} from "../html/DLS.js";
import { clubsData } from "../data/clubsData.js";
import { limit } from "../utils/config.js";
import { clubhandler } from "../handlers/clubsHandler.js";

function viewClubs(clubs, mainContent) {
    const clubElements = clubs.list.map(club => {
        return div(
            { className: 'col-md-4 mb-4 d-flex' },
            div(
                { className: 'card shadow flex-fill rounded', style: 'min-width: 250px; min-height: 350px;' },
                div(
                    { className: 'card-header text-white text-center', style: 'background-color: #c9f6b0;' },
                    h1({ className: 'card-title display-6 mb-0' }, club.name)
                ),
                div(
                    { className: 'card-body d-flex flex-column justify-content-center text-center p-3' },
                    div(
                        { className: 'my-3' },
                        img({ src: 'https://img.freepik.com/free-vector/padel-court-artificial-grass_24911-115966.jpg', alt: `${club.name} image`, className: 'img-fluid rounded' })
                    ),
                    div(
                        { className: 'mt-auto' },
                        a({ className: 'btn btn-link', href: `#clubs/${club.cid}` }, "View Club")
                    )
                )
            )
        );
    });

    const next = button({ className: 'btn btn-primary mt-3 w-100' }, "Next");
    next.addEventListener('click', () => {
        if (clubs.next) {
            clubsData.state.skip += limit;
            clubhandler.getClubs(mainContent);
        }
    });

    const previous = button({ className: 'btn btn-primary mt-3 w-100' }, "Previous");
    previous.addEventListener('click', () => {
        if (clubs.previous) {
            clubsData.state.skip -= limit;
            clubhandler.getClubs(mainContent);
        }
    });

    mainContent.replaceChildren(
        div(
            { className: 'container mt-4' },
            h1({ className: 'mb-3 text-primary' }, "Clubs"),
            div({ className: 'row justify-content-center' }, ...clubElements),
            div(
                { className: 'd-flex justify-content-center align-items-center mt-3' },
                div({ className: 'd-flex justify-content-center mx-2', style: 'width: 200px;' }, previous),
                div({ className: 'd-flex justify-content-center mx-2', style: 'width: 200px;' }, next)
            )
        )
    );
}

function viewClubById(club, mainContent) {
    mainContent.replaceChildren(
        div(
            { className: 'container mt-4' },
            h1({ className: 'mb-4 text-primary' }, "Club Details"),
            div(
                { className: 'card shadow' },
                div(
                    { className: 'card-header bg-primary text-white' },
                    h1({ className: 'h3 mb-0' }, club.name)
                ),
                div(
                    { className: 'card-body' },
                    ul(
                        { className: 'list-group list-group-flush' },
                        li({ className: 'list-group-item' }, 'Club ID: ', club.cid),
                        li({ className: 'list-group-item' }, 'Owner: ',
                            a({ className: 'btn btn-link', href: `#users/${club.owner.uid}` }, club.owner.name)
                        )
                    )
                )
            ),
            div(
                { className: 'd-flex' },
                a({ className: 'btn btn-primary mt-3 me-2', href: `#clubs` }, "Back to Clubs"),
                a({ className: 'btn btn-secondary mt-3', href: `#clubs/${club.cid}/courts` }, "View Courts")
            )
        )
    );
}

function viewClubsByName(clubs, mainContent) {
    const title = h1({ className: 'mb-3 text-primary' }, "Buscar Clubes");

    const searchInput = input({
        type: "text",
        className: "form-control my-3",
        placeholder: "Digite o nome do clube para buscar...",
        value: clubs && clubs.searchTerm ? clubs.searchTerm : ""
    });

    const resultsDiv = div({ className: "row justify-content-center" });

    if (clubs) {
        const clubElements = clubs.list.map(club => {
            return div(
                { className: 'col-md-4 mb-4 d-flex' },
                div(
                    { className: 'card shadow flex-fill rounded', style: 'min-width: 250px; min-height: 350px;' },
                    div(
                        { className: 'card-header text-white text-center', style: 'background-color: #c9f6b0;' },
                        h1({ className: 'card-title display-6 mb-0' }, club.name)
                    ),
                    div(
                        { className: 'card-body d-flex flex-column justify-content-center text-center p-3' },
                        div(
                            { className: 'my-3' },
                            img({ src: 'https://img.freepik.com/free-vector/padel-court-artificial-grass_24911-115966.jpg', alt: `${club.name} image`, className: 'img-fluid rounded' })
                        ),
                        div(
                            { className: 'mt-auto' },
                            a({ className: 'btn btn-link', href: `#clubs/${club.cid}` }, "Ver Clube")
                        )
                    )
                )
            );
        });

        resultsDiv.replaceChildren(...clubElements);
    } else {
        resultsDiv.replaceChildren(div({ className: "alert alert-info" }, "Nenhum clube encontrado"));
    }

    searchInput.addEventListener('keydown', e => {
        if (e.key !== 'Enter') return;
        const term = searchInput.value.trim();
        if (term) {
            clubhandler.getClubsByName(mainContent, { name: term });
        } else {
            resultsDiv.replaceChildren();
        }
    });

    mainContent.replaceChildren(
        div(
            { className: "container mt-4" },
            title,
            div({ className: "mb-3" }, searchInput),
            resultsDiv
        )
    );
}

export const clubViews = {
    viewClubs,
    viewClubById,
    viewClubsByName
};