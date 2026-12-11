package edu.yeditepe.comp301.station.integration;

import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.dto.StationDetailResponse;
import edu.yeditepe.comp301.station.dto.StationSummaryResponse;
import edu.yeditepe.comp301.station.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.station.service.StationQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the Flyway migrations and the list/filter queries against a real PostgreSQL database.
 */
class StationQueryIT extends AbstractPostgresIT {

    @Autowired
    private StationQueryService stationQueryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayAppliedBothMigrations() {
        List<String> versions = jdbcTemplate.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class);

        assertThat(versions).containsExactly("1", "2");
    }

    @Test
    void cityFilterIsCaseInsensitive() {
        assertThat(names(stationQueryService.findStations("istanbul", null, null)))
                .containsExactly("Sample Station Atasehir", "Sample Station Besiktas", "Sample Station Kadikoy");
    }

    @Test
    void connectorTypeFilterKeepsStationsWithThatConnector() {
        assertThat(names(stationQueryService.findStations(null, ConnectorType.CHADEMO, null)))
                .containsExactlyInAnyOrder("Sample Station Besiktas", "Sample Station Cankaya",
                        "Sample Station Nilufer");
    }

    @Test
    void availableFilterUsesConnectorTypeWhenGiven() {
        // Besiktas has CCS but it is occupied; Atasehir has CCS but it is reserved.
        assertThat(names(stationQueryService.findStations("Istanbul", ConnectorType.CCS, true)))
                .containsExactly("Sample Station Kadikoy");
    }

    @Test
    void availableFalseKeepsStationsWithoutAvailablePoints() {
        assertThat(names(stationQueryService.findStations("Istanbul", null, false)))
                .containsExactly("Sample Station Besiktas");
    }

    @Test
    void summaryCountsAvailablePoints() {
        StationSummaryResponse kadikoy = stationQueryService.findStations("Istanbul", null, null).stream()
                .filter(s -> s.name().equals("Sample Station Kadikoy"))
                .findFirst()
                .orElseThrow();

        assertThat(kadikoy.totalPoints()).isEqualTo(3);
        assertThat(kadikoy.availablePoints()).isEqualTo(2);
        assertThat(kadikoy.connectorTypes()).containsExactly(ConnectorType.TYPE2, ConnectorType.CCS);
    }

    @Test
    void stationDetailContainsChargingPointsOrderedByLabel() {
        Long kadikoyId = stationQueryService.findStations("Istanbul", ConnectorType.CCS, true).getFirst().id();

        StationDetailResponse detail = stationQueryService.getStation(kadikoyId);

        assertThat(detail.chargingPoints()).extracting("label").containsExactly("A1", "A2", "B1");
    }

    @Test
    void unknownIdsThrowNotFound() {
        assertThatThrownBy(() -> stationQueryService.getStation(999_999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> stationQueryService.getChargingPoint(999_999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static List<String> names(List<StationSummaryResponse> stations) {
        return stations.stream().map(StationSummaryResponse::name).toList();
    }
}
