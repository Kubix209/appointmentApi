package com.example.medicalappointments.appointment.dto;

import java.time.LocalDateTime;

public record AppointmentSearchCriteria(
        Long doctorId,
        Long patientId,
        LocalDateTime from,
        LocalDateTime to,
        String reason
) {
}
