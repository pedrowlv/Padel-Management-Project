import { h1, ul, li, div, a, button } from "../html/DLS.js";
import { rentalsData } from "../data/rentalsData.js";
import { limit } from "../utils/config.js";
import { rentalsHandler } from "../handlers/rentalsHandler.js";


function viewCourtRentals(rentals, mainContent, crid, cid) {
    const rentalElements = rentals.list.map(rental => {
        const rentalLink = a({className: 'btn btn-link'}, rental.rid);
        rentalLink.href = `#rentals/${rental.rid}`;
        return li(
            {className: 'list-group-item'},
            div({}, 'Rental ID: ', rentalLink)
        );
    });

    const next = button({className: 'btn btn-primary mt-3'}, "Next");
    next.addEventListener('click', () => {
        if (rentals.next) {
            rentalsData.state.skip += limit;
            rentalsHandler.getCourtRentals(mainContent, { crid, cid });
        }
    });

    const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
    previous.addEventListener('click', () => {
        if (rentals.previous) {
            rentalsData.state.skip -= limit;
            rentalsHandler.getCourtRentals(mainContent, { crid, cid });
        }
    });

    const backToCourt = a({className: 'btn btn-secondary mt-3'}, "Back to Court");
    backToCourt.href = `#courts/${crid}`;

    const rentalsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "Rentals"),
        ul({className: 'list-group'}, ...rentalElements),
        div({className: 'd-flex justify-content-between mt-3'}, previous, backToCourt, next)
    );
    mainContent.replaceChildren(rentalsContainer);
}

function viewRentalDetails(rental, mainContent) {
    const userLink = a({className: 'btn btn-link'}, rental.uid);
    userLink.href = `#users/${rental.uid}`;

    const courtLink = a({className: 'btn btn-link'}, rental.court);
    courtLink.href = `#courts/${rental.court}`;

    const backButton = a({className: 'btn btn-secondary mt-3'}, "Back to Rentals");
    backButton.href = `#rentals/users/${rental.uid}`;

    const backToUser = a({className: 'btn btn-secondary mt-3'}, "Back to User");
    backToUser.href = `#users/${rental.uid}`;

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
        backButton,
        backToUser
    );
    mainContent.replaceChildren(rentalContainer);
}

function viewUserRentals(rentals, mainContent, uid) {
    const rentalElements = rentals.list.map(rental => {
        const rentalLink = a({className: 'btn btn-link'}, rental.rid);
        rentalLink.href = `#rentals/${rental.rid}`;

        const courtLink = a({className: 'btn btn-link'}, rental.court);
        courtLink.href = `#courts/${rental.court}`;

        return li(
            {className: 'list-group-item'},
            div({className: 'fw-bold'}, 'Rental ID: ', rentalLink),
            div({className: 'mt-2'}, `Court: `, courtLink),
            div({}, `Date: ${rental.date}`),
            div({}, "Starting Time: ", rental.duration.first),
            div({}, "End Time: ", rental.duration.second)
        );
    });

    const next = button({className: 'btn btn-primary mt-3'}, "Next");
    next.addEventListener('click', () => {
        if (rentals.next) {
            rentalsData.state.skip += limit;
            rentalsHandler.getUserRentals(mainContent);
        }
    });

    const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
    previous.addEventListener('click', () => {
        if (rentals.previous) {
            rentalsData.state.skip -= limit;
            rentalsHandler.getUserRentals(mainContent);
        }
    });

    const backToUser = a({className: 'btn btn-secondary mt-3'}, "Back to User");
    backToUser.href = `#users/${uid}`;

    const rentalsContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "User Rentals"),
        ul({className: 'list-group'}, ...rentalElements),
        previous,
        next,
        backToUser
    );
    mainContent.replaceChildren(rentalsContainer);
}

function viewAvailableHours(availableHours, mainContent, crid, cid) {
    const availableElements = availableHours.map(hour => {
        return li(
            {className: 'list-group-item'},
            div({}, hour)
        );
    });

    const availableContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "Available Hours"),
        ul({className: 'list-group'}, ...availableElements)
    );
    mainContent.replaceChildren(availableContainer);
}

export const rentalViews = {
    viewCourtRentals,
    viewRentalDetails,
    viewUserRentals,
    viewAvailableHours
};