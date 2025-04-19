import { h1, ul, li, div, a } from "../html/DLS.js";

function viewCourtRentals(rentals, mainContent) {
    const rentalElements = rentals.map(rental => {
        const rentalLink = a({className: 'btn btn-link'}, rental.rid);
        rentalLink.href = `#rentals/${rental.rid}`;
        return li(
            {className: 'list-group-item'},
            div({className: 'fw-bold'}, 'Rental ID: ', rentalLink),
            div({}, `Date: ${rental.date}`),
            div({}, "Starting Time: ", rental.duration.first),
            div({}, "End Time: ", rental.duration.second),
            div({}, `User: ${rental.user.uid}`),
            div({}, `Club: ${rental.court.crid}`)
        );
    });

    const rentalsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "Rentals"),
        ul({className: 'list-group'}, ...rentalElements)
    );
    mainContent.replaceChildren(rentalsContainer);
}

function viewRentalDetails(rental, mainContent) {
    const userLink = a({className: 'btn btn-link'}, rental.user.uid);
    userLink.href = `#users/${rental.user.uid}`;

    const courtLink = a({className: 'btn btn-link'}, rental.court.crid);
    courtLink.href = `#courts/${rental.court.crid}`;

    const backButton = a({className: 'btn btn-secondary mt-3'}, "Back to Rentals");
    backButton.href = `#rentals/users/${rental.user.uid}`;

    const rentalContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3 text-primary'}, "Rental Details"),
        div(
            {className: 'card shadow'},
            div({className: 'card-header bg-primary text-white'},
                h1({className: 'h3 mb-0'}, `Rental #${rental.rid}`)
            ),
            div(
                {className: 'card-body'},
                ul(
                    {className: 'list-group list-group-flush'},
                    li({className: 'list-group-item'}, 'User: ', userLink),
                    li({className: 'list-group-item'}, 'Court: ', courtLink),
                    li({className: 'list-group-item'}, `Date: ${rental.date}`),
                    li({className: 'list-group-item'}, "Starting Time: ", rental.duration.first),
                    li({className: 'list-group-item'}, "End Time: ", rental.duration.second)
                )
            )
        ),
        backButton
    );
    mainContent.replaceChildren(rentalContainer);
}

function viewUserRentals(rentals, mainContent) {
    const rentalElements = rentals.map(rental => {
        const rentalLink = a({className: 'btn btn-link'}, rental.rid);
        rentalLink.href = `#rentals/${rental.rid}`;

        const courtLink = a({className: 'btn btn-link'}, rental.court.crid);
        courtLink.href = `#courts/${rental.court.crid}`;

        return li(
            {className: 'list-group-item'},
            div({className: 'fw-bold'}, 'Rental ID: ', rentalLink),
            div({className: 'mt-2'}, `Court: `, courtLink),
            div({}, `Date: ${rental.date}`),
            div({}, "Starting Time: ", rental.duration.first),
            div({}, "End Time: ", rental.duration.second)
        );
    });

    const rentalsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "User Rentals"),
        ul({className: 'list-group'}, ...rentalElements)
    );
    mainContent.replaceChildren(rentalsContainer);
}

export const rentalViews = {
    viewCourtRentals,
    viewRentalDetails,
    viewUserRentals
};