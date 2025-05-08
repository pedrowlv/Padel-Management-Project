import { ul, li, div, h1, a, button, img } from "../html/DLS.js";
import { clubsData } from "../data/clubsData.js";
import { limit } from "../utils/config.js";
import {clubhandler} from "../handlers/clubsHandler.js";

function viewClubs(clubs, mainContent) {
    const clubElements = clubs.list.map(club => {
        const clubLink = a({className: 'btn btn-link'}, club.cid);
        clubLink.href = `#clubs/${club.cid}`;

        const imageUrl = 'https://img.freepik.com/free-vector/padel-court-artificial-grass_24911-115966.jpg';

        return div(
            {className: 'col-md-4 mb-4 d-flex'},
            div(
                {className: 'card shadow flex-fill rounded', style: 'min-width: 250px; min-height: 350px;'},
                div(
                    {className: 'card-header text-white text-center', style: 'background-color: #c9f6b0;'}, // Exemplo de verde
                    h1({className: 'card-title display-6 mb-0'}, club.name)
                ),
                div(
                    {className: 'card-body d-flex flex-column justify-content-center text-center p-3'},
                    div(
                        {className: 'my-3'},
                        img({src: imageUrl, alt: `${club.name} image`, className: 'img-fluid rounded'})
                    ),
                    div({className: 'mt-auto'}, 'Club ID: ', clubLink)
                )
            )
        );
    });

    // --- Restante do código para botões Next/Previous e container ---
    const next = button({className: 'btn btn-primary mt-3 w-100'}, "Next");
    next.addEventListener('click', () => {
        if (clubs.next) {
            clubsData.state.skip += limit;
            clubhandler.getClubs(mainContent);
        }
    });

    const previous = button({className: 'btn btn-primary mt-3 w-100'}, "Previous");
    previous.addEventListener('click', () => {
        if (clubs.previous) {
            clubsData.state.skip -= limit;
            clubhandler.getClubs(mainContent);
        }
    });

    const clubsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3 text-primary'}, "Clubs"), // O título principal ainda é azul
        div(
            {className: 'row justify-content-center'},
            ...clubElements
        ),
        div(
            {className: 'd-flex justify-content-center align-items-center mt-3'},
            div({className: 'd-flex justify-content-center mx-2', style: 'width: 200px;'}, previous),
            div({className: 'd-flex justify-content-center mx-2', style: 'width: 200px;'}, next)
        )
    );

    mainContent.replaceChildren(clubsContainer);
}

function viewClubById(club, mainContent) {
    const ownerLink = a({className: 'btn btn-link'}, club.owner.name);
    ownerLink.href = `#users/${club.owner.uid}`;

    const courtsLink = a({className: 'btn btn-secondary mt-3'}, "View Courts");
    courtsLink.href = `#clubs/${club.cid}/courts`;

    const backToClubsLink = a({className: 'btn btn-primary mt-3 me-2'}, "Back to Clubs");
    backToClubsLink.href = `#clubs`;

    const clubContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-4 text-primary'}, "Club Details"),
        div(
            {className: 'card shadow'},
            div(
                {className: 'card-header bg-primary text-white'},
                h1({className: 'h3 mb-0'}, club.name)
            ),
            div(
                {className: 'card-body'},
                ul(
                    {className: 'list-group list-group-flush'},
                    li({className: 'list-group-item'}, 'Club ID: ', club.cid),
                    li({className: 'list-group-item'}, 'Owner: ', ownerLink)
                )
            )
        ),
        div(
            {className: 'd-flex'},
            backToClubsLink,
            courtsLink
        )
    );
    mainContent.replaceChildren(clubContainer);
}

export const clubViews = {
    viewClubs,
    viewClubById
};