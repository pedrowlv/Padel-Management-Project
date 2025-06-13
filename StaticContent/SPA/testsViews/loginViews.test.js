import { loginViews } from '../../SPA/views/loginViews.js';
import { expect } from 'chai';
import { JSDOM } from 'jsdom';
import sinon from 'sinon';
import { helpers } from '../../SPA/html/HelperFunctions.js';

describe('loginViews module', () => {
    let mainContent;
    let alertStub;
    let sessionStorageSetItemStub;

    beforeEach(() => {
        const dom = new JSDOM('<!DOCTYPE html><div id="mainContent"></div>', { url: 'http://localhost' });
        global.window = dom.window;
        global.document = dom.window.document;
        global.sessionStorage = {
            setItem: sinon.stub(),
            getItem: sinon.stub(),
            removeItem: sinon.stub(),
        };
        alertStub = sinon.stub(global, 'alert');
        sessionStorageSetItemStub = global.sessionStorage.setItem;

        mainContent = document.getElementById('mainContent');
    });

    afterEach(() => {
        sinon.restore();
        delete global.window;
        delete global.document;
    });

    describe('viewLogin', () => {
        it('should render login form with inputs and handle valid submit', () => {
            loginViews.viewLogin(mainContent);

            const inputs = mainContent.querySelectorAll('input');
            expect(inputs.length).to.equal(2);

            const [usernameInput, passwordInput] = inputs;
            usernameInput.value = 'testuser';
            passwordInput.value = 'testpass';

            const form = mainContent.querySelector('form');
            form.dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true }));

            expect(alertStub.called).to.be.false;
            expect(sessionStorageSetItemStub.calledOnce).to.be.true;
            const [key, value] = sessionStorageSetItemStub.firstCall.args;
            expect(key).to.equal('loginData');
            expect(JSON.parse(value)).to.deep.equal({ name: 'testuser', password: 'testpass' });
            expect(window.location.hash).to.equal('#afterlogin');
        });

        it('should alert if fields are empty', () => {
            loginViews.viewLogin(mainContent);
            const form = mainContent.querySelector('form');
            form.dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true }));

            expect(alertStub.calledOnce).to.be.true;
            expect(alertStub.firstCall.args[0]).to.include('fill in all fields');
        });
    });

    describe('viewSignUp', () => {
        it('should render sign-up form and save user on valid submit', () => {
            loginViews.viewSignUp(mainContent);

            const inputs = mainContent.querySelectorAll('input');
            expect(inputs.length).to.equal(4);

            const [nameInput, emailInput, passwordInput, confirmPasswordInput] = inputs;
            nameInput.value = 'John';
            emailInput.value = 'john@email.com';
            passwordInput.value = '123';
            confirmPasswordInput.value = '123';

            const form = mainContent.querySelector('form');
            form.dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true }));

            expect(alertStub.called).to.be.false;
            expect(sessionStorageSetItemStub.calledOnce).to.be.true;
            const data = JSON.parse(sessionStorageSetItemStub.firstCall.args[1]);
            expect(data).to.deep.equal({
                name: 'John',
                email: 'john@email.com',
                password: '123',
            });
            expect(window.location.hash).to.equal('#users/create');
        });

        it('should alert if passwords do not match', () => {
            loginViews.viewSignUp(mainContent);
            const inputs = mainContent.querySelectorAll('input');

            inputs[0].value = 'Jane';
            inputs[1].value = 'jane@email.com';
            inputs[2].value = '123';
            inputs[3].value = '456';

            const form = mainContent.querySelector('form');
            form.dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true }));

            expect(alertStub.calledOnce).to.be.true;
            expect(alertStub.firstCall.args[0]).to.include('Passwords do not match');
            expect(sessionStorageSetItemStub.notCalled).to.be.true;
        });

        it('should alert if required fields are missing', () => {
            loginViews.viewSignUp(mainContent);
            const form = mainContent.querySelector('form');
            form.dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true }));

            expect(alertStub.calledOnce).to.be.true;
            expect(alertStub.firstCall.args[0]).to.include('Fill in all fields');
        });
    });

    describe('viewAfterLogin', () => {
        it('should render welcome message and call checkLogin', () => {
            const checkLoginStub = sinon.stub(helpers, 'checkLogin');
            loginViews.viewAfterLogin(mainContent, 'John');

            expect(checkLoginStub.calledOnce).to.be.true;

            const welcomeText = mainContent.querySelector('h1.h3');
            expect(welcomeText).to.exist;
            expect(welcomeText.textContent).to.include('Welcome, John!');
        });
    });
});
