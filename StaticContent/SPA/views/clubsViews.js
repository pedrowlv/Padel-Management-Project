import {ul, li, div, h1, a, button, img, input, form} from "../html/DLS.js";
import { clubsData } from "../data/clubsData.js";
import {helpers} from "../html/HelperFunctions.js";

function viewClubs(clubs, mainContent, limit, skip) {
    helpers.checkLogin()

    const createClubBtn = button({ className: 'btn btn-success' }, "Create New Club");
    createClubBtn.addEventListener('click', () => {
        const nameInput = input({
            type: 'text',
            className: 'form-control mb-2',
            required: true,
            placeholder: 'Club Name'
        });

        const submitBtn = button({ type: 'submit', className: 'btn btn-primary' }, "Confirm");

        const createForm = form(
            { className: 'mt-3' },
            div({ className: 'mb-2' }, nameInput),
            submitBtn
        );

        createForm.addEventListener('submit', e => {
            e.preventDefault();
            const name = nameInput.value.trim();
            if (!name) return alert("New Club Name");
            window.location.hash = `#clubs/create/${name}`;
        });

        const formContainer = document.querySelector('.form-container');
        if (formContainer) {
            formContainer.replaceChildren(createForm);
        }
    });

    if (clubs.list.length > 0) {
        const clubElements = clubs.list.map(club => {
            return div(
                { className: 'col-md-3 mb-3 d-flex' },
                div(
                    { className: 'card shadow flex-fill rounded', style: 'min-width: 200px; min-height: 300px;' },
                    div(
                        { className: 'card-header text-white text-center', style: 'background-color: #c9f6b0;' },
                        h1({ className: 'card-title display-6 mb-0' }, club.name)
                    ),
                    div(
                        { className: 'card-body d-flex flex-column justify-content-center text-center p-2' },
                        div(
                            { className: 'my-2' },
                            img({
                                src: 'https://img.freepik.com/free-vector/padel-court-artificial-grass_24911-115966.jpg',
                                alt: `${club.name} image`,
                                className: 'img-fluid rounded',
                                style: 'max-height: 150px; object-fit: cover;'
                            })
                        ),
                        div(
                            { className: 'mt-auto' },
                            a({ className: 'btn btn-link', href: `#clubs/${club.cid}` }, 'View Club')
                        )
                    )
                )
            );
        });

        const next = button({ className: 'btn btn-primary mt-3 w-100' }, 'Next');
        next.addEventListener('click', () => {
            if (clubs.next) {
                const newSkip = skip + limit;
                window.location.hash = `#clubs?limit=${limit}&skip=${newSkip}`;
            }
        });

        const previous = button({ className: 'btn btn-primary mt-3 w-100' }, 'Previous');
        previous.addEventListener('click', () => {
            if (clubs.previous) {
                const newSkip = skip - limit;
                window.location.hash = `#clubs?limit=${limit}&skip=${newSkip}`;
            }
        });

        mainContent.replaceChildren(
            div(
                { className: 'container mt-4' },
                h1({ className: 'text-primary mb-3' }, 'Clubs'),
                div({ className: 'row justify-content-center' }, ...clubElements),
                div(
                    { className: 'd-flex justify-content-center align-items-center mt-3' },
                    div(
                        {
                            className: `d-flex justify-content-center mx-2${!clubs.previous ? ' d-none' : ''}`,
                            style: 'width: 200px;'
                        },
                        previous
                    ),
                    div(
                        {
                            className: `d-flex justify-content-center mx-2${!clubs.next ? ' d-none' : ''}`,
                            style: 'width: 200px;'
                        },
                        next
                    )
                ),
                div(
                    { className: 'd-flex justify-content-center mt-4' },
                    createClubBtn
                ),
                div({ className: 'form-container mt-3' })
            )
        );
    } else {
        const nothingFoundView = helpers.createNothingFoundView(
            "No clubs were found",
            [createClubBtn]
        );

        const formContainer = div({ className: 'form-container mt-3' });
        nothingFoundView.querySelector('.card').appendChild(formContainer);

        mainContent.replaceChildren(nothingFoundView);
    }
}

function viewClubById(club, mainContent) {
    helpers.checkLogin()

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
                a({ className: 'btn btn-secondary mt-3 me-2', href: `#clubs/${club.cid}/courts` }, "View Courts"),
            ),
        )
    );
}


function viewClubsByName(clubs, mainContent, name, limit, skip) {
    helpers.checkLogin()

    const savedName = name
    const title = h1({className: 'mb-3 text-primary'}, 'Search Clubs');
    const searchInput = input({
        type: 'text',
        className: 'form-control mb-3',
        placeholder: 'Type in the club name',
        value: clubs?.searchTerm || ''
    });
    searchInput.addEventListener('keydown', e => {
        if (e.key === 'Enter') {
            const term = searchInput.value.trim();
            if (term) window.location.href = `#clubs/search/?name=${term}`;
        }
    });

    if (clubs.list.length > 0) {
        const clubCards = (clubs.list).map(club =>
            div(
                {className: 'col-md-3 mb-4 d-flex'},
                div(
                    {className: 'card shadow flex-fill rounded', style: 'min-width:200px;min-height:300px;'},
                    div(
                        {className: 'card-header text-white text-center', style: 'background-color:#c9f6b0;'},
                        h1({className: 'card-title display-6 mb-0'}, club.name)
                    ),
                    div(
                        {className: 'card-body d-flex flex-column justify-content-center text-center p-2'},
                        img({
                            src: 'https://img.freepik.com/free-vector/padel-court-artificial-grass_24911-115966.jpg',
                            alt: `${club.name} image`,
                            className: 'img-fluid rounded mb-3',
                            style: 'max-height:150px;object-fit:cover;'
                        }),
                        a({className: 'btn btn-link mt-auto', href: `#clubs/${club.cid}`}, 'View Club')
                    )
                )
            )
        );


        const resultsRow = div({className: 'row justify-content-center'}, ...clubCards);

        const prevBtn = button({className: `btn btn-primary w-100${!clubs?.previous ? ' d-none' : ''}`}, 'Previous');
        const nextBtn = button({className: `btn btn-primary w-100${!clubs?.next ? ' d-none' : ''}`}, 'Next');

        prevBtn.addEventListener('click', () => {
            if (clubs.previous) {
                const newSkip = clubsData.state.skip - limit;
                window.location.href = `#clubs/search/?name=${savedName}&limit=${limit}&skip=${newSkip}`;
            }
        });
        nextBtn.addEventListener('click', () => {
            if (clubs.next) {
                const newSkip = clubsData.state.skip + limit;
                window.location.href = `#clubs/search/?name=${savedName}&limit=${limit}&skip=${newSkip}`;
            }
        });
        const pagination = div(
            {className: 'd-flex justify-content-center align-items-center mt-3'},
            div({className: 'mx-2', style: 'width:200px;'}, prevBtn),
            div({className: 'mx-2', style: 'width:200px;'}, nextBtn)
        );

        mainContent.replaceChildren(
            div(
                {className: 'container mt-3'},
                title,
                searchInput,
                resultsRow,
                pagination,
            )
        );
    } else {
        const nothingFoundView = helpers.createNothingFoundView(
            "No clubs were found",
        );

        const formContainer = div({className: 'form-container mt-3'});
        nothingFoundView.querySelector('.card').appendChild(formContainer);

        mainContent.replaceChildren(
            div(
                {className: 'container mt-3'},
                title,
                searchInput,
                nothingFoundView
            )
        );
    }
}



export const clubViews = {
    viewClubs,
    viewClubById,
    viewClubsByName
};