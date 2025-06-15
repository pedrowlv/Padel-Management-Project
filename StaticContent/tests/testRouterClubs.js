import router from "../SPA/utils/router";
import { clubhandler } from '../SPA/handlers/clubsHandler.js';

describe('router', function () {
    it('should find getClubs', function () {
        router.addRouteHandler("clubs", clubhandler.getClubs); // Corrigido: use clubhandler em vez de handlers
        const routeInfo = router.getRouteHandler("clubs");
        routeInfo.handler.should.equal(clubhandler.getClubs);
    });
});