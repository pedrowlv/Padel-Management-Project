import { h1, div, img, p, a } from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";

function viewHome(mainContent) {

    helpers.checkLogin()

    const title = h1({ className: "display-4 text-center" }, "ISEL Padel Management App");

    const image = img({
        src: "https://cdn-icons-png.flaticon.com/256/6835/6835910.png",
        alt: "Logo",
        style: "display:block; margin:20px auto; width:150px;"
    });

    const madeBy = p({ style: "text-align:center; margin:10px 0;" }, "Made by: Pedro Monteiro, Ruben Duarte");
    const version = p({ style: "text-align:center; margin:10px 0;" }, "V 1.0.0");

    const footer = div({}, madeBy, version);

    const clubsButton = a(
        {
            className: "btn mt-3 d-block mx-auto",
            href: "#clubs",
            style: "display: inline-block; padding: 10px; font-size: 14px; text-align: center; width: 100px; height: 50px; line-height: 30px; border: 1px solid black; border-radius: 5px; background-color: white; color: black;"
        },
        "View Clubs"
    );

    const home = div(
        { className: "container mt-4" },
        title,
        image,
        footer,
        clubsButton,
    );

    mainContent.replaceChildren(home);
}

export const homeViews = { viewHome };