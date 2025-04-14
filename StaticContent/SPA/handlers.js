/*
This example creates the students views using directly the DOM Api
But you can create the views in a different way, for example, for the student details you can:
    createElement("ul",
        createElement("li", "Name : " + student.name),
        createElement("li", "Number : " + student.number)
    )
or
    ul(
        li("Name : " + student.name),
        li("Number : " + student.name)
    )
Note: You have to use the DOM Api, but not directly
*/
import { createElement } from './handlerStuff.js';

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
            const userDetails = createElement("div",
                createElement("h1", "User Details"),
                createElement("div",
                    createElement("li", user.name),
                    createElement("li", "User ID: " + user.uid),
                    createElement("li", "Token: " + user.token)
                )
            );
            mainContent.replaceChildren(userDetails);
        })
}

function getCourtById(mainContent, params) {
    const courtId = params.crid;

    fetch(API_BASE_URL + "courts/" + courtId)
        .then(res => {
            return res.json();
        })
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
            mainContent.replaceChildren(courtDetails);
        });
}

function getCourtRentals(mainContent, params) {
    const courtId = params.crid;

    fetch(API_BASE_URL + "rentals?crid=" + courtId)
        .then(res => {
            return res.json();
        })
        .then(rentals => {
            const rentalsContainer = createElement("div")

            const rentalsList = createElement("ul");
            rentalsContainer.appendChild(rentalsList)

            rentals.forEach(rental => {
                const rentalId = createElement("a", `Rental ID: ${rental.rid}`);
                rentalId.href = `#rentals/${rental.rid}`;
                const rentalInfo = createElement("li",
                    `Rental ID: ${rentalId}`
                );
                rentalsList.appendChild(rentalInfo);
            });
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
    getCourtRentals
}

export default handlers