import { courtViews } from '../../SPA/views/courtsViews.js';
import { JSDOM } from 'jsdom';
import { expect } from 'chai';

describe('courtViews', () => {
    let dom, document, mainContent;

    beforeEach(() => {
        dom = new JSDOM('<!DOCTYPE html><div id="mainContent"></div>', { url: 'http://localhost' });
        document = dom.window.document;
        global.window = dom.window;
        global.document = document;
        global.alert = () => {};
        mainContent = document.getElementById('mainContent');

        // mocks do DLS
        const create = (tag) => (attrs = {}, ...children) => {
            const el = document.createElement(tag);
            Object.entries(attrs).forEach(([k, v]) => {
                if (k === 'className') el.className = v;
                else if (k === 'style') el.style.cssText = v;
                else el.setAttribute(k, v);
            });
            children.flat().forEach(c => {
                if (typeof c === 'string') el.appendChild(document.createTextNode(c));
                else el.appendChild(c);
            });
            return el;
        };
        global.div = create('div');
        global.h1 = create('h1');
        global.ul = create('ul');
        global.li = create('li');
        global.a = create('a');
        global.button = create('button');
        global.input = create('input');
        global.form = create('form');

        // mocks helpers
        global.helpers = {
            checkLogin: () => {},
            createNothingFoundView: (msg, children = []) => {
                const c = document.createElement('div');
                c.textContent = msg;
                children.forEach(ch => c.appendChild(ch));
                return c;
            }
        };

        // reset location
        window.location.hash = '';
        window.location.href = 'http://localhost/';
    });

    describe('viewClubCourts', () => {
        it('should render courts list with pagination and create form', () => {
            const mockCourts = {
                list: [
                    { name: 'Court A', crid: 'c1' },
                    { name: 'Court B', crid: 'c2' }
                ],
                next: true,
                previous: true
            };

            courtViews.viewClubCourts(mockCourts, mainContent, 'club123', 2, 0);

            expect(mainContent.querySelector('h1').textContent).to.include('Courts');
            expect(mainContent.querySelectorAll('li').length).to.equal(2);
            expect(mainContent.querySelector('button').textContent).to.include('Next');
            expect(mainContent.querySelector('.court-form-container').style.display).to.equal('none');
        });

        it('should render message when no courts are found', () => {
            const mockCourts = { list: [], next: false, previous: false };

            courtViews.viewClubCourts(mockCourts, mainContent, 'club456', 2, 0);

            expect(mainContent.textContent).to.include('No courts found associated to this club');
            expect(mainContent.querySelector('button').textContent).to.include('Create Court');
        });
    });

    describe('viewCourtDetails', () => {
        it('should render court details and action buttons', () => {
            const court = {
                crid: 'court789',
                cid: 'club789',
                name: 'Test Court',
                clubName: 'Test Club'
            };

            courtViews.viewCourtDetails(court, mainContent);

            expect(mainContent.querySelector('h1').textContent).to.include('Court Details');
            expect(mainContent.querySelector('.card-header').textContent).to.include('Test Court');
            expect(mainContent.querySelector('a.btn-link').textContent).to.equal('Test Club');
            expect(mainContent.querySelectorAll('button').length).to.be.greaterThan(0);
        });
    });
});
