import {h1, ul, li, div, a, button, h4, form, label, input, img} from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";


function viewCourtRentals(rentals, mainContent, crid, cid, limit, skip) {

    const backToCourt = a({className: 'btn btn-secondary mt-3'}, "Back to Court");
    backToCourt.href = `#courts/${crid}`;

    if (rentals.list.length > 0) {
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
                const newSkip = skip + limit;
                window.location.href = `#rentals/courts/${crid}/clubs/${cid}?skip=${newSkip}&limit=${limit}`;
            }
        });

        const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
        previous.addEventListener('click', () => {
            if (rentals.previous) {
                const newSkip = skip - limit;
                window.location.href = `#rentals/courts/${crid}/clubs/${cid}?skip=${newSkip}&limit=${limit}`;
            }
        });

        const rentalsContainer = div(
            {className: 'container mt-4'},
            h1({className: 'mb-3'}, "Rentals"),
            ul({className: 'list-group'}, ...rentalElements),
            div({className: 'd-flex justify-content-between mt-3'}, previous, backToCourt, next)
        );
        mainContent.replaceChildren(rentalsContainer);
    } else {
        const nothingFoundView = helpers.createNothingFoundView(
            "No rentals found",
            [backToCourt]
        );

        mainContent.replaceChildren(nothingFoundView);
    }
}

function viewRentalDetails(rental, mainContent) {
    const userLink = a({className: 'btn btn-link'}, rental.uid);
    userLink.href = `#users/${rental.uid}`;

    const courtLink = a({className: 'btn btn-link'}, rental.court);
    courtLink.href = `#courts/${rental.court}`;

    const editIcon = button({className: 'btn btn-warning btn-sm me-2'},
        img({
            src: 'https://www.freeiconspng.com/thumbs/edit-icon-png/edit-new-icon-22.png',
            alt: 'Edit',
            width: 20,
            height: 20
        })
    );
    const deleteIcon = button({className: 'btn btn-danger btn-sm'},
        img({
            src: 'https://cdn-icons-png.freepik.com/512/1345/1345874.png',
            alt: 'Delete',
            width: 20,
            height: 20
        })
    );

    const dateInput = input({
        type: 'date',
        className: 'form-control mb-2',
        value: rental.date,
        required: true
    });

    const startTimeInput = input({
        type: 'number',
        className: 'form-control mb-2',
        min: '0',
        max: '23',
        value: rental.duration.first,
        placeholder: 'Start Time (0-23)',
        required: true
    });

    const endTimeInput = input({
        type: 'number',
        className: 'form-control mb-2',
        min: '0',
        max: '23',
        value: rental.duration.second,
        placeholder: 'Ending Time (0-23)',
        required: true
    });

    const submitBtn = button({type: 'submit', className: 'btn btn-primary'}, "Salvar");
    const cancelBtn = button({type: 'button', className: 'btn btn-secondary ms-2'}, "Cancelar");

    const editForm = form(
        {className: 'mt-3'},
        div({className: 'mb-2'}, label({className: 'form-label'}, "Data:"), dateInput),
        div({className: 'mb-2'}, label({className: 'form-label'}, "Hora de início:"), startTimeInput),
        div({className: 'mb-2'}, label({className: 'form-label'}, "Hora de término:"), endTimeInput),
        div({className: 'd-flex'}, submitBtn, cancelBtn)
    );

    const editFormContainer = div(
        {className: 'card p-3 mt-3', style: 'display: none;'},
        h4({}, "Edit Rental"),
        editForm
    );

    editIcon.addEventListener('click', () => {
        editFormContainer.style.display = editFormContainer.style.display === 'none' ? 'block' : 'none';
    });

    cancelBtn.addEventListener('click', () => {
        editFormContainer.style.display = 'none';
    });

    deleteIcon.addEventListener('click', () => {
            window.location.hash = `#rentals/delete/${rental.rid}`;
    });

    editForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const date = dateInput.value;
        const startTime = parseInt(startTimeInput.value);
        const endTime = parseInt(endTimeInput.value);

        window.location.hash = `#rentals/update/${rental.rid}/${date}/${startTime}/${endTime}`;
    });

    const backButton = a({className: 'btn btn-secondary mt-3 me-2'}, "Back to Rentals");
    backButton.href = `#rentals/users/${rental.uid}`;

    const backToUser = a({className: 'btn btn-secondary mt-3'}, "Back to User");
    backToUser.href = `#users/${rental.uid}`;

    const rentalContainer = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3 text-primary'}, "Rental Details"),
        div(
            {className: 'card shadow'},
            div({className: 'card-header bg-primary text-white d-flex justify-content-between align-items-center'},
                h1({className: 'h3 mb-0'}, `Rental #${rental.rid}`),
                div({className: 'd-flex'}, editIcon, deleteIcon)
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
        editFormContainer,
        div({className: 'd-flex mt-3'}, backButton, backToUser)
    );
    mainContent.replaceChildren(rentalContainer);
}

