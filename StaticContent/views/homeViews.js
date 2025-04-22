// javascript - StaticContent/views/homeViews.js
import { h1, div, createElement } from "../html/DLS.js";

function viewHome(mainContent) {
    const title = h1({ className: "display-4 text-center" }, "ISEL Padel Management App");

    const image = createElement("img", {
        src: "https://cdn-icons-png.flaticon.com/256/6835/6835910.png",
        alt: "Logo",
        style: "display:block; margin:20px auto; width:150px;"
    });

    const madeBy = createElement("p", { style: "text-align:center; margin:10px 0;" }, "Made by: Pedro Monteiro, Ruben Duarte");
    const version = createElement("p", { style: "text-align:center; margin:10px 0;" }, "V 1.0.2");

    const footer = div({}, madeBy, version);

    const home = div(
        { className: "container mt-4" },
        title,
        image,
        footer
    );

    mainContent.replaceChildren(home);
}

export const homeViews = { viewHome };