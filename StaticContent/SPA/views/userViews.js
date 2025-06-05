import {h1, ul, div, li, a, img} from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";

function viewUser(user, mainContent) {
    helpers.checkLogin()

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
                )
            )
        ),
        rentalsLink
    );
    mainContent.replaceChildren(userDetails);
}

function viewCreateUser(mainContent, user) {

    const successIcon = div(
        {className: 'text-center mb-3'},
        img({
            src: 'https://cdn-icons-png.flaticon.com/512/5290/5290058.png',
            alt: 'Success',
            className: 'mx-auto d-block',
            style: 'width: 80px; height: 80px;'
        })
    );

    const successMessage = div(
        {className: 'container mt-5'},
        div(
            {className: 'row justify-content-center'},
            div(
                {className: 'col-md-6 col-lg-4'},
                div(
                    {className: 'card shadow'},
                    div(
                        {className: 'card-header text-center', style: 'background-color: #c9f6b0;'},
                        h1({className: 'h4 mb-0'}, "User Created Successfully")
                    ),
                    div(
                        {className: 'card-body text-center'},
                        successIcon,
                        div({className: 'mb-4'},
                            h1({className: 'mb-3'}, `Welcome, ${user.name}!`),
                        ),
                    )
                )
            )
        )
    );

    mainContent.replaceChildren(successMessage);
}

export const userViews = {
    viewUser,
    viewCreateUser
}