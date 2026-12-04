package com.example.medicalappointments.appointment.dto;

import com.example.medicalappointments.appointment.model.Appointment;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.patient.model.Patient;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CreateAppointmentCommand(
        @NotNull(message = "NULL_VALUE")
        @Positive(message = "NON_POSITIVE_VALUE")
        Long doctorId,
        @NotNull(message = "NULL_VALUE")
        @Positive(message = "NON_POSITIVE_VALUE")
        Long patientId,
        @NotNull(message = "NULL_VALUE")
        @Future(message = "DATE_NOT_IN_FUTURE")
        LocalDateTime dateTime,
        @NotBlank(message = "BLANK_VALUE")
        @Size(min = 3, max = 255, message = "INVALID_LENGTH")
        String reason
) {
    public static Appointment toEntity(CreateAppointmentCommand command, Doctor doctor,
                                       Patient patient, int durationMinutes) {
        return Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(durationMinutes)
                .reason(command.reason())
                .build();
    }
}
