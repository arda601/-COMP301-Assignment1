package edu.yeditepe.comp301.station.dto;

import edu.yeditepe.comp301.station.domain.Station;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response of {@code GET /api/stations/{stationId}}: the station with all of its charging points.
 */
public record StationDetailResponse(
        Long id,
        String name,
        String city,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        List<ChargingPointResponse> chargingPoints
) {

    public static StationDetailResponse from(Station station) {
        return new StationDetailResponse(
                station.getId(),
                station.getName(),
                station.getCity(),
                station.getAddress(),
                station.getLatitude(),
                station.getLongitude(),
                station.getChargingPoints().stream().map(ChargingPointResponse::from).toList()
        );
    }
}
