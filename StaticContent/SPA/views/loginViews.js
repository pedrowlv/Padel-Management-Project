import {div, h1, button, img, input, form, a} from "../html/DLS.js";
import {helpers} from "../html/HelperFunctions.js";

function viewLogin(mainContent) {
        const usernameInput = input({
            type: 'text',
            className: 'form-control mb-3',
            placeholder: 'Username',
            required: true
        });

        usernameInput.addEventListener('keydown', (e) => {
            if (e.key === ' ' || e.keyCode === 32) {
            e.preventDefault();
            }
         });

        const passwordInput = input({
            type: 'password',
            className: 'form-control mb-3',
            placeholder: 'Password',
            required: true
        });
    passwordInput.addEventListener('keydown', (e) => {
        if (e.key === ' ' || e.keyCode === 32) {
            e.preventDefault();
        }
    });

        const loginBtn = button(
            { type: 'submit', className: 'btn login-button w-100' },
            'Log In'
        );

        const loginForm = form(
            { className: 'mt-3' },
            div({ className: 'mb-3' }, usernameInput),
            div({ className: 'mb-3' }, passwordInput),
            loginBtn
        );

        loginForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const username = usernameInput.value.trim();
            const password = passwordInput.value.trim();

            if (!username || !password) {
                alert('Plase fill in all fields');
            }
            sessionStorage.setItem('loginData', JSON.stringify({name: username, password: password}));
            window.location.hash = `#afterlogin`;
        });

    const signupText = div(
        { className: 'text-center mt-3' },
        a({
            href: '#signup',
            className: 'text-decoration-none',
            style: 'color: black; transition: color 0.3s;',
            onmouseover: 'this.style.color="blue"',
            onmouseout: 'this.style.color="black"'
        }, 'Sign up')
    );

        const logoImage = img({
            src: 'https://cdn-icons-png.flaticon.com/128/18579/18579811.png',
            alt: 'Logo',
            className: 'mx-auto d-block mb-4',
            style: 'width: 100px; height: 100px;'
        });

        const loginContainer = div(
            { className: 'container mt-5' },
            div(
                { className: 'row justify-content-center' },
                div(
                    { className: 'col-md-6 col-lg-4' },
                    div(
                        { className: 'card shadow' },
                        div(
                            { className: 'card-header text-center', style: 'background-color: #c9f6b0;' },
                            h1({ className: 'h4 mb-0' }, 'Login')
                        ),
                        div(
                            { className: 'card-body' },
                            logoImage,
                            loginForm,
                            signupText
                        )
                    )
                )
            )
        );
        mainContent.replaceChildren(loginContainer);
}

function viewSignUp(mainContent) {
    const nameInput = input({
        type: 'text',
        className: 'form-control mb-3',
        placeholder: 'Username',
        required: true
    });

    nameInput.addEventListener('keydown', (e) => {
        if (e.key === ' ' || e.keyCode === 32) {
            e.preventDefault();
        }
    });

    const emailInput = input({
        type: 'text',
        className: 'form-control mb-3',
        placeholder: 'Email',
        required: true
    });

    emailInput.addEventListener('keydown', (e) => {
        if (e.key === ' ' || e.keyCode === 32) {
            e.preventDefault();
        }
    });

    const passwordInput = input({
        type: 'password',
        className: 'form-control mb-3',
        placeholder: 'Password',
        required: true
    });

    passwordInput.addEventListener('keydown', (e) => {
        if (e.key === ' ' || e.keyCode === 32) {
            e.preventDefault();
        }
    });

    const confirmPasswordInput = input({
        type: 'password',
        className: 'form-control mb-3',
        placeholder: 'Confirm Password',
        required: true
    });

    const signUpBtn = button(
        { type: 'submit', className: 'btn login-button w-100' },
        'Sign up'
    );

    const signUpForm = form(
        { className: 'mt-3' },
        div({ className: 'mb-3' }, nameInput),
        div({ className: 'mb-3' }, emailInput),
        div({ className: 'mb-3' }, passwordInput),
        div({ className: 'mb-3' }, confirmPasswordInput),
        signUpBtn
    );

    signUpForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const name = nameInput.value.trim();
        const email = emailInput.value.trim();
        const password = passwordInput.value.trim();
        const confirmPassword = confirmPasswordInput.value.trim();

        if (!name || !password || !confirmPassword) {
            alert('Fill in all fields');
            return;
        }

        if (password !== confirmPassword) {
            alert('Passwords do not match');
            return;
        }

        sessionStorage.setItem('userData', JSON.stringify({
            name: name,
            email: email,
            password: password
        }));

        window.location.hash = `#users/create`;
    });

    const logoImage = img({
        src: 'https://cdn-icons-png.flaticon.com/128/18579/18579811.png',
        alt: 'Logo',
        className: 'mx-auto d-block mb-4',
        style: 'width: 100px; height: 100px;'
    });

    const signUpContainer = div(
        { className: 'container mt-5' },
        div(
            { className: 'row justify-content-center' },
            div(
                { className: 'col-md-6 col-lg-4' },
                div(
                    { className: 'card shadow' },
                    div(
                        { className: 'card-header text-center', style: 'background-color: #c9f6b0;' },
                        h1({ className: 'h4 mb-0' }, 'Sign up')
                    ),
                    div(
                        { className: 'card-body' },
                        logoImage,
                        signUpForm
                    )
                )
            )
        )
    );

    mainContent.replaceChildren(signUpContainer);
}

function viewAfterLogin(mainContent, username) {

    helpers.checkLogin()

    const successIcon = img({
        src: 'https://cdn-icons-png.flaticon.com/512/5290/5290058.png',
        alt: 'success',
        className: 'mx-auto d-block mb-4',
        style: 'width: 100px; height: 100px;'
    });

    const welcomeContainer = div(
        { className: 'container mt-5' },
        div(
            { className: 'row justify-content-center' },
            div(
                { className: 'col-md-6 col-lg-4' },
                div(
                    { className: 'card shadow' },
                    div(
                        { className: 'card-header text-center', style: 'background-color: #c9f6b0;' },
                        h1({ className: 'h4 mb-0' }, 'Login was successful')
                    ),
                    div(
                        { className: 'card-body text-center' },
                        successIcon,
                        h1({ className: 'h3 mb-3' }, `Welcome, ${username}!`),
                    )
                )
            )
        )
    );

    mainContent.replaceChildren(welcomeContainer);
}

export const loginViews = {
    viewLogin,
    viewSignUp,
    viewAfterLogin
};
