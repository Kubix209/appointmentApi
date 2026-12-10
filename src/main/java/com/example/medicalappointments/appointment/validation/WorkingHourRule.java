package com.example.medicalappointments.appointment.validation;

import com.example.medicalappointments.common.exception.OutsideWorkingHoursException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Order(20)
@Component
public class WorkingHourRule implements  AppointmentTimeRule {

    @Override
    public void validate(LocalDateTime from, LocalDateTime to) {
        if (from.toLocalTime().isBefore(LocalTime.of(8, 0)) ||
                to.toLocalTime().isAfter(LocalTime.of(16, 0)) ||
                !to.toLocalDate().equals(from.toLocalDate())) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working hours");
        }
    }
}
