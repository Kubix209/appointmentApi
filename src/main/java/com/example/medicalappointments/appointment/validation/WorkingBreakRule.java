package com.example.medicalappointments.appointment.validation;

import com.example.medicalappointments.common.exception.OutsideWorkingHoursException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Order(30)
@Component
public class WorkingBreakRule implements AppointmentTimeRule {

    @Override
    public void validate(LocalDateTime from, LocalDateTime to) {
        if (from.toLocalTime().isBefore(LocalTime.of(11, 30)) &&
                to.toLocalTime().isAfter(LocalTime.of(11, 0))) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working hours");
        }
    }
}
