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
            // Create a container div with an h1 child
            const clubsContainer = createElement("div",
                createElement("h1", "Clubs")
            );
            // Create and append club elements
            clubs.forEach(club => {
                // Create an anchor element with club information
                const clubLink = createElement("a",
                    "cid: " + club.cid + " || ",
                    "name: " + club.name + " || ",
                    "owner: " + club.owner.name
                );
                // Set the href attribute
                clubLink.href = "#clubs/" + club.cid;

                // Create a paragraph containing the anchor and append it to the container
                clubsContainer.appendChild(createElement("p", clubLink));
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
            // Create a container for club details
            const clubDetails = createElement("div",
                createElement("h1", "Club Details"),
                createElement("div",
                    createElement("h2", club.name),
                    createElement("li", "Club ID: " + club.cid),
                    createElement("li", "Owner: " + club.owner.name),
                    createElement("li", "Owner ID: " + club.owner.uid)
                )
            );

            // Create a button container for better layout
            const buttonContainer = createElement("div");
            buttonContainer.classList.add("mt-3", "d-flex", "gap-2");

            // Add a back button to return to clubs list
            const backButton = createElement("button", "Back to Clubs");
            backButton.classList.add("btn", "btn-primary");
            backButton.addEventListener("click", () => {
                window.location.hash = "clubs";
            });

            // Add a courts button to view club courts
            const courtsButton = createElement("button", "View Courts");
            courtsButton.classList.add("btn", "btn-success");
            courtsButton.addEventListener("click", () => {
                window.location.hash = `clubs/${clubId}/courts`;
            });

            // Append buttons to the button container
            buttonContainer.appendChild(backButton);
            buttonContainer.appendChild(courtsButton);

            // Append the button container to the club details
            clubDetails.appendChild(buttonContainer);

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
                createElement("h2", "Club ID: " + clubId)
            );

            // Create a list for courts
            const courtsList = createElement("ul");
            courtsContainer.appendChild(courtsList);

            // Create and append court elements
            courts.forEach(court => {
                const courtInfo = createElement("li",
                    `Court ID: ${court.crid} || Court Name: ${court.name}`
                );
                courtsList.appendChild(courtInfo);
            });

            // Add a back link to return to club details
            const backLink = createElement("a", "Back to Club");
            backLink.href = `#clubs/${clubId}`;
            backLink.classList.add("d-block", "mt-3");

            courtsContainer.appendChild(backLink);

            // Replace the content of mainContent with the courts
            mainContent.replaceChildren(courtsContainer);
        })
}


export const handlers = {
    getHome,
    getClubs,
    getClubById,
    getClubCourts
}

export default handlers