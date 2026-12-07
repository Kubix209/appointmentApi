package com.example.medicalappointments.appointment.validation;

import com.example.medicalappointments.common.exception.InvalidAppointmentTimeException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Order(40)
@Component
public class StartIntervalRule implements AppointmentTimeRule {

    private static final int SLOT_INTERVAL_MINUTES = 10;

    @Override
    public void validate(LocalDateTime from, LocalDateTime to) {
        if (from.getMinute() % SLOT_INTERVAL_MINUTES != 0 ||
                from.getSecond() != 0 ||
                from.getNano() != 0) {
            throw new InvalidAppointmentTimeException("Appointment must start at a " + SLOT_INTERVAL_MINUTES + " minute interval");
        }
    }
}
