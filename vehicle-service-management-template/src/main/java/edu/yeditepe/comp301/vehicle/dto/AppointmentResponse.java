
package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record AppointmentResponse(
        Long id,
        Long customerId,
        Long vehicleId,
        LocalDate appointmentDate,
        String status,
        BigDecimal estimatedTotal,
        List<ItemResponse> items) {

    public record ItemResponse(
            Long id,
            String description,
            Long partId,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal) {
    }

    public static AppointmentResponse from(
            ServiceAppointment appointment) {

        List<ItemResponse> items = new ArrayList<>();

        for (AppointmentItem item : appointment.getItems()) {

            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            items.add(new ItemResponse(
                    item.getId(),
                    item.getDescription(),
                    item.getPartId(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    subtotal
            ));
        }

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getCustomer().getId(),
                appointment.getVehicle().getId(),
                appointment.getAppointmentDate(),
                appointment.getStatus(),
                appointment.getEstimatedTotal(),
                items
        );
    }
}
