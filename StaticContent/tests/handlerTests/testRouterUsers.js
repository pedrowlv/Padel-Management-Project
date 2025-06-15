import router from "../../SPA/utils/router.js";
import { userHandler } from '../../SPA/handlers/usesrHandler.js';
import * as chai from "chai";

describe('router', function () {

    it('should find createUser', function () {
        router.addRouteHandler("users/create", userHandler.createUser);
        const routeInfo = router.getRouteHandler("users/create");
        chai.expect(routeInfo.originalHandler).to.equal(userHandler.createUser);
    });

    it('should find getUser', function () {
        router.addRouteHandler("users/{uid}", userHandler.getUser);
        const routeInfo = router.getRouteHandler("users/1");
        chai.expect(routeInfo.originalHandler).to.equal(userHandler.getUser);
    });

})