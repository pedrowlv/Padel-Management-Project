import {a, div, h1, img} from "./DLS.js";
import {globalToken, setGlobalToken} from "../utils/config.js";

function createNothingFoundView(message, actionButtons = []) {
    return div(
        { className: 'container mt-3 text-center' },
        div(
            { className: 'card shadow p-3' },
            img({
                src: 'https://cdn-icons-png.flaticon.com/512/7486/7486754.png',
                alt: 'Nothing Found',
                className: 'img-fluid mx-auto mb-2',
                style: 'max-height: 120px; opacity: 0.7;'
            }),
            h1({ className: 'text-muted mb-2', style: 'font-size: 1.5rem;' }, "Nothing Found..."),
            div(
                { className: 'alert alert-light border mb-2 py-2' },
                message
            ),
            div(
                { className: 'd-flex justify-content-center gap-2' },
                ...actionButtons
            )
        )
    );
}

function checkLogin() {
    const token = sessionStorage.getItem('token');

    const button = a({
        className: 'nav-link',
        href: token ? '#' : '#login',
        style: 'cursor: pointer; color: black; font-weight: bold; transition: color 0.3s ease; font-size: 1.25rem;',
        onmouseover: 'this.style.color="white"; this.style.textDecoration="underline";',
        onmouseout: 'this.style.color="black"; this.style.textDecoration="none";'
    }, token ? 'Logout' : 'Login');

    if (token) {
        button.addEventListener('click', () => {
            sessionStorage.removeItem('token');
            sessionStorage.removeItem('uid');
            setGlobalToken(null);
            window.location.hash = '#home';
        });
    }

    const divider = div({
        style: 'height: 24px; width: 1px; background-color: rgba(0,0,0,0.2); margin-left: 10px;'
    });

    const loginContainer = document.getElementById('login-container');
    if (loginContainer) {
        loginContainer.replaceChildren(button, divider);
    }
}

export const helpers = {
    createNothingFoundView,
    checkLogin
}