function viewUserRentals(rentals, mainContent, uid, limit, skip) {
    if (rentals.list.length > 0) {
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
                const newSkip = skip + limit;
                window.location.href = `#rentals/users/${uid}?skip=${newSkip}&limit=${limit}`;
            }
        });

        const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
        previous.addEventListener('click', () => {
            if (rentals.previous) {
                const newSkip = skip - limit;
                window.location.href = `#rentals/users/${uid}?skip=${newSkip}&limit=${limit}`;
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
    } else {
        const backToUser = a({className: 'btn btn-primary mt-3 me-2'}, "Back to User");
        backToUser.href = `#users/${uid}`;

        const nothingFoundView = helpers.createNothingFoundView(
            "No clubs were found",
            [backToUser]
        );
        mainContent.replaceChildren(nothingFoundView);
    }
}

function viewAvailableHours(availableHours, mainContent, crid, cid, date) {
    const backToCourt = a({className: 'btn btn-secondary mt-3'}, "Voltar ao Court");
    backToCourt.href = `#courts/${crid}`;

    availableHours.sort((a, b) => a - b);

    const findContinuousRanges = (hours) => {
        const ranges = [];
        if (hours.length === 0) return ranges;

        let start = hours[0];
        let end = hours[0];

        for (let i = 1; i < hours.length; i++) {
            if (hours[i] === end + 1) {
                end = hours[i];
            } else {
                ranges.push({ start, end: end + 1 });
                start = hours[i];
                end = hours[i];
            }
        }
        ranges.push({ start, end: end + 1 });
        return ranges;
    };

    const ranges = findContinuousRanges(availableHours);

    const rangeItems = ranges.map(range => {
        const rangeText = `${range.start}:00 - ${range.end}:00`;
        const hoursCount = range.end - range.start;

        return div(
            {className: 'card mb-2 shadow-sm'},
            div(
                {className: 'card-body py-2'},
                div(
                    {className: 'd-flex justify-content-between align-items-center'},
                    div(
                        {},
                        h4({className: 'mb-1'}, rangeText),
                        div({className: 'text-muted small'}, `${hoursCount} ${hoursCount > 1 ? 'horas' : 'hora'} consecutiva${hoursCount > 1 ? 's' : ''}`)
                    )
                )
            )
        );
    });

    const availableContainer = div(
        {className: 'container mt-4'},
        div(
            {className: 'd-flex justify-content-between align-items-center mb-3'},
            h1({className: 'mb-0'}, "Available Hours"),
            backToCourt
        ),
        ...rangeItems,
        div({className: 'text-center mt-3'}, backToCourt)
    );

    mainContent.replaceChildren(availableContainer);
}

export const rentalViews = {
    viewCourtRentals,
    viewRentalDetails,
    viewUserRentals,
    viewAvailableHours
};