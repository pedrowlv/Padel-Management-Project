import router from "../../SPA/utils/router.js";
import { courtsHandler } from '../../SPA/handlers/courtsHandler.js';
import * as chai from "chai";

describe('router', function () {

    it('should find getClubCourts', function () {
        router.addRouteHandler("clubs/{cid}/courts", courtsHandler.getClubCourts);
        const routeInfo = router.getRouteHandler("clubs/1/courts");
        chai.expect(routeInfo.originalHandler).to.equal(courtsHandler.getClubCourts);
    });

    it('should find getCourtDetails', function () {
        router.addRouteHandler("courts/{crid}", courtsHandler.getCourtDetails);
        const routeInfo = router.getRouteHandler("courts/1");
        chai.expect(routeInfo.originalHandler).to.equal(courtsHandler.getCourtDetails);
    });

    it('should find createCourt', function () {
        router.addRouteHandler("courts/clubs/{cid}/create/{name}", courtsHandler.createCourt);
        const routeInfo = router.getRouteHandler("courts/clubs/1/create/courtcourt");
        chai.expect(routeInfo.originalHandler).to.equal(courtsHandler.createCourt);
    });

})