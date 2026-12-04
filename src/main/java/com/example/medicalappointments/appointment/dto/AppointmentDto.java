package com.example.medicalappointments.appointment.dto;

import com.example.medicalappointments.appointment.model.Appointment;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AppointmentDto(
        Long id,
        Long doctorId,
        String doctorFirstName,
        String doctorLastName,
        Long patientId,
        String patientFirstName,
        String patientLastName,
        LocalDateTime dateTime,
        int durationMinutes,
        String reason
) {
    public static AppointmentDto fromEntity(Appointment appointment) {
        return AppointmentDto.builder()
                .id(appointment.getId())
                .doctorId(appointment.getDoctor().getId())
                .doctorFirstName(appointment.getDoctor().getFirstName())
                .doctorLastName(appointment.getDoctor().getLastName())
                .patientId(appointment.getPatient().getId())
                .patientFirstName(appointment.getPatient().getFirstName())
                .patientLastName(appointment.getPatient().getLastName())
                .dateTime(appointment.getDateTime())
                .durationMinutes(appointment.getDurationMinutes())
                .reason(appointment.getReason())
                .build();
    }
}
