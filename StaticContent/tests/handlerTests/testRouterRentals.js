import router from "../../SPA/utils/router.js";
import { rentalsHandler } from '../../SPA/handlers/rentalsHandler.js';
import * as chai from "chai";

describe('router', function () {

    it('should find getCourtRentals', function () {
        router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}", rentalsHandler.getCourtRentals);
        const routeInfo = router.getRouteHandler("rentals/courts/1/clubs/1");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.getCourtRentals);
    });

    it('should find getRentalDetails', function () {
        router.addRouteHandler("rentals/{rid}", rentalsHandler.getRentalDetails);
        const routeInfo = router.getRouteHandler("rentals/1");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.getRentalDetails);
    });

    it('should find getUserRentals', function () {
        router.addRouteHandler("rentals/users/{uid}", rentalsHandler.getUserRentals);
        const routeInfo = router.getRouteHandler("rentals/users/1");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.getUserRentals);
    });

    it('should find getAvailableHours', function () {
        router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/available/{date}", rentalsHandler.getAvailableHours);
        const routeInfo = router.getRouteHandler("rentals/courts/1/clubs/1/available/2026-06-01");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.getAvailableHours);
    });

    it('should find getRentalsByDate', function () {
        router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/date/{date}", rentalsHandler.getRentalsByDate);
        const routeInfo = router.getRouteHandler("rentals/courts/1/clubs/1/date/2023-06-01");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.getRentalsByDate);
    });

    it('should find createRental', function () {
        router.addRouteHandler("rentals/courts/{crid}/clubs/{cid}/create/{date}/{startTime}/{endTime}", rentalsHandler.createRental);
        const routeInfo = router.getRouteHandler("rentals/courts/1/clubs/1/create/2023-06-01/10/12");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.createRental);
    });

    it('should find updateRental', function () {
        router.addRouteHandler("rentals/update/{rid}/{date}/{startTime}/{endTime}", rentalsHandler.updateRental);
        const routeInfo = router.getRouteHandler("rentals/update/1/2025-06-01/11/12");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.updateRental);
    });

    it('should find deleteRental', function () {
        router.addRouteHandler("rentals/delete/{rid}", rentalsHandler.deleteRental);
        const routeInfo = router.getRouteHandler("rentals/delete/1");
        chai.expect(routeInfo.originalHandler).to.equal(rentalsHandler.deleteRental);
    });

})