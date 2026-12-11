package edu.yeditepe.comp301.station.service;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.domain.Station;
import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException;
import edu.yeditepe.comp301.station.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.station.repository.ChargingPointRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChargingPointReservationServiceTest {

    @Mock
    private ChargingPointRepository chargingPointRepository;

    @InjectMocks
    private ChargingPointReservationService reservationService;

    @Test
    void reservesAvailablePoint() {
        ChargingPoint point = pointWithStatus(ChargingPointStatus.AVAILABLE);
        when(chargingPointRepository.findWithStationById(10L)).thenReturn(Optional.of(point));
        when(chargingPointRepository.saveAndFlush(point)).thenReturn(point);

        ChargingPointResponse response = reservationService.reserve(10L);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.stationId()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(ChargingPointStatus.RESERVED);
        verify(chargingPointRepository).saveAndFlush(point);
    }

    @Test
    void throwsNotFoundForUnknownPoint() {
        when(chargingPointRepository.findWithStationById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.reserve(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(chargingPointRepository, never()).saveAndFlush(any());
    }

    @Test
    void throwsConflictWhenPointIsAlreadyReserved() {
        ChargingPoint point = pointWithStatus(ChargingPointStatus.RESERVED);
        when(chargingPointRepository.findWithStationById(10L)).thenReturn(Optional.of(point));

        assertThatThrownBy(() -> reservationService.reserve(10L))
                .isInstanceOf(ChargingPointUnavailableException.class);
        verify(chargingPointRepository, never()).saveAndFlush(any());
    }

    @Test
    void propagatesOptimisticLockingFailure() {
        ChargingPoint point = pointWithStatus(ChargingPointStatus.AVAILABLE);
        when(chargingPointRepository.findWithStationById(10L)).thenReturn(Optional.of(point));
        when(chargingPointRepository.saveAndFlush(point))
                .thenThrow(new ObjectOptimisticLockingFailureException(ChargingPoint.class, 10L));

        assertThatThrownBy(() -> reservationService.reserve(10L))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    private static ChargingPoint pointWithStatus(ChargingPointStatus status) {
        Station station = new Station("Test", "Istanbul", "Test Street 1",
                new BigDecimal("41.000000"), new BigDecimal("29.000000"));
        ReflectionTestUtils.setField(station, "id", 1L);
        ChargingPoint point = new ChargingPoint("A1", ConnectorType.CCS, new BigDecimal("120.00"),
                status, new BigDecimal("12.90"));
        ReflectionTestUtils.setField(point, "id", 10L);
        ReflectionTestUtils.setField(point, "version", 0L);
        station.addChargingPoint(point);
        return point;
    }
}
