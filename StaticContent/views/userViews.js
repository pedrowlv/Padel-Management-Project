import {h1, ul, div, li, a} from "../html/DLS.js";

function viewUser(user, maincontent) {
    const rentalsLink = a({className: 'btn btn-primary mt-3'}, "View Rentals");
    rentalsLink.href = `#rentals/users/${user.uid}`;

    const userDetails = div(
        {className: 'container mt-4'},
        h1({className: 'mb-3'}, "User Details"),
        div(
            {className: 'card'},
            div(
                {className: 'card-body'},
                ul(
                    {className: 'list-group'},
                    li({className: 'list-group-item'}, `User ID: ${user.uid}`),
                    li({className: 'list-group-item'}, `Name: ${user.name}`),
                    li({className: 'list-group-item'}, `Token: ${user.token}`)
                )
            )
        ),
        rentalsLink
    );
    maincontent.replaceChildren(userDetails);
}

export const userViews = {
    viewUser
}