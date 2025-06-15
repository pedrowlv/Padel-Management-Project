import router from "../../SPA/utils/router.js";
import { loginHandler } from '../../SPA/handlers/loginHandler.js';
import { homeHandler } from '../../SPA/handlers/homeHandler.js';

import * as chai from "chai";

describe('router', function () {

    it('should find get login', function () {
        router.addRouteHandler("login", loginHandler.getLogin);
        const routeInfo = router.getRouteHandler("login");
        chai.expect(routeInfo.originalHandler).to.equal(loginHandler.getLogin);
    });

    it('should find getSignUp', function () {
        router.addRouteHandler("signup", loginHandler.getSignUp);
        const routeInfo = router.getRouteHandler("signup");
        chai.expect(routeInfo.originalHandler).to.equal(loginHandler.getSignUp);
    });

    it('should find afterLogin', function () {
        router.addRouteHandler("afterlogin", loginHandler.afterLogin);
        const routeInfo = router.getRouteHandler("afterlogin");
        chai.expect(routeInfo.originalHandler).to.equal(loginHandler.afterLogin);
    });

    it('should find getHome', function () {
        router.addRouteHandler("home", homeHandler.getHome);
        const routeInfo = router.getRouteHandler("home");
        chai.expect(routeInfo.originalHandler).to.equal(homeHandler.getHome);
    });
})