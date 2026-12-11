package edu.yeditepe.comp301.station.domain;

import edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargingPointTest {

    @Test
    void reserveChangesAvailablePointToReserved() {
        ChargingPoint point = point(ChargingPointStatus.AVAILABLE);

        point.reserve();

        assertThat(point.getStatus()).isEqualTo(ChargingPointStatus.RESERVED);
    }

    @ParameterizedTest
    @EnumSource(value = ChargingPointStatus.class, names = "AVAILABLE", mode = EnumSource.Mode.EXCLUDE)
    void reserveRejectsPointThatIsNotAvailable(ChargingPointStatus status) {
        ChargingPoint point = point(status);

        assertThatThrownBy(point::reserve)
                .isInstanceOf(ChargingPointUnavailableException.class)
                .hasMessageContaining(status.name());
        assertThat(point.getStatus()).isEqualTo(status);
    }

    @Test
    void addChargingPointLinksBothSides() {
        Station station = new Station("Test", "Istanbul", "Test Street 1",
                new BigDecimal("41.000000"), new BigDecimal("29.000000"));
        ChargingPoint point = point(ChargingPointStatus.AVAILABLE);

        station.addChargingPoint(point);

        assertThat(station.getChargingPoints()).containsExactly(point);
        assertThat(point.getStation()).isSameAs(station);
    }

    private static ChargingPoint point(ChargingPointStatus status) {
        return new ChargingPoint("A1", ConnectorType.TYPE2, new BigDecimal("22.00"), status, new BigDecimal("8.50"));
    }
}
