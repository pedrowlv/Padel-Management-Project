import {a} from './handlerHelper.js';
import {li} from './handlerHelper.js';
import {ul} from './handlerHelper.js';
import {div} from './handlerHelper.js';
import {h1} from './handlerHelper.js';
import {createElement} from './handlerHelper.js';


const API_BASE_URL = "http://localhost:8080/"

function getHome(mainContent){

    const h1 = document.createElement("h1")
    const text = document.createTextNode("Home")
    h1.appendChild(text)
    mainContent.replaceChildren(h1)
}

function getClubs(mainContent){
    fetch(API_BASE_URL + "clubs/")
        .then(res => res.json())
        .then(clubs => {
            const clubsContainer = createElement("div",
                createElement("h1", "Clubs")
            );
            clubs.forEach(club => {
                const clubItem = createElement("li");

                const clubLink = createElement("a", "cid:" + ` ${club.cid}`);
                clubLink.href = "#clubs/" + club.cid;
                const clubName = createElement("a", " || Name: " + `${club.name} || `);
                const clubOwner = createElement("a", "Owner: " + ` ${club.owner.name}`);
                clubItem.appendChild(clubLink);
                clubItem.appendChild(clubName);
                clubItem.appendChild(clubOwner);

                // Add the club item to the main container
                clubsContainer.appendChild(clubItem);
            });
            // Replace the content of mainContent with the new elements
            mainContent.replaceChildren(clubsContainer);
        })
}

function getClubById(mainContent, params) {
    const clubId = params.cid;

    fetch(API_BASE_URL + "clubs/" + clubId)
        .then(res => {
            return res.json();
        })
        .then(club => {
            // Create owner link element
            const ownerLink = createElement("a", club.owner.uid);
            ownerLink.href = `#users/${club.owner.uid}`;

            // Create a container for club details
            const clubDetails = createElement("div",
                createElement("h1", "Club Details"),
                createElement("div",
                    createElement("h2", club.name),
                    createElement("li", "Club ID: " + club.cid),
                    createElement("li", "Owner: " + club.owner.name),
                    createElement("li", "Owner ID: ", ownerLink)
                )
            );

            // Create a button container
            const buttonContainer = createElement("div");
            clubDetails.appendChild(buttonContainer);

            const backLink = createElement("a", "Back to Clubs");
            backLink.href = "#clubs";
            backLink.classList.add("d-block", "mt-3");

            const courtsButton = createElement("a", "View Courts");
            courtsButton.href = `#clubs/${clubId}/courts`;
            courtsButton.classList.add("d-block", "mt-3");

            // Append buttons to the button container
            buttonContainer.appendChild(backLink);
            buttonContainer.appendChild(courtsButton);

            // Replace the content of mainContent with the club details
            mainContent.replaceChildren(clubDetails)
        })
}

function getClubCourts(mainContent, params) {
    const clubId = params.cid;

    fetch(`${API_BASE_URL}courts?cid=${clubId}`)
        .then(res => {
            return res.json();
        })
        .then(courts => {
            // Create a container for courts
            const courtsContainer = createElement("div",
                createElement("h1", "Courts"),
                createElement("h2", "Club ID: ", clubId)
            );

            // Create a list for courts
            const courtsList = createElement("ul");
            courtsContainer.appendChild(courtsList);

            // Create and append court elements
            courts.forEach(court => {
                const courtIdLink = createElement("a", `Court ID: ${court.crid}`);
                courtIdLink.href = `#courts/${court.crid}`;
                const courtName = createElement("a", ` || Name: ${court.name}`);
                const courtInfo = createElement("li");
                courtInfo.appendChild(courtIdLink);
                courtInfo.appendChild(courtName);
                courtsList.appendChild(courtInfo);
            });

            // Add a back link to return to club details
            const backLink = createElement("a", "Back to Club");
            backLink.href = `#clubs/${clubId}`;

            courtsContainer.appendChild(backLink);

            // Replace the content of mainContent with the courts
            mainContent.replaceChildren(courtsContainer);
        })
}

