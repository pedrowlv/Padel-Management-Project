import { h1, ul, li, div, a } from "../html/DLS.js";

function viewClubCourts(courts, mainContent) {
    const courtElements = courts.map(court => {
        const courtLink = a({className: 'btn btn-link'}, court.crid);
        courtLink.href = `#courts/${court.crid}`;
        return li(
            {className: 'list-group-item d-flex justify-content-between align-items-center'},
            div({}, 'Court ID: ', courtLink),
            div({}, `Name: ${court.name}`)
        );
    });

    const courtsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "Courts"),
        ul({className: 'list-group'}, ...courtElements)
    );
    mainContent.replaceChildren(courtsContainer);
}

function viewCourtDetails(court, mainContent) {
    const clubLink = a({className: 'btn btn-link'}, court.club.cid);
    clubLink.href = `#clubs/${court.club.cid}`;

    const rentalsLink = a({className: 'btn btn-primary mt-3'}, "View Rentals");
    rentalsLink.href = `#rentals/courts/${court.crid}/clubs/${court.club.cid}`;

    const courtContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "Court Details"),
        div(
            {className: 'card'},
            div({className: 'card-header'}, h1({}, court.name)),
            div(
                {className: 'card-body'},
                ul(
                    {className: 'list-group'},
                    li({className: 'list-group-item'}, `Court ID: ${court.crid}`),
                    li({className: 'list-group-item'}, 'Club: ', clubLink)
                )
            )
        ),
        rentalsLink
    );
    mainContent.replaceChildren(courtContainer);
}

export const courtViews = {
    viewClubCourts,
    viewCourtDetails
};