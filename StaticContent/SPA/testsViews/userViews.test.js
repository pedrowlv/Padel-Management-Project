import { userViews } from '../../SPA/views/userViews.js';
import { expect } from 'chai';
import { JSDOM } from 'jsdom';
import sinon from 'sinon';
import { helpers } from '../../SPA/html/HelperFunctions.js';

describe('userViews module', () => {
    let mainContent;
    let checkLoginStub;

    beforeEach(() => {
        const dom = new JSDOM('<!DOCTYPE html><div id="mainContent"></div>');
        global.document = dom.window.document;
        global.window = dom.window;
        mainContent = document.getElementById('mainContent');

        checkLoginStub = sinon.stub(helpers, 'checkLogin');
    });

    afterEach(() => {
        sinon.restore();
        delete global.window;
        delete global.document;
    });

    it('should render user details and rentals link', () => {
        const user = { uid: 'u1', name: 'User One' };

        userViews.viewUser(user, mainContent);

        expect(checkLoginStub.calledOnce).to.be.true;
        expect(mainContent.textContent).to.include('User Details');
        expect(mainContent.textContent).to.include('User ID: u1');
        expect(mainContent.textContent).to.include('Name: User One');

        const link = mainContent.querySelector('a');
        expect(link).to.exist;
        expect(link.href).to.include('#rentals/users/u1');
        expect(link.textContent).to.equal('View Rentals');
    });

    it('should render success message after user creation', () => {
        const user = { name: 'Alice' };

        userViews.viewCreateUser(mainContent, user);

        expect(mainContent.textContent).to.include('User Created Successfully');
        expect(mainContent.textContent).to.include('Welcome, Alice!');
        const img = mainContent.querySelector('img');
        expect(img).to.exist;
        expect(img.src).to.include('https://cdn-icons-png.flaticon.com/512/5290/5290058.png');
    });
});
