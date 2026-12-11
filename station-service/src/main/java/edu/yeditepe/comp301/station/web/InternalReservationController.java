package edu.yeditepe.comp301.station.web;

import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.service.ChargingPointReservationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal API used only by the reservation service (service-to-service call).
 * <p>
 * Routes under {@code /internal} must NOT be exposed through the API gateway; the reservation
 * service calls station-service directly.
 */
@RestController
@RequestMapping("/internal/charging-points")
public class InternalReservationController {

    private final ChargingPointReservationService reservationService;

    public InternalReservationController(ChargingPointReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Marks the charging point as RESERVED.
     * <ul>
     *     <li>200 – reserved; the body contains the updated point and its new version</li>
     *     <li>404 – the point does not exist</li>
     *     <li>409 – the point is not AVAILABLE, or it was changed concurrently</li>
     * </ul>
     */
    @PostMapping("/{pointId}/reservation")
    public ChargingPointResponse reserve(@PathVariable Long pointId) {
        return reservationService.reserve(pointId);
    }
}
