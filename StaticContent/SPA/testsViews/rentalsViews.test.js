import { rentalViews } from '../../SPA/views/rentalsViews.js';
import { expect } from 'chai';
import { JSDOM } from 'jsdom';

describe('rentalViews module', () => {
    let mainContent;

    beforeEach(() => {
        const dom = new JSDOM('<!DOCTYPE html><div id="mainContent"></div>');
        global.document = dom.window.document;
        global.window = dom.window;
        mainContent = document.getElementById('mainContent');
        global.window.location.href = 'http://localhost/';
    });

    afterEach(() => {
        delete global.window;
        delete global.document;
    });

    it('should render rentals for a court', () => {
        const rentals = {
            list: [{ rid: 'r1' }],
            next: true,
            previous: true
        };
        rentalViews.viewCourtRentals(rentals, mainContent, 'court1', 'club1', 10, 0);

        // Debug prints para inspeção
        // console.log(mainContent.textContent);
        // console.log(mainContent.innerHTML);

        expect(mainContent.textContent).to.include('Rentals');
        expect(mainContent.innerHTML).to.include('#rentals/r1');
        expect(mainContent.querySelectorAll('button').length).to.equal(3); // Previous, Back to Court, Next
    });

    it('should render "No rentals found" if rentals list is empty', () => {
        const rentals = { list: [] };
        rentalViews.viewCourtRentals(rentals, mainContent, 'c1', 'cl1', 10, 0);

        // Como não há elementos filhos com texto direto, testamos textContent do mainContent.
        expect(mainContent.textContent).to.include('No rentals found');
    });

    it('should render rental details', () => {
        const rental = {
            rid: 'r1',
            uid: 'u1',
            userName: 'User One',
            court: 'c1',
            courtName: 'Court One',
            date: '2025-06-15',
            duration: { first: 10, second: 12 }
        };

        rentalViews.viewRentalDetails(rental, mainContent);

        expect(mainContent.textContent).to.include('Rental #r1');
        expect(mainContent.textContent).to.include('User One');
        expect(mainContent.textContent).to.include('Court One');
        expect(mainContent.querySelector('form')).to.exist;
    });

    it('should render user rentals', () => {
        const rentals = {
            list: [
                { rid: 'r1', court: 'c1', courtName: 'Court One' },
                { rid: 'r2', court: 'c2', courtName: 'Court Two' }
            ],
            next: true,
            previous: false
        };
        rentalViews.viewUserRentals(rentals, mainContent, 'u1', 5, 0);

        expect(mainContent.textContent).to.include('User Rentals');
        expect(mainContent.querySelectorAll('li').length).to.equal(2);
        expect(mainContent.innerHTML).to.include('#rentals/r1');
        expect(mainContent.innerHTML).to.include('#rentals/r2');
    });

    it('should render "No clubs were found" if user rentals list is empty', () => {
        const rentals = { list: [] };
        rentalViews.viewUserRentals(rentals, mainContent, 'u1', 5, 0);

        expect(mainContent.textContent).to.include('No clubs were found');
    });

    it('should render available hours with correct ranges', () => {
        const hours = [9, 10, 11, 13, 14];
        rentalViews.viewAvailableHours(hours, mainContent, 'cr1', 'cl1', '2025-06-20');

        expect(mainContent.textContent).to.include('Available Hours');
        expect(mainContent.textContent).to.include('9:00 - 12:00');
        expect(mainContent.textContent).to.include('13:00 - 15:00');
    });
});
