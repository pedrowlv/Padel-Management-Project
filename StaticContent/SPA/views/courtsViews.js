import {h1, ul, li, div, a, button, input, form} from "../html/DLS.js";
import { courtsData } from "../data/courtsData.js";
import { limit } from "../utils/config.js";
import { courtsHandler } from "../handlers/courtsHandler.js";
import {helpers} from "../html/HelperFunctions.js";

function viewClubCourts(courts, mainContent, cid, limit, skip) {

    const backToClubBtn = a({className: 'btn btn-success mt-3'}, "Back to Club");
    backToClubBtn.href = `#clubs/${cid}`;

    const createCourtBtn = button({className: 'btn btn-success mt-3'}, "Create Court");

    const nameInput = input({
        type: 'text',
        className: 'form-control mb-2',
        placeholder: 'Court Name',
        required: true
    });

    const submitBtn = button({type: 'submit', className: 'btn btn-primary'}, "Confirm");

    const createForm = form(
        {className: 'mt-3'},
        div({className: 'mb-2'}, nameInput),
        submitBtn
    );

    createForm.addEventListener('submit', e => {
        e.preventDefault();
        const name = nameInput.value.trim();
        if (!name) return alert("Insert Court Name");
        window.location.hash = `#courts/clubs/${cid}/create/${name}`;
    });

    const formContainer = div(
        {className: 'court-form-container card p-3 mt-3', style: 'display: none;'},
        createForm
    );

    createCourtBtn.addEventListener('click', () => {
        formContainer.style.display = formContainer.style.display === 'none' ? 'block' : 'none';
    });

    if (courts.list.length > 0) {
        const courtElements = courts.list.map(court => {
            const courtLink = a({className: 'btn btn-link'}, court.crid);
            courtLink.href = `#courts/${court.crid}`;
            return li(
                {className: 'list-group-item d-flex justify-content-between align-items-center'},
                div({}, 'Court ID: ', courtLink),
                div({}, `Name: ${court.name}`)
            );
        });

        const next = button({className: 'btn btn-primary mt-3'}, "Next");
        next.addEventListener('click', () => {
            if (courts.next) {
                const newSkip = skip + limit;
                window.location.href = `#clubs/${cid}/courts?skip=${newSkip}&limit=${limit}`;
            }
        });

        const previous = button({className: 'btn btn-primary mt-3'}, "Previous");
        previous.addEventListener('click', () => {
            if (courts.previous) {
                courtsData.state.skip -= limit;
                courtsHandler.getClubCourts(mainContent, {cid});
            }
        });

        const backToClubDetails = a({className: 'btn btn-secondary mt-3'}, "Back to Club Details");
        backToClubDetails.href = `#clubs/${cid}`;

        const courtsContainer = div(
            {className: 'container mt-4'},
            h1({className: 'mb-3'}, "Courts"),
            ul({className: 'list-group'}, ...courtElements),
            previous,
            next,
            backToClubDetails,
            createCourtBtn,
            formContainer
        );
        mainContent.replaceChildren(courtsContainer);
    } else {

        const nothingFoundView = helpers.createNothingFoundView(
            "No courts found associated to this club",
            [backToClubBtn, createCourtBtn]
        );

        mainContent.replaceChildren(
            div(
                {className: 'container mt-4'},
                nothingFoundView,
                formContainer
            )
        );
    }
}

