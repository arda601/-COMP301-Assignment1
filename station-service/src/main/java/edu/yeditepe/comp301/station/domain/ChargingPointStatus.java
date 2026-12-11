package edu.yeditepe.comp301.station.domain;

/**
 * Current state of a charging point. Only {@link #AVAILABLE} points can be reserved.
 */
public enum ChargingPointStatus {
    AVAILABLE,
    RESERVED,
    OCCUPIED,
    OUT_OF_SERVICE;

    public boolean isReservable() {
        return this == AVAILABLE;
    }
}
