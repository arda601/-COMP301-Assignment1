
package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AppointmentService {

    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(
            CustomerRepository c,
            VehicleRepository v,
            ServiceAppointmentRepository a,
            PartsInventoryClient i) {

        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public ServiceAppointment create(AppointmentRequest request) {

        Customer customer = customers
                .findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        Vehicle vehicle = vehicles
                .findById(request.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found"));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to customer");
        }

        ServiceAppointment appointment = new ServiceAppointment(
                request.appointmentDate(),
                "PENDING",
                customer,
                vehicle);

        BigDecimal total = BigDecimal.ZERO;

        Map<Long, Integer> quantities = new HashMap<>();

        for (AppointmentRequest.ItemRequest item : request.items()) {

            if (item.partId() == null || item.partId() <= 0
                    || item.quantity() == null || item.quantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid part ID or quantity");
            }

            quantities.merge(
                    item.partId(),
                    item.quantity(),
                    Integer::sum);
        }

        for (AppointmentRequest.ItemRequest item : request.items()) {

            PartsInventoryClient.PartResponse part =
                    inventory.getPart(item.partId());

            PartsInventoryClient.AvailabilityResponse availability =
                    inventory.checkAvailability(
                            item.partId(),
                            quantities.get(item.partId()));

            if (!availability.available()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for part " + item.partId());
            }

            BigDecimal subtotal = part.unitPrice().multiply(
                    BigDecimal.valueOf(item.quantity()));

            total = total.add(subtotal);

            AppointmentItem appointmentItem = new AppointmentItem(
                    item.description(),
                    item.partId(),
                    item.quantity(),
                    part.unitPrice());

            appointment.addItem(appointmentItem);
        }

        appointment.setEstimatedTotal(total);

        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getById(Long id) {

        ServiceAppointment appointment = appointments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"));

        appointment.getItems().size();

        return appointment;
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
    public List<ServiceAppointment> byStatusAndDate(
            String status, java.time.LocalDate afterDate) {

        return appointments.findByStatusAndDateAfter(
                status, afterDate);
    }
}
