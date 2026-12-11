package edu.yeditepe.comp301.station.integration;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException;
import edu.yeditepe.comp301.station.repository.ChargingPointRepository;
import edu.yeditepe.comp301.station.service.ChargingPointReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Reservation flow and optimistic locking (D2) against a real PostgreSQL database.
 */
class ReservationIT extends AbstractPostgresIT {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ChargingPointReservationService reservationService;

    @Autowired
    private ChargingPointRepository chargingPointRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void firstReservationSucceedsAndSecondReturns409() throws Exception {
        Long pointId = createAvailablePoint().getId();

        mockMvc.perform(post("/internal/charging-points/{id}/reservation", pointId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(post("/internal/charging-points/{id}/reservation", pointId))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.currentStatus").value("RESERVED"));

        assertThat(chargingPointRepository.findById(pointId).orElseThrow().getStatus())
                .isEqualTo(ChargingPointStatus.RESERVED);
    }

    @Test
    void unknownPointReturns404() throws Exception {
        mockMvc.perform(post("/internal/charging-points/{id}/reservation", 999_999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/resource-not-found"));
    }

    @Test
    void staleVersionIsRejectedByOptimisticLocking() {
        Long pointId = createAvailablePoint().getId();
        // A copy read before the reservation still has version 0.
        ChargingPoint staleCopy = chargingPointRepository.findById(pointId).orElseThrow();

        reservationService.reserve(pointId);

        staleCopy.reserve(); // still AVAILABLE in memory, so the domain check passes
        assertThatThrownBy(() -> chargingPointRepository.saveAndFlush(staleCopy))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void onlyOneOfManyConcurrentReservationsSucceeds() throws Exception {
        Long pointId = createAvailablePoint().getId();
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Callable<Boolean> attempt = () -> {
                    start.await();
                    try {
                        reservationService.reserve(pointId);
                        return true;
                    } catch (ChargingPointUnavailableException | ObjectOptimisticLockingFailureException ex) {
                        return false; // both are returned to the client as 409
                    }
                };
                results.add(executor.submit(attempt));
            }
            start.countDown();

            long successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get()) {
                    successes++;
                }
            }
            assertThat(successes).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }

        ChargingPoint point = chargingPointRepository.findById(pointId).orElseThrow();
        assertThat(point.getStatus()).isEqualTo(ChargingPointStatus.RESERVED);
        assertThat(point.getVersion()).isEqualTo(1L);
    }
}
