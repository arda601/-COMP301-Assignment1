package edu.yeditepe.comp301.station.integration;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.domain.Station;
import edu.yeditepe.comp301.station.repository.StationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Base class for database tests. Tests are skipped (not failed) when Docker is not available.
 * <p>
 * Tests that change data create their own station in a unique city, so they never affect the
 * Flyway sample data that the filter tests rely on.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
abstract class AbstractPostgresIT {

    @Autowired
    protected StationRepository stationRepository;

    /** Saves a new station in a unique city with one AVAILABLE Type 2 point and returns that point. */
    protected ChargingPoint createAvailablePoint() {
        Station station = new Station("Test Station", "Testville-" + UUID.randomUUID(), "Test Street 1",
                new BigDecimal("41.000000"), new BigDecimal("29.000000"));
        station.addChargingPoint(new ChargingPoint("A1", ConnectorType.TYPE2, new BigDecimal("22.00"),
                ChargingPointStatus.AVAILABLE, new BigDecimal("8.50")));
        return stationRepository.save(station).getChargingPoints().getFirst();
    }
}
