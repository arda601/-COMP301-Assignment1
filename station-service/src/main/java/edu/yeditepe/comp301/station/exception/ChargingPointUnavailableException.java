package edu.yeditepe.comp301.station.exception;

import edu.yeditepe.comp301.station.domain.ChargingPointStatus;

/**
 * Thrown when a reservation is requested for a point that is not AVAILABLE. Mapped to HTTP 409.
 */
public class ChargingPointUnavailableException extends RuntimeException {

    private final Long pointId;
    private final ChargingPointStatus currentStatus;

    public ChargingPointUnavailableException(Long pointId, ChargingPointStatus currentStatus) {
        super("Charging point " + pointId + " cannot be reserved because its status is " + currentStatus);
        this.pointId = pointId;
        this.currentStatus = currentStatus;
    }

    public Long getPointId() {
        return pointId;
    }

    public ChargingPointStatus getCurrentStatus() {
        return currentStatus;
    }
}
