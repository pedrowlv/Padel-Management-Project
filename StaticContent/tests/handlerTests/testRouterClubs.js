import router from "../../SPA/utils/router.js";
import { clubhandler } from '../../SPA/handlers/clubsHandler.js';
import * as chai from "chai";

describe('router', function () {

    it('should find getClubs', function () {
        router.addRouteHandler("clubs", clubhandler.getClubs);
        const routeInfo = router.getRouteHandler("clubs");
        chai.expect(routeInfo.originalHandler).to.equal(clubhandler.getClubs);
    });

    it('should find getClubById', function () {
        router.addRouteHandler("clubs/{cid}", clubhandler.getClubById);
        const routeInfo = router.getRouteHandler("clubs/123");
        chai.expect(routeInfo.originalHandler).to.equal(clubhandler.getClubById);
    });

    it('should find getClubsByName', function () {
        router.addRouteHandler("clubs/search/", clubhandler.getClubsByName);
        const routeInfo = router.getRouteHandler("clubs/search/");
        chai.expect(routeInfo.originalHandler).to.equal(clubhandler.getClubsByName);
    });

    it('should find createClub', function () {
        router.addRouteHandler("clubs/create/{name}", clubhandler.createClub);
        const routeInfo = router.getRouteHandler("clubs/create/NovoClube");
        chai.expect(routeInfo.originalHandler).to.equal(clubhandler.createClub);
    });

})