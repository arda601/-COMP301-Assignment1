
package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(
            @Valid @RequestBody AppointmentRequest request) {

        return AppointmentResponse.from(s.create(request));
    }

    @GetMapping("/appointments/{id}")
    public AppointmentResponse getAppointment(
            @PathVariable Long id) {

        return AppointmentResponse.from(s.getById(id));
    }

    @GetMapping("/customers/{id}/appointments")
    public List<AppointmentResponse> customer(
            @PathVariable Long id) {

        List<AppointmentResponse> responses = new ArrayList<>();

        for (ServiceAppointment appointment : s.byCustomer(id)) {
            responses.add(AppointmentResponse.from(appointment));
        }

        return responses;
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<AppointmentResponse> vehicle(
            @PathVariable Long id) {

        List<AppointmentResponse> responses = new ArrayList<>();

        for (ServiceAppointment appointment : s.byVehicle(id)) {
            responses.add(AppointmentResponse.from(appointment));
        }

        return responses;
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }
    @GetMapping("/appointments/search")
    public List<AppointmentResponse> search(
            @RequestParam String status,
            @RequestParam java.time.LocalDate afterDate) {

        List<AppointmentResponse> responses = new ArrayList<>();

        for (ServiceAppointment appointment :
                s.byStatusAndDate(status, afterDate)) {

            responses.add(AppointmentResponse.from(appointment));
        }

        return responses;
    }
}