function getClubOwner(mainContent, params){
    const uid = params.uid;
    fetch(API_BASE_URL + "users/" + uid)
        .then(res => {
            return res.json();
        })
        .then(user => {
            const backLink = a("Back to Clubs");
            backLink.href = "#clubs";

            const rentalsLink = a("View User Rentals");
            rentalsLink.href = `#rentals/users/${user.uid}`;
            const userDetails = createElement("div",
                createElement("h1", "User Details"),
                createElement("div",
                    createElement("li", user.name),
                    createElement("li", "User ID: " + user.uid),
                    createElement("li", "Token: " + user.token)
                ),
                div(
                    div(backLink),
                    div(rentalsLink)
                )
            );

            mainContent.replaceChildren(userDetails);
        })
}

function getCourtById(mainContent, params) {
    const courtId = params.crid;

    fetch(API_BASE_URL + "courts/" + courtId)
        .then(res => res.json())
        .then(court => {
            const cid = createElement("a", court.club.cid);
            cid.href = `#clubs/${court.club.cid}`;

            const courtDetails = createElement("div",
                createElement("h1", "Court Details"),
                createElement("div",
                    createElement("li", "Court ID: " + court.crid),
                    createElement("li", "Court Name: " + court.name),
                    createElement("li", "Club ID: ", cid)
                )
            );
            // Criação do botão "View Rentals"
            const viewRentalsButton = createElement("a", "View Rentals");
            viewRentalsButton.href = `#rentals/courts/${court.crid}/clubs/${court.club.cid}`;
            // Adiciona o botão ao container de detalhes
            courtDetails.appendChild(viewRentalsButton);

            // Substitui o conteúdo principal
            mainContent.replaceChildren(courtDetails);
        });
}

function getCourtRentals(mainContent, params) {
    const courtId = params.crid;
    const clubId = params.cid;

    fetch(`${API_BASE_URL}rentals/courts/${courtId}/clubs/${clubId}`)
        .then(res => res.json())
        .then(rentals => {
            const rentalsList = createElement("ul",
                ...rentals.map(rental => {
                    const rid = a(`Rental ID: ${rental.rid}`);
                    rid.href = `#rentals/${rental.rid}`; // Set the href attribute explicitly
                    return li(rid);
                })
            );

            const rentalsContainer = div(
                h1("Rentals"),
                rentalsList
            );

            mainContent.replaceChildren(rentalsContainer);
        });
}

function getRentalDetails(mainContent, params) {
    const rentalId = params.rid

    fetch(API_BASE_URL + "rentals/" + rentalId)
        .then( res => res.json())
        .then(rental => {
            const userLink = a(`User ID: ${rental.user.uid}`);
            userLink.href = `#users/${rental.user.uid}`;
            const courtLink = a(`Court ID: ${rental.court.crid}`)
            courtLink.href = `#courts/${rental.court.crid}`;
            const rentalDetails = div(
                ul(
                    li(
                        `Rental Id: ${rental.rid} || Date: ${rental.date} || Start Time: ${rental.duration.first} || End Time: ${rental.duration.second} || `,
                        userLink,
                        " || ",
                        courtLink
                    )
                ))
            mainContent.replaceChildren(rentalDetails)
        })
}

function getUserRentals(mainContent, params) {
    const userId = params.uid;

    fetch(`${API_BASE_URL}rentals/users/${userId}`)
        .then(res => res.json())
        .then(rentals => {
            const rentalsList = createElement("ul",
                ...rentals.map(rental => {
                    const rid = a(`Rental ID: ${rental.rid}`);
                    rid.href = `#rentals/${rental.rid}`; // Set the href attribute explicitly
                    return li(rid);
                })
            );
            const rentalsContainer = div(
                h1("Rentals"),
                rentalsList
            );

            mainContent.replaceChildren(rentalsContainer);
        });
}


export const handlers = {
    getHome,
    getClubs,
    getClubById,
    getClubCourts,
    getClubOwner,
    getCourtById,
    getCourtRentals,
    getRentalDetails,
    getUserRentals
}

export default handlers