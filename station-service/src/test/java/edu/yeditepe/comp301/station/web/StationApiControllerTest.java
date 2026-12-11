package edu.yeditepe.comp301.station.web;

import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.dto.ChargingPointResponse;
import edu.yeditepe.comp301.station.dto.StationSummaryResponse;
import edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException;
import edu.yeditepe.comp301.station.exception.GlobalExceptionHandler;
import edu.yeditepe.comp301.station.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.station.service.ChargingPointReservationService;
import edu.yeditepe.comp301.station.service.StationQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web layer unit tests: controllers + exception handler with mocked services (no Spring context, no database).
 */
class StationApiControllerTest {

    private StationQueryService stationQueryService;
    private ChargingPointReservationService reservationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        stationQueryService = mock(StationQueryService.class);
        reservationService = mock(ChargingPointReservationService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new StationController(stationQueryService),
                        new InternalReservationController(reservationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listPassesFiltersToService() throws Exception {
        StationSummaryResponse summary = new StationSummaryResponse(1L, "Sample Station Kadikoy", "Istanbul",
                "Sample Street 1", new BigDecimal("40.990200"), new BigDecimal("29.029100"), 3, 2,
                List.of(ConnectorType.TYPE2, ConnectorType.CCS), new BigDecimal("120.00"), new BigDecimal("8.50"));
        when(stationQueryService.findStations("Istanbul", ConnectorType.CCS, true)).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/stations")
                        .param("city", "Istanbul")
                        .param("connectorType", "CCS")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Sample Station Kadikoy"))
                .andExpect(jsonPath("$[0].availablePoints").value(2))
                .andExpect(jsonPath("$[0].connectorTypes[1]").value("CCS"));

        verify(stationQueryService).findStations("Istanbul", ConnectorType.CCS, true);
    }

    @Test
    void listWithoutFiltersPassesNulls() throws Exception {
        when(stationQueryService.findStations(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void invalidConnectorTypeReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/stations").param("connectorType", "USB"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(stationQueryService);
    }

    @Test
    void unknownStationReturns404ProblemDetail() throws Exception {
        when(stationQueryService.getStation(42L)).thenThrow(ResourceNotFoundException.station(42L));

        mockMvc.perform(get("/api/stations/42"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Station with id 42 was not found"));
    }

    @Test
    void returnsChargingPointDetail() throws Exception {
        when(stationQueryService.getChargingPoint(7L)).thenReturn(point(7L, ChargingPointStatus.AVAILABLE, 0L));

        mockMvc.perform(get("/api/charging-points/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.connectorType").value("CCS"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void reservationReturnsUpdatedPoint() throws Exception {
        when(reservationService.reserve(7L)).thenReturn(point(7L, ChargingPointStatus.RESERVED, 1L));

        mockMvc.perform(post("/internal/charging-points/7/reservation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void reservationOfFullPointReturns409ProblemDetail() throws Exception {
        when(reservationService.reserve(7L))
                .thenThrow(new ChargingPointUnavailableException(7L, ChargingPointStatus.OCCUPIED));

        mockMvc.perform(post("/internal/charging-points/7/reservation"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/charging-point-unavailable"))
                .andExpect(jsonPath("$.pointId").value(7))
                .andExpect(jsonPath("$.currentStatus").value("OCCUPIED"));
    }

    @Test
    void concurrentReservationReturns409ProblemDetail() throws Exception {
        when(reservationService.reserve(anyLong()))
                .thenThrow(new ObjectOptimisticLockingFailureException("ChargingPoint", 7L));

        mockMvc.perform(post("/internal/charging-points/7/reservation"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/concurrent-update"));
    }

    @Test
    void unexpectedErrorReturns500WithoutInternalDetails() throws Exception {
        when(stationQueryService.findStations(any(), any(), any()))
                .thenThrow(new IllegalStateException("database password is wrong"));

        mockMvc.perform(get("/api/stations"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."));
    }

    private static ChargingPointResponse point(Long id, ChargingPointStatus status, Long version) {
        return new ChargingPointResponse(id, 1L, "Sample Station Kadikoy", "B1", ConnectorType.CCS,
                new BigDecimal("120.00"), status, new BigDecimal("12.90"), version);
    }
}
