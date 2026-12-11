package edu.yeditepe.comp301.station.dto;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.domain.Station;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * One row of {@code GET /api/stations}: the station plus aggregated charging point information.
 */
public record StationSummaryResponse(
        Long id,
        String name,
        String city,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        int totalPoints,
        int availablePoints,
        List<ConnectorType> connectorTypes,
        BigDecimal maxPowerKw,
        BigDecimal minPricePerKwh
) {

    public static StationSummaryResponse from(Station station) {
        List<ChargingPoint> points = station.getChargingPoints();
        int available = (int) points.stream().filter(p -> p.getStatus().isReservable()).count();
        List<ConnectorType> types = points.stream()
                .map(ChargingPoint::getConnectorType)
                .distinct()
                .sorted()
                .toList();
        BigDecimal maxPower = points.stream()
                .map(ChargingPoint::getPowerKw)
                .max(Comparator.naturalOrder())
                .orElse(null);
        BigDecimal minPrice = points.stream()
                .map(ChargingPoint::getPricePerKwh)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new StationSummaryResponse(
                station.getId(),
                station.getName(),
                station.getCity(),
                station.getAddress(),
                station.getLatitude(),
                station.getLongitude(),
                points.size(),
                available,
                types,
                maxPower,
                minPrice
        );
    }
}
