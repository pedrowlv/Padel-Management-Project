import { clubViews } from '../views/clubsViews.js';
import { expect } from 'chai';

describe('clubViews', () => {
    let container;

    beforeEach(() => {
        container = document.createElement('div');
        container.id = 'main-content';
        document.body.appendChild(container);
    });

    afterEach(() => {
        document.body.removeChild(container);
    });

    describe('viewClubs', () => {
        it('should render a list of clubs with View Club links and pagination', () => {
            const clubs = {
                list: [
                    { cid: 1, name: 'Padel Club A' },
                    { cid: 2, name: 'Padel Club B' }
                ],
                next: true,
                previous: false
            };

            clubViews.viewClubs(clubs, container, 5, 0);

            const headings = container.querySelectorAll('h1');
            expect(headings[0].textContent).to.include('Clubs');

            const links = container.querySelectorAll('a');
            expect(links.length).to.be.greaterThan(0);
            expect(Array.from(links).some(link => link.href.includes('#clubs/1'))).to.be.true;

            const buttons = container.querySelectorAll('button.btn-primary');
            const nextBtn = Array.from(buttons).find(btn => btn.textContent.includes('Next'));
            expect(nextBtn).to.exist;
        });

        it('should render nothing found when the list is empty', () => {
            const clubs = {
                list: [],
                next: false,
                previous: false
            };

            clubViews.viewClubs(clubs, container, 5, 0);

            expect(container.textContent).to.include('No clubs were found');
        });
    });

    describe('viewClubById', () => {
        it('should render club details', () => {
            const club = {
                cid: 42,
                name: 'Padel Master',
                owner: {
                    uid: 7,
                    name: 'Alice'
                }
            };

            clubViews.viewClubById(club, container);

            expect(container.textContent).to.include('Club Details');
            expect(container.textContent).to.include('Padel Master');
            expect(container.textContent).to.include('Alice');
        });
    });

    describe('viewClubsByName', () => {
        it('should render a search bar and matching clubs', () => {
            const clubs = {
                list: [
                    { cid: 3, name: 'Search Club' }
                ],
                next: false,
                previous: false,
                searchTerm: 'Search'
            };

            clubViews.viewClubsByName(clubs, container, 'Search', 5, 0);

            expect(container.textContent).to.include('Search Clubs');
            expect(container.textContent).to.include('Search Club');

            const input = container.querySelector('input');
            expect(input).to.exist;
            expect(input.value).to.equal('Search');
        });

        it('should show no clubs found when search yields empty list', () => {
            const clubs = {
                list: [],
                next: false,
                previous: false,
                searchTerm: 'Unknown'
            };

            clubViews.viewClubsByName(clubs, container, 'Unknown', 5, 0);

            expect(container.textContent).to.include('No clubs were found');
        });
    });
});
