package edu.yeditepe.comp301.station.dto;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;

import java.math.BigDecimal;

/**
 * Charging point as returned by the public and internal APIs.
 * {@code version} is the optimistic locking version (D2).
 */
public record ChargingPointResponse(
        Long id,
        Long stationId,
        String stationName,
        String label,
        ConnectorType connectorType,
        BigDecimal powerKw,
        ChargingPointStatus status,
        BigDecimal pricePerKwh,
        Long version
) {

    public static ChargingPointResponse from(ChargingPoint point) {
        return new ChargingPointResponse(
                point.getId(),
                point.getStation().getId(),
                point.getStation().getName(),
                point.getLabel(),
                point.getConnectorType(),
                point.getPowerKw(),
                point.getStatus(),
                point.getPricePerKwh(),
                point.getVersion()
        );
    }
}
