import {h1, ul, li, div, a, button, h4, form, label, input, img} from "../html/DLS.js";
import { rentalsData } from "../data/rentalsData.js";
import { limit } from "../utils/config.js";
import { rentalsHandler } from "../handlers/rentalsHandler.js";


function viewCourtRentals(rentals, mainContent, crid, cid) {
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
    } else {
        const backToCourt = a({className: 'btn btn-primary mt-3 me-2'}, "Voltar para Quadra");
        backToCourt.href = `#courts/${crid}`;

        const createRentalBtn = button({className: 'btn btn-success mt-3'}, "Criar Nova Reserva");
        createRentalBtn.addEventListener('click', () => {
            // Modal para criar uma nova reserva
            const dateInput = input({
                type: 'date',
                className: 'form-control mb-2',
                required: true
            });

            const startTimeInput = input({
                type: 'number',
                className: 'form-control mb-2',
                min: '0',
                max: '23',
                placeholder: 'Hora de início (0-23)',
                required: true
            });

            const endTimeInput = input({
                type: 'number',
                className: 'form-control mb-2',
                min: '0',
                max: '23',
                placeholder: 'Hora de término (0-23)',
                required: true
            });

            const submitBtn = button({type: 'submit', className: 'btn btn-primary'}, "Confirmar");

            const createForm = form(
                {className: 'mt-3'},
                div({className: 'mb-2'}, label({className: 'form-label'}, "Data:"), dateInput),
                div({className: 'mb-2'}, label({className: 'form-label'}, "Hora de início:"), startTimeInput),
                div({className: 'mb-2'}, label({className: 'form-label'}, "Hora de término:"), endTimeInput),
                submitBtn
            );

            createForm.addEventListener('submit', e => {
                e.preventDefault();
                const date = dateInput.value;
                const startTime = parseInt(startTimeInput.value);
                const endTime = parseInt(endTimeInput.value);

                if (!date || isNaN(startTime) || isNaN(endTime)) return alert("Preencha todos os campos");

                window.location.hash = `#rentals/create/${crid}/${cid}/${date}/${startTime}/${endTime}`;
            });

            const formContainer = div(
                {className: 'card p-3 mt-3'},
                h4({}, "Nova Reserva"),
                createForm
            );

            const noRentalsContainer = document.querySelector('.no-rentals-container');
            const formDiv = noRentalsContainer.querySelector('.form-container');
            formDiv.replaceChildren(formContainer);
        });

        const noRentalsContainer = div(
            {className: 'container mt-4 text-center no-rentals-container'},
            div(
                {className: 'card shadow p-4'},
                h1({className: 'mb-3 text-primary'}, "Nenhuma reserva encontrada"),
                div(
                    {className: 'alert alert-info mb-4'},
                    "Esta quadra ainda não possui reservas cadastradas."
                ),
                div(
                    {className: 'd-flex justify-content-center gap-3'},
                    backToCourt,
                    createRentalBtn
                ),
                div({className: 'form-container mt-3'})
            )
        );

        mainContent.replaceChildren(noRentalsContainer);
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

function viewUserRentals(rentals, mainContent, uid) {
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
    } else {
        const backToUser = a({className: 'btn btn-primary mt-3 me-2'}, "Voltar para Perfil");
        backToUser.href = `#users/${uid}`;

        const exploreClubsBtn = button({className: 'btn btn-success mt-3'}, "Explorar Clubes");
        exploreClubsBtn.addEventListener('click', () => {
            window.location.hash = '#clubs';
        });

        const noRentalsContainer = div(
            {className: 'container mt-4 text-center no-user-rentals-container'},
            div(
                {className: 'card shadow p-4'},
                h1({className: 'mb-3 text-primary'}, "Nenhuma reserva encontrada"),
                div(
                    {className: 'alert alert-info mb-4'},
                    "Este usuário ainda não realizou nenhuma reserva."
                ),
                div(
                    {className: 'd-flex justify-content-center gap-3'},
                    backToUser,
                    exploreClubsBtn
                )
            )
        );

        mainContent.replaceChildren(noRentalsContainer);
    }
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