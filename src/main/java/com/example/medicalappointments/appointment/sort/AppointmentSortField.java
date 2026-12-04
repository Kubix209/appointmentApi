package com.example.medicalappointments.appointment.sort;

import com.example.medicalappointments.common.exception.InvalidSortFieldException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AppointmentSortField {

    DOCTOR_LAST_NAME("doctorLastName", "doctor.lastName"),
    PATIENT_LAST_NAME("patientLastName", "patient.lastName"),
    DATE_TIME("dateTime", "dateTime"),
    DURATION_MINUTES("durationMinutes", "durationMinutes");

    private final String sortBy;
    private final String property;

    public static AppointmentSortField fromSortBy(String sortBy) {
        for (AppointmentSortField appointmentSortField : AppointmentSortField.values()) {
            if (appointmentSortField.getSortBy().equals(sortBy)) {
                return appointmentSortField;
            }
        }
        throw new InvalidSortFieldException("Invalid sort field: " + sortBy);
    }
}