function viewCourtDetails(court, mainContent) {
    let action = null;

    const clubLink = a({ className: 'btn btn-link' }, court.cid);
    clubLink.href = `#clubs/${court.cid}`;

    const viewHoursBtn = button({ className: 'btn btn-primary mt-3 mx-2' }, "View Available Hours");
    const viewRentalsBtn = button({ className: 'btn btn-secondary mt-3' }, "View Rentals By Date");
    const createRentalBtn = button({ className: 'btn btn-success mt-3 mx-2' }, "Create Rental");

    // Elementos para datePickerContainer
    const dateInputPicker = input({ type: 'date', className: 'form-control' });
    const confirmBtnPicker = button({ className: 'btn btn-success mt-2' }, "Confirm");

    // Elementos para createRentalContainer
    const dateInputRental = input({ type: 'date', className: 'form-control' });
    const startTimeInput = input({
        type: 'number',
        className: 'form-control mb-2',
        min: '0',
        max: '23',
        placeholder: 'Start Time (0-23)'
    });
    const endTimeInput = input({
        type: 'number',
        className: 'form-control mb-2',
        min: '0',
        max: '23',
        placeholder: 'End Time (0-23)'
    });
    const confirmBtnRental = button({ className: 'btn btn-success mt-2' }, "Confirm");

    const datePickerContainer = div(
        { className: 'mt-3', style: 'display: none;' },
        div({ className: 'input-group mb-3' },
            div({ className: 'input-group-prepend' },
                div({ className: 'input-group-text' }, "Data:")
            ),
            dateInputPicker
        ),
        confirmBtnPicker
    );

    const createRentalContainer = div(
        { className: 'mt-3', style: 'display: none;' },
        div({ className: 'card p-3' },
            h1({ className: 'h4 mb-3' }, "Create New Rental"),
            div({ className: 'mb-2' },
                div({}, "Date:"),
                dateInputRental
            ),
            div({ className: 'mb-2' },
                div({}, "Start Time:"),
                startTimeInput
            ),
            div({ className: 'mb-2' },
                div({}, "End Time:"),
                endTimeInput
            ),
            confirmBtnRental
        )
    );

    const allRentalsBtn = button({ className: 'btn btn-info mt-3' }, "View All Rentals");
    allRentalsBtn.addEventListener('click', () => {
        window.location.hash = `#rentals/courts/${court.crid}/clubs/${court.cid}`;
    });

    viewHoursBtn.addEventListener('click', () => {
        action = 'available';
        datePickerContainer.style.display = 'block';
        createRentalContainer.style.display = 'none';
    });

    viewRentalsBtn.addEventListener('click', () => {
        action = 'rentals';
        datePickerContainer.style.display = 'block';
        createRentalContainer.style.display = 'none';
    });

    createRentalBtn.addEventListener('click', () => {
        action = 'create';
        createRentalContainer.style.display = 'block';
        datePickerContainer.style.display = 'none';
    });

    confirmBtnPicker.addEventListener('click', () => {
        const selectedDate = dateInputPicker.value;
        if (!selectedDate) return alert("Select a date");

        const { crid, cid } = court;

        if (action === 'available') {
            window.location.hash = `#rentals/courts/${crid}/clubs/${cid}/available/${selectedDate}`;
        } else if (action === 'rentals') {
            window.location.hash = `#rentals/courts/${crid}/clubs/${cid}/date/${selectedDate}`;
        }
    });

    confirmBtnRental.addEventListener('click', () => {
        const selectedDate = dateInputRental.value;
        if (!selectedDate) return alert("Select a date");

        const startTime = parseInt(startTimeInput.value);
        const endTime = parseInt(endTimeInput.value);

        if (isNaN(startTime) || isNaN(endTime) || startTime >= endTime) {
            return alert("Please enter valid start and end times");
        }

        const { crid, cid } = court;
        window.location.hash = `#rentals/courts/${crid}/clubs/${cid}/create/${selectedDate}/${startTime}/${endTime}`;
    });

    const courtContainer = div(
        { className: 'container mt-4' },
        h1({ className: 'mb-3' }, "Court Details"),
        div(
            { className: 'card' },
            div({ className: 'card-header' }, h1({}, court.name)),
            div(
                { className: 'card-body' },
                ul(
                    { className: 'list-group' },
                    li({ className: 'list-group-item' }, `Court ID: ${court.crid}`),
                    li({ className: 'list-group-item' }, 'Club: ', clubLink)
                )
            )
        ),
        div({ className: 'd-flex flex-wrap' }, viewHoursBtn, viewRentalsBtn, createRentalBtn, allRentalsBtn),
        datePickerContainer,
        createRentalContainer
    );

    mainContent.replaceChildren(courtContainer);
}


export const courtViews = {
    viewClubCourts,
    viewCourtDetails
};