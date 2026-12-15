package com.example.medicalappointments.appointment.dto;

import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record AppointmentSearchCriteria(
        @Positive(message = "NON_POSITIVE_VALUE")
        Long doctorId,
        @Positive(message = "NON_POSITIVE_VALUE")
        Long patientId,
        LocalDateTime from,
        LocalDateTime to,
        String reason
) {
}
