package edu.yeditepe.comp301.station.web;

import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.dto.StationDetailResponse;
import edu.yeditepe.comp301.station.dto.StationSummaryResponse;
import edu.yeditepe.comp301.station.service.StationQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public, read-only station API. These routes are exposed through the API gateway.
 */
@RestController
@RequestMapping("/api")
public class StationController {

    private final StationQueryService stationQueryService;

    public StationController(StationQueryService stationQueryService) {
        this.stationQueryService = stationQueryService;
    }

    /**
     * Lists stations. All filters are optional and can be combined, for example
     * {@code GET /api/stations?city=Istanbul&connectorType=CCS&available=true}.
     */
    @GetMapping("/stations")
    public List<StationSummaryResponse> listStations(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) ConnectorType connectorType,
            @RequestParam(required = false) Boolean available) {
        return stationQueryService.findStations(city, connectorType, available);
    }

    @GetMapping("/stations/{stationId}")
    public StationDetailResponse getStation(@PathVariable Long stationId) {
        return stationQueryService.getStation(stationId);
    }

    @GetMapping("/charging-points/{pointId}")
    public ChargingPointResponse getChargingPoint(@PathVariable Long pointId) {
        return stationQueryService.getChargingPoint(pointId);
    }
}
