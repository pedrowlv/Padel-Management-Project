import { ul, li, div, h1, a, button } from "../html/DLS.js";
import { clubsData } from "../data/clubsData.js";
import { limit } from "../utils/config.js";
import {clubhandler} from "../handlers/clubsHandler.js";

function viewClubs(clubs, mainContent) {
    console.log("this was called")
    const clubElements = clubs.map(club => {
        const clubLink = a({className: 'btn btn-link'}, club.cid);
        clubLink.href = `#clubs/${club.cid}`;
        return li(
            {className: 'list-group-item d-flex justify-content-between align-items-center'},
            'Club ID: ', clubLink
        );
    });

    const next = button({className: 'btn btn-primary mt-3'}, "Next");
    next.addEventListener('click', () => {
        clubsData.state.skip += limit;
        clubhandler.getClubs(mainContent)
    });

    const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
    previous.addEventListener('click', () => {
        clubsData.state.skip -= limit;
        clubhandler.getClubs(mainContent)
    });

    const clubsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3 text-primary'}, "Clubs"),
        ul({className: 'list-group shadow-sm'}, ...clubElements),
        previous,
        next
    );
    mainContent.replaceChildren(clubsContainer);
}

function viewClubById(club, mainContent) {
    const ownerLink = a({className: 'btn btn-link'}, club.owner.uid);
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