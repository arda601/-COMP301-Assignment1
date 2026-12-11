package edu.yeditepe.comp301.station.dto;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.domain.Station;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class StationSummaryResponseTest {

    @Test
    void aggregatesChargingPointInformation() {
        Station station = new Station("Test", "Izmir", "Test Street 1",
                new BigDecimal("38.400000"), new BigDecimal("27.100000"));
        station.addChargingPoint(new ChargingPoint("B1", ConnectorType.CCS, new BigDecimal("120.00"),
                ChargingPointStatus.OCCUPIED, new BigDecimal("12.90")));
        station.addChargingPoint(new ChargingPoint("A1", ConnectorType.TYPE2, new BigDecimal("22.00"),
                ChargingPointStatus.AVAILABLE, new BigDecimal("8.50")));
        station.addChargingPoint(new ChargingPoint("A2", ConnectorType.TYPE2, new BigDecimal("22.00"),
                ChargingPointStatus.AVAILABLE, new BigDecimal("8.50")));

        StationSummaryResponse summary = StationSummaryResponse.from(station);

        assertThat(summary.totalPoints()).isEqualTo(3);
        assertThat(summary.availablePoints()).isEqualTo(2);
        assertThat(summary.connectorTypes()).containsExactly(ConnectorType.TYPE2, ConnectorType.CCS);
        assertThat(summary.maxPowerKw()).isEqualByComparingTo("120");
        assertThat(summary.minPricePerKwh()).isEqualByComparingTo("8.50");
    }

    @Test
    void stationWithoutPointsHasEmptyAggregates() {
        Station station = new Station("Empty", "Bursa", "Test Street 2",
                new BigDecimal("40.200000"), new BigDecimal("28.900000"));

        StationSummaryResponse summary = StationSummaryResponse.from(station);

        assertThat(summary.totalPoints()).isZero();
        assertThat(summary.availablePoints()).isZero();
        assertThat(summary.connectorTypes()).isEmpty();
        assertThat(summary.maxPowerKw()).isNull();
        assertThat(summary.minPricePerKwh()).isNull();
    }
}
