package edu.yeditepe.comp301.station.service;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.station.repository.ChargingPointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reserves charging points on behalf of the reservation service (internal API).
 * <p>
 * Concurrency is handled with optimistic locking (D2): the {@code @Version} column is checked when
 * the update is flushed. If another transaction changed the point in the meantime, Spring throws
 * {@link org.springframework.orm.ObjectOptimisticLockingFailureException}, which is mapped to 409.
 */
@Service
public class ChargingPointReservationService {

    private final ChargingPointRepository chargingPointRepository;

    public ChargingPointReservationService(ChargingPointRepository chargingPointRepository) {
        this.chargingPointRepository = chargingPointRepository;
    }

    /**
     * @throws ResourceNotFoundException                                     if the point does not exist (404)
     * @throws edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException if the point is not AVAILABLE (409)
     * @throws org.springframework.orm.ObjectOptimisticLockingFailureException          on a concurrent update (409)
     */
    @Transactional
    public ChargingPointResponse reserve(Long pointId) {
        ChargingPoint point = chargingPointRepository.findWithStationById(pointId)
                .orElseThrow(() -> ResourceNotFoundException.chargingPoint(pointId));

        point.reserve();

        // Flush now so a version conflict surfaces here (as a translated Spring exception)
        // and the response contains the incremented version.
        ChargingPoint saved = chargingPointRepository.saveAndFlush(point);
        return ChargingPointResponse.from(saved);
    }
}
