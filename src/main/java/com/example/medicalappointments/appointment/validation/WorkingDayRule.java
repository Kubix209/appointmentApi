package com.example.medicalappointments.appointment.validation;

import com.example.medicalappointments.common.exception.OutsideWorkingHoursException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Order(10)
@Component
public class WorkingDayRule implements AppointmentTimeRule {

    @Override
    public void validate(LocalDateTime from, LocalDateTime to) {
        if (from.getDayOfWeek() == DayOfWeek.SATURDAY ||
                from.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working days");
        }
    }
}
