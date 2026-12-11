package edu.yeditepe.comp301.station.service;

import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.dto.StationDetailResponse;
import edu.yeditepe.comp301.station.dto.StationSummaryResponse;
import edu.yeditepe.comp301.station.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.station.repository.ChargingPointRepository;
import edu.yeditepe.comp301.station.repository.StationRepository;
import edu.yeditepe.comp301.station.repository.StationSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read-only use cases of the public station API.
 */
@Service
@Transactional(readOnly = true)
public class StationQueryService {

    private final StationRepository stationRepository;
    private final ChargingPointRepository chargingPointRepository;

    public StationQueryService(StationRepository stationRepository,
                               ChargingPointRepository chargingPointRepository) {
        this.stationRepository = stationRepository;
        this.chargingPointRepository = chargingPointRepository;
    }

    public List<StationSummaryResponse> findStations(String city, ConnectorType connectorType, Boolean available) {
        return stationRepository
                .findAll(StationSpecifications.matching(city, connectorType, available), Sort.by("city", "name"))
                .stream()
                .map(StationSummaryResponse::from)
                .toList();
    }

    public StationDetailResponse getStation(Long stationId) {
        return stationRepository.findById(stationId)
                .map(StationDetailResponse::from)
                .orElseThrow(() -> ResourceNotFoundException.station(stationId));
    }

    public ChargingPointResponse getChargingPoint(Long pointId) {
        return chargingPointRepository.findWithStationById(pointId)
                .map(ChargingPointResponse::from)
                .orElseThrow(() -> ResourceNotFoundException.chargingPoint(pointId));
    }
}
