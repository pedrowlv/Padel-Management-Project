import { errorViews } from '../../SPA/views/errorViews.js';
import { expect } from 'chai';
import { JSDOM } from 'jsdom';
import sinon from 'sinon';
import { helpers } from '../../SPA/html/HelperFunctions.js';

describe('errorViews module', () => {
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

    it('should render the error message', () => {
        const error = new Error('Something went wrong');

        errorViews.viewError(mainContent, error);

        expect(checkLoginStub.calledOnce).to.be.true;

        const container = mainContent.querySelector('.container');
        expect(container).to.exist;
        expect(container.textContent).to.include('Erro: Something went wrong');

        const h2 = container.querySelector('h2.text-danger');
        expect(h2).to.exist;
        expect(h2.textContent).to.equal('Erro: Something went wrong');
    });
});
