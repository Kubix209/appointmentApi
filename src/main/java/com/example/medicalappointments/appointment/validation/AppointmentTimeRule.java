package com.example.medicalappointments.appointment.validation;

import java.time.LocalDateTime;

public interface AppointmentTimeRule {

    void validate(LocalDateTime from, LocalDateTime to);
}
